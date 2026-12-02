#!/usr/bin/env bash
# 在独立模拟器中运行原生交互回归或生产匿名与搜索验收，并校验目标场景均实际通过。
set -euo pipefail

test_package=xyz.hlovet.portal.prototype

# 回环与生产用例分别声明接口来源，生产写入使用本次运行专属的安装包和话题编号。
case "${DEVICE_SCENARIO:?}" in
  loopback)
    test_targets=(
      'NativeDiscoverAnonymousLayoutDeviceTest#anonymousDetailRetrySurvivesSearchChange'
      'NativeRichEditorHistoryTest#unlinkSupportsCaretAndSelectedText'
      'NativeRichEditorInteractionTest#softKeyboardSpaceConvertsMarkdownBlocks'
      'NativeSearchDeviceTest#emptySearchOffersDiscoveryAndCatalog'
    )
    test_selector="$test_package.NativeDiscoverAnonymousLayoutDeviceTest,$test_package.${test_targets[1]},$test_package.NativeRichEditorInteractionTest,$test_package.NativeSearchDeviceTest"
    gradle_args=(
      '-PpreviewApiBaseUrl=http://127.0.0.1:39871'
      '-PpreviewPortalBaseUrl=http://127.0.0.1:39871'
    )
    ;;
  production|production-search)
    test_targets=('NativeProductionSearchDeviceTest#emptySearchOpensProductionDiscoveryAndRestoresQuery')
    test_selector="$test_package.NativeProductionSearchDeviceTest"
    package="xyz.hlovet.portal.productionqa.run${GITHUB_RUN_ID}a${GITHUB_RUN_ATTEMPT}"
    gradle_args=(
      "-PnativeApplicationId=$package"
      '-PpreviewApiBaseUrl=https://5200918.xyz/api'
      '-PpreviewPortalBaseUrl=https://5200918.xyz'
      "-Pandroid.testInstrumentationRunnerArguments.productionAnonymousPackage=$package"
    )
    # 单独复跑搜索时只读取现有内容。完整生产回归才创建本次运行专属话题。
    if [[ "$DEVICE_SCENARIO" == production ]]; then
      test_targets+=('NativeProductionAnonymousTopicDeviceTest#anonymousTopicLifecycleOnProduction')
      test_selector="$test_package.NativeProductionAnonymousTopicDeviceTest,$test_selector"
      gradle_args+=("-Pandroid.testInstrumentationRunnerArguments.productionAnonymousCase=ci-${GITHUB_RUN_ID}-${GITHUB_RUN_ATTEMPT}")
    fi
    ;;
  *)
    printf 'Unknown device scenario: %s\n' "$DEVICE_SCENARIO" >&2
    exit 2
    ;;
esac

# 真正的设备用例由 Gradle 安装运行，限制并发编译以便为模拟器保留内存。
node apps/android/tools/run-android-with-memory-gate.mjs \
  :prototype:connectedDebugAndroidTest --no-daemon --max-workers=2 \
  "-Pandroid.testInstrumentationRunnerArguments.class=$test_selector" \
  "${gradle_args[@]}"

# 假设不满足时 JUnit 可能跳过用例，通过 XML 确认目标用例已实际完成。
python3 - "$test_package" "${test_targets[@]}" <<'PY'
import sys
from pathlib import Path
from xml.etree import ElementTree

# 读取本次设备报告，按类名和方法名匹配实际运行记录。
results = Path("apps/android/prototype/build/outputs/androidTest-results/connected/debug")
cases = [
    case
    for report in results.rglob("TEST-*.xml")
    for case in ElementTree.parse(report).iter("testcase")
]
test_package, *targets = sys.argv[1:]
for target in targets:
    test_class, method = target.split("#")
    matches = [
        case for case in cases
        if case.get("classname") == f"{test_package}.{test_class}" and case.get("name") == method
    ]
    if not matches or any(case.find(tag) is not None for case in matches for tag in ("skipped", "failure", "error")):
        sys.exit(f"Device report does not show a completed pass for {target}")
    print(f"Device report confirms {target}")
PY
