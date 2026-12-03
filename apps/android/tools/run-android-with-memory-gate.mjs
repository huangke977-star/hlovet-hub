#!/usr/bin/env node

import os from 'node:os';
import path from 'node:path';
import { spawn } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const EXIT_MEMORY_GATE = 78;
const DEFAULT_MIN_FREE_GIB = 8;
const scriptDirectory = path.dirname(fileURLToPath(import.meta.url));
const androidDirectory = path.resolve(scriptDirectory, '..');

/**
 * 合并 Windows PowerShell 在无引号传参时拆开的点分 Gradle property。
 *
 * 例如 -Pandroid.test... 会到达 Node 后变成 -Pandroid 和 .test...，这里只在紧邻的
 * Gradle property 后续片段上重新拼接，避免它被 Gradle 误认为是任务名。
 * @param {string[]} args 进程启动时收到的原始参数。
 * @returns {string[]} 修复拆分后的 Gradle/门禁参数。
 */
function mergeSplitGradleProperties(args) {
  // 只有 Windows 有这种拆参，其他平台的 Gradle 参数保持原样。
  if (process.platform !== 'win32') return args;

  // 只合并紧邻 -P 的点分片段，避免修改普通任务名或门禁选项。
  const result = [];
  for (const argument of args) {
    const previous = result[result.length - 1];
    if (argument.startsWith('.') && previous?.startsWith('-P')) {
      result[result.length - 1] = previous + argument;
    } else {
      result.push(argument);
    }
  }
  return result;
}

/**
 * 将命令行参数拆分为内存门禁参数和需要传给 Gradle Wrapper 的参数。
 * @returns {{checkOnly: boolean, minFreeGiB: number, gradleArgs: string[]}} 门禁配置和剩余参数。
 */
function parseArguments() {
  const args = mergeSplitGradleProperties(process.argv.slice(2));
  let checkOnly = false;
  let minFreeGiB = DEFAULT_MIN_FREE_GIB;
  const gradleArgs = [];

  // 只消费门禁自身的选项，其余参数必须原样交给 Gradle，避免改变测试命令语义。
  for (let index = 0; index < args.length; index += 1) {
    const argument = args[index];
    if (argument === '--check-only') {
      checkOnly = true;
      continue;
    }
    if (argument === '--min-free-gib') {
      const value = args[index + 1];
      if (value === undefined) {
        throw new Error('--min-free-gib 需要一个数值参数。');
      }
      minFreeGiB = Number(value);
      index += 1;
      continue;
    }
    if (argument.startsWith('--min-free-gib=')) {
      minFreeGiB = Number(argument.slice('--min-free-gib='.length));
      continue;
    }
    gradleArgs.push(argument);
  }

  // 门槛只能提高不能降低，避免命令行参数绕过已确认的 8 GiB 安全线。
  if (!Number.isFinite(minFreeGiB) || minFreeGiB < DEFAULT_MIN_FREE_GIB) {
    throw new Error(`--min-free-gib 不能低于已确认的 ${DEFAULT_MIN_FREE_GIB} GiB 安全线。`);
  }

  return { checkOnly, minFreeGiB, gradleArgs };
}

/**
 * 读取当前机器的可用物理内存，并返回 GiB 口径，便于和用户确认的安全线比较。
 * @returns {number} 当前可用物理内存 GiB。
 */
function getFreeMemoryGiB() {
  return os.freemem() / 1024 ** 3;
}

/**
 * 输出内存门禁结果。
 * @param {number} freeMemoryGiB 当前可用物理内存 GiB。
 * @param {number} minFreeGiB 允许启动任务的最低可用内存 GiB。
 * @returns {boolean} 是否允许继续执行。
 */
function printMemoryGateResult(freeMemoryGiB, minFreeGiB) {
  const allowed = freeMemoryGiB >= minFreeGiB;
  const status = allowed ? '通过' : '拦截';
  console.log(`[android-memory-gate] ${status}: 可用物理内存 ${freeMemoryGiB.toFixed(2)} GiB，安全线 ${minFreeGiB.toFixed(2)} GiB。`);
  if (!allowed) {
    console.error('[android-memory-gate] 为避免内存提交不足导致应用或测试进程退出，未启动 Gradle。');
  }
  return allowed;
}

/**
 * 解析用于运行 Gradle Wrapper 主类的 Java 可执行文件。
 * @returns {string} JAVA_HOME 内的 java，或依赖 PATH 解析的 java。
 */
function resolveJavaExecutable() {
  // 与 Wrapper 一样优先使用指定 JDK，未指定时由系统 PATH 选择。
  const javaHome = process.env.JAVA_HOME?.trim();
  if (!javaHome) return 'java';
  return path.join(javaHome, 'bin', 'java.exe');
}

/**
 * 在内存通过后启动 Gradle Wrapper，并以参数数组透传原始 Gradle 参数。
 *
 * Windows 上绕过 gradlew.bat 和 cmd 的二次拆分，避免 -Pxxx.yyy 被错误解析成独立任务。
 * @param {string[]} gradleArgs 需要传给 Gradle Wrapper 的参数。
 * @returns {Promise<number>} Gradle Wrapper 的退出码。
 */
function runGradle(gradleArgs) {
  // Windows 沿用 Wrapper 的内存上限，直接把 Gradle 参数作为数组传给 Java。
  const windows = process.platform === 'win32';
  const command = windows ? resolveJavaExecutable() : './gradlew';
  const wrapperArgs = windows
    ? ['-Xmx64m', '-Xms64m', '-cp', path.join(androidDirectory, 'gradle', 'wrapper', 'gradle-wrapper.jar'), 'org.gradle.wrapper.GradleWrapperMain', ...gradleArgs]
    : gradleArgs;

  // 将 Wrapper 的退出结果交回门禁脚本，保留 Gradle 的日志与失败状态。
  return new Promise((resolve, reject) => {
    const child = spawn(command, wrapperArgs, {
      cwd: androidDirectory,
      stdio: 'inherit',
      shell: false,
    });
    child.on('error', reject);
    child.on('exit', (code, signal) => {
      if (signal) {
        reject(new Error(`Gradle Wrapper 被信号 ${signal} 终止。`));
        return;
      }
      resolve(code ?? 1);
    });
  });
}

/**
 * 执行内存检查或在通过后运行 Gradle。
 * @returns {Promise<void>} 执行完成。
 */
async function main() {
  let options;
  try {
    // 先解析门禁参数，保证非法门槛不会触发任何高内存任务。
    options = parseArguments();
  } catch (error) {
    console.error(`[android-memory-gate] ${error.message}`);
    process.exitCode = 2;
    return;
  }

  // 每次启动前重新读取内存，不使用上一次检查结果，避免检查和执行之间出现状态漂移。
  const freeMemoryGiB = getFreeMemoryGiB();
  if (!printMemoryGateResult(freeMemoryGiB, options.minFreeGiB)) {
    process.exitCode = EXIT_MEMORY_GATE;
    return;
  }

  // 只检查模式到此结束，适合在 CI 或人工执行 Gradle 前快速确认资源条件。
  if (options.checkOnly) {
    return;
  }

  try {
    // 仅在门禁通过后启动 Gradle，并保持 Gradle 参数、输出和退出码不变。
    process.exitCode = await runGradle(options.gradleArgs);
  } catch (error) {
    console.error(`[android-memory-gate] 无法启动 Gradle Wrapper：${error.message}`);
    process.exitCode = 1;
  }
}

main();
