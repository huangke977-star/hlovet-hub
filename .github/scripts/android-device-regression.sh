#!/usr/bin/env bash
# 在独立模拟器中运行回环用例或生产匿名生命周期，并校验设备报告确实包含目标场景。
set -euo pipefail

# 回环与生产用例分别声明接口来源，生产写入使用本次运行专属的安装包和话题编号。
case "${DEVICE_SCENARIO:?}" in
  loopback)
    test_class=NativeDiscoverAnonymousLayoutDeviceTest
    gradle_args=(
      '-PpreviewApiBaseUrl=http://127.0.0.1:39871'
      '-PpreviewPortalBaseUrl=http://127.0.0.1:39871'
    )
    ;;
  production)
    test_class=NativeProductionAnonymousTopicDeviceTest
    package="xyz.hlovet.portal.productionqa.run${GITHUB_RUN_ID}a${GITHUB_RUN_ATTEMPT}"
    gradle_args=(
      "-PnativeApplicationId=$package"
      '-PpreviewApiBaseUrl=https://5200918.xyz/api'
      '-PpreviewPortalBaseUrl=https://5200918.xyz'
      "-Pandroid.testInstrumentationRunnerArguments.productionAnonymousCase=ci-${GITHUB_RUN_ID}-${GITHUB_RUN_ATTEMPT}"
      "-Pandroid.testInstrumentationRunnerArguments.productionAnonymousPackage=$package"
    )
    ;;
  *)
    printf 'Unknown device scenario: %s\n' "$DEVICE_SCENARIO" >&2
    exit 2
    ;;
esac

# 真正的设备用例由 Gradle 安装运行，限制并发编译以便为模拟器保留内存。
node apps/android/tools/run-android-with-memory-gate.mjs \
  :prototype:connectedDebugAndroidTest --no-daemon --max-workers=2 \
  "-Pandroid.testInstrumentationRunnerArguments.class=xyz.hlovet.portal.prototype.$test_class" \
  "${gradle_args[@]}"

# 假设不满足时 JUnit 可能跳过用例，通过 XML 确认目标用例已实际完成。
python3 - "$test_class" <<'PY'
import sys
from pathlib import Path
from xml.etree import ElementTree

test_class = sys.argv[1]
results = Path("apps/android/prototype/build/outputs/androidTest-results/connected/debug")
target = ("anonymousTopicLifecycleOnProduction" if test_class == "NativeProductionAnonymousTopicDeviceTest"
          else "anonymousDetailRetrySurvivesSearchChange")
cases = [
    case
    for report in results.rglob("TEST-*.xml")
    for case in ElementTree.parse(report).iter("testcase")
    if case.get("classname", "").endswith("." + test_class) and case.get("name") == target
]
if not cases or any(case.find(tag) is not None for case in cases for tag in ("skipped", "failure", "error")):
    sys.exit(f"Device report does not show a completed pass for {test_class}.{target}")
print(f"Device report confirms {test_class}.{target}")
PY
