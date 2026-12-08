# Android 与 PC 功能覆盖矩阵

## 生产 0.1.2 发布与环境收尾（2026-12-08）

- 使用生产超级管理员测试账号通过真实 `/api/auth/login` 认证后，调用 `/api/android-releases` 写入接口上传并启用 Android `0.1.2`（版本编码 `3`、通道 `test`），生产记录为 `id=3`。接口回读的文件大小为 `61868498` 字节，SHA-256 为 `CDABD806A9F4144AF332157480340DCFFDE89C8C50C3050C58BD11FB20360BC3`，与工作区发布 APK 一致。
- 从生产安装包 API 下载地址和站点静态安装页下载地址分别完整下载 APK，两份文件均为 `61868498` 字节且 SHA-256 均为 `CDABD806A9F4144AF332157480340DCFFDE89C8C50C3050C58BD11FB20360BC3`。Android 11 超级管理员重新打开原生“安装包管理”页，页面回读 `2 个版本`，并将 `v0.1.2` 显示为启用版本。
- Android 11 原生文件选择器显示 Downloads 中的 `hlovet-native-0.1.2.apk`，其文件行在该系统的无障碍树中没有暴露可点击属性，坐标点击也没有触发回调。通过选择器键盘焦点移至 APK 行并按确认键后，URI 正常返回 Android 安装包管理页，文件名和版本号自动回显。该结果确认应用的 URI 读取与回调链路可用，触控自动化限制单独记录为系统选择器现象。
- 使用设备回调返回的 APK，将版本名称改为 `0.1.3`、版本编码改为 `4`，关闭“上传后设为最新版”，通过 Android 页面真实执行 multipart 上传。页面提示“安装包已上传”，列表从 `2 个版本` 回显为 `3 个版本`，新记录显示文件名 `hlovet-native-0.1.2.apk`、大小 `59.0 MB` 和 SHA-256 前缀 `CDABD806A9F4…`。随后通过同一页面确认删除本轮创建的非启用记录，页面恢复 `2 个版本` 且 `v0.1.2` 仍为启用版本，未遗留本轮发布记录。
- 为取得生产超级管理员直接登录令牌，本轮临时将非信任设备邮箱验证设为关闭，上传完成后立即恢复为开启。生产安全配置回读确认 SMTP、注册邮箱验证、密码找回和非信任设备邮箱验证均为启用状态，未保留临时配置。
- 生产服务器 6 个运行容器均保持运行，没有停止容器。清理了 3 个确认无容器引用的悬空镜像，清理后无 dangling 镜像，未删除数据卷、数据库或 Redis 数据。

## 生产验收与菜单图标复核（2026-12-07）

- Android 15 安装当前源码构建的独立生产包 `xyz.hlovet.portal.productionqa.run20261207icons`，主 APK 和测试 APK 均构建成功。个人中心实拍确认工作台、站内导航、工具、文章、收藏、点赞、稍后阅读、历史和订阅使用对应图标。从个人中心点击“站内导航”，已加载生产导航数据。源码核对为后台 `24/24`、“更多” `14/14`、个人中心 `29/29` 个不同图形配置。生产搜索在该包复跑 `1/1` 通过。证据为 `apps/android/tmp-production-android-profile-icons-20261207.png`、`apps/android/tmp-qa-profile-to-production-navigation-1207.xml` 和 `apps/android/tmp-production-search-icons-20261207.txt`。
- Android 15 的生产普通管理员会话显示 `15` 个授权后台入口。在内容管理中新建停用导航分类 `AndroidQA-Navigation-1207-icons`，保存分类说明后刷新并重新打开，回显 `Production-readback-1207`。同分类下创建停用条目 `AndroidQA-Entry-1207-icons`，刷新后列表回显标题、地址和停用状态。生产公开导航接口返回 HTTP `200` 和 `8` 个分类，两条测试记录均未出现在公开结果中。分类和条目保留为停用。证据为 `apps/android/tmp-qa-portal-disabled-category-*-1207.xml` 和 `apps/android/tmp-qa-portal-disabled-entry-*-1207.xml`。
- Android 15 执行 `NativeAdminFormTest` 共 `19/19` 通过，失败、错误和跳过均为 `0`。该测试通过设备内 MockWebServer 覆盖后台表单校验、失败重试和结果回显。
- 测试举报在管理端处理后，提交方的“我的举报”回显已处理和处理反馈。反馈、群聊、公告和匿名话题的终态分别回显已解决、解除限制、已归档和已关闭。
- 专题编辑原先发送 `pageSize=100`，超过生产接口每页 50 条的限制。提交 `902ef8c` 按 50 条读取全站已发布文章并按文章编号合并分页。Android 15 在生产创建并编辑 `Android-QA-Topic-1207`，刷新重开回显新文案、登录可见和停用状态，游客详情返回 `404`。设备回环用例验证了第二页的文章可选。
- Android 11 超级管理员在生产备份管理中下载 `manual-20261206_202212.sql.gz`，通过系统文件选择器保存至 Downloads。文件为 `319715` 字节，SHA-256 与服务器源文件一致，设备端可以解压。数据库恢复会覆盖生产数据，需要独立恢复目标。
- 普通管理员的 Android 后台显示 15 个授权入口，超级管理员显示 24 个入口。用于补充验收的专用超管成功登录并通过兴趣引导。测试登录时临时调整的非信任设备邮箱验证已恢复，公开安全策略回读确认 SMTP、注册邮件验证、找回密码和非信任设备邮箱验证均启用。
- Android 15 和 Android 11 使用各自生产测试账号接受好友申请并建立会话。语音通话完成接听、连接、静音切换和挂断同步，双方回显 `00:42`。视频通话完成双向出帧、切换摄像头及挂断同步，复跑双方回显 `00:25`。双方通话截图和层级保存在 `apps/android/tmp-qa-webrtc-retest-active-*`，实际双向收听及不同实体网络间的通话质量仍需音频采集与独立网络设备。
- 使用当前工作区源码生成独立生产 QA 包 `xyz.hlovet.portal.productionqa.run20261207p7k4`，确认 APK 内 API 地址为 `https://5200918.xyz/api`、站点地址为 `https://5200918.xyz`，主包和 AndroidTest 包均成功安装到 Android 15 `emulator-5554`。生产搜索用例 `1/1` 通过；匿名话题用例 `1/1` 通过，覆盖创建、发言、PNG 附件上传与预览、创建者身份恢复、点赞、关闭、重新开放和再次关闭。场景标记为 `1207p7k4`，服务端测试数据按既定规则保留，最终状态为 `closed`。
- 当前源码独立生产包构建执行 `:prototype:assembleDebug` 和 `:prototype:assembleAndroidTest`，均 `BUILD SUCCESSFUL`；构建只报告 Android SDK XML 版本提示和既有 `OpenInNew` deprecated 警告。JVM 单测报告为 `386/386`，失败、错误和跳过均为 `0`；PC 后台首页 `apps/web/src/app/admin/page.tsx` 定向 ESLint 通过。
- 提交 `9c95fae` 和 `eeca3c3` 为 PC 后台及 Android 原生菜单按业务区分图形和配色。生产 Web 已部署 `eeca3c3`，超管实际看到 19 个不同图形、10 种配色，普通管理员的 13 个入口也各有独立图形。Android 独立生产验收包的后台、“更多”和个人中心分别配置 24、14 和 29 种图形。生产 PC 截图为 `apps/android/tmp-production-web-admin-icons-colors-20261207.png`。
- Android 原生测试版 `0.1.1`（版本编码 `2`）从提交 `ff1949c` 构建，Release 构建、Lint 和正式证书验签通过。Android 11 和 Android 15 均覆盖安装成功并冷启动，Android 15 的 `5200918.xyz` App Links 状态为 `verified`。从公开发布链接完整下载 `61868450` 字节，SHA-256 为 `FDE160206026A05E3D24AE644D4C09320CCC77E6B94F43047E44A7E98B4E53D6`。[预发行版](https://github.com/huangke977-star/hlovet-hub/releases/tag/android-native-v0.1.1)
- 提交 `30fe992` 的 Web 镜像已上线。Chrome 实测生产 `/install` 显示 `0.1.1`，下载按钮指向对应发布文件。Android 11 超管在生产安装包后台通过系统文件选择器选择签名 APK，完成上传并启用 `0.1.1`，刷新后仍回显版本、通道和 SHA-256，生产 API 记录 `id=1` 为启用状态。生产下载地址返回 `61868450` 字节，SHA-256 为 `FDE160206026A05E3D24AE644D4C09320CCC77E6B94F43047E44A7E98B4E53D6`，与 API 记录及本地发布文件一致。线上安装页与完整文件下载均已核验。
- 本轮从真实生产服务器重新执行公开接口检查，健康、就绪、站点分发资源、文章、评论、专题、合集及合集 RSS 共 `16/16` 通过。路由/API 对齐审计为 PC 用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`，未发现确认遗漏。公开检查只证明真实 GET 读取链路，不替代登录态权限或写操作验收。
- 使用当前工作区重新构建 `:prototype:testDebugUnitTest`、`:prototype:compileDebugAndroidTestKotlin`、`:prototype:assembleDebug` 和 `:prototype:assembleAndroidTest`，均 `BUILD SUCCESSFUL`。JVM 测试报告为 `386/386`，失败、错误和跳过均为 `0`。独立生产 QA 包在 Android 15 和 Android 11 上执行 `NativeProductionSearchDeviceTest`，分别 `1/1` 通过，失败、错误和跳过均为 `0`，验证生产专题、资源文章、资源中心入口和 PC 链接格式搜索状态返回。
- 既有 12 月 5 日生产验收仍有效，包含生产匿名话题生命周期 `2/2`、生产搜索返回 `1/1`、管理员举报处理、反馈回复、群聊限制/解除、公告草稿/发布/归档、专题编辑、资源积分、文章计划自然发布/下线、离线文章图片渲染和正式包 App Links。当前生产安全配置备份回读为 SMTP、注册邮箱验证、找回密码和非信任设备邮箱验证均启用，未留下临时关闭状态。相关设备 XML 和生产回读证据均保留在 `apps/android/tmp-*`。
- 本次生产验收排除静态映射统计和外部供应商功能。Google 成功授权、FCM 后台推送、OSS/R2 备份与恢复、OCR、语音转文字、图像生成及外部 AI/媒体调用按排除范围记录。Passkey 成功注册和登录需在正式签名包的设备凭据提供方完成验证。

## Android 生产验收收尾复核（2026-12-08）

- Android 15 独立生产 QA 包搜索专项 `1/1` 通过，匿名话题生命周期专项 `1/1` 通过；Android 11 同一生产配置下搜索和匿名话题生命周期共 `2/2` 通过。匿名话题专项实际覆盖创建、发言、PNG 附件上传与预览、创建者身份恢复、点赞、关闭、重新开放和再次关闭，测试记录保留在服务器并以关闭状态结束。
- Android 11 和 Android 15 的后台表单隔离回归各 `19/19` 通过，失败、错误和跳过均为 `0`。该回归使用设备内 MockWebServer，只证明表单校验、失败重试、权限分支和结果回显，不替代生产数据库写入验收。
- 当前工作区 `:prototype:testDebugUnitTest` 为 `386/386`，`:prototype:assembleDebug` 和 `:prototype:assembleAndroidTest` 均 `BUILD SUCCESSFUL`。生产 APK 下载完整，文件大小 `61868450` 字节，SHA-256 为 `FDE160206026A05E3D24AE644D4C09320CCC77E6B94F43047E44A7E98B4E53D6`，与发布记录一致。
- 本轮补齐 Android 安装包管理页私有函数的中文职责、参数和返回值注释，并保留 APK 流式读取和大小限制逻辑。现有 `.dockerignore`、`apps/android/tmp-*` 证据和工作区其它改动未清理。
- 当前仍未形成真实供应商闭环的项目为 Google 成功授权、Passkey 凭据注册与登录、FCM 后台到达、OSS/R2 备份恢复、OCR、语音转文字、图片生成、外部 AI/媒体调用，以及真实音频收听和独立实体网络间的 WebRTC 质量验收。相关 Android 功能代码已保留并按缺少条件记录为未验证。

## 当前目标与生产验收口径（2026-11-25）

完成 PC 已有功能对应的 Android 原生移植。按页面逐项核对 PC 入口、服务端接口、Android 状态与交互。先补齐代码和非设备验证，再集中执行设备回归。故障定位所需的聚焦设备用例随修复执行。

生产验收覆盖功能实际操作，包括在对应角色和专用测试数据上登录、提交、保存及读取结果。源码通过验证后推送。涉及服务端变更时按生产发布流程部署并确认服务就绪。Android 客户端用连接生产 API 的构建在设备上核对。

设备或构建任务启动前记录可用物理内存，但按用户后续要求不再以 `8 GiB` 作为硬性拦截条件。保留现有工作区改动、历史 `tmp-*` 证据和业务数据。写操作使用可追溯的测试数据。Google/Passkey、FCM、生产 WebRTC、OSS/R2、外部 AI 和媒体服务按各自的真实条件验收，缺少条件的项目单独记录。

生产匿名话题专项使用独立应用包名 `xyz.hlovet.portal.productionqa.run…` 和 `NativeProductionAnonymousTopicDeviceTest`。仅在显式传入对应包名和一次性 `productionAnonymousCase` 场景编号且配置为生产 API 时运行。每次创建一个带 `Android QA` 标记的话题并保留其测试记录。设备回环夹具继续用于稳定复现请求竞态。GitHub Actions 的 Android parity checks 支持显式选择运行回环或生产设备用例。

## 匿名话题详情竞态修复与生产生命周期验收（2026-11-26）

- Android 15 回环日志记录了话题 13 的完整重试链路。首包为 HTTP 200，夹具故意返回错误编号，客户端拒绝解析并显示重试。第二包等搜索请求开始后放行，正确解析话题 13 和一条消息，写入当前代际并通过弹窗可见性断言。原先“第二次成功却未显示”的故障尚缺对应失败记录，当前复现条件下未重现。
- 详情读取、历史分页和失败重试使用各自登记的详情请求代际，关闭弹窗立即废弃在途读取。列表搜索和筛选保留原话题的重试入口。发言、关闭/重开及隐藏/恢复的回包只更新发起操作时打开的详情，成功后按当前条件刷新列表。公开和管理端详情均校验回包的话题编号。
- 临时的 `AnonTopicTrace` 和 `AnonTopicFixture` 插桩已从源码删除，已有设备日志继续保留。`NativeRequestGenerationTest` 覆盖新请求废弃旧回包和关闭弹窗废弃在途回包。
- 匿名发现专项设备测试 `NativeDiscoverAnonymousLayoutDeviceTest` 已完成 `10/10`，失败 `0`、错误 `0`、跳过 `0`。真实生产匿名生命周期测试 `NativeProductionAnonymousTopicDeviceTest` 已完成 `1/1`，覆盖创建、发言、PNG 附件、密码恢复创建者身份、关闭、重新开放和再次关闭；生产测试数据按约定保留，证据文件为 `apps/android/tmp-production-anonymous-lifecycle-20261126-051134.xml`。
- 设备报告为上述修订前的证据。搜索发生在重试前和重试中的新增断言，以及关闭后写回的状态保护，仍需在新构建上复验。

## 当前设备与生产复验（2026-12-01）

- 提交 `42a8444` 已通过 Debug APK、AndroidTest APK 和 JVM 测试。Android 15 的 JUnit 报告为回环 `10/10`、生产匿名 `1/1`，均无失败、错误或跳过。回环覆盖筛选与详情重试并发、关闭后的回包处理和只读状态。生产场景从 Android 页面创建话题、发言、恢复身份、关闭和重开，PNG 由生产 multipart API 上传后在 Android 查看。[构建和设备报告](https://github.com/huangke977-star/hlovet-hub/actions/runs/46602788575)
- 提交 `6f5164e` 的 Debug APK、AndroidTest APK 和 JVM 测试通过。Android 15 回环 `10/10`、生产匿名 `1/1`，均无失败、错误或跳过。生产用例通过系统 Downloads 选择 PNG，由 Android 发言区提交，并验证原图解码、点赞、关闭和重开。服务端回读确认话题 `11` 最终为关闭状态，保留两条测试发言、一张 PNG 和一次点赞。附件选择返回和读取结果绑定发起操作的弹窗，关闭后重开会进入新的草稿。[最新构建和设备报告](https://github.com/huangke977-star/hlovet-hub/actions/runs/46613689623)
- 发布计划专项已接入生产模式，待设备登录普通测试账号后运行。它通过独立私有文章验证保存、重开回显、清除计划及服务端自然发布和下线。生产运行传入 instrumentation 参数 `productionArticleScheduleCase` 和 `productionArticleScheduleUserId`，其中场景编号为 8 至 16 位字母、数字或短横线，用户编号与设备上已登录的测试用户一致。生产社交与后台写入，以及 Google、Passkey、FCM、WebRTC、OSS/R2 和外部 AI/媒体仍待真实验收。
- 提交 `39349ff` 补齐富文本的取消链接操作。光标在链接内时移除链接并保留文字、行内样式和光标，选中文本时只移除选区内的链接。Debug APK、AndroidTest APK 和 JVM 测试通过，Android 15 `connectedDebugAndroidTest` 通过 `11/11`，含取消链接、撤销、重做和匿名详情重试，失败、错误和跳过均为 `0`。生产公开检查通过 `16/16`。[Android 15 报告](https://github.com/huangke977-star/hlovet-hub/actions/runs/46619904749)
- 本机内存低于 `8 GiB` 时，可使用 Android parity checks 的 `production-apks` 模式生成连接生产 API 的应用和测试 APK。覆盖安装前核对签名与现有应用一致，必要时由本机为两个 APK 使用现有 Debug 密钥签名，以保留设备会话和数据。

## 生产应用包与 Android 15 复核（2026-12-02）

- 提交 `6b539f1` 的 Debug APK、AndroidTest APK 和 JVM 测试通过。两个 APK 均使用生产 API 和门户地址，应用与测试包的证书和已安装应用一致。已在 `emulator-5570` 覆盖安装，通过设备回读核对两个 APK 的 SHA-256，测试运行器指向原生应用包。[CI 构建与 APK](https://github.com/huangke977-star/hlovet-hub/actions/runs/46807450732)
- 冷启动后从「发现」进入生产文章 `2`，确认原生详情显示标题、正文、图片节点和评论区，点评论区登录提示进入站内登录页。生产匿名话题 `11` 回读为已关闭，保留两条发言。设备实测证据保存在 `apps/android/tmp-production-apk-46807450732/`。
- 生产账号会话仍缺失。文章计划、社交及后台写入待具备对应角色后运行。此次本机内存检查为 `6.69 GiB`，未启动本机 Gradle 或 instrumentation。

## 全站搜索与生产匿名复验（2026-12-02）

- Android 全站搜索无匹配时展示热门搜索、专题、积分资源和完整目录入口。PC 搜索链接中的关键词、结果类型、排序、分类和单类型页码会传入原生页面。单类型搜索每页 12 条，与 PC 分页一致。已打开的搜索页接到新链接时重建查询，离开前的详情读取随页面取消。
- Debug APK、AndroidTest APK、JVM 测试以及路由和 API 审计通过。PC 用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`。Android 15 回环复跑 `26/26`，覆盖匿名详情重试、富文本编辑、搜索分页和无匹配入口。旧用例在横向范围栏的「专题」移入可点击区域后再执行点击。[回环报告](https://github.com/huangke977-star/hlovet-hub/actions/runs/46822498409)
- 生产匿名用例在 Android 15 完成创建话题、恢复身份、系统选择和上传 PNG、打开原图、点赞、关闭及重开。话题 `13` 回读为关闭，保留两条发言。较早运行创建的话题 `12` 保留一条发言，后续步骤停在系统文件选择器。[生产设备报告](https://github.com/huangke977-star/hlovet-hub/actions/runs/46821900995)
- 提交 `85309f4` 的生产搜索设备用例通过 `1/1`，失败、错误和跳过均为 `0`。Android 15 从搜索空态打开生产专题、资源文章与资源中心，返回后保留原查询。在已打开的搜索页接收另一条 PC 链接，进入专题再返回，仍显示新查询、文章类型和热门排序。[生产搜索报告](https://github.com/huangke977-star/hlovet-hub/actions/runs/46825850651)
- 生产公开接口 `16/16`。本机可用内存低于 `8 GiB` 时，将构建和设备测试交给 GitHub Actions。生产搜索可选择 `production-search` 独立复跑，访问现有公开数据。
- `emulator-5570` 当前缺少生产测试会话。私有文章定时发布及下线、社交写入和后台写入待对应账号和角色。Google、Passkey、FCM、生产 WebRTC、OSS/R2、外部 AI 与媒体待各自真实条件。

## 搜索结果返回链补齐与最终设备复验（2026-12-03）

- 提交 `a9c87f3` 补齐搜索结果打开用户主页、公告和群聊后的返回状态。用户结果现在保存点击瞬间的关键词、范围、排序、分类、页码和滚动锚点。个人主页继续打开文章、合集或会话时也保留原搜索来源。提交 `1130c5e` 修正回环用例在长列表中的定位后触发最终设备回归。
- `NativeSearchDeviceTest` 新增用户、群聊和公告结果的搜索状态快照用例。最终提交的 Debug APK、AndroidTest APK、JVM 测试、路由审计和 API 审计均通过。Android 15 回环报告为 `27/27`，生产报告为 `2/2`，失败、错误和跳过均为 `0`。生产报告包含匿名话题生命周期和生产搜索返回验证。[最终 Android parity run](https://github.com/huangke977-star/hlovet-hub/actions/runs/47017098345)
- 设备 XML 证据保存在 `apps/android/tmp-ci-47017098345-android-device-loopback/` 和 `apps/android/tmp-ci-47017098345-android-device-production/`。本机本轮可用内存约 `3.94 GiB`，低于 `8 GiB`，没有启动本机 Gradle、AndroidTest 或 `adb` 设备测试，构建和回归由 GitHub Actions 完成。
- 本次推送触发 Docker Images 工作流，API 和 Web 镜像已成功推送到 GHCR。仓库没有自动生产部署工作流，未执行服务器部署；本轮没有服务端源码变更。`.dockerignore`、内存门禁脚本、既有文档改动和历史 `tmp-*` 证据均保留。
- 尚未关闭的真实条件包括登录账号下的私有文章计划发布/下线、社交写入、后台写入、Google、Passkey、FCM、生产 WebRTC、OSS/R2、OCR、语音转文字、图片生成以及外部 AI/媒体服务闭环。

## 当前状态复核（2026-11-18，服务器可达性与内存门禁）

- 本轮再次执行路由/API 静态对齐审计：PC 用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`，确认缺失候选仍为 `0`。该结果只证明源码入口和接口覆盖关系，不替代真实服务器、账号、设备或外部供应商验收。
- 本轮执行 `node apps/android/tools/run-android-with-memory-gate.mjs --check-only`，可用物理内存约 `5.47 GiB`，低于约定的 `8 GiB` 安全线；因此没有启动 Gradle、JVM 测试、APK 安装或 Android Instrumentation。
- 本轮于 `2026-11-18 21:38`（北京时间）执行 `node apps/android/tools/check-real-server-readonly.mjs --json`，结果为 `0` 个通过、`11` 个失败、`5` 个跳过。DNS 显示 `5200918.xyz` 和 `turn.5200918.xyz` 直接解析到 `47.80.24.188`；本机到该地址的 TCP `443` 连接失败，直接 HTTPS 请求也超时。因此服务器只读验收本轮记为未通过，原因属于源站/网络可达性阻断，不作为 Android 功能缺陷结论；本轮没有执行生产写操作。
- 现有 `.dockerignore` 改动和 `tmp-*` 测试证据继续保留，不清理。待源站 `443` 可达且可用内存稳定达到安全线后，再继续 APK 构建、设备回归和真实服务器文章详情验证。

## 当前状态复核（2026-11-18，继续验收）

- 本轮重新执行路由/API 静态对齐审计：PC 用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`，确认缺失候选仍为 `0`。该结果只证明当前源码的入口和接口覆盖关系，不替代服务器、账号、设备或外部供应商验收。
- 测试前通过 `node apps/android/tools/run-android-with-memory-gate.mjs --check-only` 读取到可用物理内存约 `6.85 GiB`，低于约定的 `8 GiB` 安全线；因此本轮没有启动 Gradle、JVM 测试、APK 安装或 Android Instrumentation。在线设备 `emulator-5554` 仅证明设备连接存在，不能记为本轮设备回归通过。
- 当前仍保留现有 Debug APK 和历史测试证据，不清理 `.dockerignore` 改动或 `tmp-*` 验收材料。待可用内存稳定达到安全线后，继续安装当前 APK，并按真实服务器规则优先回归发现、匿名、搜索、文章详情、离线和管理页面。

## 当前状态复核（2026-11-18）

- 本轮通过 `node apps/android/tools/run-android-with-memory-gate.mjs --check-only`，测试前可用物理内存约 `10.51 GiB`，达到约定的 `8 GiB` 安全线。使用 JDK 17 和本机 Android SDK 依次执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugAndroidTestKotlin`、`:prototype:assembleDebug`，三项均 `BUILD SUCCESSFUL`；构建只报告既有弃用和未使用参数警告，没有编译错误。
- 本轮重新执行路由/API 静态对齐审计：PC 用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`，确认缺失候选 `0`。当前 Debug APK 为 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`，SHA-256 为 `3f99373203db4fd5872b067aa849e6268abe1a8d5ddc0aa0a9d54475f2283ca8`。
- 当前真实服务器公开只读检查为 `0` 通过、`11` 失败、`5` 跳过；失败请求均在约 `2` 秒超时。当前 `5200918.xyz` 直接解析到源站 `47.80.24.188`，本机 TCP `443` 连接失败，因此该结果属于服务器/网络可达性问题，不能作为 Android 功能缺陷结论；本轮没有执行生产写操作。
- 已正常关闭并重新启动回归模拟器 `HlovetChatRegression15`，设备 `emulator-5554` 能够上线；但模拟器启动后可用物理内存约 `7.69 GiB`，低于安全线，因此本轮没有安装 APK 或启动 `connectedDebugAndroidTest`，避免设备测试期间发生内存提交不足导致应用退出。待内存稳定达到安全线后继续当前源码的设备回归。
- OSS/R2、OCR、语音转文字、图片生成、Google、Passkey、FCM、WebRTC、外部 AI/媒体供应商等仍按“PC 等价功能已实现，缺少必要条件则跳过供应商闭环测试”处理；后端相关验收继续要求连接真实服务器或真实隔离服务器。

## 当前状态复核（2026-11-17）

- 本轮再次检查真实服务器公开只读接口，`16/16` 通过；PC/Android 静态对齐审计为用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`，无确认缺口。
- 本机 `prototype-debug.apk` 与在线设备 `emulator-5554` 中 `xyz.hlovet.portal.prototype` 的 APK SHA-256 均为 `66d5c661b30bb4c8d55d42c87d211ebf9fa9fabb42e95a2e5410cc415f746bfb`；设备安装更新时间为 `2026-11-17 00:48:07`。这只证明本机产物与设备包一致，不代表本轮完成了页面或功能回归。
- 最后一次内存门禁读数为 `4.31 GiB`，低于约定的 `8 GiB` 安全线；本轮未启动 Gradle、JVM、APK 安装或 Instrumentation。设备虽在线，但当前源码的设备功能回归仍待内存达到安全线后执行。
- 下方较早的“本机产物与设备状态复核”及其后记录是当时的历史快照；其中 APK 哈希和“设备尚未安装当前包”的判断已被本节后续状态取代，不应当作当前设备状态。历史测试结果仍保留其原始日期和范围。

## 2026-11-17 本机产物与设备状态复核

- 本机 `testDebugUnitTest` XML 汇总为 `72` 套件、`365/365` 项通过，失败、错误和跳过均为 `0`；`compileDebugAndroidTestKotlin` 与 `assembleDebug` 成功。重新执行路由和 API 静态审计：用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`，确认缺失候选 `0`。
- 当前磁盘上的 `prototype-debug.apk` SHA-256 为 `5799325a4a66f91e5118804ce7cabcb59bd677bdee71e3cceb62c0983edda6f5`。在线设备 `emulator-5554` 已安装原生包 `xyz.hlovet.portal.prototype`，但其 `lastUpdateTime` 为 `2026-11-16 22:02:59`，早于当前 APK；因此当前 APK 尚未在设备上安装或操作验证。
- 测试前内存门禁读数为 `7.95 GiB`，低于 `8.00 GiB` 安全线，已拦截新的 Gradle/设备测试。此前短暂读数达到 `8.01 GiB`，但复核未能稳定满足门槛；没有关闭模拟器或其他进程。
- 当天真实服务器公开只读检查 `16/16` 结果仍按上文记录；本次没有执行生产写操作。OSS/R2 等外部条件不足的闭环测试继续按“PC 等价实现后跳过并标记未验证”处理。

## 真实服务器规则下的当前源码回归（2026-11-17）

- 按当前验收规则，后端相关检查直接连接 `https://5200918.xyz`；公开只读检查 `16/16` 通过，覆盖健康、就绪、站点地图、RSS、中英文 Manifest、Service Worker、App Links、公开文章/详情/评论、专题/详情、合集/详情/RSS。没有用设备内 MockWebServer 代替服务器结果，也没有执行生产写操作。
- 测试前可用物理内存约 `19.57 GiB`，高于 `8 GiB` 安全线；构建结束后仍约 `14.43 GiB`。当前源码执行 `:prototype:testDebugUnitTest :prototype:compileDebugAndroidTestKotlin :prototype:assembleDebug --rerun-tasks` 成功，JVM 单测 XML 汇总为 `365/365`，失败、错误和跳过均为 `0`。
- 当前源码 Debug APK 已重新生成：`prototype/build/outputs/apk/debug/prototype-debug.apk`，SHA-256 为 `7022972b7c49c9b48cfb27cdfd6912d25411c33bb7defe850b68f7e61b640f77`。本轮 ADB 没有在线设备，因此没有把设备 instrumentation、真实登录会话或 Android 页面操作标记为通过。
- OSS/R2、OCR、语音转文字、图片生成、Google、Passkey、FCM、WebRTC、外部 AI/媒体供应商等仍按“PC 等价功能已实现，缺少必要条件则跳过供应商闭环测试”处理；待设备在线后再继续当前源码的设备回归，后端写操作仍需连接真实服务器或真实隔离服务器执行。

## 真实服务器与设备测试执行规则补充（2026-11-16）

- 后端、API、数据库、权限和业务状态相关测试必须连接真实服务器或真实隔离服务器；设备内 MockWebServer 仅用于验证 Android 请求契约、页面状态和竞态边界，不能作为后端验收结论。
- OSS/R2、OCR、语音转文字、图片生成、Google、Passkey、FCM、外部 AI/媒体供应商等在缺少必要凭据或服务条件时，先完成与 PC 端一致的功能实现并跳过对应真实供应商验收，交付时明确标记为未验证。
- Android 页面继续采用资讯类移动应用的交互基线：首行搜索与筛选、连续信息流、页面内独立滚动、触底懒加载、返回位置恢复、稳定的手势触摸区和统一组件令牌；不能只用静态路由覆盖或截图替代真实操作验证。
- 本次补充检查前通过 `node apps/android/tools/run-android-with-memory-gate.mjs --check-only` 复核，脚本因可用内存未稳定高于 `8 GiB` 安全线而拦截 Gradle，未启动高内存构建或设备回归。
- 同期通过 HTTPS 公开只读检查真实服务器：`/api/health/ready` 返回 `200`，数据库和 Redis 正常；文章列表、当前有效文章 `gfjsfdhsdf-04e5f6fd` 的详情和评论接口均返回 `200`。`test260909` 当前详情和评论均为 `404`，不作为现行测试数据。
- 在线设备 `emulator-5554` 已安装的 `xyz.hlovet.portal` 是旧 TWA 包；启动后进入 Chrome 首次运行页，不能作为原生 Android 版本的功能回归证据。待内存稳定超过门槛并安装当前原生 Debug APK 后，再执行真实服务器文章详情/评论只读回归。

## 真实服务器文章详情与评论公开检查（2026-11-16，续）

- 按真实服务器验收规则，通过 HTTPS 直接检查 `https://5200918.xyz`，没有使用 MockWebServer 代替后端结果，也没有写入生产数据。
- `/api/health/ready` 返回 `200`，数据库和 Redis 检查均为 `ok`；`/api/articles?page=1&pageSize=5` 返回 `200`，当前公开文章总数为 `48`。
- 从当前公开列表取得的 slug `gfjsfdhsdf-04e5f6fd`，文章详情 `/api/articles/gfjsfdhsdf-04e5f6fd` 返回 `200`，评论接口 `/api/articles/gfjsfdhsdf-04e5f6fd/comments?pageSize=5` 返回 `200`，首批返回 `5` 条评论并标记还有下一页。
- `test260909` 当前访问文章详情和评论接口均返回 `404`。此前文档中的成功记录属于 `2026-11-16` 早先的历史数据状态，不能作为本次当前数据的验收依据。
- 本次只完成公开 GET 检查，未执行登录、评论发布、点赞、收藏、订阅等业务写操作；安卓 Gradle/设备回归仍受当前可用内存低于 `8 GiB` 安全线的门禁约束。

## 真实服务器发现详情定位回归（2026-11-16）

- 测试前通过 Windows 内存门禁确认可用物理内存约 `8.27 GiB`，达到约定的 `8 GiB` 安全线；使用当前 Debug APK 和在线 Android 15 `emulator-5554` 执行回归，没有清除应用数据、登录会话或服务器业务数据。
- 设备通过默认生产 API 地址 `https://5200918.xyz` 加载真实发现文章列表；滚动信息流后打开真实文章 `test260909`，详情页能够读取正文并继续滚动。
- 从详情页返回发现页后，`test260909` 仍保持返回前的信息流锚点，未被重新加载到顶部；这验证了详情返回时保留列表分页数据和 `LazyListState` 的修复。
- 在已滚动的信息流中输入搜索词 `test260909` 后，真实搜索结果回到新结果集首条；打开筛选弹层并切换文章排序后，结果仍从首条开始，未继续沿用旧列表位置。
- 本轮公开只读 GET 检查和 Android 页面回归均未执行登录、发布、收藏、订阅或其它业务写操作；设备 Logcat 未发现 `FATAL EXCEPTION` 或应用 ANR。
- 本轮没有把 MockWebServer、编译结果或静态路由映射当作真实服务验收。OSS/R2、OCR、语音、图片生成、Google、Passkey、FCM、外部 AI/媒体供应商等仍按“完成实现、缺少条件则跳过真实验证”的约定处理。

这份清单用于把 Android 原生端从“视觉预览”推进到可验收的功能端。每一项都需要同时满足：

- Android 有真实页面和交互，不使用写死的演示数据；
- 请求复用现有 API 权限和安全策略；
- 与 PC 的同类组件使用同一套移动端设计令牌；
- 在模拟器或真实设备完成至少一条成功路径和一条失败/空状态路径。

## Android 与 PC 覆盖复核及生产公开接口检查（2026-11-16）

- 重新执行 `node apps/android/tools/check-route-parity.mjs`：PC 用户路由 `70/70`、后台入口 `24/24` 均有 `MainActivity` 映射；重新执行 `node apps/android/tools/check-api-parity.mjs`：当前 PC API 模块 `27/27`，`0` 个确认缺失候选。
- 已通过 `D:\app\android-build\android-sdk\platform-tools\adb.exe devices -l` 确认 `emulator-5570` 在线，但执行 Android 内存门禁时可用物理内存仅约 `2.71 GiB`，后续复核降至约 `2.13 GiB`，低于已确认的 `8 GiB` 安全线。因此本轮没有启动 Gradle、JVM 测试、APK 安装或 instrumentation，避免内存提交不足导致应用退出；设备在线不等于本轮设备回归通过。
- 在不写入生产数据的前提下完成公开只读 GET 检查：主页、`/api/health/ready`、`/api/articles?page=1&pageSize=1` 均返回 HTTP `200`，TLS 校验结果正常。该结果只证明公开入口可访问，不替代登录、权限、写操作、Google/Passkey、FCM、WebRTC、外部 AI/媒体服务或 OSS/R2 验收。
- 本轮没有修改业务源码、应用数据、服务器配置或历史 `tmp-*` 验收材料；待可用物理内存达到 `8 GiB` 后，继续执行当前源码的 JVM、AndroidTest 编译和在线设备重点回归。

## 同日资源恢复后的补充验证（2026-11-16）

- 在确认可用物理内存约 `12.12 GiB`（高于 `8 GiB` 安全线）后，使用 JDK 17 执行 `:prototype:testDebugUnitTest :prototype:compileDebugAndroidTestKotlin :prototype:assembleDebug --rerun-tasks`；构建成功，JVM 单测 XML 汇总为 `365/365`，失败、错误和跳过均为 `0`。
- 重新执行 PC/Android 静态对齐检查：用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`，确认缺失候选 `0`。静态映射只说明入口有原生承接，不替代各功能服务端验收。
- 将当前 Debug APK 覆盖安装到在线设备 `emulator-5570` 并启动至 `MainActivity`；发现页从配置的生产 API 地址显示文章列表，最近 Logcat 缓冲区未发现应用 `FATAL EXCEPTION` 或 ANR。此项只作为设备启动和公开内容读取冒烟，不代表完整页面流程回归。
- 通过 HTTPS 对生产主页、`/api/health/ready` 和 `/api/articles?page=1&pageSize=1` 执行公开 GET，均返回 `200`。本轮未在生产执行登录后写操作或任何业务数据变更。
- 本机 Docker daemon 未运行，`127.0.0.1:3000/3001` 均拒绝连接；因此真实数据库/API 写操作、权限状态变化及端到端业务链路仍待可用的隔离服务器环境验证。没有用 MockWebServer 结果替代服务器验收。
- OSS/R2、OCR、语音、图片生成及 Google/Passkey、FCM、WebRTC 等依赖外部凭据或服务的功能按 PC 端继续保留实现；缺少条件时跳过对应真实供应商验收，不据此判定功能实现缺失或已通过。

## 测试前内存门禁脚本（2026-11-15）

- 本轮通过门禁脚本检查到本机可用物理内存读数在 `6.45–7.37 GiB` 之间变化，均低于已确认的 `8 GiB` 安全线，因此没有启动 Gradle、JVM 测试、模拟器或设备测试。
- 新增 `apps/android/tools/run-android-with-memory-gate.mjs`：默认在可用物理内存达到 `8 GiB` 后才启动 Gradle；低于门槛时退出码为 `78`，并明确保证不启动 Gradle。`--check-only` 可只做资源检查，其余参数会原样透传给 Gradle Wrapper。
- 语法检查通过；低于门槛时脚本以 `78` 退出且没有启动 Gradle，尝试将门槛降到 `7 GiB` 则以 `2` 拒绝。路由/API 静态审计通过：PC 用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`，无确认缺口；24 个可见管理入口均标记为已接入并映射到原生目标，未映射提示只兜底处理当前入口列表之外的未知路径。
- 本轮没有修改业务源码、应用数据、服务器配置或历史 `tmp-*` 验收证据。待可用内存达到安全线后，再继续 JVM、AndroidTest 编译和设备回归。

## Android 覆盖审计与测试前内存门槛复核（2026-11-15）

- 本轮先检查本机可用物理内存：实测约为 `7.07 GiB`，低于已确认的 `8 GiB` 安全线，因此没有启动 Gradle、JVM 测试、模拟器或设备测试，避免测试过程中发生内存提交不足导致应用退出。
- 在不启动高内存任务的前提下完成轻量静态审计，并重新执行路由/API 对齐脚本：PC 用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27` 均通过，API 审计为 `0` 个确认缺口，`git diff --check` 通过；未发现 Android 主源码中的明确 `TODO`、`NotImplemented` 或功能占位分支。
- 本轮没有修改业务源码、应用数据、服务器配置或历史 `tmp-*` 验收证据，也没有把历史构建/设备结果重复计入本轮测试。待可用内存达到 `8 GiB` 后，继续执行当前源码的 JVM、AndroidTest 编译和已有设备回归，并读取本次新生成的 XML 结果。

## Android 发现/匿名、合集与账号阅读四设备回归（2026-11-12）

- 使用 `:prototype:testDebugUnitTest`、`:prototype:compileDebugAndroidTestKotlin` 和 `:prototype:assembleDebug` 完成当前源码构建；JVM 单测 XML 汇总为 `365/365`，失败、错误和跳过均为 `0`。
- 使用隔离预览地址 `http://127.0.0.1:39871` 运行 `:prototype:connectedDebugAndroidTest`，指定 `NativeDiscoverAnonymousLayoutDeviceTest`、`NativeCollectionsDeviceTest` 和 `NativeAccountReadingDeviceTest`。Gradle 托管的 `HlovetChatUi11(AVD)`、`HlovetAndroid11(AVD)`、`HlovetChatRegression11(AVD)` 与 `medium_phone(AVD)` 四台设备均完成 `15/15`，合计 `60/60` 通过，失败、错误和跳过均为 `0`。
- 覆盖发现和匿名信息流的搜索、筛选、分页及迟到请求隔离；合集创建校验、失败保留草稿、文章保存重试、删除失败保留确认、候选文章分页/搜索、拖拽排序和英文控件；以及稍后读/历史切换与触底分页。设备内 MockWebServer 只绑定回环地址，不访问生产 API，也不写入服务器业务数据。
- `node apps/android/tools/check-route-parity.mjs` 通过：PC 用户路由 `70/70`、后台入口 `24/24`；`node apps/android/tools/check-api-parity.mjs` 通过：当前 PC API 模块 `27/27`，无确认缺口；`git diff --check` 通过。
- 本轮没有修改业务源码，也没有清理应用数据、账号、Docker 卷或历史 `tmp-*` 证据。Google、Passkey、FCM、WebRTC、AI/OCR/语音/图片供应商、OSS/R2、生产数据库写入和真实服务器联调仍不属于本轮隔离测试覆盖范围。

## Android 合集与账号阅读现有设备复验（2026-11-12）

- 使用现有隔离预览 Debug APK 和 AndroidTest APK，通过设备内 `127.0.0.1:39871` 的 MockWebServer 直接执行 instrumentation；没有访问生产 API，也没有写入服务器业务数据。
- Android 15 `emulator-5554`：`NativeCollectionsDeviceTest` 为 `10/10`，`NativeAccountReadingDeviceTest` 为 `1/1`。
- Android 11 `emulator-5562`：`NativeCollectionsDeviceTest` 为 `10/10`，`NativeAccountReadingDeviceTest` 为 `1/1`。
- 两台设备合计 `22/22` 通过，失败、错误和跳过均为 `0`。覆盖合集创建校验、失败保留草稿、封面和文章保存重试、删除失败保留确认、候选文章分页/搜索、拖拽排序、英文控件、迟到请求隔离、退出后的迟到结果丢弃，以及稍后读/历史切换和触底分页。
- Android 15 首次整类运行曾在 `partialArticleSaveRetriesFromConfirmedState` 收尾阶段出现 Compose 运行时 `ArrayIndexOutOfBoundsException`；该方法单独重跑为 `1/1`，随后整类重跑为 `10/10`，未复现为稳定业务失败，因此不作为功能缺陷记录。
- 本次只复验现有构建和设备交互，没有重新编译源码；外部 Google、Passkey、FCM、WebRTC、AI/OCR/语音/图片供应商、OSS/R2 和生产数据库写入仍不属于这组隔离测试的覆盖范围。

## Android 文章编辑与预览深链接收口（2026-11-12）

- 修复 `/articles/edit/{id}` 和 `/articles/preview/{id}` 的原生分发顺序：入口现在会在普通文章详情判断之前解析，避免编辑或预览链接被误判为普通文章详情；语言前缀和尾部斜杠仍可正常处理。
- 无效文章编号仍保留对应的编辑/预览入口类型，由运行时显示明确错误，不会静默回退到普通文章详情；普通文章 slug 不会被误判为编辑或预览链接。
- 新增 `NativeAdminRouteTest` 的有效编辑、有效预览、无效编号和普通 slug 边界测试。当前执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin`、`:prototype:assembleDebug` 均成功，JVM XML 汇总为 `365/365`，失败、错误和跳过均为 `0`；路由/API 对齐为 `70/70`、`24/24`、`27/27`，`git diff --check` 通过。
- 本轮只验证编译、单元测试和静态映射，未把它扩大为真实登录会话、生产文章写操作或外部服务验收；现有模拟器和服务器业务数据未清理。

## Android 合集管理与阅读集合双设备回归（2026-11-12）

- 使用隔离预览地址 `http://127.0.0.1:39871`，在 Android 15 `emulator-5554` 与 Android 11 `emulator-5562` 上通过直接 `adb shell am instrument` 执行 `NativeCollectionsDeviceTest`，每台均 `OK (10 tests)`；覆盖创建校验/失败保留草稿、封面失败重试不重复创建、部分文章保存重试、删除失败保留确认与列表、候选文章分页和搜索、拖拽排序、英文控件、旧分页迟到回包隔离、退出后的迟到结果丢弃。
- 同一隔离构建在两台设备执行 `NativeAccountReadingDeviceTest`，每台均 `OK (1 test)`；覆盖稍后读/历史页签切换、独立文章行和触底自动加载第二页。两组共 `22/22`，失败、错误和跳过均为 `0`；MockWebServer 运行在设备内回环，不访问生产 API，也不写入服务器业务数据。
- 本轮预览 Debug/AndroidTest 构建成功；测试结束后两台设备均恢复默认生产地址 Debug APK（`https://5200918.xyz`）并启动到 `MainActivity`，没有清除应用数据、登录会话或历史测试证据。该回归验证原生页面和接口契约，不替代线上管理员账号及生产数据库写操作验收。

## Android 发现与匿名信息流四设备复核（2026-11-12）

- 使用当前源码重新执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugAndroidTestKotlin` 和 `:prototype:assembleDebug`；JVM 测试 XML 汇总为 `363/363`，失败、错误和跳过均为 `0`，AndroidTest 编译和 Debug APK 构建成功。路由/API 对齐复核仍为 PC 用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`。
- 使用隔离预览地址 `http://127.0.0.1:39871` 运行 `NativeDiscoverAnonymousLayoutDeviceTest`。Android 11 的 `HlovetChatUi11`、`HlovetAndroid11`、`HlovetChatRegression11` 三台设备由 Gradle 托管任务各完成 `4/4`；覆盖发现搜索与分页、筛选切换、慢旧请求回包隔离、匿名搜索与分页。该夹具只在设备内回环运行，不访问生产 API，也不写入业务数据。
- 同一份预览 APK/测试 APK 在 Android 16 `emulator-5566` 上通过直接 `adb shell am instrument` 运行同一测试类，最终 `OK (4 tests)`。Gradle 聚合任务在该设备启动仪器时曾返回 `Process crashed` 且测试数为 `0`，因此该编排层失败单独保留，不能写成 Gradle 托管通过；直接仪器结果证明用例本身在该设备完成通过。
- 测试结束后四台设备均恢复默认生产地址 Debug APK（`https://5200918.xyz`）并启动到 `MainActivity`；没有清除应用数据、登录会话、服务器业务数据或历史验收证据。

## Android 发现与匿名信息流布局再次收紧（2026-11-11）

- 发现页和匿名页继续采用资讯类应用的首屏结构：第一行只显示搜索框和右侧筛选图标，下面直接进入占满剩余高度的连续信息流；筛选类型、排序和管理可见性仍在筛选弹层中操作。
- 文章、匿名话题、专题和合集统一为无外层大卡片的整宽信息流行；标题在列表中保持单行并使用省略号，减少长标题对首屏内容数量的影响，同时保留作者/时间/统计信息、缩略图、订阅和打开详情操作。
- 发现与匿名列表继续使用独立 `LazyColumn`、搜索条件变化回到首条、接近底部自动加载下一页，以及分页失败后的显式重试；本轮只调整布局密度和同类组件样式，不改变权限、接口或分页口径。
- 本轮执行 `:prototype:assembleDebug`、`:prototype:compileDebugAndroidTestKotlin` 与设备回环 `:prototype:connectedDebugAndroidTest`；`NativeDiscoverAnonymousLayoutDeviceTest` 在 4 台已连接模拟器上各 `4/4` 通过，失败、错误和跳过均为 `0`。回环测试 API 固定为设备内 `127.0.0.1:39871`，不访问生产数据。

## Android 站内消息收件箱请求竞态收口（2026-11-10）

- 收件箱首屏刷新、通知分页、通知点击标记已读、全部/批量标记已读、单条/批量删除、频道清空和通知频道设置现在共用账号、访问令牌、会话标识与请求代际校验；迟到回包不会覆盖刷新后的会话、重新出现已删除通知或恢复旧的忙碌状态。
- 通知点击在读取实时状态后会再次确认目标仍属于当前收件箱，并校验返回通知编号；目标已被删除、刷新移除或账号已变化时停止打开跳转，不会把失效通知带入文章或聊天页面。
- 新增 `NativeInboxRequestTest`，覆盖当前请求可写回、刷新/分页旧请求丢弃以及账号和令牌变化丢弃；全部收件箱写操作继续使用既有服务端权限和接口，不改变通知业务规则。
- 本轮执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 和 `:prototype:assembleDebug`，JVM 单测 `361/361` 通过，失败、错误、跳过均为 `0`；Debug APK 已安装到 Android 15 `emulator-5554` 和 Android 11 `emulator-5562`，两台设备冷启动前台均为 `MainActivity`，最近日志未发现应用崩溃或 ANR。
- Docker 引擎当前未运行，因此本轮没有执行本地真实账号、数据库和 Socket 收件箱联调；这部分不以编译或冷启动结果替代真实业务验收。

## Android 公告详情请求竞态收口（2026-11-10）

- 公告详情打开现在按公告编号、请求代际和访问令牌共同校验；快速从公告 A 切换到公告 B 时，A 的迟到详情、错误和加载结束状态不会覆盖 B。
- 公告附件下载和标记已读沿用当前公告请求代际；关闭详情、切换公告或切换账号后，旧附件和阅读回包不会重新打开面板、修改新详情或恢复旧状态。
- 新增 `NativeCommunityRequestTest` 的公告目标与账号边界用例；本轮执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 与 `:prototype:assembleDebug` 均成功，未改变公告权限和阅读接口规则。

## Android 文章详情评论请求竞态收口（2026-11-10）

- 文章详情按文章 slug、评论定位、离线模式和访问令牌建立独立 Compose 作用域；切换文章、账号或离线入口时，旧详情协程会被取消，不会把文章内容、附件或互动结果写入新页面。
- 评论首屏、刷新和加载更多现在共享请求代际；删除评论触发刷新时会使正在进行的旧分页失效，迟到的评论页不会覆盖首屏、游标、总数或错误状态。
- 新增 `NativeArticleDetailRequestTest` 覆盖当前请求、切换文章/请求代际和账号变化三条边界；本轮同时通过 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 与 `:prototype:assembleDebug`。

## Android 会话消息搜索请求竞态收口（2026-11-10）

- 会话页面按账号、会话和定位消息建立独立作用域；切换会话或账号时，旧消息列表、Socket 回调和搜索任务不会继续写入当前窗口。
- 消息搜索首屏和加载更多共享请求代际，并同时校验会话、查询词和令牌；切换搜索词或关闭搜索时，迟到结果不会覆盖新结果，也不会遗留旧的加载状态。
- 新增 `NativeConversationRequestTest` 覆盖当前请求、会话/查询变化和账号变化三条边界；本轮同步通过 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 与 `:prototype:assembleDebug`。

## Android 群聊管理请求竞态收口（2026-11-10）

- 群聊管理的列表刷新、群详情、群搜索和邀请成员搜索现在分别记录请求代际，并校验当前群、查询词和访问令牌；快速刷新或切换目标时，旧结果不会覆盖新列表或详情。
- 关闭详情、退出/解散群聊或关闭邀请弹窗会使相应的旧请求失效，迟到回包不会重新打开已关闭的群详情、成员候选或忙状态。
- 新增 `NativeGroupRequestTest` 覆盖当前群、目标/查询变化和账号变化三条边界；本轮执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 与 `:prototype:assembleDebug` 均成功。

## Android 公开个人主页分页请求竞态收口（2026-11-10）

- 公开个人主页的首屏资料、代表内容和文章列表现在使用统一请求代际；切换用户名、登录会话或重新发起加载后，旧回包不能覆盖当前主页，也不能提前关闭当前加载状态。
- 主页文章“加载更多”固定使用发起请求时的用户名、访问令牌和页码；只有当前主页仍属于同一请求代际且页码未变化时才合并文章，迟到错误也不会显示到新主页。
- 新增 `NativePublicProfileRequestTest`，覆盖当前请求可写回、旧请求代际丢弃以及用户/令牌变化丢弃三条纯逻辑边界；本轮未改变订阅、好友申请、消息请求或拉黑接口规则。
- 本轮执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 与 `:prototype:assembleDebug` 均成功；真实个人主页 API 依赖的本地 Docker 服务当前未启动，因此没有把本地数据库联调冒充为本轮真实业务通过。

## Android 外部集成列表请求竞态收口（2026-11-10）

- 外部集成页的令牌和通知通道读取现在各自保留成功数据，同时共享读取代际和列表变更版本；连续刷新时旧回包不能覆盖新列表，也不能提前关闭当前刷新状态。
- 创建、验证、启停、撤销或删除成功后会使写操作之前开始的列表读取失效，避免迟到快照把刚确认的状态或新行覆盖掉；失败反馈和现有重试行为保持不变。
- 新增 `NativeIntegrationsRequestTest`，覆盖当前读取可写回、旧读取代际丢弃和写操作后旧读取丢弃三条边界；已有设备测试继续覆盖账号切换、读取失败、创建/验证/删除失败重试和一次性令牌显示。
- 本轮执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 与 `:prototype:assembleDebug` 均成功；外部 Google、Webhook 的真实供应商投递仍不在本地 Mock 回归范围内。

## Android 发现与匿名资讯流紧凑布局（2026-11-10）

- 发现和匿名页继续统一为资讯流布局：首行只保留搜索框和右侧筛选图标，筛选类型与排序仍在弹层中选择；首行下方直接进入连续列表，不再插入额外标题、筛选标签或内容卡片。
- 发现文章行和匿名话题行统一收紧左右边距、上下留白、头像/操作图标和右侧缩略图尺寸；文章列表与匿名列表都直接占满剩余页面高度，保持独立 `LazyColumn` 滚动和接近底部自动加载，不改变分页请求、搜索重置和筛选回到顶部规则。
- 最新 Debug APK 已覆盖安装到 `emulator-5562`，实际打开发现和匿名页核对了搜索首行、筛选入口、列表连续展示和底部导航占用；生产数据截图验证未发现应用崩溃。此次设备检查只验证可视布局和已存在的列表加载入口，不把生产网络数据结果扩大为完整业务联调。
- 本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug`、`:prototype:compileDebugAndroidTestKotlin` 与 `:prototype:assembleDebugAndroidTest` 均成功；Gradle 使用本机 JDK 17 和 Android SDK，未改动生产数据库或账号数据。

## Android 社区详情请求竞态收口（2026-11-10）

- 反馈和建议详情读取现在按账号、目标请求代际写回；快速打开不同记录时，旧详情或旧错误不会重新打开当前弹窗。
- 关闭详情、切换账号或切换到另一条记录后，迟到的回复提交、建议状态更新和反馈回复结果不会重新写入已关闭/已替换的详情；当前列表摘要仍只在目标详情有效时同步。
- 反馈和建议的详情草稿、回复内容及保存状态按账号隔离，避免账号切换后沿用上一个账号的弹窗内容。
- 新增 `NativeCommunityRequestTest`，覆盖当前详情可写回、旧请求代际丢弃和账号变化丢弃；本轮执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 与 `:prototype:assembleDebug` 均成功。

## Android 信息流布局独立包双设备复验（2026-11-06）

- 本轮补齐信息流查询状态切换的滚动边界：发现页切换内容类型/文章排序、匿名页修改搜索/筛选条件时，都会先把懒列表回到第一条，避免沿用上一组结果的深滚动位置；用户继续向下滚动时仍按接近底部自动加载下一页。
- 扩展 `NativeDiscoverAnonymousLayoutDeviceTest`：先滚到第一页末尾，再切换发现排序或输入匿名搜索词，Android 11 `HlovetChatUi11` 与 Android 15 `HlovetChatUi15` 各 `2/2` 通过，失败、错误和跳过均为 `0`。
- 在该布局基础上进一步收紧发现与匿名页：共用搜索/筛选首行改为 `40dp` 单行控件，文章和匿名话题行减少上下留白并保持全宽连续分隔，首屏可以展示更多内容；搜索、筛选、分页和权限请求逻辑不变。
- 本轮执行 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug :prototype:assembleDebugAndroidTest --rerun-tasks`，以及指定 `NativeDiscoverAnonymousLayoutDeviceTest` 的 `:prototype:connectedDebugAndroidTest`，Android 15 `HlovetChatUi15` 和 Android 11 `HlovetChatUi11` 各 `2/2` 通过，失败、错误和跳过均为 `0`。
- 使用独立测试包 `xyz.hlovet.portal.feedtest` 构建当前源码，API 指向设备内 `127.0.0.1:39871` 的 MockWebServer，不覆盖现有生产 Debug 包，也不读取或写入服务器业务数据。
- Android 15 `emulator-5560` 与 Android 11 `emulator-5562` 各执行 `NativeDiscoverAnonymousLayoutDeviceTest`，均为 `2/2`，失败、错误和跳过均为 `0`。发现页和匿名页分别核对了首行搜索/筛选控件、独立懒列表、筛选后列表保持可用，以及滚动到末项自动请求第二页。
- 当前源码不依赖外部服务的回归同时为 JVM `337/337`，`:prototype:compileDebugKotlin`、`:prototype:assembleDebug`、`:prototype:assembleDebugAndroidTest` 均成功；路由与 API 对齐审计仍为 PC 用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27` 且确认缺失为 `0`。
- 测试结束后已卸载 `xyz.hlovet.portal.feedtest` 及其测试包；本轮没有清理生产应用、账号、离线内容或历史 `tmp-*` 证据。Docker 引擎未运行，因此本轮没有把本地真实 API 联调扩大为生产数据验收。

## Android 发现与匿名列表信息流收口（2026-11-09）

- 发现和匿名页统一采用“首行搜索、右侧筛选、下方连续列表”的结构；发现文章模式和热门/最新模式不再在列表中插入额外标题，筛选内容类型与排序继续在筛选弹层中选择，不挤占文章首屏。
- 文章行保持无卡片的整行点击与分隔线布局；有首图时使用本地媒体缓存显示右侧缩略图，没有图片不保留空占位；首页文章行仍保留“不感兴趣”操作。匿名话题行统一左右边距，标题允许两行显示。
- 共用搜索/筛选首行收紧为固定 `38dp`，搜索胶囊为 `32dp`，筛选使用独立紧凑触摸区，不再被 Material 按钮默认最小尺寸撑高；列表继续使用独立 `LazyColumn` 和接近底部自动分页，资源中心不再混入发现筛选弹层，仍从“更多”入口进入。
- 本轮在 Android 11 `HlovetChatUi11(AVD)`、Android 15 `HlovetChatUi15(AVD)` 和 Android 16 `medium_phone(AVD)` 执行 `NativeDiscoverAnonymousLayoutDeviceTest`，各 `3/3` 通过，失败、错误和跳过均为 `0`；覆盖搜索、筛选、回到顶部和第二页自动加载。
- `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 与设备回环 `:prototype:connectedDebugAndroidTest` 均成功；生产地址 Debug 包已增量安装到 Android 15 `emulator-5556` 完成发现/匿名视觉检查。设备夹具只绑定 `127.0.0.1:39871`，不访问生产数据。

## Android 订阅动态请求竞态收口（2026-11-09）

- 订阅动态第一页和加载更多现在使用请求版本号保护：快速切换“最新/未读/热度”、刷新或账号变化后，迟到的旧请求不能覆盖当前列表，也不能把旧分页拼接到新排序结果中。
- 排序变化会把订阅动态列表回到第一条；刷新第一页时会同步结束旧的加载更多状态，避免底部进度状态阻塞新的分页请求。
- 本轮执行 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:compileDebugAndroidTestKotlin --no-daemon`，均成功；本地 `3001/health/ready` 当前不可用，因此没有把 `NativeLocalSubscriptionFeedTest` 的真实数据库链路误报为本轮通过，既有真实订阅回归记录保持不变。

## Android 资源与积分请求竞态收口（2026-11-09）

- 资源中心、积分明细、兑换记录和资源收益页现在统一使用请求版本保护；快速翻页、刷新、兑换后重载或账号切换时，迟到的旧响应不会覆盖当前列表、余额、流水或收益。
- 兑换记录的刷新和分页继续沿用既有服务端状态、下载、失败重试和交付记录逻辑，本轮只收紧异步状态写回边界，没有改变积分扣除、退款或权限规则。
- 本轮资源页源码通过 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:compileDebugAndroidTestKotlin --no-daemon`；本地真实资源 API 当前不可用，未把历史资源兑换/管理员联调证据扩大为本轮真实数据库通过。

## Android 首页推荐信息流懒加载复验（2026-11-06）

- 首页“为你推荐”不再把文章包成一个不可拆分的大块，也不再依赖标题右侧的“更多”按钮；每篇推荐文章现在是外层 `LazyColumn` 的独立行，滚动到推荐区末尾会自动请求并追加下一页，第一页内容不会被替换。
- 首页的匿名入口、关注动态、建议预览和其它混合区块顺序保持不变；分页监听只识别推荐文章的稳定末行 key，不会把后续关注或建议区块误判为推荐分页触发点。
- 新增 `NativeHomeRecommendationLayoutDeviceTest`，使用设备内回环 MockWebServer 验证首条/末条推荐文章、第二页自动追加、第一页保留；Android 15 `HlovetChatUi15(AVD)` 与 Android 11 `HlovetChatUi11(AVD)` 各 `1/1` 通过，失败、错误和跳过均为 `0`。与既有发现/匿名夹具合并执行时，两台设备各 `3/3` 通过。
- 本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `:prototype:assembleDebugAndroidTest` 均成功；设备夹具只使用 `127.0.0.1:39871`，不访问生产数据，也没有清理账号、离线内容或历史 `tmp-*` 证据。

## Android 离线媒体预取边界补充（2026-11-06）

- 文章、专题和合集显式保存时统一最多尝试 40 个去重后的媒体引用；专题和合集不再只预取封面/图片，也会纳入正文中的图片、音频、视频和受支持附件链接。
- 单个预取媒体仍限制为 4 MB，共享媒体缓存仍限制为 32 MB；超过共享预算的旧媒体按最近使用时间淘汰，正文索引不会被媒体淘汰影响。
- 保存完成后会复查媒体是否仍在本地缓存：网络失败、单文件超限、共享预算淘汰或超过 40 个上限都会在离线提示中显示未缓存数量，避免用户误以为所有媒体都能断网打开。
- `NativeOfflinePersistenceTest#mediaPrefetchReportsBoundAndUnavailableItems` 覆盖 42 个引用的 40 项上限、404 媒体失败和最终缓存数量统计；`mediaPrefetchCountsPreviouslyCachedItemsOutsideCurrentAttempt` 额外覆盖已有缓存超出本次预取范围的情况。Android 15 `emulator-5560` 与 Android 11 `emulator-5562` 的整类 `NativeOfflinePersistenceTest` 均为 `11/11` 通过。
- 本轮重新执行 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug :prototype:assembleDebugAndroidTest --rerun-tasks`，构建成功；测试只使用设备回环 MockWebServer，不读取或修改生产文章、用户和离线数据。

## Android 隔离功能跨版本回归（2026-11-06）

- 使用同一独立测试包和设备内 MockWebServer，在 Android 15 `emulator-5560` 执行 AI 助手、AI 配置、备份管理、OAuth 回调、通话浮层和行内媒体六组设备测试，共 `64/64` 通过，失败、错误和跳过均为 `0`。覆盖模型拉取/缓存价格、知识库索引与失败重试、备份任务轮询/恢复阻塞、OAuth 成功与拒绝回调、通话面板状态及音视频播放控制。
- Android 11 `emulator-5562` 上，媒体任务轮询用例单独执行 `1/1` 通过；备份测试小批次中已通过媒体分页、策略保存失败重试和目录失败重试等场景。随后整类测试受到模拟器测试进程和 UiAutomation 被系统强制终止影响，出现无 Compose hierarchy，未发现应用进程 `FATAL EXCEPTION`，因此 Android 11 这组跨版本回归暂不标记为完整通过，待设备恢复稳定后再分批复跑。
- 当前源码不依赖外部服务的 JVM 回归为 `337/337`，失败、错误和跳过均为 `0`；本轮仍未把 MockWebServer 结果扩大为真实 Google/Passkey、FCM、外部 AI/媒体供应商、OSS/R2 或生产网络验收。

## 订阅动态真实回归（2026-11-05）

- 在本地 Docker API、MySQL、Redis 和 Android 11 `emulator-5562` 上执行 `NativeLocalSubscriptionFeedTest#subscriptionFeedLoadsNextPageAndOpensSubscribedCollection`，最终 `OK (1 test)`，失败、错误和跳过均为 `0`。
- 该专项使用隔离作者、读者、13 篇公开文章和公开合集，实际核对作者订阅与合集订阅合并后按文章去重、第一页/第二页服务端分页、订阅管理中的合集详情入口、返回列表后的触底自动加载、打开未读文章前写入已读状态以及文章详情跳转，共 5 个检查点通过。
- 回归夹具现在会在本地专项读者 refresh token 失效时注册替代读者，并完成首次兴趣引导；返回订阅页后由懒列表自身执行定位，避免把未组合的末项当作已显示内容。测试账号、文章、合集和订阅关系按约定保留，`testDataRemoved=false`。
- 结束后本地 API 的 `3000/3001` ADB reverse 已移除；本轮只验证本地真实链路，不扩大为生产环境、实体网络切换或外部服务验收。

## Android 15 匿名信息流真实回归（2026-11-05）

- 在本地 Docker API、MySQL、Redis 和 Android 15 `emulator-5560` 上执行 `NativeLocalAnonymousTopicTest#realAnonymousTopicLifecycleAndInteractions`，最终 `OK (1 test)`，失败、错误和跳过均为 `0`。
- 真实页面核对了匿名信息流首行搜索、搜索结果打开、话题详情、匿名发言、附件、点赞、收藏、创建者关闭/重开及密码恢复；服务端回读确认本轮数据全部落库，业务测试数据按约定保留。
- 结束后已移除 `3000/3001` ADB reverse，重新安装默认生产地址 Debug APK 并冷启动到 `MainActivity`；本轮不把本地 API 结果扩大为生产网络验收。

## 发现与匿名信息流真实布局复验（2026-11-05）

- 使用当前 `main` 构建的 Debug APK 覆盖安装到 Android 11 `emulator-5562`，未清除账号、离线内容或业务数据；应用冷启动成功，前台仍为 `MainActivity`。
- 发现页 UI 树核对为首行搜索框和筛选图标，下面直接进入文章信息流；文章行独立位于 `LazyColumn`，列表接近底部会自动追加下一页，未再使用会压缩首屏的额外筛选区或大卡片容器。
- 匿名页 UI 树核对为首行搜索框和筛选图标，创建入口移到右下角悬浮按钮；话题列表使用独立懒加载行，接近底部自动追加分页，搜索/筛选不会占用文章或话题列表区域。
- 原始截图和 UI dump 保存在 `tmp-discover-layout-current-20261105.png`、`tmp-discover-layout-current-20261105.xml`、`tmp-anonymous-layout-current-20261105.png` 和 `tmp-anonymous-layout-current-20261105.xml`；本轮未执行真实创建、收藏或内容写入操作。

## 发现与匿名紧凑工具栏回归（2026-11-06）

- 发现页和匿名页共用 `NativeFeedToolbar`：首行固定为 `48dp` 胶囊搜索框和无背景筛选图标，输入、占位文字与光标共用垂直居中容器；筛选激活只显示小标记，不再让返回按钮挤压搜索区域。
- 发现页文章、匿名页话题继续使用独立 `LazyColumn` 行，并在接近底部时自动追加下一页；纯文章模式不再插入专题/合集标题或其它推荐块，首屏直接进入内容流。
- 发现分页请求按当前模式只读取文章、专题或合集对应接口，避免文章信息流为不可见内容发起额外请求，也避免其它内容的页数误触发文章继续加载。
- 新增 `NativeDiscoverAnonymousLayoutDeviceTest` 设备夹具回归，在 Android 15 `emulator-5560` 与 Android 11 `emulator-5562` 各执行 2/2，失败、错误、跳过均为 0；覆盖两个页面的首行控件存在、筛选切换、列表滚动和第二页自动加载。夹具只绑定设备回环 `127.0.0.1:39871`，不访问生产数据。

## 双设备 WebRTC 真实媒体验收（2026-11-04）

- 在本地 Docker API、Android 11 `emulator-5562` 和 Android 15 `emulator-5566` 上，使用两台设备各自通过真实注册/密码登录建立的本地会话，未复制或导出任何认证材料；两端均通过真实 `MainActivity`、Socket 信令和通话控件完成配对。
- 语音专项 `NativeLocalDualDeviceCallTest#pairedNativeVoiceCallConnectsAndEnds` 双端均为 `OK (1 test)`：主叫、被叫、WebRTC 活跃状态、静音/恢复和同步挂断共 5 个检查点完成，双方会话均保留。
- 视频专项 `NativeLocalDualDeviceCallTest#pairedNativeVideoCallMinimizesAndEnds` 双端均为 `OK (1 test)`：真实本地/远端视频帧、两轮最小化恢复、静音、摄像头关闭/恢复、单摄像头能力边界和同步挂断共 7 个检查点完成，报告中 `turnConfigured=true`。
- 本轮 TURN 使用随机临时密钥的隔离 coturn 容器和 `3002` 本地签发夹具，不修改正式 TURN、代理、服务器配置或数据库；结束后容器、签发夹具、设备 `3001/3002` reverse 和临时密钥均已清理，5562 原有的 `18080` 映射保留。原始双端日志和设备报告保存在 `tmp-dual-call-results-20261104/voice1104c/`、`tmp-dual-call-results-20261104/video1104a/`，测试业务数据按约定保留。
- 这次关闭了本地双设备真实媒体这一项验收门槛，但不扩大为生产 TURN、实体手机网络切换、FCM、Google/Passkey 成功授权、外部 AI/OCR/语音/图片服务或 OSS/R2 的验收；这些仍需对应外部条件。

## Android 本地注册策略链路差异复核（2026-11-03）

- 为避免认证页读取旧配置，`NativeAuthApi` 的策略类 GET 请求已关闭 HTTP 缓存，并发送 `Cache-Control: no-cache, no-store`；提交 `f629949` 已推送。
- 随后在 Android 15 `emulator-5556` 使用本地 `3000/3001` 回环地址重跑公开主页专项，测试在注册前置条件处停止：Android 端读取到 `registrationEmailVerificationEnabled=true`、`turnstile.registrationEnabled=true`，而宿主直接访问同一 API 返回均为 `false`。
- 本轮没有创建账号、文章、关系或消息，也没有把该次结果计入通过；测试结束已移除 ADB reverse，重新安装默认生产地址 Debug 包，两台设备均冷启动进入 `MainActivity`。该差异仍需继续核对本地服务/设备测试链路，不能用历史成功报告替代当前复核。

## Android 本地公开主页专项回环链路复核（2026-11-03）

- 针对上方首轮策略读数异常，重新为 Android 15 `emulator-5556` 和 Android 11 `emulator-5562` 建立仅限本地测试的 `3000/3001` ADB reverse，并使用 `http://127.0.0.1:3001`、`http://127.0.0.1:3000` 构建测试包；宿主直接访问 API 返回的注册邮箱验证和 Turnstile 配置均为关闭状态，测试设备读取结果一致。
- `NativeLocalPublicProfileTest#realPublicProfileContentAndSocialActions` 通过直接 instrumentation 在 Android 15 和 Android 11 各执行 `1/1`，合计 `2/2`，0 失败、0 错误、0 跳过；覆盖公开主页内容、订阅/取消订阅、好友申请与接受、陌生消息请求、拉黑后的不可见校验、合集详情和文章详情入口。
- 测试数据和测试账号按既定约定保留；结束后重新构建并安装默认生产 API Debug 包，两台设备均冷启动到 `MainActivity`，最近 Logcat 未发现应用 `FATAL EXCEPTION` 或 ANR，并移除了本轮 `3000/3001` ADB reverse。首轮异常保留为测试链路历史记录，不再作为当前代码失败结论。

## Android 安装版本页与文章评论筛选复验（2026-11-03）

- 原生 `/install` 深链在默认生产地址 Debug 包中完成双设备核对：Android 15 `emulator-5554` 和 Android 11 `emulator-5562` 均进入 `NativeInstallScreen`，展示当前客户端版本、服务器最新版状态、无发布 APK 时的空状态，以及 PWA 诊断入口；两台设备均未发现应用崩溃或 ANR。
- Android 15 的英文账号语言展示 `Install and version`、`Latest server release`、`No release available` 和 `Open web diagnostics`；Android 11 的中文账号语言展示对应中文文案。原始 UI dump 保存在 `tmp-native-install-results-20261103/emulator-5554.xml` 和 `tmp-native-install-results-20261103/emulator-5562.xml`，测试没有清除应用数据、会话或业务数据。
- 新增 `NativeAdminArticlesDeviceTest#commentFiltersExposeReportedAndPendingRows`，在 Android 15 `emulator-5554` 的隔离 MockWebServer 设备环境执行 `1/1` 通过。真实页面操作覆盖文章管理页、评论与回复页签、全部/有举报/待处理筛选；夹具包含 3 条评论（全部 3 条、有举报 2 条、待处理 1 条），顶部举报计数按文章与评论两个来源合计为 2，并核对了文章、评论、汇总接口请求均实际发出。
- 该测试不写入真实数据库或账号。首次运行中发现两个测试选择器问题：顶部计数不保证在当前视口，以及“待处理”文本在语义树中存在两个匹配；已改为存在性断言和精确节点集合选择后重新执行通过。测试结束后已重新构建并覆盖安装默认生产地址 Debug 包，恢复 5554 的生产深链环境。

## 原生公开主页与发现导航复验（2026-11-03）

- 底部主导航的显示名称统一为“发现”，英文显示为 `Discover`；发现页内部仍保留稳定的 `文章` 模式键，用于筛选参数、深链和服务端接口，不把显示文案改动扩散到业务协议。
- `NativeLocalPublicProfileTest#realPublicProfileContentAndSocialActions` 在本地 Docker API、MySQL、Redis 和 Android 15 `emulator-5554` 上实际执行 `1/1`，测试数据没有清除，读者会话已恢复。
- 在本轮提交后的最新回归中，同一测试在 Android 15 `emulator-5554` 与 Android 11 `emulator-5562` 各执行 `1/1`，共 `2/2`，0 跳过、0 失败；Gradle XML 分别记录测试耗时约 56 秒和 38 秒。
- 真实路径覆盖作者公开文章/合集及代表内容、订阅和取消订阅、好友申请及备注、作者端接受好友申请、重新打开已接受好友主页、陌生人消息请求、拉黑后的不可见校验、合集详情入口和文章详情入口，共 12 个检查点全部通过。
- 本轮修复原生会话刷新在多 Activity 切换账号时的迟到结果覆盖：刷新完成保存前会复核设备中的账号和 refresh token，旧结果不能覆盖新会话；好友状态展示同时按服务端 `status=accepted` 和兼容方向值渲染。
- 测试结束已移除两台设备的 `3000/3001` ADB reverse，重新构建并安装默认生产 API Debug 包；测试账号、文章、合集、好友关系、消息请求和拉黑记录按约定保留，设备私有报告标记 `testDataRemoved=false`、`completed=true`。

## Android/PC 对齐持续校验（2026-11-03）

- 在公开主页修复提交后重新执行路由与接口审计：PC 用户路由 `70/70`、后台入口 `24/24` 均有 Android 分发映射；PC 的 `27/27` 个 API 模块得到 `388` 个精确/跨模块匹配、`21` 个有意别名、`11` 个动态解析候选，`0` 个确认缺失候选。
- 使用 JDK 17 执行 `:prototype:compileDebugKotlin`、`:prototype:testDebugUnitTest` 和 `:prototype:assembleDebug`，均成功；当前源码级校验没有发现本轮会话稳定性修复引入的编译或 JVM 回归。
- 新增 `.github/workflows/android-parity.yml`，在 `main` 的推送和 PR 上自动执行上述路由/API 对齐检查及 Android JVM 测试，避免新增 PC 页面或接口后只更新 Android 单端。
- 修复 FCM 与前台轮询通知在标题/正文为空时固定显示中文的问题；通知频道名称、描述和正文兜底现在都跟随账号保存的语言，新增 `NativeI18nTest#notificationFallbacksFollowTheSelectedLocale`，并随 `testDebugUnitTest` 与 Debug 构建通过。
- 该持续校验仍不替代 Google/Passkey 成功授权、FCM 真推送、生产双设备 WebRTC、外部 AI/OCR/语音/图片服务、OSS/R2 和物理断网等外部条件验收；这些边界仍按上方门槛单独记录。

## FCM 双语后台通知文案修复（2026-11-05）

- 后台 FCM 服务现在先恢复账号保存的语言，再从数据消息中选择对应文案：中文使用 `title/body`，英文优先使用 `titleEn/bodyEn`；英文字段缺失时回退到主字段，避免旧服务端或部分供应商导致通知为空。
- 新增 `NativeNotificationPayloadTextTest`，覆盖英文优先、中文默认和英文缺失回退三条路径；已通过 `:prototype:compileDebugKotlin`、`:prototype:testDebugUnitTest` 和 `:prototype:assembleDebug`。
- 本轮未进行真实 FCM 到达验证，因为仍需要 Firebase Android 配置、服务端 FCM 凭据和带 Google Play 服务的真实设备；不把本地构建结果扩大解释为生产推送已验收。

## Android 当前源码与冷启动复核（2026-11-03）

- 使用当前 `main` 再次执行 `node apps/android/tools/check-route-parity.mjs` 和 `node apps/android/tools/check-api-parity.mjs`：PC 用户路由 `70/70`、后台入口 `24/24`、PC API 模块 `27/27` 均通过，审计结果为 `0` 个确认缺失候选。
- 在指定 JDK 17 和 Android SDK 环境中执行 `:prototype:compileDebugKotlin`、`:prototype:testDebugUnitTest`、`:prototype:assembleDebug`，Gradle `BUILD SUCCESSFUL`；Debug APK 生成于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 当前 APK 覆盖安装到 Android 15 `emulator-5554` 后冷启动 `MainActivity` 成功；UI 树确认主标题、底部主导航和发现筛选均显示英文 `Discover`，搜索入口和发现内容正常呈现。清空 Logcat 后未发现 `FATAL EXCEPTION`，未清除应用数据、会话或业务数据。
- 本轮仍只证明源码映射、构建和冷启动边界；Google/Passkey 成功授权、FCM 真推送、生产双设备 WebRTC、外部 AI/OCR/语音/图片服务、OSS/R2 和物理断网仍按外部验收门槛处理。

## Android 本地会话与富文本编辑真实回归（2026-11-03）

- 在本地 Docker API、网页、MySQL、Redis 和 Android 15 `emulator-5554` 上，以独立测试包和 `3000/3001` ADB reverse 执行 `NativeLocalMainSessionTest#realUiLoginPersistsEncryptedSessionAndSurvivesActivityRecreation`，实际通过 `1/1`；覆盖动态注册、密码登录、兴趣引导跳过、加密会话保存、备份目录隔离和 Activity 重建后的会话恢复。
- 沿用本轮保留的 `native_restore_*` 本地读者会话执行 `NativeLocalRichEditorTest#realEditorSavesAndReopensTaskSplitWithComplexHtml`，实际通过 `1/1`；覆盖真实富文本/WebView 编辑、任务列表回车拆分、撤销/重做、多语言代码块、保存按钮持久化、关闭重开、预览渲染和服务端回读，测试文章及报告按约定保留。
- 首次 Gradle 聚合任务因同时发现三台模拟器且只有 5554 建立 reverse，未把连接失败计入业务结果；随后在同一 APK 和同一设备上直接执行 instrumentation，两个专项均 `OK (1 test)`。测试结束已卸载临时测试包、移除 `3000/3001` reverse，恢复默认生产地址 Debug 包并完成 `MainActivity` 冷启动，未清除服务器业务数据。

## Android 本地内容套件双设备复核（2026-11-03）

- 在 Android 11 `emulator-5562` 上以独立本地测试包执行 `NativeLocalContentSuiteTest`，最终 `OK (3 tests)`，用时约 52.7 秒；会话持久化、专题/合集创建编辑排序与可见范围、订阅/取消订阅，以及富文本任务列表、多语言代码块、撤销/重做、保存重开和预览回读均通过。
- Android 15 `emulator-5554` 的同一套件已先完成会话和合集两项 `2/3`，第三项开始后设备从 ADB 消失，未将掉线结果计入产品失败；富文本专项此前已在该设备单独 `OK (1 test)`，本轮在 Android 11 套件中再次获得完整通过证据。
- 测试结束已卸载临时测试包、移除 `3000/3001` reverse，保留设备原有 `18010` 转发；Android 11 已恢复默认生产地址 Debug 包并冷启动到 `MainActivity`，服务器测试数据和历史证据均未清理。

## Android 当前 JVM 回归复核（2026-11-03）

- 使用 JDK 17 在当前源码上执行 `:prototype:testDebugUnitTest`，实际统计为 `333/333`，失败、错误、跳过均为 `0`；覆盖认证、发现、文章编辑、社交、通话状态、AI 配置、离线缓存、管理入口和安全边界等原生逻辑。
- 本轮没有把 JVM 单测扩大解释为 Google/Passkey 成功授权、FCM 真推送、生产双设备 WebRTC、外部 AI/OCR/语音/图片服务、OSS/R2 或物理断网验收；这些仍按外部条件表单独保留。

## 公开主页双设备本地真实回归（2026-11-03）

- 本地 API 健康检查返回 HTTP 200，数据库和 Redis 均正常；使用本地构建参数与 `3000/3001` ADB reverse，在 Android 15 `emulator-5554` 通过 `NativeLocalPublicProfileTest#realPublicProfileContentAndSocialActions` 完成 `1/1`，在 Android 11 `emulator-5562` 通过同一测试完成 `OK (1 test)`。
- 两台设备均覆盖了独立作者/访客、公开文章和合集、主页代表内容、订阅/取消订阅、好友申请与备注、接受关系、陌生人消息请求、拉黑后的不可见校验及文章/合集跳转；测试数据和账号按测试约定保留。
- 首次使用 Gradle 聚合任务时，另外两台未建立 reverse 的设备因连接本地 `3001` 失败；该次不计入通过数，随后改为单设备直接 instrumentation，在 5554 和 5562 均通过。测试结束后已恢复生产地址 Debug 包，并移除本轮 `3000/3001` 映射，保留既有 `18010` 映射。

## 匿名话题 Android 真实生命周期回归（2026-11-03）

- 在 Android 15 `emulator-5554` 的本地 API/MySQL/Redis 环境中执行 `NativeLocalAnonymousTopicTest#realAnonymousTopicLifecycleAndInteractions`，最终 `OK (1 test)`；覆盖创建两个话题、关键词搜索与分页、详情打开、匿名发言、服务端回读、点赞、文本附件、收藏、创建者关闭/重开和密码恢复昵称。
- 测试每轮使用随机标记和新的匿名话题身份，附件、发言和话题记录按约定保留，未触碰生产 API、账号或生产数据。测试结束后已重新安装生产地址 Debug 包，移除 `3000/3001` reverse，并完成冷启动检查。
- 首次执行因 Compose Dialog 系统窗口切换时的 `assertIsDisplayed()` 几何判断误报失败；保留真实对话框节点、输入点击和服务端状态断言后重跑通过，未放宽创建、发送、互动或状态变更的业务断言。

## Android 公开主页双设备复跑（2026-11-03）

- 使用本地 Docker API、MySQL、Redis 和当前源码 Debug 测试包，先后在 Android 15 `emulator-5554` 与 Android 11 `emulator-5562` 执行 `NativeLocalPublicProfileTest#realPublicProfileContentAndSocialActions`，最终各 `1/1`，合计 `2/2`，失败、错误和跳过均为 `0`。
- Android 15 首轮在切换到第二个辅助账号后出现一次 60 秒页面用户名断言超时；报告已保留，随后在相同源码和环境下独立重跑通过。Android 11 首次运行通过，因此没有把一次设备 Activity 时序抖动改写成产品缺陷或忽略失败证据。
- 最终两台设备各完成 12 个检查点：公开文章/合集和代表内容、订阅与取消、好友申请备注、作者端接受申请、已接受关系回显、陌生人消息请求、拉黑后的不可见校验、合集详情和文章详情跳转。测试数据、账号、关系、消息和审计记录均保留，报告位于 `tmp-native-public-profile-retry-20261103/`，两份报告均为 `completed=true`、`testDataRemoved=false`。
- 测试结束后移除本轮 `3000/3001` ADB reverse，保留设备原有 `18010` 转发；重新构建并安装默认生产地址 Debug APK，两台设备前台均为 `xyz.hlovet.portal.prototype/.MainActivity`。本轮没有清理业务数据、生产配置或历史 `tmp-*` 证据。

## Android 发现与更多导航双设备复验（2026-11-03）

- `NativeMoreNavigationTest#publicMoreEntriesDispatchToExpectedTargets` 在 Android 15 `emulator-5554` 与 Android 11 `emulator-5562` 各执行 `1/1`，共 `2/2`，失败、错误和跳过均为 `0`。
- 该专项确认默认入口为“发现”，匿名内容使用独立页签；“更多”中的专题、合集会回到发现页对应筛选，公告、站内导航、工具中心、问题反馈、意见建议和资源中心分别分发到正确的原生目标，没有因为入口合并而串页或丢失。
- 测试包已卸载，主应用、登录会话和业务数据保留；两台设备重新回到 `MainActivity`，本轮没有清理数据库、生产配置或历史证据。

## 资源兑换异常交付真实复验（2026-10-28）

- 在本地 Docker API、MySQL、Redis 和 Android 15 `emulator-5554` 上，沿用已保留的读者 `373/native_restore_*` 与文章 `226/native_resource_20261015_*`，重新执行资源兑换异常交付闭环。业务数据、兑换记录、积分流水和审计记录均保留，没有重置数据库或删除测试账号。
- 失败交付用例 `NativeLocalResourceRedemptionTest#realFailedDeliveryRetriesThroughOrdersUiWithoutChargingAgain` 实际执行 `1/1`：订单页点击“重试”后状态变为“已解锁”，`attemptCount` 和 `retry/unlocked` 事件即时更新，正文资源恢复可见，积分保持不变。
- 已退款用例 `NativeLocalResourceRedemptionTest#realRefundedResourceShowsErrorAndStaysLocked` 实际执行 `1/1`：阅读页提示“该资源已退款，不能再次兑换”，正文继续锁定，原文件和缩略图均返回 `403`，下载登记和再次兑换均返回 `400`，重复退款返回幂等结果且没有再次返还积分。
- 设备报告保存在 `tmp-android-resource-redemption-results-20261028/native-local-resource-retry-report.json` 和 `native-local-resource-refunded-report.json`；构建日志为同目录的 `build-local.txt`、设备日志为 `device-retry.txt` 与 `device-refunded.txt`。这些报告不包含令牌、密码、API Key 或文章附件内容。
- 本轮新增的受限准备工具为 `apps/android/tools/prepare-local-resource-fixture.cjs`。它必须显式传入买家 ID、文章 ID 和模式，只接受本地 `native_restore_*` 买家、`native_resource_*` 文章及超级管理员夹具；使用前通过 `LOCAL_ANDROID_RESOURCE_FIXTURE=1` 明确开启，不能省略参数复用历史账号。

## 群聊附件真实入口复验（2026-10-28）

- `NativeLocalCommunityAttachmentTest#groupChatAttachmentUsesRealSocketMessageAndSystemSave` 在 Android 15 `emulator-5554`、本地 API/数据库和动态读者会话下实际执行 `1/1`，没有跳过或失败；测试创建独立邀请制群聊和独立文件消息，未向既有群或生产账号发送内容。
- 真实链路覆盖群聊附件上传、Socket 发送、服务端消息回读、聊天页定位、原生文件面板、DocumentsUI 默认名称和另存为字节核对；保存文件与认证下载响应完全一致，报告中记录的 6 个检查点全部通过。
- 非成员账号读取该会话消息和附件均被拒绝，说明知道附件 URL 不能绕过群成员权限。测试账号、群聊、消息、附件和系统 Downloads 文件均保留，报告为 `tmp-android-community-attachment-results-20261028-report.json`。
- 仅将测试前置从历史固定账号改为本地 `native_restore_*` 动态读者；生产代码、群成员权限和附件接口没有放宽。测试包使用本地回环地址，结束后已移除 ADB reverse；随后会恢复默认生产地址 Debug 包。

## 当前剩余外部验收门槛（2026-10-28）

| 功能 | 当前代码/隔离证据 | 尚未关闭的真实边界 | 需要的条件 |
| --- | --- | --- | --- |
| Google 登录 | 原生回调 `2/2`、生产入口已进入 Google 官方授权页 | 真实授权成功、首次账号建立、同邮箱关联和新设备二次验证 | 用户在外部浏览器完成一次授权，并保留可核对的回调结果 |
| Passkey | 无凭据、取消和返回保护已验证 | 已注册凭据的注册、成功登录和敏感操作成功验证 | Android 屏幕锁、可用凭据提供方及已注册 Passkey |
| FCM | 原生 Token 注册/注销、无配置安全降级和配置完整性 `3/3` 单测已验证 | 后台推送真实到达、点击通知定位 | Firebase 项目参数、设备推送权限和可发送测试消息 |
| AI/OCR/语音/图片 | 配置页、受控工具、草稿确认和失败边界已隔离验证 | 外部模型真实调用、计费记录和媒体结果 | 对应供应商 API 配置及可用额度 |
| OSS/R2 | 备份页面、配置校验、失败重试和恢复前检查已验证 | 远端媒体备份、文件读取和恢复写入 | 可用 OSS/R2 存储桶及访问凭据 |
| WebRTC/离线 | Socket、模拟中继、媒体恢复和本地缓存已验证 | 生产媒体、实体网络切换和长时间物理断网 | 生产 TURN/媒体环境及第二台真实设备或网络切换条件 |

该表中的“尚未关闭”是验收条件缺失，不代表对应 Android 页面或接口未实现；在获得条件前不能用 MockWebServer、空配置或静态映射把它们标记为完整通过。

## 当前源码覆盖审计复核（2026-10-30）

- 使用当前 `main` 源码重新执行路由映射检查：PC 用户路由 `70/70`、后台入口 `24/24` 均有 `MainActivity` 的真实分发映射。
- 使用当前 PC API 清单重新执行接口对齐检查：`27/27` 个 API 模块完成审计，得到 `388` 个精确/跨模块匹配、`21` 个已确认的有意别名、`11` 个动态解析候选，`0` 个确认缺失候选。
- 本轮审计没有发现新的 Android 页面或接口映射缺口；这些结果仍只证明源码覆盖关系，不能替代外部验收表中的真实授权、推送、第三方服务、远程存储和双设备网络条件。

## 公告生命周期最新源码真实复验（2026-10-30）

- 使用当前源码构建本地 API/网页地址 Debug 包，在 Android 11 `emulator-5562` 通过真实 `MainActivity`、本地 Docker API/MySQL/Redis 和动态测试夹具执行公告专项；主会话先通过 `1/1`，随后普通公告生命周期补跑通过 `1/1`，耗时约 50 秒。
- 普通公告覆盖读者权限拒绝、管理员真实页面保存与发布、指定角色投递、收件人阅读同步、归档、删除和记录保留，共 `9/9` 个检查点通过；测试数据、公告、通知、角色和账号均保留，没有清理数据库。
- 定时公告生命周期通过 `1/1`，耗时约 269 秒；`7/7` 个检查点通过，包含系统日期/时间取消、定时值精确保存、发布时间前不可见、服务端自然调度发布、收件人阅读、自然过期和管理员历史记录保留。报告明确记录 `naturalSchedulerTested=true`、`lifecycleInvokedManually=false`、`testDataRemoved=false`。
- 非敏感报告和截图分别保存在 `tmp-android-announcements-results-20261030/regular/` 与 `tmp-android-announcements-results-20261030/scheduled/`。测试结束已卸载本地包、移除 Android 11 的 `3000/3001` reverse、停止本地 Web，并重新构建安装生产地址 Debug 包；生产包 BuildConfig 为 `https://5200918.xyz/api` 与 `https://5200918.xyz`，Android 15 冷启动前台为 `MainActivity`，最近 Logcat 未发现应用 FATAL/ANR。
- 本轮仍不扩大为 Google/Passkey 成功授权、FCM 真推送、生产双设备 WebRTC、外部 AI/OCR/语音/图片服务、OSS/R2 或物理断网验收；这些边界仍需要对应外部账号、设备或服务配置。

## Android 15 合集线程边界修复与复验（2026-10-29）

- Android 15 `emulator-5556` 首轮复验曾在合集页面生命周期切换后出现 `CalledFromWrongThreadException`，堆栈指向 Compose 布局请求，说明合集页面的异步状态回写没有显式固定在 Android 主线程；这次异常不是接口、权限或测试数据失败。
- `MyCollectionsContent` 的保存、删除、候选分页、文章分页、订阅和封面读取回调统一使用 `Dispatchers.Main.immediate` 启动协程，网络请求仍明确放在 `Dispatchers.IO`，避免页面关闭/重开时后台线程直接触发 Compose 状态更新。
- 修复后使用当前源码在 Android 15 `emulator-5556` 连续执行合集专项两次，均为 `1/1` 通过；富文本专项执行 `1/1` 通过。合集报告包含 9 个检查点，富文本报告包含 8 个检查点，均已保存在 `tmp-android-content-suite-results-20261029/android15-fixed/`。
- Android 15 主会话专项本轮因设备已保留本地会话按测试设计跳过，沿用前一轮当前源码的 `1/1` 通过证据；本轮不把跳过写成通过。测试数据未清理，结束后已恢复生产地址 Debug 包并移除 ADB reverse。

## Android 15 干净安装主会话复验（2026-10-29）

- 使用当前源码以独立包名 `xyz.hlovet.portal.paritytest` 构建本地 API/网页地址 Debug 包，并在 Android 15 `emulator-5556` 卸载旧测试包后重新安装主包和 AndroidTest 包；构建入口的显式包名校验同时修复为完整包名正则，支持独立原生包的干净安装验证。
- `NativeLocalMainSessionTest` 通过真实 `MainActivity` 实际执行 `1/1`，耗时约 12.9 秒，0 失败、0 错误、0 跳过；6 个检查点全部通过：动态注册、密码登录、引导跳过、加密会话保存、备份目录隔离和 Activity 重建后的会话恢复。
- 设备报告为 `tmp-android15-clean-main-session-20261029.json`，只记录本地 API 来源、测试夹具 ID、随机测试用户名和通过项，不包含密码、令牌或 API Key；本地业务测试数据按约定保留，没有清理数据库。
- 测试结束已卸载独立测试包、移除临时 ADB reverse，并重新构建安装默认生产地址 Debug 包；该轮没有修改生产服务、代理配置或业务数据。

## Android 15 内容主流程当前源码复验（2026-10-30）

- 使用当前源码以独立包名 `xyz.hlovet.portal.paritytest`、本地 API `http://127.0.0.1:3001` 和本地网页 `http://127.0.0.1:3000` 在 Android 15 `emulator-5556` 执行内容套件，真实 `MainActivity` 仪器测试结果为 `3/3`，耗时约 65.7 秒，0 失败、0 错误、0 跳过。
- 主会话、合集和富文本三个专项均实际通过：合集 9 个检查点覆盖持久化顺序、可见性、订阅/取消订阅和删除边界；富文本 8 个检查点覆盖任务列表、撤销/重做、代码语言、复杂 HTML 保存重开和预览回读。
- 无敏感信息的报告保存在 `tmp-android-content-suite-results-20261030/`；动态测试账号、文章、合集、订阅和审计记录按约定保留，没有清理数据库。测试期间未发现应用 FATAL/ANR。
- 测试结束已卸载独立测试包、移除 ADB reverse，并重新构建安装默认生产地址 Debug 包；生产包冷启动前台为 `MainActivity`，本轮没有修改生产服务、代理配置或业务数据。

## 本地内容主流程补充复验（2026-10-29）

- 使用当前源码重新构建本地 API 地址 Debug/AndroidTest 包，在 Android 11 `emulator-5562` 通过真实 `MainActivity`、本地 Docker API/MySQL/Redis 和动态测试账号执行 `NativeLocalContentSuiteTest`，结果为 `3/3`、0 失败、0 跳过，耗时约 61 秒。
- 主会话专项实际完成注册、密码登录、兴趣引导、个人页回显、加密会话保存和 Activity 重建恢复；合集专项实际完成创建、文章收录排序、编辑增删、私密/登录可见/公开切换、读者搜索订阅、取消后重新订阅、删除合集不删除文章及失效会话回到登录页。
- 富文本专项实际完成任务列表回车拆分、撤销/重做、代码语言切换撤销、桥接插入撤销、真实保存按钮持久化、关闭重开、预览中的任务/代码/表格回读，并确认预览未把未编辑内容标记为脏草稿。合集 9 个检查点、富文本 8 个检查点均在设备报告中标记通过。
- 无敏感凭据的设备报告保存在 `tmp-android-content-suite-results-20261029/android11/`；测试账号、文章、合集、订阅和审计数据按约定保留，未清理业务数据。测试结束后已移除临时 ADB reverse，并恢复默认生产地址安装包。
- Android 15 `emulator-5556` 本轮安装时系统 `package/activity` 服务异常，未进入业务测试；该模拟器系统问题不计为产品失败，也不能替代 Android 15 本专项的再次复验。

## 本地内容主流程真实回归（2026-10-28）

- `NativeLocalContentSuiteTest` 在 Android 15 模拟器上通过标准 `am instrument` 实际执行 `3/3`，0 失败、0 错误、0 跳过，耗时约 58 秒。
- 测试按真实 `MainActivity` 顺序覆盖：动态本地账号注册/密码登录、Activity 重建后的加密会话恢复；合集的持久化顺序、可见性和订阅；富文本文章编辑、任务列表和复杂 HTML 保存后重新打开回显。测试数据和业务记录保留，没有清除数据库或应用数据。
- 首次使用 Gradle `connectedDebugAndroidTest` 未产生用例结果（`0 tests`），原因是测试驱动与设备连接超时；重新安装主包/测试包后，直接启动同一 instrumentation runner 完成上述 `3/3`，因此不把前一次驱动超时误记为业务失败。
- 测试结束后重新执行默认生产地址 Debug 构建，确认 `API_BASE_URL=https://5200918.xyz/api`、`PORTAL_BASE_URL=https://5200918.xyz`；安装并冷启动后无崩溃、无 ANR、无 SSL/网络异常，ADB reverse 已清空。

### 同设备直接仪器复验（2026-10-28）

- 为排除多设备 Gradle 聚合任务把本地前置条件误判为跳过，在 `emulator-5554` 上重新安装本地配置包，并显式使用 `API_BASE_URL=http://127.0.0.1:3001`、`PORTAL_BASE_URL=http://127.0.0.1:3000`。
- 通过同一 instrumentation runner 按依赖顺序直接执行 `NativeLocalMainSessionTest`、`NativeLocalCollectionsTest` 和 `NativeLocalRichEditorTest`，结果分别为 `1/1`、`1/1`、`1/1`，无失败；合集和富文本用例分别实际耗时约 32 秒和 20 秒，不是 `Assume` 跳过。
- 本轮只建立并移除了 `emulator-5554` 到本机 API 的 `3001` reverse，保留测试账号、文章、合集、订阅和证据；没有触碰生产配置或清除业务数据。

## 本地社交与聊天直接仪器复验（2026-10-28）

- 在 `emulator-5554` 上使用本地 API/网页地址直接执行 `NativeLocalSocialTest`，结果 `1/1`，无失败。
- 本轮覆盖好友申请与同意、通知已读、Socket 私聊收发、聊天搜索定位、非成员权限隔离、拉黑即时拒绝和解除后重新同意；测试账号、关系、消息和报告均保留。
- 测试结束已移除 API reverse，没有访问生产账号或修改生产配置。

## 集成管理列表并发更新修复（2026-10-28）

- `NativeLocalIntegrationsTest` 首次直接设备回归复现了集成管理页在创建只读令牌回包后的 Compose `LazyList` `IndexOutOfBoundsException`；原始失败证据保留，没有把崩溃误记为通过。
- 根因是外层 `LazyColumn` 根据登录、加载、Google、令牌、通道和提示状态动态增删多个 item，令牌/通道状态在测量期间变化时修改了懒列表区间。现将主体固定为一个带 key 的 item，卡片状态在内部 `Column` 更新，保留原有滚动、刷新和弹窗行为。
- 修复后重新编译主包和 AndroidTest，并在 `emulator-5554` 使用本地 API/网页地址直接执行该类，结果 `2/2` 通过；随后 JVM 全套回归为 `331/331`，失败/错误/跳过均为 0。

## 本地账号与隐私回归复核（2026-10-28）

- 在本地 API `http://127.0.0.1:3001` 构建上重新执行 `NativeLocalAccountApiTest` 与 `NativeLocalPrivacyDeviceTest`，Android 15 共 `4/4` 通过，0 失败、0 错误、0 跳过。
- 本轮再次核对注册/登录、资料与邮箱/密码变更、错误密码反馈、TOTP/恢复码、六格自动提交、审计记录和 Activity 会话恢复；测试使用新建本地账号并保留业务记录，未触碰生产账号。
- 测试结束重新构建并安装默认生产 API Debug 包，确认 `API_BASE_URL=https://5200918.xyz/api`、`PORTAL_BASE_URL=https://5200918.xyz`；冷启动前台为 `MainActivity`，无崩溃、无 ANR、无 SSL/网络异常，ADB reverse 为空。

### 同设备直接仪器复验（2026-10-28）

- 在 `emulator-5554` 上使用本地 API/网页地址和已配置的本地凭据加密条件，直接执行 `NativeLocalAccountApiTest`、`NativeLocalMainPrivacyTest` 和 `NativeLocalPrivacyDeviceTest`。
- 结果分别为 `2/2`、`1/1`、`2/2`，合计 `5/5`，无失败；覆盖账号注册/登录、资料和邮箱/密码变更、错误密码反馈、隐私敏感操作继续执行，以及 TOTP/恢复码六格交互。
- 本轮只使用新建本地账号并保留业务记录，未修改生产配置、未清除数据库或应用数据；临时 API reverse 已移除。

## 源码覆盖最终审计节点（2026-10-28）

- 重新执行 `apps/android/tools/check-route-parity.mjs`：70 个 PC 路由和 24 个后台入口均有真实 `MainActivity` 分发映射。
- 重新执行 `apps/android/tools/check-api-parity.mjs`：当前 PC 的 27 个 API 模块全部完成对齐审计，得到 388 个精确/跨模块匹配、21 个已确认的有意别名、11 个动态解析候选和 0 个确认缺失候选。
- 重新执行 `:prototype:testDebugUnitTest`：63 个测试类共 `331/331`，0 失败、0 错误、0 跳过。该审计证明源码覆盖和 JVM 回归没有回退，不替代 Google/Passkey 成功授权、FCM、生产 WebRTC、外部供应商和 OSS/R2 等外部条件验收。
- 使用本机 `D:\files\hlovet-android-signing\build-native-release.ps1`（PowerShell 7，避免 Windows PowerShell 5.1 的脚本编码解析问题）重新生成正式 Release 包，包名为 `xyz.hlovet.portal.native`，生产 API/站点地址和 HTTPS 关联入口均正确；本机构建脚本已校验 APK 包名、证书指纹与公开证书一致。产物为 `output/android/native-release/20261028-194825/hlovet-native-release.apk`，SHA-256 为 `114CCEFD5FA92F39EF99B596E2571512FDD4F72536BBD1D83E3DF918F8750A74`，公开证书指纹为 `45:74:83:FE:04:2E:97:8B:99:88:10:0E:05:2D:65:71:DB:93:CD:A2:D1:C6:F9:3A:98:BD:FC:31:1D:46:CC:EC`。APK 未上传或部署，不把构建/签名通过扩大为 Passkey 成功登录通过。
- 该正式 APK 已在 Android 15 模拟器与 `xyz.hlovet.portal.prototype` Debug 预览包、旧 TWA 并存安装；系统 `pm get-app-links` 实际显示正式包 `5200918.xyz: verified`，签名指纹与构建产物一致，正式包冷启动前台为 `MainActivity`，无崩溃或 ANR。深链路由本轮未重新执行，不把系统关联状态扩大为文章深链或真实登录成功。
- 使用正式包名和上述公开指纹重新执行 `P22_WEB_BASE_URL=https://5200918.xyz`、`P22_API_BASE_URL=https://5200918.xyz/api` 的公网只读发布检查，`10/10` 通过：API 健康/就绪、首页中英文、Manifest、Service Worker、Sitemap、RSS，以及旧 TWA 和正式原生包两条 assetlinks 声明均有效。该结果不扩大为 Google/Passkey 成功授权或 FCM 到达。

## FCM 可选配置边界回归（2026-10-28）

- 抽出纯配置判断：四个 Firebase 标识全部非空才允许初始化 SDK；空配置或只填写部分参数时保持关闭，不申请令牌、不注册服务端推送，也不影响站内通知。
- 新增 `NativeFirebasePushConfigurationTest`，空配置、部分配置和完整配置 `3/3` 通过；加入后 JVM 单测总数为 `331/331`，0 失败、0 错误、0 跳过。
- 默认生产 API Debug APK 重新构建并安装到 Android 15，冷启动前台为 `MainActivity`，清空 Logcat 后未发现应用崩溃或 ANR。真实 FCM 到达仍需 Firebase 项目参数和可发送的测试消息。

## 原生 Google 回调设备时序回归（2026-10-28）

- `NativeOAuthCallbackDeviceTest` 在 Android 15 模拟器上 `2/2` 通过，0 失败、0 错误、0 跳过：成功回调显示独立处理中状态，处理中不出现账号/密码登录表单，消费成功响应后直接进入首页；用户取消回调时保留登录页、显示提供方错误且不请求 OAuth 消费接口。
- 测试使用设备内 `MockWebServer` 和 `NativeLoopbackNetworkRule`，固定回环 API `http://127.0.0.1:39871`，未访问 Google、生产 API、账号或数据库；这证明的是原生回调宿主和状态时序，不扩大为真实浏览器授权、Google 账号登录或 Passkey 成功路径。
- 首轮失败是测试等待短暂文案状态造成的观测竞态，未改写为通过；随后为处理中容器增加明确语义标签并延长隔离响应窗口，最终定向设备任务 `:prototype:connectedDebugAndroidTest` 通过。修改后的 `:prototype:compileDebugKotlin` 和 `:prototype:compileDebugAndroidTestKotlin` 均通过。
- 当前生产匿名探针确认 `GET /api/auth/providers` 返回 `200` 且 Google 已启用，`/api/auth/google/start?native=android` 返回 `302`；未继续代替用户完成浏览器授权，也未读取或记录授权地址中的敏感参数。
- 外部 Playwright 实际打开生产登录页并点击 Google 入口后进入 Google 官方登录页，页面显示“继续前往 5200918.xyz”，控制台无页面错误；原生启动参数的匿名响应确认提供方为 `accounts.google.com`，回调先回到 `5200918.xyz/api/auth/google/callback`。未填写账号、未授权，真实成功回调和账号绑定仍未标记为通过。
- 默认生产 API Debug APK 在 Android 15 上实际注入 `hlovet-native://auth/google?error=access_denied` 后，登录页稳定保留 Passkey、Google、注册和找回密码入口，并显示 `access_denied`；前台仍为 `MainActivity`，没有跳首页、崩溃或 ANR。该证据只关闭真实包的取消回调路径，不代表成功授权路径。

## 后台设置、管理表单与用户管理隔离回归（2026-10-28）

- 在 Android 15 模拟器上执行 `NativeAdminSettingsDeviceTest`、`NativeAdminFormTest` 和 `NativeAdminUsersDeviceTest`，共 `48/48` 通过，0 失败、0 错误、0 跳过。
- 站点设置覆盖超级管理员权限门槛、内置资源和角色选择、分类/标签校验、排序输入校验、恢复默认、背景清理失败重试、账号切换后的迟到响应丢弃及重复提交保护。
- 管理表单覆盖公告草稿保存/发布失败重试、分类/专题/文章入口校验、积分调整与重复提交、普通管理员只读边界，以及失败时弹窗保留输入；用户管理覆盖层级权限、分页搜索、停用/启用、昵称和双因素操作、密码错误反馈、重复提交和账号切换清理。
- 本轮使用设备内 `MockWebServer` 隔离接口，不写入真实 API、MySQL、Redis 或线上配置；该结果证明 Android 页面交互和接口契约已闭环，不替代普通管理员生产角色和超级管理员真实登录写操作验收。

## 文章定时发布真实生命周期回归（2026-10-28）

- 在 Android 15、本地 API `http://127.0.0.1:3001` 和本地网页 `http://127.0.0.1:3000` 上，与动态普通读者会话同一次安装执行 `NativeLocalArticleScheduleTest`，`2/2` 通过，0 失败、0 错误、0 跳过。
- 真实 MainActivity 完成计划弹窗取消、非法仅下线时间校验、发布时间/下线时间保存、Activity 重开回显、清除计划，以及由服务端自然任务触发的发布和下线；测试没有改系统时间、数据库时间或手动调用生命周期接口，文章和记录均保留。
- 本次验证的是同一设备日期内的真实时间字段和生命周期；跨 UTC 日期的系统日期选择器交互仍需单独验证，不能由本轮结果扩大推断。

## 本地管理员与公告真实回归（2026-10-28）

- `NativeLocalUserManagementTest` 在 Android 15、本地 API `http://127.0.0.1:3001` 和本地网页 `http://127.0.0.1:3000` 上实际通过 `1/1`。覆盖普通管理员真实密码登录、普通用户停用/启用、昵称重置、管理员越权拒绝、超级管理员修改密码并重新登录、授予/撤销管理员、TOTP 解除及目标会话撤销；新增和修改的账号、审计及管理记录均保留。
- `NativeLocalAnnouncementsTest` 的普通生命周期和定时生命周期分别通过 `1/1`、`1/1`。前者覆盖读者权限拒绝、管理员真实登录、长正文草稿保存/更新、指定角色发布、收件人阅读、归档与删除；后者真实等待定时发布和自动过期，并核对过期后不可访问。定时专项耗时约 `237.727` 秒，未用固定等待或手动改时间替代自然触发。
- 这两组测试原先把读者固定为历史 ID `63/64`，导致动态本地测试账号无法进入；现改为只接受精确本地来源下的普通读者会话，同时继续校验超级管理员一次性授权和本地安全策略，不放宽生产来源。公告夹具脚本也改为从 API 项目 `package.json` 解析 Nest 依赖，修复从容器临时目录执行时的模块解析问题。
- 最终使用低内存 Gradle 配置完成 Debug/AndroidTest 构建；测试结束已删除容器、主机和应用私有目录中的一次性授权，移除 ADB reverse，停止本地网页服务，并重新安装默认生产 API Debug 包。最终 APK SHA-256 为 `A453E0C2AE882CA36AA2F2EDD8ECCD4E0253F4A9E03026F537D7429C3F8724DA`；没有推送、生产部署、修改 sing-box 或清理业务数据。

## 本地真实账号、社交与集成回归（2026-10-27）

- `NativeLocalAccountApiTest` 在 Android 15 本地 API `http://127.0.0.1:3001` 上实际通过 `2/2`，覆盖注册、资料与用户名/语言/安全偏好持久化、邮箱和密码变更授权、错误密码拒绝、TOTP 绑定/恢复码/停用、审计记录及刷新令牌撤销。测试账号和业务记录保留，没有触碰生产账号。
- 为满足页面测试的本地会话前置，`NativeLocalMainSessionTest` 通过真实 `MainActivity` 完成动态本地读者注册、密码登录、引导跳过、Activity 重建和加密会话恢复，实际通过 `1/1`；随后 `NativeLocalSocialTest` 通过 `1/1`，覆盖好友申请/同意、通知已读、Socket 私聊收发、聊天搜索定位、非成员权限隔离、拉黑即时拒绝和解除后重新同意。
- `NativeLocalIntegrationsTest` 实际通过 `2/2`，覆盖只读令牌创建、文章/资料/通知权限范围、站内可见文章一致性、明文不回显、最近使用、撤销后的 401 和跨用户通知隔离。证据日志保留为 `tmp-native-local-account-20261027.txt`、`tmp-native-local-main-session-20261027.txt`、`tmp-native-local-social-20261027.txt`、`tmp-native-local-integrations-20261027.txt`。
- 路由/API 静态对齐复核同时通过：`27/27` API 模块、`70/70` PC 路由和 `24/24` 后台入口均有 Android 映射。用户管理和公告的本地数据库专项本轮未强行执行，因为当前设备会话是新建动态读者，缺少这两组测试要求的固定 63/64 读者及一次性超级管理员授权夹具；不伪造或改写前置条件，避免把无效结果当成验收通过。
- 测试结束已移除 ADB reverse、停止本地网页服务，并重新构建/安装默认生产 API Debug 包；本轮没有推送、生产部署、修改代理或清理业务数据。Google/Passkey 成功回调、FCM、双设备 WebRTC、外部 AI/OCR/语音/图片供应商、OSS/R2 和物理断网仍按后续外部条件单独验收。

## 用户侧原生 AI 助手隔离回归（2026-10-27）

- 新增 `NativeAiAssistantDeviceTest`，在两台 Android 11 模拟器上各 `2/2` 通过，合计 `4/4`，0 失败、0 错误、0 跳过。覆盖用户侧 AI 助手首次加载、受控工具列表、站内问题发送与回答展示，以及“描述文章 → 生成草稿预览 → 确认创建”的完整流程。
- 测试使用设备内 `MockWebServer` 和 `NativeLoopbackNetworkRule`，只返回固定的接口夹具，不访问外部 AI 模型、不写入真实文章、账号或数据库；本轮两台测试设备均为 Android 11，未将其他未连接设备计入结果。
- 编译命令 `:prototype:compileDebugAndroidTestKotlin` 和定向设备任务 `:prototype:connectedDebugAndroidTest -PpreviewApiBaseUrl=http://127.0.0.1:39871` 均成功。该结果证明原生端调用链和确认边界可用，不扩大为真实账号、外部供应商、OCR、语音、图片生成或生产文章写入验收。

## 本地真实登录会话恢复回归（2026-10-27）

- `NativeLocalMainSessionTest` 在两台 Android 11 模拟器上各 `1/1` 通过，0 失败、0 错误、0 跳过。真实通过 MainActivity 完成注册、密码登录、首次兴趣引导跳过、个人页用户名回显、Activity 重建后的登录态恢复，并检查会话文件位于 Android 不备份目录且内容为加密密文。
- 测试使用本地 API `http://127.0.0.1:3001`，保留测试账号 `295/296` 及对应 `native_restore_*` 前缀账号，不使用生产账号；测试期间临时建立的 ADB reverse 已移除，测试前已有的 `emulator-5554:3000` 映射保持不变。
- 失败首轮是设备未建立 `3001` reverse 导致的连接前置失败，未进入注册或登录业务，不计入最终结果；建立隔离映射后两台设备均通过。该结果不扩大为真实 HTTPS 新设备验证、Google/Passkey 成功回调、FCM 或生产账号验收。

## 公告管理 Android 11 隔离回归（2026-10-27）

- 使用设备内 `MockWebServer` 运行 `NativeAdminAnnouncementsDeviceTest`，Android 11 共 `15/15` 通过，0 失败、0 错误、0 跳过。覆盖公告列表、权限边界、草稿保存与发布、归档再编辑、删除、定时与角色字段、搜索/状态筛选/分页、重复提交保护、失败重试、账号切换清理以及中文/英文错误反馈。
- 所有请求只在测试包内回环地址 `127.0.0.1:39871` 处理，未写入真实 API、MySQL、Redis、账号或公告数据；测试结束已卸载临时测试包，并重新安装默认生产 API Debug 包。XML 证据为 `apps/android/prototype/build/outputs/androidTest-results/connected/debug/TEST-HlovetAndroid11(AVD) - 11-_prototype-.xml`。
- 本轮证明 Android 页面与隔离接口契约的成功/失败交互闭环，不扩大为生产管理员登录、真实数据库写操作或 FCM 推送验收；这些边界仍需独立验证。

## 运营与质量 Android 11 隔离回归（2026-10-27）

- `NativeAdminOperationsTest` 在 Android 11 共 `17/17` 通过，0 失败、0 错误、0 跳过。覆盖运营与质量权限门槛、告警确认/解决及失败重试、审计留存策略、依赖评估、压测参数校验与运行详情、恢复演练阻塞反馈、重复提交保护、权限撤销后的清理和浏览器验收成功/失败状态。
- 测试使用设备内 `MockWebServer`，并补齐 `NativeLoopbackNetworkRule`，确保模拟器系统代理不会改写 `127.0.0.1:39871`；首轮缺少该规则导致的超时不计入结果。最终 XML 证据已复制为 `tmp-android-admin-operations-results-20261027-android11.xml`，测试结束已恢复默认生产 API Debug 包。
- 本轮只验证原生页面与隔离接口的状态变化和错误反馈，没有执行真实管理员登录、生产数据库写操作、真实压测或恢复演练；后者仍需在明确的本地/生产操作条件下单独验收。

## 备份与其它后台页面 Android 11 隔离回归（2026-10-27）

- `NativeAdminBackupTest` 共 `15/15` 通过，0 失败、0 错误、0 跳过；覆盖数据库/媒体备份、分页搜索、策略保存、远端连接测试、批量删除、恢复确认、预检阻断、失败重试和媒体列表刷新。测试只使用设备内 MockWebServer，证据 XML 已在后续设备回归前保存。
- 另外 7 个固定回环 MockWebServer 测试类共 `112/112` 通过，0 失败、0 错误、0 跳过：`NativeAdminIntegrationsDeviceTest`、`NativeAdminReportActionsDeviceTest`、`NativeAdminSecurityDeviceTest`、`NativeAnnouncementsReadDeviceTest`、`NativeIntegrationsDeviceTest`、`NativeReportMediaDeviceTest`、`NativeSystemCacheTest`。覆盖集成配置权限与失败恢复、举报处理/媒体、后台安全配置与记录、公告阅读、只读集成、缓存分页/批量操作及错误反馈。
- 为上述测试统一补充 `NativeLoopbackNetworkRule`，保证模拟器系统代理不会改写设备内 `127.0.0.1:39871` 请求；本轮所有请求均未写入真实 API、数据库、账号或线上配置。最终汇总 XML 为 `tmp-android-admin-isolated-results-20261027-android11.xml`，测试结束已恢复默认生产 API Debug 包。
- 这些结果关闭的是页面与隔离契约的交互回归，不替代真实管理员登录、生产数据库写操作、真实 OSS/R2、FCM、外部供应商或恢复演练验收。

## 共享移动端设计系统收敛（2026-10-27）

- `HlovetUi` 新增表单控件共享令牌：`controlShape` 统一为 12dp 圆角，`controlHeight` 统一为 56dp；这组令牌用于下拉框、输入框和并列操作入口，并作为 Material 主题的默认 `extraSmall` 形状，避免同一页面的控件高度和圆角漂移。
- AI 配置页的模型选择器和模型列表拉取入口已切换到共享高度、圆角和边框；下拉菜单仍使用站点玻璃菜单背景，API、权限和保存顺序没有变化。
- 已保留并复用既有 `NativeAiControlsTest` 的窄屏几何、菜单选择、API Key 图标和价格网格检查；本轮 `:prototype:compileDebugKotlin`、`:prototype:testDebugUnitTest` 和 `:prototype:compileDebugAndroidTestKotlin` 均成功。
- `NativeAiControlsTest` 在 Android 11 实际运行 `6/6`、0 失败/跳过，覆盖模型选择与拉取按钮等高、加载状态、密钥查看/取消清除、未配置密钥右侧不留空位、价格三行两列和英文窄屏布局；`NativeAdminAiTest` 使用本地 MockWebServer 实际运行 `28/28`、0 失败/跳过，覆盖模型拉取、供应商切换、缓存价格保存、密钥清除、RAG 文档状态、索引重试、权限边界和重复提交保护。最终 XML 位于 `apps/android/prototype/build/outputs/androidTest-results/connected/debug/TEST-HlovetAndroid11(AVD) - 11-_prototype-.xml`。
- 首次运行管理页测试时错误设置了与设备内 MockWebServer 相同端口的 ADB reverse，产生 `EADDRINUSE`；移除 reverse 后又确认设备代理会把回环请求改写成 502，随后给测试类接入已有 `NativeLoopbackNetworkRule`，最终重跑通过。两轮失败日志保留，不计入最终通过数；测试结束已移除所有 reverse 并关闭 AVD。上述结果不扩大为全站视觉审计完成，其他页面仍需按页面分组查看真实截图。

## 通话错误提示多语言收口（2026-10-27）

- `NativeWebRtcCall` 和 `NativeChatSocket` 的摄像头初始化/断开、ICE 和媒体连接失败、SDP 创建/设置失败、无效邀请/应答、Socket 回执解析失败及连接未就绪提示统一接入 `nativePhrase`；English 账号不会再在通话错误路径中混入中文，底层异常详情只保留在诊断日志，不直接泄露到用户界面。
- 本轮重新执行 `:prototype:testDebugUnitTest` 和 `:prototype:assembleDebug`，JVM `328/328`、0 失败/错误/跳过；API `calls/chat-gateway/social` 三套回归 `45/45` 通过。恢复默认生产 API Debug APK 后，Android 11 模拟器冷启动前台为 `MainActivity`，最近日志无崩溃、ANR 或输入超时。
- 使用设备内隔离 MockWebServer 的 AI 管理页回归实际 `28/28` 通过；该结果覆盖模型拉取、供应商/备用配置、API Key 清除、价格网格、RAG 文档和权限边界，不代表外部模型服务已配置或成功调用。临时测试包已卸载，主应用数据和本地测试记录保留。

## 原生认证响应与 Google 回调时序（2026-10-27）

- `NativeAuthApi` 将普通登录成功、可信设备邮箱验证、TOTP 验证和 Google 同邮箱关联统一解析为可测试的认证状态；设备验证、TOTP 和 Google 关联响应缺少挑战/待关联令牌时立即拒绝，不进入无法提交的半状态。
- Google 回调消费期间原生端显示独立的处理中状态，不先展示密码登录卡片；认证成功直接切换首页，需要同邮箱关联或二次验证时才恢复对应操作页面，失败则留在登录页显示可理解错误。该调整只改变 Android 显示时序，不改变服务端认证策略。
- 本轮 JVM `:prototype:testDebugUnitTest` 通过，新增 `NativeAuthResponseParserTest` 覆盖会话资料、设备验证、TOTP、Google 验证方式和缺失令牌；`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 均通过。当前无在线 AVD，因此本轮没有重新执行设备级认证测试；既有 Passkey 无凭据回退证据仍不扩大为 Passkey 成功路径。

## 主页面隐私敏感操作验收（2026-10-27）

- 新增 `NativeLocalMainPrivacyTest`，从真实 `MainActivity` 深链进入隐私与数据页面，不直接挂载组件。Android 11/15 各 `1/1`、0 跳过，共 `28/28` 个业务检查点通过；测试使用新建本地账号 `251/252`，不使用生产账号。
- 已真实验证：验证方式弹窗取消不改变状态；错误密码在当前弹窗内明确显示且不退出账号；密码验证成功后继续修改邮箱、绑定双因素、修改密码、解除双因素和申请注销；成功提示可见；六格 TOTP 输入填满后自动验证；错误 TOTP 留在弹窗；注销进入 7 天冷静期后可撤回；重开 Activity 后邮箱、TOTP、注销状态和审计记录仍正确。
- 两台设备的账号审计均包含 `email_changed`、`password_changed`、`totp_enabled`、`totp_disabled`、`account_deletion_requested`、`account_deletion_cancelled`。测试结束撤回注销申请，保留账号、审计和测试记录；原加密会话、语言偏好恢复，ADB reverse 最终为空。
- 联合证据为 `tmp-main-privacy-results-20261027/verification.json`，设备报告在 `third/emulator-5556` 与 `fourth/emulator-5558`。两台设备安装的主包 SHA-256 均为 `063656FA71D8289B19F3BCFE8901BACC02E305D10236B0D894BF5B7AF9035D99`，本轮测试包 SHA-256 均为 `96BC919941EC767A0A31472BBD1C14FE8E9AC59EA23D29EE17C2F35E332A379F`。
- 首两轮只在注册夹具阶段失败：第一轮测试昵称超过本地 24 字符限制，第二轮安装了尚未重新构建的旧测试包，均未进入隐私业务流程，不计入通过数；失败日志保留在 `first`/`second`。构建修正后第三、四轮才作为最终证据。
- 本专项关闭的是本地真实宿主隐私页面和上述敏感操作范围，不扩大为生产 HTTPS 新设备挑战、Google/Passkey 成功回调、FCM 或全量后台权限验收；完整移植目标仍未完成。

## Passkey 登录失败回退验收（2026-10-27）

- 新增 `NativeLocalPasskeyFallbackTest`，在 Android 11 的真实 `MainActivity` 登录页点击“使用通行密钥登录”，通过本地真实 API 获取登录挑战，再由设备凭据提供方返回“无可用凭据/取消”分支。
- `1/1`、0 跳过、用时约 4 秒通过：登录页保留、密码登录输入框仍可用、本地没有生成会话，未把异常或系统取消误报为登录成功。
- 证据为 `tmp-passkey-fallback-results-20261027/device.txt`；本轮只验证设备无凭据和取消回退，不冒充 Passkey 注册成功、Passkey 成功登录或敏感操作成功验证。后续需要配置真实 Android 凭据提供方、屏幕锁和已注册凭据后再完成成功路径。

## 仅媒体中断与双端恢复验收（2026-10-27）

- `NativeLocalDualDeviceCallTest` 新增语音/视频仅媒体故障专项。Android 11/15 共 `4/4`、0 跳过、28 个业务检查点：先建立真实原生媒体，短暂暂停专用 TURN 后原通话恢复，持续暂停后双方清理通话面板，恢复中继不复活旧电话，用户明确重新拨号及同步挂断均通过。
- 两端均强制 relay，只暂停本轮临时 coturn 容器；API 和聊天信令不被切断。短暂停顿实际约 `8.564/8.110` 秒，每段真实暂停窗口内两个账号都有界面发送并落库的消息，不以在线图标代替信令仍可用的证据。
- 视频在初连、短暂停顿恢复和重新拨号三个阶段，双方各两条实际 Surface 轨道均收到至少三帧后续帧，并保存非空像素与整屏截图。语音证明媒体连接及生命周期，不宣称测过实际听感或音质；未以本地中继暂停冒充实体 Wi-Fi/移动网络切换。
- 视频原电话 `185`、语音原电话 `187` 的 failed 是持续媒体中断后的预期收尾；恢复后的新电话 `186/188` 均 completed。最终两轮各保留 18 条同步消息，全库开放通话为零。首轮 `media27a` 因临时中继外部地址配置造成初始连接失败，电话 `184` 与失败日志保留，不计入故障恢复通过数；夹具去除外部地址后完整重跑。
- 证据索引为 `tmp-media-outage-results-20261027/verification.json`，独立数据库结果为 `database-final.json`，源码快照为 `sources.json`；视频/语音最终目录分别是 `media27b/media27c`。主包 SHA-256 为 `063656FA71D8289B19F3BCFE8901BACC02E305D10236B0D894BF5B7AF9035D99`，测试包为 `4098840881E07E0B99AA8D2E8128546ACF9AD35B1DA36D48E7E20A214C4106EF`，两端安装文件均与冻结副本一致。
- 本专项只新增测试，没有修改生产实现；现有媒体失败清理在本场景已满足要求。AndroidTest 构建通过，路由 `70/70`、后台入口 `24/24`、API 模块 `27/27` 静态映射再次通过；本专项没有重新执行 JVM 或 API 全套回归。实体切网、长离线、生产媒体、Google/Passkey 成功、FCM 及其它后台/外部服务仍需独立验收，完整移植目标未完成。

## 真实令牌自然到期与服务端宽限期（2026-10-27）

- `NativeLocalSocketExpiryTest` 在 Android 11/15 各 `1/1`、0 跳过，每台五个业务检查点通过，实际耗时分别为 `900.801/900.975` 秒。令牌来自正常刷新接口，寿命仍为默认 900 秒；没有短签 JWT、加速产品时钟、重启 API 或修改服务器认证配置。
- 两台均在约第 869 秒收到真实服务端 `chat:reauthenticate`。正常宿主刷新后保持同一个 Socket 对象和连接编号，未发生断线或重复上线；另一条连接故意不完成刷新回调，分别在 `29998/30000` 毫秒宽限期后由服务端关闭，不以客户端立即断开冒充服务端兜底。
- 原 JWT 实际过期后，两台真实 HTTP 请求均为 `401`；续期后的原连接仍能完成已读 ACK、发送及搜索回读。独立 MySQL 查询确认消息 `1624/1625` 分别属于读者 `164/180`、会话 `74/144`；全库开放通话为零。原加密会话、消息和全部测试记录保留。
- 新增服务端四项隔离回归，覆盖提前三十秒提示、完整宽限期、成功续期取消旧关闭计时器，以及提示前/宽限期内主动断线清理；与四套既有回归合计 `60/60` 通过，新测试文件范围 ESLint 通过。隔离计时器测试与两台设备的真实十五分钟证据分开记录，不能互相替代。路由 `70/70`、后台入口 `24/24`、API 模块 `27/27` 静态映射再次通过。
- 最终报告、独立数据库结果、源码快照及实际安装包对照保存在 `tmp-socket-expiry-results-20261027/expiry27a/`，索引为 `verification.json`。主包 SHA-256 为 `063656FA71D8289B19F3BCFE8901BACC02E305D10236B0D894BF5B7AF9035D99`，测试包为 `5F2308D2C6D0FFE009C5CB6AB80CCD311F813DF6EC5C07D15E603DA2AEB7B1FF`；两端实际安装文件均匹配冻结副本，本地运行网关编译文件也与当前本机 `dist` 一致。
- 测试直接使用原生 Socket 适配器，不启动会在第八分钟主动刷新的 MainActivity；因此本节证明真实服务端到期与续期，不扩大为十五分钟双端媒体连续性或全部页面验收。通话中的八分钟主动刷新仍以此前双端视频章节为准。
- 结束后已恢复本轮开始时的空 reverse 状态，正常关闭两台任务 AVD，本地 API/MySQL/Redis 保留。未修改系统代理、sing-box、生产配置或业务数据，未推送、部署或发布公开 APK。仅媒体 ICE 中断、物理切网/长离线、原生 Google/Passkey 成功、FCM 和其它后台/外部服务继续未验收，完整移植目标仍未完成。

## 认证失败恢复与页面重试（2026-10-27）

- 核对当前源码后确认：认证超时或拒绝会主动断开 Socket，但原 `connect()` 遇到已有实例直接返回，页面连接图标也不能点击。现在显式重试先通过宿主会话协调器刷新凭据，再恢复原 Socket；连续点击合并，退出后的迟到回调不恢复旧连接，不自动重拨电话。
- 聊天页右上角断线图标改为无边框重试按钮，同时检查聊天连接与全局通话信令。任一未恢复均可重试，已经在线的连接不会被打断；成功后清除旧错误。旧 APK 在延迟初次认证 ACK 的真实协议夹具上复现“过早显示在线”，日志为 `tmp-socket-recovery-results-20261027/baseline/initial-ready.txt`；现在等待最新凭据 ACK 成功才通知可用，在线令牌轮换不重复通知或替换 Socket。
- 第一轮真实断网页面测试在第二次恢复时失败：离线点击重试、刷新失败后主动 `disconnect()` 取消了已有自动重连。已区分在线认证失败与离线重试失败，后者保留底层网络恢复；失败记录在 `final/emulator-5556/network-ui.txt`。新增协议补测首轮使用 Engine.IO 优雅关闭，未在预期时间产生断线，记录在 `fixed/`；夹具改为终止真实 WebSocket 后单项通过，再完整复跑。上述两轮均不计入最终通过数。
- 最终冻结包在 Android 11/15 共 `66/66` 项、0 跳过：28 项固定假令牌协议竞态/恢复、4 项真实 API 令牌轮换/拒绝恢复、32 项窗口/渲染/真实身份、2 项真实断网页面重试。每台断网专项包含 11 个业务检查点，验证响铃和连接阶段清理、真实点击重试、恢复后旧电话不复活、新来电可拒绝、其它真实 Socket 接听归属。辅助 Socket 没有媒体，这些检查不冒充双端音视频通话。
- 真实服务端 JWT 拒绝后，通过正常刷新接口恢复同一 Socket 对象，连接编号改变而账号不变；恢复后的已读 ACK 和消息搜索均成功。最终两台设备分别保留消息 1602（账号 164、会话 138）和 1613（账号 180、会话 74），独立 MySQL 查询确认落库；较早消息 1593 与所有历史夹具也保留。最终网络专项通话 173/180 为 cancelled，174/181 为预期连接阶段中断 failed，175/182 为 declined，176/183 为无媒体辅助接听后的 completed，不误写为所有电话都是媒体成功。
- 当前源码 Debug/AndroidTest 构建通过，JVM 实际运行 `321/321`、61 套、0 失败/错误/跳过；70 个 PC 路由、24 个后台入口、27 个 API 模块静态映射通过。静态映射不等于全功能业务验收。
- 最终证据为 `tmp-socket-recovery-results-20261027/fixed2/`，包含逐项日志、真实报告、按轮次命名的整屏、源码哈希、安装文件对照、数据库及 `verification.json`。主包 SHA-256 为 `063656FA71D8289B19F3BCFE8901BACC02E305D10236B0D894BF5B7AF9035D99`，测试包为 `8378845A568779614FD6EAB19D6C40F5DDC2B4D294DB358F19ECF2AC4BB5EDA5`；两台设备实际安装文件均与冻结副本一致。
- 已关闭本轮任务 AVD 和临时网关/协议夹具，恢复开始时的空 reverse 状态，系统代理未改；本地 API/MySQL/Redis 和其它项目容器继续运行，数据库开放通话为 0。测试数据及历史失败保留，不提交临时证据。本轮未推送、生产部署、公开发布 APK、修改 sing-box 或删除业务数据。
- 本节关闭所列认证拒绝/超时恢复及页面重试范围，没有重跑上一节八分钟视频长测。真实服务端令牌到期提示、仅媒体 ICE 中断、物理切网/长时间离线、FCM、原生 Google/Passkey 成功、生产媒体及其它后台/外部服务继续保留在未验收范围，完整移植目标仍未完成。

## 通话期间令牌轮换与认证竞态（2026-10-27）

- 旧版主包在真实本地 API 上已复现：刷新令牌后替换了原 Socket，`NativeLocalSocketAuthTest` 在对象身份断言失败。基线通话 114 最终为 cancelled（测试清理取消，不误写为 failed），失败日志、报告和数据库证据保留在 `tmp-call-auth-results-20261027/baseline/`。
- `NativeChatSocket` 现将连接、凭据更新、ACK 和清理统一到 Socket.IO 事件线程，在原连接重新认证。共享握手 Map 保留最新凭据，重连不退回旧值；在途 ACK 完成后继续提交更新值，迟到刷新回调不能覆盖更新版本。10 秒 ACK 上限真实超时后关闭连接，拒绝认证同样断开，不静默保留无认证保障的连接。
- 主窗口的重新认证回调交给主线程会话协调器，全局通话宿主和聊天窗口都读取最新回调，不重建账号或媒体。中间修复包真实轮换/响铃保留/实际传输重连专项在 Android 11/15 各 `1/1` 通过，各四个业务检查点，夹具 218/219、会话 112/113、通话 115/116 保留。
- 双端视频首轮 `auth27a` 在十分钟等待后双方失败：Compose 测试调度器没有随 `Thread.sleep` 推进，计时停在 0/1 秒，自动刷新也没有触发。通话 117 在关闭测试页面后为 failed、604 秒；该轮不计为产品自动刷新成功。测试驱动已改为只补齐真实经过的时长，禁止提前推进八分钟；`auth27b` 双端通过，分别等待 477/479 秒完成刷新，通话 118 正常 completed、486 秒，但不替代后续主线程修复包的最终验收。
- 中间包 Android 15 的权限替换来电回归先后复现布局重入和 WebRTC `Not on main thread`，两次异常均由 Socket 线程启动宿主协程触发测试重组。现在消息、通话、连接状态、认证请求和业务 ACK 全部显式投递 Android 主线程；认证状态仍在事件线程串行。关闭代次同时阻止已排队的旧界面回调。主线程修复包权限隔离 `1/1`，最终两端四项真实权限回归均通过；原失败保留在 `auth-final27`、`auth-isolated27a`，不改写为一直通过。
- 最终冻结包的双端视频 `auth27c` 各 `1/1`、四个检查点通过。Android 11/15 分别真实等待 478/477 秒后，访问及刷新令牌都变化，计时均至少 480 秒；刷新前后双方各两条实际视频轨道均重新收到三帧，并核对非空像素与整屏截图。通话 140 在 MySQL 为同一条 completed 记录、486 秒，双方六条 `refresh_auth27c` 同步消息均真实落库；没有用关闭再拨伪装连续通话。
- 新增六项协议夹具测试覆盖在途更新排队、服务端请求重新认证、迟到刷新、关闭后的回调、拒绝 ACK 和真实十秒超时，最终两端各 `6/6` 通过，额外断言连接、错误和刷新回调确实在 Android 主线程。这些测试使用固定假令牌、独立本机 Socket.IO 服务，不读取加密登录态，也不代替真实服务端 JWT/会话或双端媒体成功证据。
- 最终正式设备回归 `60/60`、0 跳过：双端长测两项、真实认证两项、协议竞态十二项、窗口/渲染/真实身份三十二项、网络两项、权限四项、三轮双端语音六项。三轮主叫按 Android 11→15→11 轮换，通话 159/161/163 的 failed 是预期信令中断，160/162/164 为明确重拨并正常 completed。最终全库开放通话为零，所有夹具、原会话和历史失败保留。
- 当前源码 Debug/AndroidTest 构建成功，JVM 明确重跑 `321/321`、61 套、0 失败/错误/跳过；API 构建、范围 ESLint 和四套回归 `51/51` 通过。路由 `70/70`、后台入口 `24/24`、API 模块 `27/27` 只是静态映射，不代表全量业务验收。
- 最终索引为 `tmp-call-auth-verification-20261027.json`，长测在 `tmp-call-auth-results-20261027/auth27c/`，认证/窗口回归在同父目录 `regression-main27/`，网络/权限在各自结果目录的 `auth-main27/`，语音在 `tmp-call-camera-results-20261027/voice-auth27c-pair-{1,2,3}/`。最终主包 SHA-256 为 `643D128A4EE5E5B99B1862F93C727B0F9120D5BF5674278AA239CBDC4EAA522F`，测试包为 `6AA885DC2701F1F68AAE1C653CB6FD08A546D90B2C00E678B63BBF0E39634C25`；两端实际安装文件哈希已独立核对，源码冻结快照在 `artifacts-main/sources.json`。本机证据和入口脚本不提交 Git。
- 已恢复 API 直连、移除本轮 3002/3004 reverse、专用网关/协议夹具和两个临时 TURN/ICE 容器（不删卷），正常关闭任务 AVD；系统代理、麦克风/摄像头授权及决定标志与开始时完全一致，本地 API/MySQL/Redis 保留。收尾证据为 `tmp-call-auth-results-20261027/cleanup.json`；未推送、部署生产、发布公开 APK、修改 sing-box 或删除测试数据。
- 此处关闭真实八分钟主动刷新期间的通话连续性及已声明的认证竞态，不将协议夹具当成服务端真实 JWT 到期提示。真实到期提示、认证拒绝/超时后的交互恢复、仅媒体 ICE 中断、物理切网/长时间离线、FCM、原生 Google/Passkey 成功、生产媒体及其它后台/外部服务验收仍保留，完整 Android 移植目标继续保持未完成。

## 通话信令恢复、接听归属与单摄保护（2026-10-27）

- 本地真实断网曾复现来电面板不消失；直接从旧 Socket 回调调用 remembered 局部清理函数的首轮修复仍失败。现由回调使操作代次失效并递增清理版本，再从当前 Compose 组合清空面板和媒体；旧 ICE 请求、接听回执和已排队回调不得恢复旧电话。聊天自动重连不自动重拨。
- Socket 只有收到服务端 `chat:ready` 才可发起通话，临时网络错误继续有界退避重试，不持续回显 Java 异常。服务端在重新鉴权后只补送当前仍响铃且数据库仍为 ringing 的来电，异步查询后再次核对连接与运行态；不会恢复已接听或已结束通话。
- 通话 77 曾因自己的接听事件先于媒体快照重组到达，被误判为其它设备接听。现依据服务端 `acceptedBySocketId` 与实际 Socket ID 判断归属，不以媒体快照是否为空猜测；两端真实网络专项各九个检查点，均包含另一真实 Socket 接听后清除本机来电面板。辅助接听者没有媒体，不冒充双原生通话。
- 视频补测真实发现两台模拟器原配置都只有后置摄像头，点击切换会触发 `No camera to switch to` 并错误挂断。现按系统实际采集源数量禁用单摄切换，切换失败只作非致命提示；临时以前后双摄启动参数验证真正切换回调及双方连续出帧，不改 AVD 配置文件。单摄和双摄两轮分别在 Android 11/15 各 `1/1`，都覆盖两轮收起、恢复、消息发送、计时、静音、摄像头开关及同步挂断。
- 最终主包连续三轮双原生语音断线恢复全部通过，主叫按 Android 11→15→11 轮换；每轮首次电话故意断开，双方清理，再由用户明确重新发起/接听并真实完成新 WebRTC 连接。通话 90/92/94 的 failed 为预期信令中断，91/93/95 为正常 completed；双摄 96 和最终单摄 113 均 completed。较早一轮第二通点击早于全局通话 Socket 恢复的测试驱动失败保留，现等待实际入口可用，不用固定睡眠或聊天已连接替代。
- 最终设备测试共 `48/48`、0 跳过：双摄/单摄四项、三轮双端语音六项、两端窗口/渲染/真实身份各 `16/16`、两端网络各 `1/1`、四项真实系统权限。JVM 实际执行 `321/321`、61 套、0 失败/错误/跳过；本轮累计 API 构建、范围 ESLint 与四套测试 `48/48` 通过。路由 `70/70`、后台入口 `24/24` 和 API 模块 `27/27` 为静态映射证据，不替代完整业务验收。
- 最终数据库开放通话为零；网络夹具账号 210/214、会话 104/108、通话 99–102/107–110，权限夹具 211/212/215/216 及真实身份夹具 209/213 均保留。读者 164/180 的本地会话保留，不删除任何测试账号、好友关系、消息或历史失败证据。
- 最终证据索引为 `tmp-call-camera-verification-20261027.json`；视频在 `tmp-call-camera-results-20261027/{single27b,dual27b}`，三轮语音在同目录 `voice-final27b-pair-{1,2,3}`，联合回归在 `regression/`。网络和权限最终子目录分别为 `tmp-call-network-results-20261026/camera-final27/`、`tmp-call-permission-results-20261026/camera-final27/`。只使用报告明确标记的本轮截图和最终日志，导出目录中遗留的旧截图不算本轮证据；这些本机入口和产物不提交 Git。
- 主包 SHA-256 为 `1BFDE78616B9D654CE7D2498D08C578DE2197C5C980F626D0460533727DBA7A4`，最终测试包为 `0392D8D011DFCCB90A415F644A7F7ADCD826C2B477C9406298C71DDB9102C583`。只覆盖安装到两台任务模拟器；未推送、部署生产或发布公开 APK，未修改 sing-box 或系统代理。当前本地 API 容器仍包含本轮编译补丁，底层镜像未重建，重建容器前需重新构建 API。
- 收尾已恢复任务模拟器的 API 直连映射，移除本轮 3002/3004 转发、专用 TCP 网关和两个临时 TURN/ICE 容器（不删卷），并正常关闭本任务启动的两台 AVD。实际核对系统代理未变、麦克风/摄像头授权及 USER_SET/USER_FIXED 标志恢复原值；最终单摄测试后的两端崩溃缓冲均无 FATAL EXCEPTION，不将其扩大为此前全部运行期间无崩溃。收尾证据为 `tmp-call-camera-results-20261027/cleanup.json`。
- 此处关闭明确列出的信令断线/重连、接听归属和摄像头能力分支；仅媒体 ICE 中断、物理切网/长时间离线、通话期间令牌刷新连续性仍未闭环。FCM、原生 Google/Passkey 成功、生产媒体及其它后台/外部服务验收继续保留，完整 Android 移植目标未完成。

## 真实系统通话权限与授权竞态（2026-10-26）

- 旧实现已经真实复现：等待语音麦克风授权期间，旧来电取消并换成视频邀请，旧授权会错误接听新视频。基线通话 36 在摄像头未授权时写入 `acceptedAt`，不是只从源码推断的风险；旧主包哈希为 `370A247BA9C3334606026A4432287051DF157D0178620DDF409A0EF588ACE793`。较早的测试驱动错误、瞬时断言和失败夹具继续保留，不能把中间报告的局部 passed 当作整场景通过。
- 系统授权现绑定原账号、会话、类型和原来电编号。回调先丢弃已结束、已被其他设备接听或已换成新邀请的旧请求，再同时核对非空授权结果和系统实际权限；空回调、仅授予麦克风的视频请求和重复申请均不会开始媒体或接听新来电。
- 新增六项 JVM 边界回归；全套实际执行 `317/317`、59 套、0 失败/错误/跳过。主包及测试包构建通过；路由 `70/70`、后台入口 `24/24` 和 API 模块 `27/27` 静态审计再次通过，不代替以下真实联调。
- `NativeLocalCallPermissionTest` 使用真实 Android 系统面板、MainActivity、本地 API/MySQL 和辅助 Socket。Android 11 的替换来电/发起拒绝分别 `14.939/8.933` 秒，Android 15 分别 `25.457/16.144` 秒，四项独立测试均 `1/1`、0 跳过。替换来电各六个检查点，覆盖麦克风拒绝提示、旧授权作废、摄像头拒绝仍待接听、重新明确授权后的真实 accepted 以及结束清理；辅助主叫没有媒体，不冒充本轮双原生视频连接成功。
- 现有头像、拒接/取消、小窗和真实帧渲染联合回归在同一冻结主包上，Android 11/15 各 `15/15`、0 跳过，分别 `41.424/50.317` 秒。加上两端权限专项，本轮设备测试共 `34/34`；此前双原生 TURN 视频仍以对应章节证据为准。
- 成功权限夹具为账号 190–193、会话 84–87：语音 39/41 正常取消，新视频 40/42 仅在用户再次接听并授予摄像头后接受，最终 completed。发起权限拒绝的会话 85/87 独立查库均为零通话。最新身份回归保留账号 194/195、会话 88/89，通话 43/45 declined、44/46 cancelled；最终全库开放通话为零，读者 164/180 会话保留。
- 最终报告、真实权限窗口及来电待接听截图位于 `tmp-call-permission-results-20261026/fixed/{emulator-5556,emulator-5558}`；回归截图和报告在同父目录 `regression/`，独立数据库结果为 `database-final.json`，冻结安装包在 `artifacts/`，最终计数和哈希索引为根目录 `tmp-call-permission-verification-20261026.json`。已查看两端替换来电、摄像头授权窗口以及最新头像和双画面恢复截图；拒绝发起的即时截图包含系统窗口退出动画，不当作稳定最终画面。Toast 通过实际系统无障碍事件断言，不在 Compose 树中伪造反馈。所有本机证据和 `tmp-*` 入口不提交 Git。
- 两台设备测试前的麦克风/摄像头均为 granted 且无 USER_SET/USER_FIXED；每项结束后恢复原值和标志，保留其它系统标志、应用数据和账号。Android 11 缺少 `pm clear-permission-flags`，仅在测试进程临时借用 shell 能力调用同一包的权限标志 API，真实交互前即释放，不重置全设备权限。系统代理和正式服务器配置未改。
- 本轮主包 SHA-256 为 `C7DCF98FD375761D299AF0CB8DD0B299D8CA8CFAA3F851A7667787D8D152DA8F`，匹配测试包为 `531500D2E873C92376D8C42DD5C81132BC67C00BE46DF497C9560AF97DDEECAF`，均只覆盖安装到本任务两台模拟器。未推送、部署生产、发布/覆盖公开 APK 或清理业务数据；通话断网重连、FCM、Google/Passkey 成功及其它剩余模块继续验收，全量移植目标未完成。

## 通话身份、真实拒接与主叫取消（2026-10-26）

- `NativeCallSession` 保留对方头像 URL；语音来电使用已有共享图片组件，无头像或下载失败时继续显示名称后两字。完全缺失名称不在解析期写死中文，小窗和面板随当前语言显示兜底名称。
- 真实上传验收发现服务端通话返回不存在的 `/users/{id}/avatar`，现改为实际 `/auth/avatars/{avatarStoredName}`，保持通话参与者权限和身份选择规则。原生图片显示不是通过直接给组件注入 bitmap 证明。
- API 构建、范围 ESLint 和五套回归 `60/60` 通过；JVM 实际重跑 `311/311`、58 套、0 失败/错误/跳过，主包和测试包构建通过。最终身份、展示和视频组件联合专项在 Android 11/15 各 `15/15`、0 跳过，分别 `49.958/60.946` 秒。
- 两端分别经真实注册、头像上传和接受好友关系，用辅助真实 Socket 呼入 MainActivity，检查实际图片像素与名称，点击原生拒接，再发起第二通并由主叫取消。两份完整报告均 `completed=true`、`sessionPreserved=true`，每台四个业务检查点；辅助主叫不提供媒体，不冒充双原生通话。
- 最终 Android 11 读者 164、夹具 183、会话 77、通话 27/28；Android 15 读者 180、夹具 184、会话 78、通话 29/30。独立数据库核对 27/29 为 `declined`、28/30 为 `cancelled`，没有开放通话；账号、头像、好友关系和系统消息全部保留，辅助会话正常退出。
- 最终截图与报告保存在 `tmp-call-identity-results-20261026/stable/{emulator-5556,emulator-5558}/files`，设备日志为 `tmp-call-identity-stable-android11-20261026.txt`、`tmp-call-identity-stable-android15-20261026.txt`。所有最终截图已实际查看；早期编译错误、图片重组测试驱动误用及窗口关闭动画截图继续保留，不算作产品通过证据。这些本机文件不提交 Git。
- 此处关闭上述身份、拒接和主叫取消路径；系统权限拒绝、授权期间来电变化、断网重连、FCM 和生产媒体仍需继续验收。未推送、部署生产、发布 APK、修改代理或删除历史数据，完整 Android 目标保持未完成。

## 双原生视频、收起恢复及并发消息真实验收（2026-10-26）

- Android 11 与 Android 15 使用保留的真实本地会话 74、账号 164/180，通过 MainActivity 发起/接听视频，强制 TURN relay。每端验证摄像头本地/远端实际出帧与非空像素、两轮最小化期间真实聊天发送、恢复画面、静音状态和连续计时、关闭/打开及切换摄像头、最小化挂断和对端同步结束，不以组件夹具代替双端信令/媒体。
- 最终 G 轮两端各 `1/1`、7 个检查点、0 跳过；Android 11 主叫 `47.302` 秒、Android 15 被叫 `38.749` 秒。报告均 `completed=true`、`forceRelay=true`、`sessionPreserved=true`；通话 22 在 MySQL 中为 `completed`、25 秒。Android 11 两轮时长 `0→6→6`、`6→12→12`，Android 15 为 `1→5→5`、`8→14→14`，收起不归零、恢复不倒退；最终两端连接、恢复、切换镜头和最小化截图已实际查看。
- E 轮也已双端通过，通话 20 `completed`、24 秒。中途 A 的错误 relay 地址、B 的一次性帧监听误用、D 的真实聊天死锁，以及 F 的切换摄像头瞬时黑帧测试失败均保留；D/F 对应通话 19/21 为 `failed`，不能将最终成功改写为所有尝试都成功。帧监听改为逐次注册，并对镜头切换后的真实非空像素作有界等待，不接受过渡黑帧。
- 双端同时发送聊天消息时复现 `P2034` 死锁，基线 24 次中 12 次失败。`createMessage` 将原本就有的会话更新时间写入移至子记录插入之前，先按同一会话串行取得写锁，再保持原事务、附件/提及/通知边界；参与者按稳定 ID 排序。相同真实 MySQL 场景修复后 `24/24` 提交且精确落库 24 条，不依赖客户端重试。Socket 不再向用户回显 Prisma 内部异常，正常业务错误仍保留。
- 本专项 API 构建、范围 ESLint 和四套回归 `54/54` 通过；Android Debug/AndroidTest 构建通过。JVM 在该轮为 `UP-TO-DATE`，不称为重新执行。Android 15 另有真实注册、登录、会话恢复 `1/1` 通过，新账号保留。
- 最终报告/截图位于 `tmp-paired-video-evidence-20261026g/emulator-5556`、`emulator-5558`，日志为 `tmp-paired-video-host-20261026g.txt`、`tmp-paired-video-peer-20261026g.txt`；基线/修复后的数据库证据为 `tmp-paired-video-infra-20261026/concurrent-baseline.json`、`concurrent-fixed.json`。这些本机证据和运行凭据不提交 Git；较早 A–F 轮记录继续保留。
- 已核对无开放通话，移除本专项 `3002` reverse 及两个临时 TURN/ICE 容器（不删卷），恢复两台模拟器原系统代理。API 容器内当前编译产物已更新，但底层镜像尚未重建，容器重建前须重新构建本地 API；没有部署生产、发布 APK、修改 sing-box 或删除业务记录。
- 此处关闭真实本地双端视频及上述最小化/计时路径；拒接、取消、权限拒绝、断网重连、生产媒体和 FCM 仍需独立验收，不据此宣布全部通话或完整 Android 移植完成。

## 原生通话最小化、计时与窗口适配（2026-10-26）

- 对照 PC `chat-call.tsx` 补齐最小化/返回通话和接听时长。展示状态按通话 ID 隔离，Socket 和媒体仍由全局宿主持有；小窗允许操作底层页面、整行恢复、独立挂断。来电必须明确接听或拒绝，非来电阶段系统返回等同收起。
- 时间来自服务端 `acceptedAt`，兼容 API 24；合法 ISO 时间换算为单调时钟持续递增，收起/恢复不归零；没有合法接听时间不伪造时长。小窗复用 GlassCard、账号色值和无边框图标按钮，长名称单行省略。
- 首轮 Android 11 的 11 项中有一项测试读取失败：可点击小窗合并了文字语义，测试现读取未合并树，不改变产品无障碍行为；原日志和截图保留。修正后 Android 11/15 各 `11/11` 通过，但合成截图额外发现 Android 11 视频恢复后的标题/计时及卡片背景未绘出，因此没有将该轮计为完整视觉验收。
- 面板改为保留标题/控制区并让视频按可用高度缩小，本地预览随视频高度同步缩放。新增 220dp 矮窗口测试，以及同一张稳定整屏内远端红帧、本地绿帧和标题实际像素同时存在的断言。自适应版本构建通过、JVM `308/308`；Android 11 的标题像素断言仍失败，证明移除滚动并未修复合成问题，原失败截图和像素诊断保留。
- 实际诊断显示远端/本地帧均有正确颜色，但整个卡片表面及标题区域被透明/黑色覆盖；最终为 AndroidView 与原生 SurfaceView 设置明确裁剪边界，防止旧系统的视频透明区域清空整张圆角卡片。相同标题范围的蓝色像素从 0 恢复为 1703，修复前后截图和诊断均保留；不是通过跳过失败断言或只检查 View 存在来关闭问题。
- 最终 `NativeCallOverlayDeviceTest` 五项与 `NativeCallVideoRendererTest` 七项，在 Android 11/15 各 `12/12`、0 失败/跳过，分别 `36.218/46.350` 秒；逐项成功状态数与最终 `OK (12 tests)` 一致。覆盖小窗下页面操作、恢复静音状态、连续计时、来电明确处理、返回键、新通话重置、英文长名称，以及视频两次收起/恢复后原轨道保持存活、新 Surface 继续出帧、双画面与标题同时可见、220dp 矮窗口的全部控制按钮。两端最终整屏截图已人工核对。
- 最终 Debug/AndroidTest 构建通过（`tmp-call-overlay-clipping-build-20261026.txt`），JVM 重新执行 `308/308`、57 套、0 失败/错误/跳过；路由 `70/70`、后台入口 `24/24`、API 模块 `27/27` 静态审计及差异检查通过。Debug APK SHA-256 为 `229FC9D0FD449EC48925C8B514B98B2C29961F283886DB6243D02753C38245DE`，测试包为 `53212AD1B3D54A784341E5E34735BEF339B3313A4CEAD49B65D9D86D12EA9279`。
- 最终日志为 `tmp-call-overlay-clipping-android11-20261026.txt`、`tmp-call-overlay-clipping-android15-20261026.txt`；对应 `tmp-call-overlay-clipping-android11-results-20261026/`、`tmp-call-overlay-clipping-android15-results-20261026/` 中的 `*-composited.png` 和同名像素诊断是最终视觉证据。此前 11 项语义误读、自适应测试旧滚动动作、标题像素失败均保留，不能把测试目录中的历史过渡帧称为最终画面；汇总与源码/产物哈希见 `tmp-call-overlay-verification-20261026.json`，这些本机文件不提交 Git。
- 此处没有新增真实双端 API/TURN/摄像头通话验收；此前真实语音结果仍以对应章节为准。真实通话中的最小化、计时、双端视频、权限拒绝和重连仍需继续验收。源码另发现原生通话没有读取对方头像 URL，已列入剩余表，不因本专项通过而宣布全部通话与外观完成。
- 未推送、生产部署、发布或覆盖公开 APK、修改代理或清理业务数据和历史证据；仅覆盖安装本任务的两台模拟器，完成后正常关闭。完整移植目标继续进行中。

本地手动复核时，在真实通话面板点“最小化通话”图标，应出现底部悬浮行且可以操作当前页面；点悬浮行返回面板，时长不能归零。小窗中的挂断图标应结束通话，不能同时重新打开面板。上述真实双端业务路径尚未由本组件专项代替验收，不将本地 API 测试包当作生产版本。

## 原生通话视频渲染与画中画层级（2026-10-26）

- 实测发现原视频 View 在创建后首次重组时就可能释放 `SurfaceViewRenderer`，产生持续黑屏；旧代码的三项设备像素回归全部失败，原始日志有 `Dropping frame - Not initialized or already released`，失败截图保留。修复为轨道变化只解绑/重绑 sink，原生 View 真正移除时才释放渲染器；共享 EGL 或叠放层级改变时新建 View。
- 第二次实际检查发现：先有本地预览、后收到远端大画面时，两条轨道各自 Surface 都有正确帧，但整屏只有远端画面。本地预览现显式使用 `setZOrderMediaOverlay(true)`，不依赖 Surface 创建先后。通话面板继续使用既有 GlassCard 和按钮样式，没有更换设计系统。
- `NativeCallVideoRendererTest` 在 Android 11/15 各 `5/5`、0 失败/跳过，分别 `12.368/19.770` 秒：晚到轨道开始渲染、红/绿换轨与空轨道后重绑、卸载重开及 EGL 替换、晚到远端画面与本地预览同时可见、媒体轨道先释放后的界面卸载。使用真实 WebRTC I420 帧、PixelCopy 和整屏截图，换轨必须出现不同颜色，不能以旧帧或连接文案通过；两台最终截图已人工查看。
- 当前源码 Debug/AndroidTest 构建通过，最终构建日志为 `tmp-call-renderer-overlay-fixed-build-20261026.txt`；本轮 JVM 重新执行 `303/303`、56 套、0 失败/错误/跳过。APK SHA-256 为 `870C506BA908CAC6AD57706E37EA759428CF9C6D643BF46ACBCE460C87A40130`，匹配测试 APK 为 `A70FAC0BF36C548D3CC2193601A09246C2DA45F61A9FC2F436D224DACAEE6D9F`。
- 原始黑屏失败为 `tmp-call-renderer-baseline-android11-20261026.txt` 和 `tmp-call-renderer-baseline-results-20261026/`；首次生命周期修复后 `2/3` 的 EGL 测试驱动提前读旧 View，现等待替代 Surface 出现，原日志保留；本地预览遮挡的 `4/5` 结果和截图保留在 `tmp-call-renderer-expanded-android11-20261026.txt`、`tmp-call-renderer-overlay-first-results-20261026/`。最终日志为 `tmp-call-renderer-final-android11-20261026.txt`、`tmp-call-renderer-final-android15-20261026.txt`，截图在对应的 `tmp-call-renderer-final-android11-results-20261026/` 与 `tmp-call-renderer-final-android15-results-20261026/`；汇总见 `tmp-call-renderer-verification-20261026.json`。这些本机证据不提交 Git。
- 本专项仅验证生产视频组件的本机渲染，不发送业务 API、不代表两台设备的视频信令/TURN/摄像头或生产通话成功。本节时点发现最小化/返回通话和通话时长尚未移植，后续实现与展示层验收见上方最新章节；双端视频、拒接、权限拒绝和重连仍待真实验收。
- 本轮未推送、部署、发布 APK、修改代理或服务器配置，也未清理账号、数据库卷、既有测试记录及证据；仅覆盖安装到本任务的两台模拟器，验证后正常关闭。全量原生移植目标保持进行中。

## 站点设置宿主外观与真实联调（2026-10-26）

- 设置保存、活动背景启用/删除及恢复默认后，仅刷新公共外观和有效背景，不再通过首页 Loading 卸载设置页。个人配色继续优先；外观和首页缓存写入串行，较慢的旧响应不能覆盖新背景。背景读取失败保留当前显示并提示刷新重试，不将写入成功误报为保存失败。
- 设置列表使用稳定卡片键并避让 IME，新增/移除提示不会改变卡片身份。背景同步期间未保存字段、列表节点身份与滚动锚点保持；背景 URL 未变化时不反复解码图片。
- 当前源码 Debug/AndroidTest 构建通过；JVM 显式重跑 `303/303`、56 套、0 失败/错误/跳过。70 个 PC 路由、24 个后台入口和 27/27 API 模块静态审计、`git diff --check` 均通过，不把这些静态结果扩大为全功能验收。
- `NativeSiteAppearanceDeviceTest` 在标准 Android 15/11 各 `5/5`、0 跳过，分别 `42.479/47.146` 秒。覆盖背景启用/删除、无背景恢复、第二阶段恢复失败、迟到响应和读取失败重试；检查真实屏幕像素、个人色值、草稿、节点身份、锚点和首页内容请求次数。Android 15 首次 `4/5` 的失败证据保留：IME 动画结束前滚动使保存按钮移出组合，请求尚未提交；修正驱动为等待真实 IME/窗口几何稳定，不隐藏键盘。
- `NativeLocalSiteAppearanceTest` 在 Android 11/15 各 `1/1`、0 跳过，分别 `25.324/34.677` 秒，每台四个检查点：真实上传背景、MainActivity 表单保存与数据库回读、启用背景后的整屏像素/草稿留存、关闭重开读取已保存值。使用本地账号 7 的短期容器签名授权，`superAdminInteractiveLoginTested=false`，不代表超级管理员交互登录或生产写入通过。
- 测试前后分别保存 `local-before.json`、`local-after.json`，独立回读核对除 `updatedAt` 外全部配置字段完全一致、活动背景仍为零。两份设备报告均为 `completed=true`、`settingsRestored=true`；原来源登录态与语言恢复，短期授权传递文件已删除。背景 1 `native_site_771816ed.png`、背景 2 `native_site_b7d48e54.png` 保留且未启用，便于本地页面核对，不删除测试记录。
- 本轮日志为 `tmp-appearance-keyboard-android15-20261026.txt`、`tmp-appearance-resume-android11-20261026.txt`、`tmp-appearance-real-android11-20261026.txt`、`tmp-appearance-real-android15-20261026.txt`；截图、报告、原始失败和前后配置在 `tmp-appearance-resume-results-20261026/`，均不提交 Git。当前本地 API APK 的 SHA-256 为 `17E22BDB06A57EC76CDF32F17821A6B595C89585D9F08BC6A7861253138F933E`，匹配测试包为 `4FD6A96ECC6F4B2CD8BB5E20C80FAE3B1BDF1186C2695D6CC7A55445645EE456`；没有覆盖公开 APK 或既有 `output/android` 导出副本。
- 本项目 API/MySQL/Redis 已恢复运行，未重置 Docker、删除卷或操作其它项目容器；本任务两台模拟器在验收后正常关闭。未推送、生产部署、清理历史证据或修改 sing-box。完整移植目标继续保持未完成，下一步补齐其余管理员真实写入、HTTPS 新设备验证、Google/Passkey 成功、FCM、视频通话及外部服务。

手动复核入口为 Android“我的 → 管理后台 → 站点设置”：保存站点名称后应留在本页；另输入未保存名称，再启用背景，背景应立即变化而输入保留；关闭重开应显示实际已保存名称。请在本地测试来源复核，不把测试包连接的 `127.0.0.1:3001` 当作生产。

## 站点恢复默认与配置名称回归（2026-10-26）

- 对照 PC 调用链发现 Android 恢复默认只调用 `/site-settings/reset`，漏掉 `/backgrounds/active/clear`。旧实现的新增设备用例实际失败，记录显示只收到重置请求；修复后先取消活动背景，再恢复设置，保留已上传资源、背景文件、分类和标签。
- 两次接口写入不是一个事务：清除背景失败时不继续重置；清除成功但重置失败时如实保留已取消的活动标记和未保存设置草稿。只允许用户明确重试，不自动重复写入；重试先清除旧反馈，成功提示不再被旧错误覆盖。
- 默认主题和文章可见范围改为显示中英文名称，未知值原样展示，保存仍使用稳定接口代码。设备用例从中文菜单选择后切换英文，实际核对提交值仍为 `night-purple`、`private`。管理表单及站点设置测试接入既有回环代理规则，服务显式绑定 IPv4，不修改产品网络或系统代理。
- 最终主包、测试包和 JVM 构建成功，耗时 `1m 52s`；XML 复核 `301/301`、55 套、0 失败/错误/跳过。管理表单与站点设置联合设备回归在 Android 15、11 各 `35/35`，分别 `186.694/190.592` 秒，逐项成功状态数与最终 `OK (35 tests)` 一致，均无失败或跳过。新增五项覆盖取消、完整恢复、第二阶段失败重试、第一阶段失败阻断以及双语显示/提交。
- 这是设备内 `127.0.0.1:39871` 隔离 HTTP 交互验证，不是真实 API/MySQL 写入验收。本次只读检查本地 `3001/health/ready` 无法连接，没有启动或修改其它项目的 Docker 环境。静态审计记录为 70 个 PC 路由、24 个后台入口及 `27/27` API 模块通过，不代替行为验证。
- 原始失败在 `tmp-settings-reset-original-android15-20261026.txt`；最终构建及设备日志为 `tmp-settings-final-build-20261026.txt`、`tmp-settings-final-android15-20261026.txt`、`tmp-settings-final-android11-20261026.txt`。最终两端截图导出至 `tmp-settings-final-evidence-20261026-094827/`，已抽查英文主题名称和恢复成功反馈；中间轮次与历史证据均保留且不提交 Git。
- 本节时点的全局外观同步缺口随后已补齐，最新实现和真实联调见上方“站点设置宿主外观与真实联调”。本节原轮次仅提交、推送相关源码、测试和文档，不部署、不发布或覆盖公开 APK、不删除业务数据；完整原生移植目标仍未完成。

## 隔离设备回归与本机代理边界（2026-10-26）

- 用户管理隔离测试此前在列表加载阶段超时。直接运行设备测试保留的诊断显示 HTTP 502，设备内服务没有收到请求；本轮确认是回环夹具请求被设备代理拦截，不能据此认定用户管理业务或密码操作回归失败。
- 用户管理与公告隔离测试增加进程级网络规则：仅标准回环主机绕过代理，其它地址仍委派原选择器，测试成功、失败或跳过后均恢复原策略；两套服务显式绑定 `127.0.0.1:39871`。不修改 Android 系统代理或产品网络逻辑。列表失败诊断只保留请求方法/路径、可见文案和截图，不保存认证头或请求正文。
- Android 15、11 的用户管理、公告和 Compose 线程联合回归各 `31/31`，分别 `134.452/116.343` 秒；逐项成功状态与最终 `OK (31 tests)` 一致，均无失败或跳过。新增代理精确主机边界、异常退出恢复专项在两台设备各 `2/2`，分别 `0.147/0.027` 秒，无失败或跳过。
- 测试包重新构建成功；路由映射 `70/70`、后台入口 `24/24`、API 模块 `27/27` 静态审计通过。联合日志保存在 `tmp-admin-joint-android15-20261026.txt`、`tmp-admin-joint-android11-20261026.txt`，网络规则日志保存在 `tmp-loopback-network-android15-20261026.txt`、`tmp-loopback-network-android11-20261026.txt`，均不提交 Git。
- 本次仅推送测试源码和验收文档，不部署生产、不发布 APK、不删除历史证据或业务数据。隔离夹具通过不代替真实 API/MySQL 联调，也不代表此前 Compose 崩溃根因或完整原生移植已关闭；Google/Passkey 成功登录、FCM、其余通话与外部服务验收仍按矩阵继续。

## Passkey 取消返回回归（2026-10-21）

- 修复 Android Credential Manager 系统面板关闭后，同一次返回可能继续传给宿主并关闭登录页的问题。通行密钥登录与 Google 关联验证共享短暂返回保护；版本号使快速重试时旧延迟释放不能解除新请求的保护。
- 状态转换抽为 `NativeCredentialReturnState` 并增加两项 JVM 回归，覆盖凭据面板打开/结束时拦截宿主返回，以及旧请求延迟释放不得清除新请求状态。`:prototype:testDebugUnitTest :prototype:assembleDebug` 成功，JVM `301/301`、0 失败/错误；路由 `70/70`、后台入口 `24/24`、PC API 模块 `27/27` 静态审计通过。
- Android 15 `emulator-5558` 覆盖安装 Debug APK 后真实打开 Credential Manager，按系统返回键和关闭按钮均回到登录页并显示验证失败提示，没有退出到首页。这里验证的是取消/关闭路径，不是 Passkey 注册或成功登录。
- 生产 `assetlinks.json` 实时声明旧 TWA 与原生包，API 健康检查为 `ok`；Android 15 正式包域名状态为 `verified`。使用真实浏览器链接的 `DEFAULT+BROWSABLE` 类别从冷启动发起公开文章 URL 后，前台 Activity 为 `xyz.hlovet.portal.native/.MainActivity`，页面层级读取到文章标题、作者和正文 WebView，主域名 App Links 实际打开通过。此前省略 Intent 类别的 ResolverActivity 查询不作为结论。本轮未修改模拟器默认链接偏好、重部署服务器或上传 APK。
- 本轮代码已推送：`edfe428` 修复返回行为，`06a0062` 抽取状态并加入回归测试。完整 PC/Android 移植仍未完成；真实 Passkey 成功注册/登录和矩阵中其它账号/外部服务验收继续保持未完成。

## 主域名 App Links 实际打开（2026-10-21）

- 正式包 `xyz.hlovet.portal.native` 与旧 TWA 均安装在 Android 15 专用模拟器；生产主域名 `5200918.xyz` 的 Digital Asset Links、包签名和系统 `verified` 状态均已核对。
- 选择原生包作为专用模拟器临时的用户域名处理者后，按真实浏览器类别启动 `https://5200918.xyz/articles/gfjsfdhsdf-04e5f6fd`，系统返回 `Activity: xyz.hlovet.portal.native/xyz.hlovet.portal.prototype.MainActivity`，冷启动耗时约 1 秒；页面 XML 显示文章标题和正文区域。随后恢复了模拟器原有用户选择，未改变设备持久偏好。
- 这关闭的是主域名链接分流和实际文章页面打开缺口；尚无 DNS 的 `www.5200918.xyz`、真实 Passkey 成功注册/登录以及 Google OAuth 成功回调仍未验收。

## Android 11 App Links 再验证（2026-10-21）

- 在 Android 11 专用模拟器 `emulator-5556` 上重新覆盖安装同一正式签名 APK，临时借用本机已有回环代理触发 GMS 域名校验，测试结束后精确恢复原代理配置。
- GMS 日志为 `Verification 0 complete. Success:true. Failed hosts:.`；`dumpsys package domain-preferred-apps` 显示 `5200918.xyz` 状态为 `always`，使用 `DEFAULT+BROWSABLE` 规则解析公开文章链接时进入 `xyz.hlovet.portal.native/xyz.hlovet.portal.prototype.MainActivity`。
- 本次没有手动授予默认链接状态、清除应用数据或修改生产配置。此前 Android 11 的超时失败记录继续保留，结论以本次成功复验为准；`www.5200918.xyz` 仍未配置 DNS，因此不纳入本次结论。
- 原始证据保存在 `tmp-native-legacy-links-results-20261020/android11-retest-20261021.txt`，不提交 Git。

## 规范域名与旧版 Android 关联（2026-10-20）

- 实际发现并复现旧系统缺口：先前 APK 自动声明主域名及尚无 DNS 的 `www`。Android 11 的 GMS 明确记录主域名关联为真、www 为假，最终整包 `Success:false`，普通文章链接不能默认解析到原生应用；Android 15 单个主域名通过不能证明旧系统兼容。
- 现在清单、登录凭据 `asset_statements` 与运行时站内/认证回调白名单只使用 `previewPortalBaseUrl` 的实际主机，不再自动添加或去掉 www。保持现有自定义协议、认证/退订和全部站内路径，不改服务端域名、公开证书声明或 Google 配置；未部署别名不再进入回调信任范围。若站点规范域名本身带 www，构建时应直接配置该实际来源。
- Debug 完整重跑构建成功，43 项任务实际执行、5 分 4 秒；JVM `299/299`、54 套、0 失败/错误/跳过。70 路由、24 后台入口、27/27 API 模块静态审计和证书解析 Node 四项也通过，不以静态检查替代业务验收。
- 最新正式签名包为 `output/android/native-release/20261020-165020/hlovet-native-release.apk`，SHA-256 为 `64D063501BA5931208B24447D8F72F6410E39D2BB9196A97379B82D0BAA4B185`；包名及长期证书不变，实际 APK 清单只包含一个 HTTPS 站点主机。签名 Release 构建和验签通过，6 分 2 秒；此前日志转存路径错误导致控制进程退出的记录保留，仅结束本轮已核实的孤立 Gradle 子进程后重跑，未将中断算作构建成功。
- Android 11 覆盖安装后系统验证为 `Success:true`，域名状态 `always`，实际启动默认过滤规则解析到原生 `MainActivity`；Android 15 使用同一 APK 复验，系统主域名为 `verified`，默认解析同样通过，设备实际 APK 哈希与导出包一致。没有使用 `set-app-link`/`set-app-links` 手动授予默认状态，没有卸载或清空任何应用数据，电脑及服务器网络配置未改。只在本任务模拟器临时使用已有回环代理，均精确恢复，两个专用实例正常关闭，未操作其它项目设备。
- Android 11 的 `pm get-app-link` 原始值仍为 `undefined`，因此不将它当作域名验证结论；最终同时读取 GMS 成功日志、`dumpsys package domain-preferred-apps` 的实际域名状态和默认解析。基线失败、两版 APK 清单、包/证书对照、构建日志及最终结果保存在 `tmp-native-legacy-links-results-20261020/`，不提交 Git。
- 本轮无服务器配置变更或部署，也未上传 APK、覆盖公开下载入口或删除测试数据。本节关闭的是规范域名声明和旧系统验证缺口；实际页面点击跳转、真实 Passkey/Google 登录、FCM、双设备通话、外部供应商和其它剩余流程仍需继续验收，完整移植目标未完成。

## 正式关联部署与原生默认文字色（2026-10-20）

### 生产公开关联

- 用户授权追加独立原生包关联并部署 Web/API。已保留旧 TWA `xyz.hlovet.portal` 及原签名，追加 `xyz.hlovet.portal.native` 的长期证书；两包均包含 `handle_all_urls` 与 `get_login_creds` 关系，API 增加同证书派生的 Android WebAuthn Origin。未上传私钥、修改 sing-box 或删除业务数据。
- 实际部署发现旧 `public/.well-known/assetlinks.json` 会遮盖动态 Route Handler。首次公网验收失败后已自动恢复原配置和应用镜像；没有把配置写入成功当作关联成功。提交 `669a10f` 删除冲突静态文件，GitHub Actions `39390001888` 的 API/Web 镜像均构建成功。
- 第二轮先在无外部网络的独立 Web 容器检查真实 HTTP 响应，确认旧、新两包及两种关系，再切换生产。正式环境运行 `669a10f` 镜像，仅重建 Web/API；MySQL、Redis、Caddy、TURN 的容器 ID 与启动时间保持不变，卷配置未变。服务器源码目录仍保留历史 Git 基线，实际发布版本以镜像提交和本次证据为准。
- 切换前已备份 `.env`、Compose、原镜像和数据库并通过 gzip 校验。迁移前备份为 `/opt/lingxi-portal/backups/native-links-20261020-075320`，最终部署备份为 `/opt/lingxi-portal/backups/native-links-20261020-080231`；首次只增量创建原生推送令牌表，最终核对 84 个迁移、无待执行项，不运行种子数据或重建卷。
- 公网 P22 完整复跑 `10/10` 通过，显式核对新包名及长期指纹。首次检查 readiness 连接失败，其余含关联检查通过；随后 readiness 返回 200 且数据库/Redis 正常，完整复跑通过。原失败与最终结果均保留，不将一次瞬时网络失败抹去。
- 公开配置、镜像 ID、自动回退、隔离镜像验证和 P22 报告保存在本机 `tmp-native-production-association-20261020/`，不含 Android 私钥或账号令牌，不提交 Git。主域名关联部署不代表尚无 DNS 的 `www` 可用，也不等于真实 Passkey/Google 登录、FCM 或通话验收通过。

### 默认原生内容色

- `HlovetTheme` 现在提供账号默认 `LocalContentColor`；共享 `GlassCard` 显式提供账号前景色。裸布局、卡片文字和未指定 tint 的图标随账号深浅色变化；辅助、强调、错误等显式颜色保持原有语义，不修改卡片形状、透明度或布局。
- 新增真实组件设备专项，读取最终 `TextLayoutResult` 与图标绘制像素。修复前 Android 11 三项中两项明确失败：根内容为黑色、卡片继承外层黄色；统一弹窗原有显式颜色通过。修复后组件三项通过，包含已挂载组件的暗转浅重组和显式颜色不被覆盖。
- Android 11 的组件三项加真实 MainActivity/API 一项合计 `4/4`、0 失败/跳过，`78.291` 秒。真实场景包含 12 个业务检查点，不是 12 项测试；用户 158 `native_appearance_48ba33c3`、私有文章 123 保留，原读者 64 会话恢复，夹具退出，主包和测试包覆盖安装恢复后哈希均与原备份一致。
- 本轮测试先后暴露两处测试驱动问题：可点击作者行的合并语义误取头像强调色；Activity 重建后错误假设仍停留在编辑子页。现分别读取独立文字节点、经真实深链重新进入资料页，不改产品颜色语义或用直接回调替代页面操作。较早用户 156/157、文章 121/122 及失败日志保留。
- JVM 实际重跑 `299/299`、54 套，0 失败/错误/跳过；后续只调整设备测试驱动。Android 11 本轮 8 张完整页面截图与组件截图、计算 CSS 和原包恢复结果在 `tmp-native-content-colors-results-20261020/verified11`。本地 APK/匹配测试包另存 `output/android/local-api-testing/20261020-content-colors`，不覆盖既有预览或下载入口。
- Android 15 启动时未找到原生包或原会话，已停止原先依赖读者 63 的场景，未清空设备。通过真实 `NativeLocalMainSessionTest` 正常注册/密码登录保留读者 159 `native_restore_d41dd43c0d0e`，`1/1`、6 检查点、17.144 秒通过；不复制其它设备令牌。首轮完整外观断言虽为 `4/4`，实际截图却出现 System UI 无响应遮罩，不记为视觉验收通过；用户 160、文章 124 与被遮挡截图保留。
- 在截图前后增加系统遮罩及前台包检查，专用 Android 15 实例内存从 1536 MB 调整为 3072 MB，构建完成后串行复跑：最终 `4/4`、0 失败/跳过，`80.352` 秒；真实 MainActivity 场景完成 12 检查点。用户 161 `native_appearance_09bc0a45`、私有文章 125 保留，读者 159 会话恢复、夹具退出，主包/测试包恢复后的哈希均与本实例原备份一致。
- Android 15 最终 8 张完整页面截图已逐一查看，无系统遮罩，暗/浅色原生文字、编辑器、预览和阅读正文均正常；证据位于 `tmp-native-content-colors-results-20261020/verified15-screen`。这关闭的是本轮默认内容色缺口，不代表系统 ANR 根因已修复或全部页面视觉验收完成；后面的早期“默认黑字未关闭”记录由本节结果取代。

### 正式包安装与系统验证

- 最新生产 API 来源的正式签名包包含本轮默认内容色修复：`output/android/native-release/20261020-160930/hlovet-native-release.apk`，SHA-256 为 `B8B34350EE427C08C661F7A02ACAA9C9428631E08541E6FEBFD9DAEA17093A42`。实际包名及长期证书验签通过；已安装至本任务 Android 15，与旧 TWA、Debug 预览包三款并存，没有卸载或清空任一包的数据。未上传 APK，也未覆盖线上下载入口。
- 首轮系统关联验证返回 `legacy_failure`，打开普通链接进入 Chrome，保留该失败和截图。Google 官方 Digital Asset Links API 随后核对 `handle_all_urls`、`get_login_creds` 均为 `linked: true`；模拟器 GMS 日志显示连接超时。仅对本任务模拟器临时使用电脑已有回环代理重试后，主域名由系统真实验证为 `verified`，未使用 `set-app-links` 或手动授予默认处理权；测试结束精确恢复原代理设置。
- 默认解析专项使用与 Android 启动一致的 `MATCH_DEFAULT_ONLY`，真实公开文章链接解析至 `xyz.hlovet.portal.native/xyz.hlovet.portal.prototype.MainActivity`。第一次诊断的无默认过滤查询返回 ResolverActivity，不能据此判断实际默认处理者；旧证据保留。最终结果位于 `tmp-native-production-association-20261020/release-network-final`，Google 官方结果在同父目录。系统验证/默认解析已通过，验证成功后没有再执行实际点击打开流程，不将解析通过写成完整页面跳转通过。
- `www.5200918.xyz` 仍无 DNS，系统失败如实保留；本轮只验证 Android 15 的主域名。正式包真实 Passkey/Google 登录、FCM、双设备通话、外部 AI/媒体/OSS 与其余覆盖矩阵项仍需独立验收，完整移植目标保持进行中。本任务 Android 15 已正常关闭，未操作其它项目的模拟器。

## 长期证书与真实账号正文外观（2026-10-20）

### 独立原生版长期证书

- 用户选择新建专用长期证书。已在本机生成 `xyz.hlovet.portal.native` 专用 RSA-4096 / SHA256withRSA 签名身份，有效期至 2056-10-12；与旧 TWA `xyz.hlovet.portal` 的实际 APK 证书不同，未改动旧包。
- 私钥、DPAPI 加密口令和本机构建入口位于 `D:\files\hlovet-android-signing`，便携恢复副本位于 `D:\files\hlovet-android-signing-backup\native-20261020`。两个目录均关闭继承，仅当前 Windows 用户和系统可访问；已核对备份哈希、口令可读取私钥以及公开证书一致。私钥、口令、本机配置不进入 Git 或聊天输出。
- 公开 SHA-256 指纹为 `45:74:83:FE:04:2E:97:8B:99:88:10:0E:05:2D:65:71:DB:93:CD:A2:D1:C6:F9:3A:98:BD:FC:31:1D:46:CC:EC`。生成材料不等于已发布：生产 App Links、Android WebAuthn Origin、Google/Firebase 和对外下载入口均未自动更新。
- 已通过本机入口完成生产来源 Release 构建及实际 APK 验签，包名与长期指纹均一致；独立导出至 `output/android/native-release/20261020-151144/hlovet-native-release.apk`，SHA-256 为 `FAEF79E0159A4E5520B630AF78B39E28BBBB5C88E1B2E8301A8E5BB78B97E1BC`，日志和公开关联配置在同目录。证书解析 Node 专项 `4/4` 通过。该 APK 未安装、上传或用于生产部署，不覆盖既有预览导出包；尚不能将构建/验签通过视为真实 App Links/Passkey 登录通过。
- 备份仍在同一块硬盘，不能抵御磁盘损坏；需要另存受控离线加密介质。DPAPI 口令绑定当前 Windows 身份，迁移或重装时必须保留便携恢复材料，不能只复制 DPAPI 文件。

### 真实 MainActivity 正文与账号外观

- 新增真实本地 API 专项 `NativeLocalArticleAppearanceTest`：只接受 `127.0.0.1:3001/3000` 和已保留读者 63/64，不改注册、邮件或安全策略；独立注册夹具、发布私有文章，经过真实密码表单登录、实际个人资料表单保存，再重建 Activity，核对编辑器、独立预览弹窗及阅读页。
- 回归先复现真实解析缺陷：`custom` 色板虽然颜色正确，主题标识却变为 `cloud-blue`。修复为同时保留自定义身份，避免重新登录或再次保存后回退默认方案。修复前单测的明确失败和修复后结果均保留。
- 主包/测试包构建成功；JVM 实际重跑 `299/299`、54 套，0 失败/错误/跳过。Android 11 最终专项 `1/1`、10 个业务检查点通过，用时 `42.516` 秒；检查点不是独立测试数量。尚未在 Android 15 重跑此新增完整专项。
- 暗色和浅色均核对实际 CSS 文字/链接颜色、`color-scheme`、12px 编辑任务复选框、正文横向边界、预览区域完整可见；六张稳定截图已人工查看。保存后核对真实 API 与加密会话，页面重建后颜色保留；文章内容没有被外观 CSS 污染。
- 最终夹具用户 155（`native_appearance_a0101d28`）、私有文章 120 保留，另一读者真实收到当前服务端契约的 403 和阅读权限错误。最终报告确认读者 64 会话恢复、夹具退出。早期用户 153/154 和文章 118/119 也保留，没有清理测试数据。
- 前三次设备失败依次为夹具昵称超长、测试误用 404 而非现有 403 契约、测试未滚动懒加载外观表单；修正测试准备/驱动后完整重跑，不修改后端规则，也不把部分完成记作全通过。证据、原始失败、报告、六张截图、实际 CSS 和 JVM 汇总位于 `tmp-android-main-appearance-results-20261020/`，不加入 Git。
- 测试后已覆盖安装恢复原主包/测试包，重新读取实际 APK 并核对哈希与测试前备份一致；保留原账号数据。只正常关闭本任务 `HlovetAndroid11`，未操作其它项目的两台模拟器。
- **当时发现的视觉缺口，已由本日最新章节关闭**：暗色自定义卡片下，部分原生标题、作者名称和摘要仍继承黑字；正文 WebView 颜色通过不代表整页所有原生文字通过。现已统一默认内容色并完成 Android 11/15 真实专项与截图核对。正式关联部署和并存安装也已有后续结果；Google/Passkey、FCM、双端通话和外部供应商仍需独立验收，全量移植目标保持进行中。

## 独立正式包与签名校验（2026-10-20，先前构建检查）

- 用户确认保留旧 TWA，并将正式原生版作为独立应用：默认 Release 为 `xyz.hlovet.portal.native`，旧 TWA 仍为 `xyz.hlovet.portal`。Debug 继续使用 `xyz.hlovet.portal.prototype`，不迁移或清除已保留的预览会话和离线数据；正式原生版首次安装需要自行登录。显式 `nativeApplicationId` 仍完整覆盖包名，不追加变体后缀。
- Release 签名只从四项本机 Gradle 属性或环境变量注入；全部缺失时产物未签名，部分缺失或文件不存在立即拒绝，不能静默使用 Debug 证书。没有提交 keystore、密码、本地配置或 APK。
- 新增只读 `apps/android/tools/inspect-apk-links.mjs`：先使用 SDK 对实际 APK 验签，再读取清单包名和当前签名证书。App Links 返回冒号分隔的 SHA-256 指纹；WebAuthn Origin 返回摘要原始字节的 Base64URL，两者不能混用。只输出供人工合并的公开配置，不覆盖既有包或线上 Origin。
- 最终 Debug/Release 构建成功，实际 APK 清单分别为 `.prototype`、`.native`。JVM 本轮实际重跑为 `299/299`，54 套，0 失败/错误/跳过；构建日志 `tmp-native-signing-final-20261020.txt`。独立 Node 专项 `4/4`、0 跳过通过；静态路由/后台入口 `70/24`、API 模块 `27/27` 再次通过，不代替真实业务验收。
- 使用一次性本地证书完成六个签名构建/检查点：未签名包拒绝输出配置、部分配置拒绝、不存在的证书文件拒绝、错误密码签名失败、正确配置打包成功、实际已签名 APK 的 `.native` 包名和 SHA-256 与独立 `keytool` 读取一致。失败是预期边界，未算作成功构建。证据在 `tmp-native-signing-results-20261020/results.json` 和对应日志，测试密码仅在进程环境生成并在结束时恢复；该证书不用于生产、不加入可信列表。
- 验证后不带签名环境重新执行 `assembleRelease` 成功，默认输出目录仅保留 `prototype-release-unsigned.apk`，避免把一次性签名包误用于发布。恢复日志为 `tmp-native-signing-restore-unsigned-20261020.txt`；测试包仅在本地证据目录保留。本次只提交/推送六个源码、测试和文档文件，不提交临时证据、私钥或构建产物。
- `.env.example` 已切换为正式原生版示例。生产 Compose 的历史预览回退值没有改动，正式发布必须显式配置真实包和证书，并将旧 TWA 与新包同时合并进 `ANDROID_APP_LINKS_JSON`。已有生产只读结果仍以前一节日期为准，没有因本轮构建自动更新。
- 本轮没有安装或替换模拟器应用、更新对外下载、修改生产配置、部署或删除测试数据。正式长期证书、两包并存安装、App Links/Passkey/Google 成功回调、FCM、双设备通话和外部 AI/媒体/OSS 仍需独立验收，完整原生移植目标保持进行中。

## 生产只读复核与本机环境边界（2026-10-19）

- 通过 SSH 对生产服务器完成只读检查：`hlovet-web`、`hlovet-api`、`hlovet-caddy`、`hlovet-mysql`、`hlovet-redis` 和 `hlovet-turn` 均在运行；公网 `/api/health/ready` 返回 `200`，主域名 HTTPS 证书有效，API 的 `PASSKEY_ORIGIN=https://5200918.xyz`、`PASSKEY_RP_ID=5200918.xyz` 与 `WEB_ORIGIN` 一致。没有修改生产配置、容器、数据库、对象存储或业务数据。
- 线上 `https://5200918.xyz/.well-known/assetlinks.json` 仍只声明旧 TWA 包 `xyz.hlovet.portal` 及其签名指纹；当前原生调试包为 `xyz.hlovet.portal.prototype`，因此不能把这次只读检查记作原生 App Links 或系统 Passkey 关联通过。`www.5200918.xyz` 当前没有 DNS 解析，备用域名的 TLS/App Links 仍待域名与证书配置。
- 本机尝试启动既有 Docker Desktop 以恢复 `127.0.0.1:3001` 真实 API，Docker Desktop 仍因残留 `dockerInference` socket 初始化失败而退出。已保留既有 Docker 运行目录和备份目录，没有删除 socket、执行恢复出厂、重置 WSL、重建卷或清理数据库；因此本轮没有新增本地真实数据库验收。
- Android 全量设备回归的最终统计仍以 XML 为准：本轮三台设备均完成测试，但依赖本地 API 的 5 个场景各自失败，其余大量本地服务场景主动跳过；这不能替代真实 Google/Passkey、FCM、双设备 WebRTC、外部 AI/媒体、OSS/R2 和正式签名包验收。当前完整原生移植目标保持进行中。

## 最新验收补充（2026-10-19）

### App Links 多包关联配置能力

- `/.well-known/assetlinks.json` 现在支持 `ANDROID_APP_LINKS_JSON`，可在 TWA 到正式原生包迁移期间同时声明多个包名和签名指纹；原有 `ANDROID_APP_PACKAGE_NAME` 与 `ANDROID_APP_SHA256_CERT_FINGERPRINT` 继续作为兼容配置，并对包名、64 位指纹做校验和去重。
- 已用运行时环境分别验证旧单包输出、多包合并、重复项去重、无效项过滤和错误 JSON 回退；Web TypeScript、ESLint、Next 生产构建及 `git diff --check` 均通过。该改动只提供配置能力，没有修改线上环境、正式包名、证书、DNS 或 assetlinks 实际部署结果。
- P22 发布契约现在也读取并校验 assetlinks；本地合法双关系声明和期望包/指纹边界通过，当前生产只读检查按真实返回结果失败，因为旧 TWA 声明缺少 `delegate_permission/common.get_login_creds`。这确认了正式 Passkey/App Links 仍不能提前宣称通过。
- 正式闭环仍需要确定正式原生包名/签名，把旧 TWA 和新包的真实指纹配置到生产，再在主域名和实际使用的备用域名上完成系统 App Links 与 Passkey 成功回调验收。

### 公告时间选择与自然定时验收（本次推送）

- 实际截图及系统控件树复现公告只读时间字段只获得焦点而不打开选择器：外层 `clickable` 不能可靠收到字段已消费的点击。改为监听字段自身 `MutableInteractionSource` 的释放事件，回调使用最新草稿状态；无障碍点击复用相同行为，清除图标保持独立。
- 主包/测试包构建成功，实际 JVM `295/295`、0 失败/错误/跳过。最终普通生命周期在 Android 15、11 各 `1/1`、9 个检查点通过，分别 `44.986/36.801` 秒；新增自然定时专项各 `1/1`、7 个检查点通过，分别 `276.336/252.537` 秒。四项均无失败/跳过，不把业务检查点数量称为独立测试数量。
- 自然定时专项从真实系统日期/时间窗口完成取消、选时、清除和再次选择；确认清除不会同时打开选择器，保存值与设备时区转换后的 UTC 完全一致。定时之前深链拒绝访问且没有投递；只轮询只读管理接口，等待既有服务端任务自然发布/到期，没有修改系统时间、数据库时间或手动触发业务任务，也不自动重试写操作。
- 发布后仅指定角色收件、详情可读且列表同步已读；到期后点击未刷新的旧行显示独立不可访问提示并移除旧入口，管理端保留下线记录。普通生命周期新增归档后真实深链的不可访问弹窗验收；不再将真实后端下的这一失败反馈列为完全未测。
- 最终只读数据库核对：公告 10/12 为 `expired`、11/13 为 `archived`；各仅账号 136 的一条通知、一次投递和一次确认阅读。管理员 147–152 均已撤销身份；四份最终报告均确认恢复原读者 63/64 及撤销夹具管理员权限。账号、角色、公告和通知均保留。
- 首次选择器无法打开的失败、公告 9 的自然发布/到期后最终选择器断言失败均保留；后者修正为匹配卡片内可见后代后完整重跑。截图改为每轮唯一前缀，只导出本轮存在的图片，早期误取的残留 `recipient-read` 图片不作验收证据。最终日志、报告、截图、JVM 汇总及只读核对位于 `tmp-android-announcements-real-results-20261019/natural`，均不加入 Git。
- 本次仅提交/推送公告源码、测试和本验收文档，不部署、不更新公开 APK或删除测试数据；设备使用本地 API 预览包。日期交互仅覆盖当天默认日期，跨日/多时区、浏览器实际推送/FCM、外部认证及其它模块仍需独立验收；完整原生移植未完成。

### 公告阅读同步与真实验收

- 已核对 Compose 1.8.3 源码：`performScrollTo()` 仅滚动最近祖先，原测试只滚动横向选项行，没有将整行滚入外层纵向表单。测试现先定位整行再定位选项，保持长正文、真实键盘和单次物理点击，不改业务回调或调换操作顺序规避问题。
- 修正滚动后，真实流程进一步复现“服务端已读、原生列表仍未读”：公告 2 的数据库阅读/通知时间已写入而列表未更新。详情成功后现在同步当前列表的摘要和阅读状态，迟到列表只合并仍可见的行及已确认计数，不增加额外详情请求；刷新/分页采用最新请求，账号或令牌切换取消旧页面及请求。
- 主包、测试包构建成功，JVM 本轮实际执行并复核为 `295/295`、0 失败/错误/跳过。最终真实 MainActivity/API/MySQL 验收在 Android 15、11 各 `1/1`、0 跳过通过，每台 8 个业务检查点，分别 `40.050/31.766` 秒；覆盖读者管理权限拒绝、独立普通管理员密码登录、长草稿和同 ID 更新、取消/定向发布、角色拒绝、已发布编辑拒绝、打开即已读和归档后不可访问。
- 最终保留公告 7/8 均为归档、每条只投递给专用收件账号 136、浏览及确认各一次；管理员 145/146 已撤销身份，原读者 63/64 已恢复。只读数据库核对也确认 137–146 均不再是管理员。失败公告 2 和较早通过轮次 3–6 保留，不删除测试记录；超级管理员短期授权不计作其交互登录验收。
- 增加关闭详情后等待弹窗语义消失，截图再等待实际合成像素连续稳定 250 ms；两端最终阅读截图已检查，弹窗确实关闭、目标行没有未读标记。较早只有页面/无障碍空闲的截图仍处于系统窗口关闭动画，已保留，不能用它们证明最终布局。前三轮滚动失败和第四轮已读失败同样保留，不能以最终通过抹去失败记录。
- 新增三项隔离设备专项：迟到初始列表不能恢复未读/旧计数、刷新失败保留已读行及错误反馈、账号切换丢弃旧私有详情。此前 Android 15、11 各 `3/3`、0 跳过通过，分别 `12.546/7.878` 秒。这是精确 `39871` 设备内服务的响应时序验证，不计作新增真实数据库验收。
- 详情失败原先只写入未打开的详情弹窗内部，现改成独立共享弹窗。HTTP 404/410 使用不泄漏内容存在性的不可访问提示，403 提示无权限，401 提示重新登录但不清空会话，其余临时故障可手动重试；无权限/已下线只刷新可见列表，不自动重试详情。
- 本次推送前重新构建主包/测试包并实际执行 JVM `295/295`，0 失败/错误/跳过。受控设备专项扩为七项：新增 404 深链提示且不误标其他行、英文 403、401 和 503 主动重试；保留已读回退、刷新失败和账号切换回归。Android 15、11 各 `7/7`、0 跳过，分别 `33.992/23.968` 秒；逐项完成状态数与最终 `OK (7 tests)` 均已核对。路由/API 映射审计通过，但不能替代真实业务验收。真实定时发布/到期自然触发、浏览器实际推送、真实后端下的详情失败反馈和其余后台模块仍需继续验收。
- 按用户要求仅提交/推送公告源码、测试及验收文档，不部署、不覆盖对外 APK、不清理账号/数据库/配置。设备已恢复先前本地 API 预览包及测试包。证据、冻结包、失败记录及非敏感只读核对保留在 `tmp-android-announcements-real-results-20261019`，最终真实结果在 `seventh`、此前隔离结果在 `read-race`、本次推送前结果在 `push-check`，均不加入 Git；正式来源预览包未更新，完整原生移植目标仍未完成。

### 此前公告真实联调未完成

- 新增真实 MainActivity/API 公告专项，覆盖计划包括管理员实际密码登录、长草稿更新、指定角色发布、阅读确认、归档和服务端权限。执行前要求精确本地 `3001/3000` 来源、原读者 63/64、已有安全策略及本地一次性夹具；不内置授权或绕过二次验证，不广播给既有账号。
- 共享稳定点击方法扩展为接受 `ComposeTestRule`，兼容空规则承载的 MainActivity；不改变触摸逻辑，不直接调用业务回调，不自动重试写请求。生产业务源码未改动。
- 主包及测试包已有构建日志均成功，JVM XML 本次复核为 `295/295`、0 失败/错误/跳过；推送前未重新执行设备测试。Android 15 的三轮真实专项均失败，只有普通读者管理页/API 权限拒绝和独立普通管理员原生密码登录两个检查点通过，不能将部分检查点计为整项通过。
- 最新一轮在长正文编辑后选择“指定角色”时失败，目标不在可见区域：`Tests run: 1, Failures: 1`，`19.807` 秒。弹窗尺寸/点击坐标等待尚未解决问题，下一步需核实纵向表单内横向选项行的嵌套滚动定位。没有保存或发布公告；更新、收件范围、已读同步、归档等后续真实步骤均未执行，Android 11 也尚未运行本专项。
- 收件账号 136、辅助角色及管理员测试账号 137–139 保留，各轮结束均恢复原读者并撤销辅助管理员身份；最新报告确认 `readerSessionRestored`、`fixtureAdministratorRevoked` 均为 `true`。超级管理员仅使用本地短期夹具授权，不计作其交互登录验收。
- 本次按用户要求推送测试源码和上述进度，不发布 APK、不部署生产、不清理账号或数据。失败日志、报告、截图、冻结包和本地授权保留在 `tmp-android-announcements-real-results-20261019`，均不加入 Git；当前剩余验收项仍有效，完整移植目标未完成。

### 正文外观同步与推送范围

- 富文本编辑、文章阅读和写作/版本预览现在共用账号外观令牌，覆盖正文、工具栏、光标、链接、任务框、表格及资源块；代码卡片保留独立高对比度配色。首次加载即应用当前配色，后续只更新根样式，不重载文档、不修改正文，也不重置选区、撤销/重做或阅读位置。写作预览不再因普通重组反复加载 HTML。
- 兼容 Android 11 的 WebView 83：任务框使用明确的 12px 主题样式，不依赖旧内核不支持的 `accent-color`；模糊保留在原生玻璃宿主，WebView 不再重复建立 backdrop 合成层。截图等待视觉提交后获取，并校验真实合成背景像素；正文净化和媒体权限策略未放宽。
- 主包/测试包构建成功，JVM XML 复核 `295/295`、0 失败/错误/跳过。外观设备专项 Android 11、15 各 `5/5`、0 跳过通过，分别 `15.097/21.213` 秒；原有编辑历史、任务交互、正文快照和阅读布局回归各 `36/36`、0 失败/跳过通过，分别 `105.680/107.518` 秒，均核对完成状态数与最终 `OK`。
- 两端浅色、暗色和自定义配色截图已抽查，正文非空且颜色生效；设备专项使用 ComponentActivity 中的真实正文组件，不代表完整 MainActivity 状态栏、页面布局或真实账号流程验收。首轮 JVM 的透明度预期失败、第二轮 Android 15 的不受支持行内样式断言，以及 Android 11 的 CSS 序列化等待和空白像素失败记录均保留，不能据最新结果宣布所有内存紧张场景已解决。
- 本地 `3001/health/ready` 已重新返回 HTTP 200，MySQL 和 Redis 均正常；此前 API 不可用是历史状态，不再作为当前阻塞。本次没有修复/重置 Docker、轮换密钥或新增真实账号/配置写操作验收，后续可继续真实业务联调。静态审计再次通过：70 个路由、24 个后台入口、27/27 API 模块，静态映射不替代行为验收。
- 本次按用户要求推送上述源码、测试和文档，不发布 APK、不部署生产、不清理账号或测试数据；对外预览包未覆盖。构建、首轮失败、最新两端日志、截图及冻结安装包保留在 `tmp-android-article-appearance-results-20261019`，不加入 Git。完整原生移植目标仍未完成。

### 站点数值草稿与 Android 15 复核

- 修复五项站点数值在输入途中被钳位或回填旧值的问题：卡片透明度、模糊、色调透明度、APK 保留数量、文章图片上限现在保存原始文本，保存时统一按后端整数范围校验。分类/标签排序也允许中途清空，不再把空输入当作旧排序保存。网络失败保留输入，成功后才采用服务器规范化结果；例如 `038` 失败后仍显示 `038`，用户明确重试成功后显示 `38`。
- 主包和测试包构建成功，JVM XML 复核 `292/292`、0 失败/错误/跳过。新增两项设备场景后，Android 15、11 均为 `12/12`、0 失败/跳过，分别 `59.232/63.324` 秒；完成状态数和最终 `OK (12 tests)` 一并核对。覆盖清空/越界零写入、合法边界、一次保存失败、保留原始草稿、明确重试仅产生两次请求及最终回显。
- 继续诊断上一轮 Android 15 启动 ANR：日志显示测试运行器/基础类校验缓慢，宿主机内存紧张。只停止了本任务已经空闲的 Gradle 守护进程；设备预编译命令返回成功，但实际 dexopt 状态仍为 `verify`，不能宣称性能修复。随后运行已进入测试，但首项等待失败、渲染仍秒级卡顿，主动结束该轮，末尾 `Process crashed` 来自这次主动停止。普通重启 `emulator-5554` 后，同一旧冻结包 `10/10` 通过、`58.252` 秒，之后新包十二项也通过；这补齐当前设备复核，不等于启动 ANR 根因或所有资源压力条件已闭环。
- 重新运行静态审计：70 个 PC 路由、24 个后台入口有真实分发映射，27 个 PC API 模块审计通过；这些是映射/源码证据，不能替代各流程端到端验收。调用链核对另发现富文本编辑器的内部正文与工具栏仍使用固定浅色 CSS，尚未同步账号外观，已列入下方剩余项。
- 本地 `3001/health/ready` 仍不可用，没有新增真实数据库或生产写操作。本次提交范围仅为源码、测试和说明；未覆盖对外 APK、未部署、未清理数据。原始失败、普通重启后旧包日志及截图保留在 `tmp-android-site-settings-results-20261019/startup-diagnosis`，新包、十二项日志和摘要在 `numeric-draft`，均不加入 Git。

### 站点设置候选与分类表单

- 站点设置补齐与 PC 一致的内置 Logo、PWA 图标候选，新用户默认角色改为读取服务端角色列表，不再要求手填角色代码。角色读取失败只禁用该候选，保留其它设置及刷新重试入口。
- 上传资源改为固定宽度选择菜单及独立文件行，长文件名截断，删除图标保持固定区域；菜单复用共享形状与背景令牌。资源路径已经带 `/api/` 时不再重复添加前缀，背景启用也采用同一规则。
- 分类、标签弹窗先校验名称、颜色和排序，保存失败保留草稿及弹窗内提示；请求期间禁止关闭和重复提交，成功响应必须有有效 ID 且种类匹配。弹窗正文限高并独立滚动。页面按账号、令牌及管理员权限隔离，旧身份响应与草稿不能落入新身份；无权限或上传期间禁用刷新和恢复默认。
- 首轮 Android 15 隔离测试为 `4/10`：五项遇到弹窗缺少滚动祖先，一项因弹出菜单与页面同名资源匹配重复而失败。已分别补齐表单滚动及限定弹出菜单定位，保留首轮失败证据，没有把初轮计作通过。
- 修正后的主包、测试包构建成功，JVM XML 复核 `290/290`、0 失败/错误/跳过。Android 11 新增十项隔离设备测试 `10/10`、0 跳过通过，耗时 `49.787` 秒；实际展开菜单及选择后截图已检查。Android 15 同一冻结包两次运行均在任何测试开始前发生应用启动 ANR，最终返回 `Process crashed`，本轮未完成该版本功能验收，原因仍待诊断，不能从 Android 11 通过推导两端通过。
- 本地 `3001/health/ready` 仍不可用，本轮不新增真实数据库或配置写操作验收。只推送源码、测试与说明，不发布 APK、不部署服务器、不删除账号或测试数据；对外预览包未覆盖。构建、首轮失败、最新两端日志、启动 ANR 日志和截图保留在 `tmp-android-site-settings-results-20261019/first`、`second`，不加入 Git。完整原生移植目标及下方剩余项仍未完成。

### 滚动调度与表单交互复核

- 本次仍只修改设备测试与验收文档，不修改生产业务源码或升级依赖。通过设备线程栈及 Compose 1.8.3 源码核对，标准调度器中尚未启动的滚动协程不会被内置空闲资源识别；新增空闲资源仅在自动时钟开启时推进当前时刻 `0 ms`，让任务进入帧等待，实际空闲状态继续由内置资源判断。手动暂停时钟时不推进任务或未来时间。
- 新增六轮 80 项列表首尾语义滚动，以及手动时钟的排队任务/一秒延迟检查。手动时钟专项使用语义点击排除触摸注入自身推进的一帧；业务表单继续使用真实触摸。新测试包构建成功，JVM 本轮实际重跑的 XML 复核为 `289/289`、0 失败/错误/跳过。
- 修正排队任务后，原顺序 48 项联合回归在 Android 15、11 各 `48/48` 通过；随后换序均为 `47/48`：前者分类提交等待失败，后者公告发布错误提示等待失败。Android 15 失败现场显示文字已输入但没有发出写请求，输入法/窗口位移是待验证的时序因素，不能据单次通过宣称所有根因闭环。
- 新增屏幕坐标连续稳定 `250 ms` 后的一次真实点击，最多等待五秒；不自动重试写请求、不改为直接调用业务回调，也不主动隐藏键盘。四轮分类表单覆盖空名称不提交、一次网络失败、用户明确重试和列表回读，合计仅八次写请求，均使用设备内隔离夹具。截图已导出检查，但未断言软键盘全程展开，因此不计入完整真实输入法验收。
- 最新包的七项定向复核在 Android 15、11 各 `7/7`、0 跳过通过，分别为 `51.358/47.064` 秒；其中包括上述四轮表单、此前分类/公告失败场景、归档编辑，以及三个调度专项。最新换序 49 项联合回归在 Android 15、11 各 `49/49`、0 失败/跳过通过，分别为 `172.717/180.076` 秒。结果同时核对了完成状态记录和 `OK (49 tests)`，不只依赖进程退出码；这是各一轮联合结果，不等同于所有顺序和真实输入法路径均已覆盖。
- 本地 `3001/health/ready` 当前无法连接，不新增真实数据库验收。只有公告、用户管理和管理表单三类业务设备测试迁移了调度规则，其余测试类及下方真实角色、HTTPS 安全挑战、外部服务、签名和关联验证仍需继续。本次仅推送源码、测试与文档，不发布 APK、不部署生产、不删除测试数据或本地证据。构建、原始失败、最新日志及截图保留在 `tmp-android-admin-regression-results-20261019/scroll-diagnosis`，不加入 Git 提交。

### 此前测试调度修正与推送边界

- 本次只修改测试规则、测试等待与验收说明，不修改生产业务源码。公告、用户管理和管理表单三类测试统一使用 `StandardTestDispatcher`，由 Compose 主线程测试时钟推进；显式声明的 `kotlinx-coroutines-test:1.10.2` 与此前实际解析版本一致，没有升级依赖。
- 新增十二轮真实 IO 挂起、页面恢复及 Dialog 销毁线程对照。默认测试规则在 Android 15、11 均明确复现恢复线程为 `DefaultDispatcher-worker-1` 而非 `main`；标准规则和条件等待修正后，两端专项各 `1/1`、0 跳过通过，分别为 7.313/6.236 秒。首轮标准规则因阻塞等待未推进时钟而失败的记录同样保留，不能只保留最终通过记录。
- 公告并发测试改为等待请求真正发出，并在发布成功提示后继续等待权威列表加载完成，再操作已发布行。主包和测试包构建成功，JVM 通过 `--rerun` 实际重跑，XML 复核为 `289/289`、0 失败/错误/跳过。
- 新规则的 46 项联合回归未完成：Android 15 完成 2 项后停在公告搜索分页测试，Android 11 完成 1 项后停在归档编辑测试；数分钟无进展后主动停止测试进程。日志末尾的 `Process crashed` 来自本次主动停止，不能表述为自主崩溃或全部通过；其余项目未执行，33 项重复联合回归也未执行。滚动/等待停滞及此前 `SlotWriter` 销毁异常仍待诊断，不能以线程专项通过宣称全部根因闭环。
- 其余设备测试类尚未迁移和复验；本地 Docker 故障仍阻断新增真实数据库验收。本次按用户要求仅推送源码、测试与文档，不发布 APK、不部署生产、不清理数据。证据位于 `tmp-android-admin-regression-results-20261019/threading-baseline`、`threading-standard`、`threading-final`，联合结果为 `threading-final/android15-combined46.txt` 和 `android11-combined46.txt`；完整移植目标及剩余清单继续保留。

### 此前同日记录

- 公告时间改为解析服务端时刻后按设备时区展示完整年月日，不再从字符串尾部截断年份；无效非空值保留原文。默认选中项的 `secondaryContainer` 统一使用共享外观色板，避免部分公告选项仍显示 Material 默认紫色。
- 本轮主包、匹配测试包构建成功，JVM `289/289`、0 失败/错误/跳过。原有 30 项公告与用户管理联合回归在禁用增量缓存、完整重编译后，两台各 `30/30` 通过，Android 15/11 分别为 96.536/97.127 秒；这不等于旧 Compose 崩溃的根因已经解决。
- 旧冻结包在两台联合回归中均复现用户管理弹窗等待失败及 Activity 销毁时的 `SlotWriter` 越界；同一用例单跑、不同前序组合的结果不一致。新增失败诊断只记录期望文案、异常和请求方法/路径，不保存认证头与请求正文。
- 扩展 32 项首轮两台均为 `30/32`：新增外观检查的整段文字匹配/可视定位不正确，已修正测试定位；原有公告并发专项在 Android 15 出现主线程生命周期异常、Android 11 出现刷新后的行查找失败。上述失败记录保留，不记为全量通过。新增用户管理六轮权限切换、密码草稿销毁和状态失败重试在两台均通过，核对每台仅 12 次状态请求、没有密码提交。
- 外观定向复核在修正文字匹配、真实滚动和像素背景采样后，两台各 `1/1`、0 跳过通过，Android 15/11 分别为 6.678/4.083 秒；实际截图已检查。像素基准取选项旁的面板背景，而非 Dialog 透明外缘；此前采样失败也保留在 `ui-rechecked`。最终日志与截图位于 `ui-pixel-final`，定向通过不覆盖 32 项整组失败，也不代表公告并发问题已修复。
- 本地 Docker 仍因可选推理运行时 socket 错误无法启动；本轮设备使用 `127.0.0.1:39871` 隔离服务，没有新增真实数据库或生产写操作验收，也没有重置 Docker 或删除卷。完整原生移植目标及下方外部服务、正式发布等剩余项继续保留。
- 构建、旧包复现、完整重编译和扩展回归证据保留在本地 `tmp-android-admin-regression-results-20261019`。本次推送仅包含源码、测试和验收说明，不加入 APK、临时证据、业务数据或凭据，不部署生产或清理测试数据。

## 此前验收摘要（2026-10-16）

- Android 15 系统文件输入专项 `4/4` 通过、0 跳过：普通文字 Ctrl+V、图片文件 Ctrl+V、系统长按菜单图片粘贴和跨应用文件拖放均完成真实系统交互。仅在测试期间通过模拟器设置关闭电脑剪贴板共享，结束后已恢复开启；不再使用会关闭来宾剪贴板服务的 `-feature -Clipboard` 参数。
- 原生端全部 12 个下拉菜单调用点已统一使用 `HlovetUi.menuShape` 和 `menuSurface`，背景复用弹窗令牌、最低不透明度 94%，避免独立弹层缺少页面模糊时文字难以辨认。Android 15、Android 11 的共享 AI 表单组件均 `6/6` 通过，实际展开截图已检查；这是设备组件验收，不代表供应商接口验收。
- 当前 JVM 测试 `287/287` 通过；正式地址预览包 `output/android/hlovet-native-preview.apk` 保留 SHA-256 `004010AC9BE8E506B85B1C81F2CB35412922931025D25E07E494A09C14B6421F`，未包含此后本地专项的全部修改，不应与最新本地验收包混用。
- 本地 Docker 正常运行期间，Android 15、Android 11 的真实账号/隐私测试各 `4/4` 通过，真实 MainActivity 登录与会话重建各 `1/1` 通过；每台共 41 个检查点。新增账号 55–64 及业务记录均保留。用户管理验收后 Docker 再次遇到推理运行时 socket 启动错误，目前服务不可用；这不否定此前真实结果，也不能据此声称当前 API 健康。未重置 Docker 或删除卷。
- 真实集成专项已去除固定 34 号账号依赖，改用当前本地会话和正常注册的独立夹具；Android 15、11 各 `2/2` 通过。每台覆盖七类文章可见性、本人通知归属、真实页面创建/撤销令牌与撤销后 401，共 12 个检查点；此前前置准备失败仍保留历史记录。
- 真实好友/私聊专项在两台各 `1/1` 通过，每台 7 个检查点，含请求方向、通知/同意、MainActivity 与辅助账号真实 Socket 收发、搜索和非成员/拉黑边界。这一批尚不代表两个原生客户端互聊。设备截图还发现并修复了键盘上推标题与 Android 15 输入栏遮挡，修复后 Social、Privacy、Integrations 再次通过。
- 随后新增双原生端配对专项，Android 15/11 各 `1/1` 通过、0 跳过：两端使用账号 63/64 同时运行真实 MainActivity，私聊/群聊双向发送与已读、群提及通知、首次旧置顶/循环置顶定位、搜索结果定位和两秒整行高亮/恢复均通过。后续提及候选、删除通知拦截与历史锚点各 `1/1` 真实通过；共享提及输入各 `10/10`、真实评论各 `1/1`，交替系统通知各 `1/1` 通过，详见末尾专项。双设备通话仍待验收。
- 用户管理专项已完成：Android 15/11 的隔离设备测试各 `12/12`、真实 MainActivity/API 测试各 `1/1`（各 10 检查点）通过。普通管理员通过真实密码表单登录；超级管理员使用本地容器签发的短期授权，不代表超级管理员交互登录通过。两台均已恢复原读者账号 63/64，管理测试账号和记录保留。
- 最新本地业务包 `output/android/local-api-testing/native-local-current.apk` 的 SHA-256 为 `5D379C7797BBD130DDB973AE30E4459AB5BED6793088EBCD3D8E8F8F8DCF93D6`，匹配测试包为 `47599248B24DC5195247B3DD733DF8D91B34953A2206E5D6C0B82827485C5100`；这是本地来源 Debug 验收包，不是正式签名或生产发布。
- 总目标仍未完成：真实新设备验证、其余敏感操作/管理员角色、Google/Passkey 成功回调、FCM、双设备 WebRTC、外部 AI/OCR/语音/图片供应商、OSS/R2 和发布签名/App Links 仍需独立验收。生产主域名的关联声明当前指向旧 TWA 包 `xyz.hlovet.portal`，而原生预览包为 `xyz.hlovet.portal.prototype`；`www` 的 TLS 请求失败，不能仅凭主域名 HTTP 200 就视为原生关联已通过。下方历史记录按当时条件保留，最新结论以本摘要和末尾补充为准。

## 当前剩余验收项

| 范围 | 当前证据与缺口 | 完成条件 |
| --- | --- | --- |
| 真实账号与隐私 | 本地两台设备均已通过账号 API、密码校验、邮箱/密码修改、六格 TOTP/恢复码、真实登录和 Activity 重建；尚未覆盖真实 HTTPS 新设备挑战及其余 MainActivity 敏感操作 | 对每种可用二次验证方式分别完成成功、错误、取消与后续操作，确认会话不被误清除 |
| 集成及管理员写操作 | 普通用户独立集成专项两台各 `2/2`；用户管理普通管理员实际登录和角色操作、超级管理员短期授权下的密码/身份/TOTP 管理已真实通过；公告生命周期及自然定时有两端证据，跨日日期交互未测；本地 API 已恢复，站点设置/背景真实 MainActivity 写入两端各 `1/1` 通过并恢复配置 | 补齐其余后台模块的真实角色/配置写操作、跨日日期交互及超级管理员交互登录；不影响其它项目 Docker，实际推送另见 FCM 项，短期授权不计作交互登录 |
| 双设备社交与聊天 | 双原生客户端收发、已读、群提及、首次置顶/搜索与两秒高亮已通过；提及候选权限、实时删除通知拦截、历史分页与读历史收到新消息的锚点已另行真实通过 | 继续核对尚未覆盖的消息操作和双设备通话；既有测试账号、关系及记录保留，不重复清库 |
| 原生发布、App Links 与 Passkey | 独立正式包 `xyz.hlovet.portal.native` 及长期签名已确定，生产已追加公开关联和 Android Origin，保留旧 TWA；Android 11/15 系统主域名验证及默认解析通过，2026-10-21 Android 15 已从真实浏览器类别冷启动主域名文章并显示正文；Passkey 取消返回也已验证 | 不重复列主域名实际打开为完全未测；系统凭据成功注册/登录及其它入口仍需单独验收，尚无 DNS 的 www 不纳入通过结论 |
| Google OAuth | 网页验证不替代 Android 系统浏览器回调 | 真正完成授权、同邮箱关联、取消、失败和登录后的页面恢复 |
| FCM 与双设备通话 | 本地双原生 TURN 语音/视频、真实信令断线恢复、跨 Socket 接听归属及单摄/双摄已有设备证据；双端视频中真实八分钟主动刷新连续性已通过；认证拒绝/超时交互恢复及真实十五分钟到期提示、原连接续期和服务端宽限期关闭亦已分别验收；仅媒体中断专项四项设备测试、28 个检查点通过 | 配置有效 Firebase 凭据并实测前后台消息路由；继续补齐物理切网/长离线及生产媒体，不把本地信令、认证和临时中继故障通过扩大为全部网络场景或生产验收 |
| 通话对方身份展示 | 已保留对方头像并修正 API 实际图片路径；真实 MainActivity 两端均下载头像并核对像素，展示专项覆盖图片失败、缺省名称中英文动态切换 | 此处列明的头像和兜底缺口已关闭；不以语音来电身份通过代替其它页面或生产图片验收 |
| AI 与远端存储 | 用户侧原生 AI 对话、受控工具和草稿确认在两台 Android 11 设备共 `4/4` 通过；P24 服务端工具链 `10/10` 通过。当前证据仍是本地夹具，未冒充外部供应商成功 | 按实际配置逐项验证模型、向量、OCR、语音、图片、用量/费用/限流，以及 OSS/R2 备份/恢复；未配置能力保持禁用并明确提示 |
| 正文外观整页验收 | 编辑、阅读和写作/版本预览已接入共享令牌；真实 MainActivity/API 的账号登录、外观表单保存、重建及深浅色编辑/预览/阅读专项在 Android 11/15 各 `4/4`，各 12 业务检查点，整页截图已检查；默认黑字和 custom 身份丢失已修复 | 本轮列明的正文与默认内容色缺口已关闭；其它页面的一致性仍需按真实流程核对，不能由局部通过推导全站视觉通过 |
| 站点设置全局外观同步 | 宿主更新、草稿/节点/锚点留存、个人配色优先、旧响应隔离和读取失败重试两端各 `5/5`；真实 MainActivity/API/数据库保存及背景切换两端各 `1/1`，原配置已恢复 | 本节列明的同步缺口已关闭；两端实际截图已核对，不能据此宣布所有后台设置、管理员交互登录或全站视觉均完成 |

## 状态定义

- `已接入`：原生页面和真实接口已接通；仍可能有依赖账号、设备或外部服务的端到端验收项，具体见验收重点。
- `部分完成`：仍有明确的 PC/Android 行为差异，或关键路径尚未完成验收；具体差异和条件写在验收重点中。
- `未开始`：尚未移植。
- `阻塞`：依赖设备、第三方服务或服务器配置，代码可以先完成。

## 用户功能

| PC 功能 | Android 状态 | 验收重点 |
| --- | --- | --- |
| 首页推荐、文章公开阅读 | 部分完成 | 首页推荐已使用服务端推荐排序，支持分页追加、去重、登录可见性、订阅动态和匿名话题公开入口；登录后文章阅读位置会按滚动进度保存并在重新打开时恢复；文章详情正文已使用受限 WebView 渲染 Markdown/HTML 的标题、列表、任务列表、表格、代码块、图片、音频、视频和积分资源区块，并支持点击图片预览；文章图片缓存、离线打开和聊天附件缓存仍另见离线/消息功能 |
| 发现、搜索、专题、合集 | 部分完成 | 发现页支持真实关键词搜索、推荐/热门/最新排序、文章模式综合推荐/最新发布/综合热度/最多浏览/最多点赞/最多收藏/最多评论排序、专题/合集类型筛选和分页；原生全站搜索已覆盖文章、用户、导航、工具、专题、合集、群聊和公告，支持分类筛选、排序和分页，用户结果可进入原生个人主页；首页推荐支持登录用户标记“不感兴趣”，个人中心可按类型查看、恢复和清理推荐反馈；专题和合集详情、封面读取与本地缓存、登录后订阅/取消订阅、空状态和网络错误 |
| 登录、设备验证、TOTP | 已接入 | 新设备、错误验证码、信任设备；服务端可信设备 Cookie 按 API 来源经 Android Keystore 加密保存，过期和站点隔离已测试；真实 HTTPS 新设备验证及取消信任后再登录仍需单独验收 |
| Passkey 登录 | 已接入 | Credential Manager、无凭据、成功登录 |
| Google 登录 | 已接入 | 浏览器回调、关联已有邮箱、失败回调 |
| 注册 | 已接入 | 邮箱验证码、Turnstile、密码校验、注册后登录 |
| 找回密码 | 已接入 | 登录页直接进入原生找回流程，支持从站点策略读取开关、邮箱、人机验证、找回邮件、App 深链接设置新密码以及一次性/过期 token 错误；邮件仍保留网页备用链接 |
| 首次兴趣引导 | 已接入 | 登录后最多选择 3 个专题和 6 位创作者，可预选已有订阅、暂时跳过，提交后写入订阅并记录完成状态 |
| 文章编辑、预览、发布 | 部分完成 | 已接入真实草稿列表、单篇读取、Markdown/HTML、站点分类/标签、公开/登录/按角色/仅自己可见范围、自动保存、手动保存、附件上传、预览、版本历史、恢复、个人模板套用、发布检查和定时发布/下线；字号、撤销/重做、删除线、下划线、分割线、清除格式、多语言代码块、高亮/格式化、链接、积分资源和 AI 写作助手已接入；任务回车拆分/退出/嵌套提升和复杂 HTML 的真实按钮保存、关闭重开、预览已验证，仍不等同于 PC 端完整富文本编辑引擎 |
| 文章管理、收藏、点赞、评论 | 已接入 | 文章管理真实列表、状态筛选、编辑/查看/下架/删除/恢复已接入；文章详情支持文章举报，文章管理页现在按选中文章展示文章/评论举报记录，并支持驳回、保留处理、屏蔽和删除；评论页支持全部/有举报/待处理筛选和举报计数，文章详情评论支持一级评论、回复、点赞、举报、本人/管理员删除、@用户候选和通知定位高亮，写操作仍需登录后逐项验收 |
| 专题/合集创建和管理 | 部分完成 | 合集页已支持浏览可见合集、关键词搜索、分页加载、订阅/取消订阅；我的合集支持真实列表、创建、编辑名称/描述/封面地址或图片、可见范围、删除、文章收录选择和拖拽排序；管理员专题管理已接入创建、编辑、状态/角色可见范围、文章收录拖拽排序、删除和封面上传，仍需登录管理员会话逐项验收 |
| 消息、通知、聊天、群聊 | 部分完成 | 真实会话、历史分页、已读、删除单条通知、Socket.IO 文本/附件/语音消息发送、图片预览、行内音视频播放、普通文件下载/系统打开、本地缓存、通知已读和删除消息提示；聊天、评论和匿名话题附件与 PC 端统一按图片 8 MB、音频 20 MB、视频 50 MB、普通文件 20 MB、单条总计 50 MB、最多 9 个校验，并阻断可执行文件和脚本扩展名；Android 语音消息使用系统麦克风录制 AAC/M4A，最长 5 分钟，与 PC 端一致，发送前可取消；引用回复、@候选与键盘选择、消息操作菜单、单条/多选消息转发、单条/多选删除、群消息置顶/取消置顶、群消息举报、清空会话和从当前列表删除已接入；通知动作路由已接入聊天 @ 定位、好友/陌生消息请求入口、文章/评论跳转和删除拦截；`/messages?conversation=...&messageId=...` 深链会打开原生会话并定位消息，未登录时会在登录后自动恢复；Android 消息页已支持按系统/订阅/互动频道控制推送、订阅日报，以及清除并隐藏旧频道通知；好友与请求页支持好友申请、陌生人消息请求、关系删除/拉黑和直接聊天；直接会话 WebRTC 通话已接入，应用级来电监听不再依赖当前聊天页，仍需双账号/双设备验收，群聊管理已接入 |
| 个人主页和内容管理 | 部分完成 | 真实用户资料摘要、个人资料编辑、@username、头像、账号级外观和公开主页设置已接入；公开主页设置已覆盖主页可见范围、站内搜索、好友申请、陌生私信、群聊邀请、资料字段显示和代表文章/合集选择；公共用户主页已补齐头像、角色、加入时间、可见统计、代表文章/合集、作者合集、公开文章分页，以及订阅、好友申请、消息请求、直接聊天和拉黑入口；我的文章、收藏、点赞、稍后阅读、阅读历史、订阅动态和作者/专题/标签/合集订阅管理已接入；个人工作台、站内导航和工具中心已接入原生页面与真实门户接口；社交写操作仍需有效会话逐项验收 |
| 隐私与数据、账号安全 | 部分完成 | 原生隐私概览、数据导出任务/保存、屏蔽关系解除、双因素/可信设备/通行密钥状态和隐私操作记录已接入；账号安全提醒开关、邮件服务状态和可信设备取消信任已接入；修改邮箱/密码、申请注销、绑定双因素、添加/重命名/移除通行密钥和解除双因素已接入统一强验证。本地真实账号的 25 个原生 API 检查点通过；实际 Compose 页面中的错误密码反馈、邮箱/密码修改及成功提示、密码验证后绑定双因素、六格 TOTP 自动提交与六格字母恢复码解绑已通过本地真实接口测试。MainActivity 路由、真实 HTTPS 登录挑战和其余敏感操作仍需端到端验收 |
| 集成管理 | 部分完成 | 只读 API 令牌创建、一次性显示、撤销和按本人权限过滤已通过本地真实 MainActivity/API/MySQL 验收；外部通知通道支持创建、6 位验证码验证、启停和删除，失败恢复与身份隔离通过设备隔离测试，真实 HTTPS 接收端收码和投递仍待验收 |
| 我的举报、举报媒体 | 部分完成 | 四个举报入口共用原图、行内音视频及系统文件操作；本人举报创建/回读/保存字节/退群拒绝，群主与非群成员管理员的最小附件权限已通过本地真实接口；后台举报中心已通过真实 MainActivity/API/MySQL 的文章/评论/群消息单条及同类批量处理、汇总刷新和媒体操作；失败重试与身份隔离通过设备隔离测试。管理员使用短期本地授权，不代表交互登录；普通管理员真实角色、治理配置写入及更广泛流程仍待验收 |
| 公开建议与我的反馈 | 已接入 | 首页公开建议预览、建议列表/详情、登录后提交建议、标题/内容搜索、分页和管理员回复/进度展示已接入真实接口；我的反馈列表支持搜索和详情；搜索无结果状态已在 Android 11 模拟器验证，登录态提交和私有反馈需要有效账号验收 |
| 积分、收益、资源中心 | 已接入 | 公开/登录资源目录、搜索排序和分页、文章资源区块兑换、积分概况与流水、个人兑换记录、下载/失败重试、作者收益和最近兑换已接入；本地真实阅读兑换、系统另存为、订单下载登记/失败重试和已退款错误提示已通过；作者收益空态/待入账/退款、到账时间和积分流水，以及本地短期授权下超级管理员页面补发/扣分/记录失败/退款已通过真实 API 联调，普通管理员只读及表单失败恢复通过隔离场景。真实管理员登录、普通管理员实际角色和 72 小时自然结算仍待验收；补发/扣分不放入普通用户端 |
| AI 助手和 AI 用量 | 已接入 | Android 已接入对话、历史、站内来源、只读工具、文章草稿预览/确认、质量评价，以及 OCR、语音转文字、图片生成和媒体任务详情；服务端继续负责权限范围、上下文、限流和费用；真实账号与外部供应商验收仍待完成 |
| 匿名话题 | 已接入 | 首页公开入口、话题列表、搜索、排序、分页、话题详情、历史消息加载、喜欢、匿名昵称创建/恢复、发言附件、点赞/踩、创建者关闭/重开和管理员隐藏/恢复均已接入；匿名创建和发言会写入线上数据，仍需用户明确提供测试内容后验收 |
| 离线/PWA/推送 | 部分完成 | 原生文章、专题和合集保存、离线列表、单项删除、全部清空、断网详情回读和 32 MB 媒体缓存已接入；原生 `/install` 提供客户端版本、公开 APK 下载和浏览器 PWA 诊断入口，浏览器内 HTTPS/manifest/图标/Service Worker 检查仍由网页诊断页执行；登录会话下的离线首页恢复、Android 前台新通知提醒和通知点击路由已接入；FCM token 注册、服务端 HTTP v1 发送和退出/切换账号注销已接入，真实后台到达仍需单独配置 Firebase 与服务端凭据 |

## 管理功能

管理后台暂不放入普通用户导航，但会保留在移植清单中：用户、文章、专题、合集、群聊、安全、存储、备份、媒体、AI、数据分析、系统状态、集成、公告、违规处理和用户删除。Android 原生后台总入口 `/admin` 已接入权限门槛；运营数据 `/admin/analytics`、审计日志 `/admin/audit`、系统状态 `/admin/system`、备份管理 `/admin/system/backups`、运营与质量 `/admin/system/operations`、存储管理 `/admin/storage`、专题管理 `/admin/topics`、文章管理 `/admin/articles`、用户管理 `/admin/users`、举报中心 `/admin/reports`、公告管理 `/admin/announcements`、门户内容管理 `/admin/content`、违规作者 `/admin/violations`、用户反馈 `/admin/feedback`、资源与积分 `/admin/resources`、群聊管理 `/admin/groups`、匿名话题管理 `/admin/voices`、已注销账号 `/admin/deleted-users`、安全管理 `/admin/security`、缓存管理 `/admin/cache`、安装包管理 `/admin/android`、外部集成 `/admin/integrations`、站点设置 `/admin/settings` 和 AI 配置 `/admin/ai` 已接入。举报中心还包含治理统计/规则命中、超级管理员规则与回复模板管理、处理时限和自动提醒配置。页面接入不等于验收完成，登录后写操作、第三方配置和设备功能按下文记录继续逐项验收。

## 设计系统验收

Android 页面统一使用 `HlovetUi` 和 `GlassCard`：背景、玻璃卡片、圆角、间距、文字层级、输入框、按钮、头像缺省规则都不能在单页另写一套。新增页面先补共享组件，再接业务接口。

## 路由覆盖审计

`apps/android/tools/check-route-parity.mjs` 会从 `apps/web/src/app` 重新生成 PC 页面路由，然后只检查 Android `MainActivity.kt` 的真实分发分支；动态文章、专题、合集、用户、公告、退订路由按 `startsWith` 分支检查，Google 原生回调按 `NativeAuthenticationLink.Google` 检查。脚本还会核对后台首页列出的 24 个管理入口是否都能解析到 `nativeAdminAccountTarget`，避免仅因源码中出现路径字符串就被误判为已移植。当前审计结果为 70 个 PC 页面路由和 24 个后台入口全部有 Android 分发映射。

## 当前本轮实现

- 登录页增加注册账号入口；
- 注册策略从 `/site-settings/public` 和 `/auth/security-policy` 动态读取；
- 支持邮箱验证码注册和 Cloudflare Turnstile 注册；
- 注册成功直接进入已登录状态，并同步外观配置；
- 移除个人中心中写死的“你的 HLOVET / @hlovet / 12 篇文章”占位卡片；
- 个人中心读取真实用户资料和真实文章列表；
- 个人资料编辑页已接入 `/auth/me`、`/auth/me/profile`、`/auth/me/username`、`/auth/me/appearance`、`/auth/me/avatar` 和 `/discovery/profile/settings`，支持昵称、@username、个人介绍、头像、主题、卡片透明度、磨砂程度、磨砂透明度、五项颜色配置和公开主页可见性设置；颜色输入按 `#RRGGBB` 校验后才能保存，邮箱修改继续由隐私与数据安全验证流程负责；
- 文章详情读取正文和评论，并支持点赞、收藏、稍后读、一级评论、回复、评论附件、评论点赞、评论举报、本人/管理员删除、@用户候选插入和评论通知定位高亮；
- 消息列表读取真实会话和通知，聊天详情支持历史消息分页、已读、Socket.IO 文本、附件和语音消息发送；语音消息在本机缓存目录临时录制为 AAC/M4A，发送前可取消，最长 5 分钟且单文件不超过 20 MB；聊天、评论和匿名话题附件按图片 8 MB、音频 20 MB、视频 50 MB、普通文件 20 MB、单条总计 50 MB、最多 9 个校验，并阻断可执行文件和脚本扩展名；消息操作菜单已接入文字复制、引用回复、转发、群消息置顶/取消置顶、群消息举报、撤回、当前账号删除和双向删除，并监听服务端删除广播同步移除；聊天设置支持清空当前账号的会话记录和从当前列表隐藏会话；输入 @ 后支持真实候选列表、上下键滚动和回车选择，完整 @username 会用强调色展示；图片显示缩略图并可预览，音频/视频/普通文件会下载后交给系统应用打开；受保护附件按账号隔离缓存，媒体缓存上限 32 MB，单个大文件使用临时缓存；
- 发现页支持文章/专题/合集关键词搜索；
- 发现页文章模式增加综合推荐、最新发布、综合热度、最多浏览、最多点赞、最多收藏和最多评论排序；排序选择会重新读取第一页，分页继续沿用当前排序，加载更多控件位于当前列表末尾；
- 发现页推荐/热门/最新、专题/合集筛选芯片已接入真实分页请求，切换筛选会从第一页重新读取并在继续加载时按文章/专题/合集 ID 去重；
- 专题和合集详情点击后重新读取真实接口，显示描述、文章列表、订阅数和当前订阅状态；详情页顶部提供与 PC 一致的站外 RSS 入口，专题使用 slug、合集使用 ID 生成对应 feed URL，并交给系统 RSS/浏览器应用打开；
- 登录后可订阅或取消订阅专题和合集，未登录操作会进入登录页，接口失败会显示错误提示；
- 专题和合集详情支持使用右上角下载图标保存到本机；离线列表会显示文章、专题和合集类型，断网打开已保存的专题或合集时读取本地文章清单并提示互动暂不可用；
- 个人中心的我的收藏、稍后阅读和我的订阅改为调用真实文章列表接口；
- 合集页接入 `/discovery/collections/visible`：支持浏览可见合集、关键词搜索、分页加载、打开详情和订阅/取消订阅；个人中心的我的合集继续读取 `/discovery/collections/mine`，并可进入合集详情；
- 消息页支持通知全部标记已读、单条通知标记已读；聊天 @ 通知可打开会话并定位消息，文章评论通知可打开文章，已删除的消息/评论会提示并阻止跳转；通知中的好友申请、陌生人消息请求、群邀请、入群申请和群举报会直接显示与 PC 一致的同意/拒绝或处理/驳回操作，成功后删除对应通知、刷新通知列表和未读数；通知中的普通站内 action URL 统一复用门户原生路由，因此文章、专题、合集、用户和公告通知不会因来源不同而误开网页；
- 为登录、详情、聊天、个人内容和合集页面补充 Android 系统返回键处理；
- 写作页移除写死的演示草稿，登录后读取真实草稿列表；
- 写作页支持新建草稿、编辑标题/摘要/正文/格式/分类/标签/可见范围，停顿后自动保存，提供手动保存、发布检查和发布；
- 写作页在自动保存失败或退出前会按账号和文章隔离保存本地草稿；重新进入同一篇文章时可恢复或丢弃本地副本，服务端保存成功后自动清理本地副本。
- 写作页的保存请求复用服务端现有文章权限、内容格式和发布策略；
- Android 个人中心补齐网页端的账号寄语展示：使用现有个人资料摘要中的账号 ID、用户名和加入时间生成稳定的本地寄语，并随当前界面语言显示中文或英文；同一账号不会因刷新随机变化，也不新增服务器存储。
- 写作页从公开站点设置读取启用中的分类、标签、默认可见范围和图片大小限制；
- 写作页从 `/roles` 读取真实角色，支持按角色限制文章可见范围，并在未选择角色时阻止保存/发布；
- 写作页支持使用系统文件选择器上传图片、文件、音频和视频，并自动插入 Markdown/HTML 引用；
- 写作页的已上传附件列表支持按文章编辑权限移除附件；移除时同步删除服务端存储文件、数据库记录和正文中的对应 Markdown/HTML 引用，并保留编辑器撤销历史；
- 写作页提供本地 Markdown/HTML 预览、自动保存版本列表、版本查看和恢复为新草稿；
- 写作页正文提供光标感知的 H1/H2/H3、粗体、斜体、引用、无序/有序/任务列表、链接和多语言代码块插入；代码语言选择按当前代码块生效，Markdown 与 HTML 均使用对应语法，自动保存不会把光标强行移到文末；
- 写作页在 HTML 源码/可视编辑模式切回 Markdown 时会先将当前安全 HTML 转换为 Markdown，保留标题、段落、粗体/斜体/删除线、链接、图片、引用、普通/任务列表、代码语言、表格和积分资源区块；不支持的音视频媒体保留为安全 HTML，不会静默丢失；切换后会提示用户检查并保存；
- 写作页工具栏支持 12/14/16/18/20px 字号、撤销/重做、删除线、下划线、分割线、清除格式；字号会直接作用于当前选区或光标后的输入，选区移动时正文/字号/粗体等工具栏状态会同步，清除格式只处理当前选区并恢复标题为正文；源码模式和可视 HTML 模式的代码块都支持选择语言并显式触发 Android 本地基础格式化，格式化结果会写回正文并进入自动保存，不会在输入过程中擅自重排代码；
- 写作页支持插入积分资源区块（Markdown 使用 `:::resource{points=n}`，HTML 使用 `<resource-block data-points="n">`），以及结构化 AI 写作助手：可选择标题、提纲、摘要、分类/标签、润色、改写、扩写、缩写、纠错和排版；结果先预览，再分别应用到标题、摘要、分类/标签或正文，AI 结果不会未经确认直接保存或发布文章。
- 我的文章页已补齐创作数据、资源收益和发布计划读取；文章编辑页可通过时间选择器设置未来发布/下线时间，支持清空计划和在列表中取消计划，沿用服务端的发布检查与权限校验。
- 我的页面的“账号与隐私”入口已接入原生隐私与数据页；页面读取邮箱、邮箱验证状态、双因素状态、注销状态、屏蔽关系、登录保护、可信设备、通行密钥和隐私操作记录；
- 数据导出支持创建任务、轮询生成状态，并通过 Android 系统文件选择器保存 JSON 文件；解除屏蔽使用服务端已有关系接口并在成功后即时更新列表；账号安全页已支持登录提醒、邮件提醒和新设备提醒开关，邮件服务停用时邮件提醒会自动禁用；可信设备支持确认后取消信任，并在成功后即时从列表移除；
- 隐私页已接入邮箱、密码、TOTP/恢复码和 Passkey 验证方式；邮箱/TOTP 验证码输入满 6 位自动提交，错误会显示在弹窗内；验证成功后会继续原操作并显示结果。
- 敏感操作使用邮箱验证码、TOTP 或当前密码完成后，会统一关闭验证弹窗、清空本次验证状态、刷新隐私卡片并显示明确成功提示；TOTP 绑定仍会进入后续密钥录入步骤，不会被提前关闭。
- 我的合集已接入创建、编辑、删除、封面地址/图片上传、文章收录选择和拖拽排序，调用 `/discovery/collections` 真实接口；管理员专题管理已接入 `/discovery/admin/topics`，支持专题属性、角色范围、文章收录拖拽排序、删除和封面上传。专题和合集共用长按拖拽把手、上移/下移微调和移除控件，保存时复用服务端排序接口。
- 积分与资源已接入公开资源目录、搜索/排序/分页、文章资源区块锁定展示和兑换入口；个人中心可进入积分流水、兑换记录和资源收益，支持下载登记、失败重试与交付事件查看。本地真实登录后的阅读兑换、系统保存、下载登记、失败重试、退款拒绝及积分/待结算收益核对已通过，详见文末资源兑换专项；不代表作者收益页面、生产数据或 72 小时结算已验收。
- 订阅动态已接入最新、未读、热度排序、分页、单条/全部已读；订阅管理已接入作者推送开关、作者/专题/标签频率、取消订阅、站内订阅日报和邮件订阅日报开关，并显示邮件服务可用状态与最近投递结果。未登录入口拦截已在模拟器验证，登录态接口操作仍需真实会话验收。
- 群聊管理已接入 `/social/groups`：我的群聊、创建、搜索、申请加入、按群处理邀请、入群申请审批、群名/公告/成员邀请设置、群昵称、群头像上传、管理员角色、禁言、移除成员、拉黑/解除拉黑、群主转让、封禁记录、退出和解散，并可从管理页直接进入群聊。未登录入口已在模拟器验证；真实登录态的头像上传、成员权限边界、黑名单、群主转让和封禁记录仍需用对应群主/管理员账号验收。
- 附件离线缓存和直接会话 WebRTC 通话已完成代码接入；通话 Socket 已提升到应用级，用户停留在首页、发现、写作或我的页面时也能收到来电，聊天详情只保留消息 Socket，避免重复处理通话事件。通话仍需要两个已登录账号、麦克风/摄像头权限和可用 STUN/TURN，当前模拟器只能完成构建、安装和启动回归，仍需双设备验收；通知动作路由已完成代码接入，但仍需要真实登录会话验证成功和失败路径。
- AI 助手已接入真实对话、历史对话、新建对话、站内来源跳转、受控只读工具、文章草稿“描述→预览→确认写入”、回答质量评价，以及 OCR、语音转文字、图片生成和最近媒体任务详情；文件通过系统选择器读取，生成图片按账号缓存，未配置能力保持禁用。未登录、服务端未启用或接口失败时会显示可理解的状态，不会崩溃。服务端仍按当前账号权限过滤站内上下文，AI 配置、模型、限流和用量继续在后台管理；当前尚未取得可用登录会话，真实问答、工具、草稿写入和媒体样本仍待账号/供应商验收。
- Android 后台总入口已接入 `/admin`，按管理员/超级管理员权限展示管理模块状态；运营数据页面支持 7/30/90 天汇总、趋势、转化指标、排行榜和补算，审计日志页面支持关键词、业务/安全/服务器范围、成功/失败筛选、分页、展开查看脱敏详情以及超级管理员 CSV 导出。两页未携带管理员令牌时只显示登录或权限提示，不执行管理请求。
- Android 公告管理已接入 `/admin/announcements`：支持公告列表、关键词搜索、状态筛选、分页、新建/编辑草稿、保存、立即发布、定时发布、自动下线、置顶、角色可见范围、浏览器推送开关、归档和草稿删除；编辑弹窗有最大高度，正文和投放统计在弹窗内部滚动展示。发布、归档和删除均需要确认，并继续由服务端管理员权限和状态规则最终校验。
- Android 用户管理已接入 `/admin/users`：支持真实用户列表、昵称/用户名搜索、分页、启用/停用账号、授予/取消站点管理员、重置昵称、超级管理员修改密码和解除普通账号双因素认证；停用、权限变更、昵称重置、密码修改和双因素解除均通过确认或专用弹窗完成，服务端继续执行管理员层级和超级管理员保护规则。
- Android 举报中心已接入 `/admin/reports`：支持文章、评论和群消息举报的来源/状态筛选、汇总、分页、详情、同来源多选、批量处理，以及单条保留/屏蔽/删除内容后处理或驳回；统计页展示处理队列、超时和规则命中；超级管理员可维护自动治理规则、回复模板、处理时限与自动提醒，操作反馈模板可在单条/批量处理时套用。队列写操作与媒体已有本地短期管理员授权下的真实页面验收，治理配置及真实交互登录仍待验收，详见文末专项。
- Android 举报中心治理扩展统计读取 `/moderation/overview` 和 `/moderation/rule-hits`；规则与模板 CRUD、处理时限/自动提醒配置分别复用 `/moderation/rules`、`/moderation/templates` 和 `/moderation/settings`。删除需二次确认，所有配置写入继续受服务端超级管理员守卫和 DTO 约束。
- Android 门户内容管理已接入 `/admin/content`：复用 `/portal/admin` 及分类/条目增改删接口，支持导航、工具、自定义页面和超级管理员服务器入口筛选；分类支持类型、名称、说明、排序和启停，条目支持所属分类、标题、说明、链接、图标地址、打开方式、可见范围、角色限制、启停、首页推荐和推荐排序。删除分类会在仍有条目时禁用，所有写操作继续由服务端管理员权限校验。
- Android 违规作者已接入 `/admin/violations`：读取有效举报汇总和发布限制，支持打开作者详情、查看被举报/主动举报记录、进入只读文章预览、按 30 天/自定义结束时间限制发布、永久限制和解除限制；限制原因与时间由原生表单提交，服务端继续执行管理员权限、目标账号和时间合法性校验。
- Android 用户反馈管理已接入 `/admin/feedback`：支持关键词搜索、状态筛选、分页、反馈详情、状态处理和管理员回复；列表与详情使用统一玻璃卡片和弹窗，真实写操作继续由服务端管理员权限和状态规则校验。
- Android 匿名话题管理已接入 `/admin/voices`：复用管理员模式的匿名话题列表和详情，支持可见性筛选、搜索、分页、隐藏/恢复话题与消息；服务端继续执行管理员权限和内容状态校验。
- Android 资源与积分管理已接入 `/admin/resources`：支持资源交付分页、交付失败记录、退款、积分补发、违规扣分和积分调整记录；补发/扣分使用 @username、正整数积分、唯一事件键和备注，写操作继续由服务端超级管理员权限与账本幂等规则校验。
- Android 群聊管理已接入 `/admin/groups`：支持群聊搜索、成员查看、临时/永久群聊限制、解除限制、群消息举报状态筛选、举报详情、驳回和处理并删除；写操作继续由服务端管理员权限、群聊限制和举报状态规则校验。
- 原生全站搜索已接入 `/search/public` 和 `/search/visible`：从首页搜索图标进入，支持文章、用户、导航、工具、专题、合集、群聊和公告分类，按服务端返回的分类提供筛选，支持综合/最新/热门排序、分页、热门搜索和登录用户搜索历史；文章、专题和合集结果可直接进入现有详情页，用户结果进入原生个人主页，公告进入公告详情，群聊进入对应会话，导航/工具按后台配置的 URL 打开，结果继续遵守服务端公开/登录可见权限。
- 原生公共用户主页已接入 `/profiles/public/:username`、`/profiles/visible/:username` 和 `/discovery/profiles/*`：读取头像、角色、加入时间、可见字段、关系状态、消息权限、访问量、代表内容、作者合集和公开文章分页；页面使用统一 `GlassCard`/`HlovetUi`，无头像时显示名称后两位；订阅、好友申请/响应、消息请求、直接会话和拉黑均复用服务端社交接口，并将文章/合集/聊天操作交回现有原生路由。文章作者头部也可以直接进入公共主页，站外 RSS 交给系统应用打开。
- 个人中心已补齐登录设备和成长摘要：登录设备页复用 `/auth/sessions`、`/auth/sessions/revoke-others`、`/auth/sessions/revoke-all` 和 `/auth/sessions/:id`，显示当前/其他设备、IP、登录时间和有效期，支持确认后退出单设备、其他设备或全部设备；个人中心同时读取 `/reputation/me` 展示成长等级、经验、积分和等级进度，并可进入积分流水。
- Android 会话恢复已补齐失效边界：冷启动和前台使用期间会用 Refresh Session 提前轮换 15 分钟 Access Token；短暂网络/服务异常保留加密会话以支持离线内容，服务端明确返回 401 时清理本地凭据并回到登录页；单设备退出的 ID 也会进行路径编码并拒绝空值。聊天与通话 Socket 按登录会话 ID 保持生命周期，令牌轮换只更新认证并重连，不清空聊天输入、历史或正在进行的通话状态。
- 原生文章模板详情已增加“使用模板”操作，可直接打开新建文章并预填标题、摘要、正文、正文格式、分类、标签、可见范围和角色限制；保存仍由站点配置和服务端权限校验最终把关。
- 原生文章模板编辑器不再使用普通多行文本框：模板正文现在复用文章编辑器的同一套受限富文本 WebView，支持 Markdown 源码、HTML 源码和 HTML 可视编辑；从 Markdown 切换到可视编辑时会先转换为 HTML。模板正文可使用标题、列表、任务列表、链接、引用、多语言代码块、基础代码格式化、撤销/重做、积分资源区块等已有编辑能力，模板保存时保留正文格式和内容。模板编辑器暂不接入文章页专属的 AI 和附件上传回调，这两项仍通过文章编辑页验证。
- 原生离线内容链路已在模拟器验证：在线保存文章、专题后可在离线列表查看，断网仍能打开已保存的详情；支持单项删除和全部清空。首页公开内容缓存已按登录账号隔离保存，断网时可回退到对应账号最近一次成功读取的数据；保存文章时最多预取 6 个独立图片或正文媒体/附件，单个不超过 4 MB，失败不会阻断正文保存。
- 原生文章阅读进度已接入服务端 `/articles/:id/reading-progress`：登录后正文滚动暂停约 900ms 才按百分比低频保存，重新打开文章会恢复到最近位置；阅读历史入口支持查看进度、移除单条记录和清空全部记录。未登录、离线文章和保存失败不会阻断阅读。
- 首页推荐改用服务端 `recommended` 排序；点击“更多”按页追加并按文章 ID 去重，服务端分页结束后隐藏入口；“正在关注”改为读取当前账号的订阅文章，未登录时显示登录入口，点击“查看订阅”进入订阅动态页，不再使用写死的账号名称。
- 匿名话题已接入 `/anonymous-topics`：首页增加公开入口；列表支持搜索、最近活跃/参与最多/点赞最多/喜欢最多排序和分页，详情支持消息列表、加载更早消息、喜欢话题、匿名昵称创建/恢复、匿名发言和附件、消息点赞/踩；创建者可关闭/重新开放自己的话题，管理员可查看隐藏列表并隐藏/恢复话题和消息。匿名访客 key、话题身份 token 保存在 Android 私有偏好中，服务端仍是权限和状态的最终判断。
- 推荐反馈已接入 `/discovery/recommendations/feedback`：首页推荐文章提供“不感兴趣”入口，登录用户可在个人中心按文章、专题、合集、作者或群聊筛选反馈，单条恢复或清理当前类型/全部反馈；未登录点击会进入登录门槛。
- Android 首页公开建议预览、完整建议列表和详情已接入 `/suggestions`；登录后建议页支持公开建议、我的建议和超级管理员收件箱三种模式，管理员详情可更新进度并回复，提交/更新/回复后会即时同步列表。列表支持标题/内容搜索、防抖、重置到第一页、清空搜索和无结果提示，旧查询响应不会覆盖新关键词结果。
- 首次兴趣引导已接入 `/discovery/onboarding`：登录后读取服务端推荐的可见专题和创作者，分别最多选择 3 个和 6 个，预选已有订阅；玻璃弹窗内部独立滚动，支持专题封面/作者头像缺省字样、明确完成和暂时跳过，提交失败会保留弹窗并显示错误，不会阻断主页面加载。
- 个人工作台、站内导航和工具中心已接入：个人中心新增三项入口；工作台并行读取文章状态、消息待办、群聊、内容表现和管理员举报摘要；站内导航读取 `/portal/public`；工具中心读取 `/portal/me` 与 `/portal/me/preferences`，支持搜索、加入/移出常用工具、加入/移出首页快捷方式和常用工具上下移动排序；内部入口会路由到原生页面，外部入口交给系统浏览器，未登录工作台和受保护工具操作会进入原生登录门槛。
- 管理员系统概况已接入：工作台的管理待办区域提供“系统概况”入口，HTTPS 深链 `/admin/system` 也会进入原生页面；页面调用受 JWT 与超级管理员保护的 `/admin/system/status`，展示应用进程、MySQL、Redis、本地存储、数据库/媒体备份、备份覆盖率、磁盘预警、慢请求与错误采样；备份区提供确认后的“立即备份”，完成后会重新读取备份列表；系统概况右上角进入原生“运营与质量”页，接入 `/admin/system/operations/overview`、`/admin/system/quality/overview` 及对应操作接口，展示 P21 告警、恢复目标、依赖评估、外部存储、审计留存、运行记录和 P22 检查项；支持确认后的告警检查、依赖评估、质量检查、本地/已配置远端恢复演练、只读白名单压测、告警确认/解决、审计策略保存和过期日志清理；运行记录可打开详情和指标。未登录显示登录门槛，非超级管理员显示权限不足，不会把管理接口降级为公开数据。
- 个人中心新增原生“集成管理”和“我的举报”：集成管理复用 `/integrations/tokens`、`/integrations/external-channels`，支持只读令牌和外部通知通道的完整用户操作；我的举报复用 `/moderation/my-reports`，统一展示文章、评论、群消息举报和处理结果，文章举报通过专用预览接口打开原文。
- Android 消息页已读取服务端通知频道状态，支持系统/订阅/互动频道推送开关、订阅日报开关，以及清除并隐藏当前频道的旧通知；通知列表支持当前已加载通知的选择、全选、批量标记已读、批量删除和按最后一条 ID 分页加载；会话设置支持消息免打扰并即时回写服务端；保存失败会在弹窗内保留错误并不覆盖本地状态。
- Android 应用壳新增收件箱摘要同步：前台每 45 秒轻量读取 `/social/summary`，切回应用或点击消息导航会立即刷新；消息导航显示未读消息、通知、好友申请和陌生人请求合计徽标，消息页的刷新/已读/删除/清空操作会即时同步徽标；应用进入后台时暂停轮询，恢复前台后重新读取。
- Android 原生通知增加前台兜底：登录后应用处于前台时每 45 秒读取最近未读通知，按账号隔离已见记录，避免首次安装重复刷出旧通知；系统通知点击会回到现有聊天、文章、评论和删除内容拦截路由。Android 13 及以上可在“消息 → 通知设置”中授予系统通知权限。未配置 Firebase 时仍只走该前台兜底；配置完整后，Android 会注册 FCM token，服务端通过 Firebase HTTP v1 发送后台数据消息，并在退出、切换账号和当前会话撤销时 best-effort 注销 token。
- FCM 配置约定：API 使用 `FCM_PROJECT_ID`、`FCM_CLIENT_EMAIL`、`FCM_PRIVATE_KEY` 三个服务端环境变量；Android 使用 `firebaseApiKey`、`firebaseProjectId`、`firebaseApplicationId`、`firebaseSenderId` 四个构建参数。服务账号私钥只放服务端环境，不进入 APK；Firebase 配置为空时不影响 Android 编译和前台通知功能。启用前需要执行 `20261001100000_add_native_push_tokens` Prisma 迁移。
- 邮件日报退订已补齐原生 `/unsubscribe/{token}` 页面：复用现有无认证 `POST /api/distribution/email/unsubscribe/{token}` 接口，支持 HTTPS/`hlovet-native://unsubscribe/{token}` 深链，成功和无效/过期 token 均有明确状态，不会要求用户登录；保存离线内容时最多预取 4 张图片、单张 4 MB，仍由 32 MB 媒体缓存总上限和 LRU 清理控制，媒体预取失败不阻断正文保存。
- 本轮补充验证：最新 APK 已重新编译并安装到 `emulator-5554`；匿名发现页打开真实专题“是大飘飘”和合集“大法官克拉”的详情，顶部均显示 RSS 图标，点击后两者都由 Chrome 接管打开；冷启动、返回和页面切换未发现 `FATAL EXCEPTION`。通知路由重构已通过 Kotlin 编译和 APK 打包，真实通知点击定位仍需登录会话中的通知数据继续验收。
- 本轮补充验证：消息深链路由已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，新 APK 已安装到 `emulator-5554`；使用带有 `/messages?conversation=999&messageId=888` 的通知 Intent 冷启动时，未登录状态会稳定进入原生登录页并保留待处理入口，未发现 `FATAL EXCEPTION`。当前模拟器没有有效会话，因此真实会话列表读取、目标消息加载和登录后定位高亮仍需登录账号继续验收。
- 本轮补充修复：系统通知 Intent 现在同时解析 `messageDeleted`、`commentDeleted` 和 `commentStatus`，统一原生路由也会拦截这些删除标记；消息或评论已删除/屏蔽时会在进入文章或聊天前提示并阻止跳转。已通过 Kotlin 编译和 APK 打包，真实登录态通知数据仍需账号验收。
- 本轮补充验证：邮件退订原生页已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 并安装到 `emulator-5554`；使用格式正确但不存在的 64 位 token 冷启动深链后显示“退订链接不可用”，未登录也不会跳转登录页，未发现应用 `FATAL EXCEPTION`。真实成功页需要使用邮件中尚未消费的真实退订链接继续验收，未使用测试 token 伪造成功结果。
- 订阅邮件日报改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，APK 已安装并冷启动回归；无登录状态访问 `/api/distribution/email` 返回预期 `401 Access token is required`，未发现 `FATAL EXCEPTION`。邮件开关的成功/不可用状态和最近投递展示仍需在有效登录账号、SMTP 配置下验收。
- Android 消息页新增好友与请求入口，复用 `/social/friends`、`/social/users/search`、`/social/friendships/*` 和 `/social/stranger-message-requests/*`，支持好友申请、陌生人消息请求、关系维护和直接创建/打开聊天；好友申请通知会进入该页面，不再落到无动作提示。
- Android 文章评论链路已补齐：评论列表携带 `status`、`reported`、引用评论和附件等字段；回复使用 `parentId`/`quotedCommentId`，附件使用服务端 `files` multipart 接口，举报使用现有举报原因和补充说明，删除后重新读取评论和文章统计；评论通知打开文章时通过 `focusId` 读取目标线程并短暂高亮定位，目标不存在时明确提示不可定位。

## 本轮验证记录

- 继续补充的路由覆盖审计已通过：`node apps/android/tools/check-route-parity.mjs` 报告 70 个 PC 页面路由和 24 个后台入口均有 `MainActivity` 原生分发映射；该审计同时覆盖动态文章/专题/合集/用户/公告/退订路由以及 Google 原生回调，不把网页回退页误判为 Android 原生页面。随后 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `:prototype:connectedDebugAndroidTest` 均通过，仪器测试 9/9 通过；最新 APK 已安装到 `emulator-5554`，冷启动前台为 `xyz.hlovet.portal.prototype/.MainActivity`，清空 Logcat 后未发现应用崩溃或 ANR。
- `:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 已通过；正式登录保护源码重新构建后的 APK 已安装到 `emulator-5554`，冷启动和写作入口检查未发现 `FATAL EXCEPTION`；未登录点击写作入口仍停留在“登录后开始写作”，不会绕过登录直接进入编辑器。
- 本轮补齐可视 HTML 编辑器的代码块格式化：点击“格式化”后由 Android 本地格式化器处理当前代码块并回填 WebView，支持范围与源码模式一致；单元测试 28 项通过，APK 已安装到 `127.0.0.1:5555`，冷启动和写作页未发现 `FATAL EXCEPTION`。可视编辑中的真实代码块选中、格式化回写和草稿保存仍需有效登录会话验收。
- 本轮补齐 Android 结构化文章助手：调用 `/ai/article-assistant`，覆盖 PC 端 10 种操作；标题、摘要、分类/标签和正文结果分别应用到对应字段，HTML 正文会把 Markdown 结果转换为净化后的 HTML；新增分类/标签中英文格式、标签数量限制和异常文本单测。`testDebugUnitTest`、`compileDebugKotlin`、`assembleDebug` 均通过，APK 已安装到 `127.0.0.1:5555`，冷启动与未登录写作入口未发现 `FATAL EXCEPTION`；真实登录、AI 供应商调用、结果应用后的保存仍需有效会话验收。
- 在临时本地编辑器回归中已验证字号弹窗、代码语言选择、资源区块弹窗、AI 写作助手弹窗、代码块插入和撤销；这些操作没有调用真实保存、发布或 AI 接口，真实业务链路仍需有效登录会话和对应服务配置。
- 首页公开推荐已在模拟器回归：生产接口推荐第 1、2 页均返回 8 条、共 6 页；点击“更多”并向下滚动后可看到追加的第二页内容，未登录订阅区显示登录提示，日志未发现 `FATAL EXCEPTION`。
- 全站搜索已在模拟器在线验证：输入 `test` 能返回文章结果；输入 `test87` 能返回用户结果，点击后可打开原生个人主页并读取公开统计。
- 公共用户主页已在模拟器在线验证：从全站搜索用户结果进入生产账号主页，真实读取头像/缺省头像、角色、加入日期、统计、合集封面、合集文章数和公开文章列表；文章、合集返回现有原生详情路由，未登录点击订阅/社交操作会进入登录门槛；冷启动和页面打开未发现 `FATAL EXCEPTION`。有效会话下的订阅、好友、消息请求和拉黑写操作仍需用户账号继续验收。
- 公共主页入口回归已补充：从文章作者头部返回公共主页成功，公共主页的站外 RSS 点击后由 Chrome 打开；新增登录设备入口在未登录状态正确进入原生登录页；最新源码已通过 `:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`，APK 已安装到 `emulator-5554`，冷启动、搜索、公共主页和作者跳转未发现 `FATAL EXCEPTION`。登录设备真实列表、退出单设备/其他设备/全部设备和成长数据需要有效登录会话继续验收。
- 会话恢复边界回归已补充：结构合法但不存在的生产 Refresh Token 返回 `401`，最新 APK 已重新安装到 `emulator-5554`；冷启动首页、登录页和个人中心未发现应用 `FATAL EXCEPTION`。当前模拟器没有有效站内会话，因此刷新成功轮换、Socket 不中断聊天/通话、退出其他设备和服务端 401 后自动回到登录页仍需登录账号继续验收。
- 搜索范围、排序、文章/导航/工具分类筛选和横向滚动控件已通过页面检查；分页控件由服务端 `totalPages` 驱动，需使用结果超过一页的关键词继续验收。
- 未登录状态下群聊搜索按服务端权限返回空结果是预期行为；群聊真实打开、登录用户搜索历史、模板套用保存仍需在有有效登录会话的设备上验收。
- 集成管理和我的举报页面已完成编译、APK 安装与个人中心入口回归；未登录点击入口会进入原生登录页。当前没有可用的站内测试账号密码，因此令牌创建/撤销、通道验证/启停/删除及举报真实数据仍明确保留为登录态验收项。
- 消息通知频道设置、好友与请求页面、通知删除操作已完成编译和 APK 冷启动回归；未登录点击消息页的好友、通知设置入口会进入原生登录页，未发现 `FATAL EXCEPTION`。好友/用户搜索/陌生人请求及通知设置接口的未认证请求均未放行；真实账号下的成功写操作仍需验收。
- 收件箱同步改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，APK 已安装到 `emulator-5554`；无登录会话时消息页仍显示登录门槛，刷新图标和页面切换未发现 `FATAL EXCEPTION`。由于当前模拟器没有有效会话，前台摘要的真实未读数、已读后徽标归零和后台恢复后的服务器数据仍需登录账号验收。
- 评论链路改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，新 APK 已安装到 `emulator-5554`；未登录文章详情可以读取真实评论、评论附件元数据并显示登录门槛，冷启动和文章详情未发现 `FATAL EXCEPTION`。回复、附件发布、举报、删除、@候选和通知定位的成功路径仍需要有效登录账号验证。
- 阅读进度改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，新 APK 已安装到 `emulator-5554`；匿名冷启动、真实推荐和公开长正文详情已回归，滑动过程中未发现崩溃。服务端进度写入、恢复位置和阅读历史写操作仍需有效登录账号验收。
- 合集浏览改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，新 APK 已安装到 `emulator-5554`；未登录个人中心入口仍正确显示登录门槛，冷启动未发现 `FATAL EXCEPTION`。可见合集真实列表、搜索、分页和订阅状态回读仍需有效用户会话验收；专题/合集编辑器的长按拖动、保存后服务端顺序回读仍需有效用户/管理员会话验收。
- 匿名话题改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，APK 已安装到 `emulator-5554`；线上列表和详情接口均返回 200，首页入口、列表搜索框/排序芯片、话题详情和消息滚动已在模拟器打开回归，未发现应用 `FATAL EXCEPTION`。匿名创建、发言、附件上传、点赞/踩和创建者恢复昵称尚未主动写入生产数据，需后续用指定测试内容验收。
- 推荐反馈改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，新 APK 已安装到 `emulator-5554`；首页推荐行显示“不感兴趣”图标，未登录点击会进入登录页，冷启动和点击门槛未发现应用 `FATAL EXCEPTION`。反馈记录、恢复和批量清理的成功路径需要有效登录账号，且会修改该账号的推荐偏好，尚未主动写入生产数据。
- 首次兴趣引导改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，APK 已安装到 `emulator-5554`；模拟器冷启动、公开首页和无登录状态未发现 `FATAL EXCEPTION`。由于当前模拟器没有有效登录会话，无法在不伪造账号的前提下触发真实引导弹窗和提交订阅；生产接口无令牌访问 `/api/discovery/onboarding` 返回预期 `401 Access token is required`，登录态成功/跳过/错误提交仍需使用测试账号验收。
- 原生语音消息改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，新 APK 已安装到 `emulator-5554`，匿名冷启动未发现 `FATAL EXCEPTION`；当前模拟器没有有效站内会话，且未主动写入聊天数据，因此麦克风授权后的录制、上传和 Socket 发送仍需使用测试账号在真实会话中验收。
- 聊天消息删除同步和操作菜单改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，新 APK 已安装到 `emulator-5554`，匿名冷启动未发现 `FATAL EXCEPTION`；删除/撤回权限、双端广播、系统撤回提示和服务端时间窗口仍需使用两个有效会话进行端到端验收。
- Android 聊天扩展已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，APK 已重新安装到 `emulator-5554`；未登录消息页仍显示“登录后查看消息”，冷启动和消息入口未发现 `FATAL EXCEPTION`。转发目标从 `/social/conversations` 读取，单条/多选转发通过 `chat:messages:forward`，多选删除复用现有删除事件，清空/删除通过 `chat:conversation:clear` 与 `chat:conversation:delete`，群消息置顶通过 `/social/conversations/:id/messages/:messageId/pin`，举报通过 `/social/groups/:id/messages/:messageId/reports`；真实转发、群管理员置顶权限、举报记录和会话清空/隐藏仍需有效账号验收。
- 本轮消息中心改动已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，APK 已安装到 `emulator-5554`；未登录进入消息页可正常显示登录门槛，好友/通知设置入口会正确进入登录页，冷启动和页面切换未发现 `FATAL EXCEPTION`。通知分页、批量已读/删除和会话免打扰已对接真实接口，但当前模拟器没有有效登录会话，真实通知数据、批量结果、静音状态刷新和权限边界仍需登录账号验收。
- 原生前台通知兜底已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，APK 已安装到 `emulator-5554`；系统通知频道创建成功，通知点击 Intent 在无登录态下正确回到登录门槛，未发现 `FATAL EXCEPTION`。由于当前模拟器没有有效登录会话，新的未读通知展示、账号隔离去重和点击后的真实聊天/文章定位仍需登录账号验收；后台 FCM 真实到达另见下一条配置后验收记录。
- FCM 链路已完成 API 构建和 Android 接入：未配置 Firebase 时保持前台轮询降级；服务端 token 表、注册/注销接口、HTTP v1 数据消息和 Android 点击路由已接入。当前模拟器没有有效登录会话，也没有配置 Firebase 项目凭据，因此尚未宣称真实后台推送到达；登录态 token 注册、后台接收、点击定位和注销仍是后续配置后的验收项。
- 本轮补充原生深链：`/articles/edit/{id}` 在登录后进入原生文章编辑器，未登录会暂存编辑目标；`/articles/preview/{id}` 在登录后通过管理员接口打开只读状态预览，显示文章状态、屏蔽说明和正文。最新 APK 已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 并安装到 `emulator-5554`，冷启动首页未发现 `FATAL EXCEPTION`；真实编辑保存和管理员预览仍需对应账号会话验收。
- 本轮补充系统概况：新增 `NativeSystemStatusApi` 与 `NativeSystemStatusScreen`，完成 `:prototype:assembleDebug`；调试 APK 已安装到 `emulator-5554`。通过显式 HTTPS 深链打开 `/admin/system` 时，未登录稳定显示“登录后查看系统概况”门槛，页面标题、返回、刷新和备份确认入口正常，未发现 `FATAL EXCEPTION`；真实 MySQL/Redis/备份指标、立即备份成功路径和非超级管理员 403 页面仍需用对应登录账号验收。
- 本轮补充运营与质量页面：新增 `NativeAdminOperationsApi` 与 `NativeAdminOperationsScreen`，并增加 `/admin/system/operations` 原生深链；系统概况右上角可进入该页面。页面已覆盖 P21 告警检查、告警确认/解决、恢复目标与本地/OSS/R2 演练入口、白名单只读压测、依赖评估、审计留存策略/清理和运行记录详情，以及 P22 质量检查与浏览器验收命令展示；所有写操作都要求有效管理员令牌并保留确认弹窗，未配置 OSS/R2 时按钮禁用并明确显示阻塞。最新 APK 已重新编译、安装到 `emulator-5554`，显式 HTTPS 深链冷启动会稳定进入登录门槛，清空 Logcat 后未发现 `FATAL EXCEPTION`；无令牌访问 P21/P22 概览接口均返回预期 `401`，真实管理员数据和操作成功路径仍需有效超级管理员会话验收。
- 本轮将 HTTPS 站内链接统一接入 Android 原生路由：文章、专题、合集、用户、搜索、聊天、个人中心和管理入口都可以交给 `MainActivity` 解析，登录保护入口会暂存目标并在登录后继续。`/articles/edit/{id}`、`/articles/preview/{id}`、公开文章 `test-fd57e55a` 已通过显式 Intent 冷启动/热启动回归；未登录时分别稳定显示登录门槛或公开文章详情，未发现 `FATAL EXCEPTION`。线上自动 App Link 仍需正式 APK 的包名/签名指纹与 `https://5200918.xyz/.well-known/assetlinks.json` 一致：当前线上文件声明的是正式包 `xyz.hlovet.portal`，模拟器调试包是 `xyz.hlovet.portal.prototype`，因此调试包会由系统显示通用链接选择器，这是环境配置差异，不是原生路由失败。
- 离线媒体回归已补充：目标文章正文和图片、已保存专题封面均在关闭 Wi-Fi/移动数据并强制重启后正常打开，离线列表和缓存内容没有丢失；测试结束后已恢复模拟器网络。
- 已注销账号管理已接入 `/admin/deleted-users`：支持按原用户名、昵称或邮箱搜索、分页、查看注销账号的文章与评论归属，并沿用管理员权限和统一玻璃样式；安全管理已接入 `/admin/security`：支持读取和保存 SMTP、注册/密码找回/非信任设备邮箱验证、Turnstile 开关与失败阈值，支持 SMTP 连通性测试，以及邮件任务、验证码、风险事件的搜索、状态筛选和分页。两页均已补充未登录门槛，敏感密钥只在本次输入时提交，不在页面回显。
- 缓存管理已接入 `/admin/cache`：仅超级管理员可访问，支持 Redis 运行概览、游标扫描、键名搜索、分类/类型/批量数量筛选、批量选择、脱敏详情、会话/失败计数清理、业务缓存 TTL 单项或批量更新，以及详情内容复制；认证缓存会显示为系统管理且不会被手动修改 TTL。
- 存储管理已接入 `/admin/storage`：仅超级管理员可访问，支持存储概览、扫描及轮询、异常文件分页、分类/异常类型/关键词筛选、图片预览、系统保存下载、孤立文件回收、远端恢复、替换文件上传、标记无法恢复、修复历史、回收站分页恢复/永久删除和存储策略保存；文件接口继续复用服务端权限、远端备份和内容校验。
- 安装包管理已接入 `/admin/android`：仅超级管理员可访问，支持读取 APK 版本列表、系统文件选择器上传不超过 120 MB 的 APK、版本名称/编码/通道/更新说明、上传后激活最新版、切换最新版、下载和确认删除；上传和删除继续由服务端文件校验、管理员权限和当前最新版规则保护。
- 原生 `/install` 已接入：读取公开安装开关和 `/android-releases/latest`，展示当前客户端版本与服务端最新版、更新状态、更新说明和下载入口；“打开网页诊断”会交给系统浏览器打开 PC 端 PWA 检查页，不在原生端伪造浏览器安装状态。
- 外部集成已接入 `/admin/integrations`：仅超级管理员可访问，支持 Google OAuth 启停、Client ID、Client Secret 和回调地址配置，Webhook 新增、启停、测试和确认删除，以及最近投递记录和失败投递重放；已保存的 Client Secret 不回显，只提交本次输入值。
- 站点设置已接入 `/admin/settings`：仅超级管理员可访问，支持站点名称和浏览器标题、主题/颜色/卡片透明度/毛玻璃参数、Logo 与 PWA 图标上传和选择、背景图库上传/启用/删除、注册和文章规则、APK 保留策略、通知开关与中英文模板、文章分类/标签增删改及恢复默认；上传、删除和保存均沿用服务端权限与格式校验。
- AI 配置已接入 `/admin/ai`：仅超级管理员可访问，支持主模型与备用模型、供应商/模型列表拉取、API Key 清除标记、输入/缓存/输出价格、并发/超时/每日限流、RAG 与上下文压缩参数；Embedding、OCR、语音转文字和图片生成支持独立启停、模型、价格、缓存价、预算、限流、测试和备用配置；同时展示服务器推荐、调用用量/费用、工具审计和知识库索引状态，并支持全库/单文档重建。
- 本轮补充原生存储管理：新增 `NativeAdminStorageApi` 与 `NativeAdminStorageScreen`，并将 `/admin/storage` 从运营页面分流为独立原生页面；完成 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，APK 输出为 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。生产接口在未携带登录令牌时返回预期 `401`；当前 `adb devices` 没有连接设备，因此本轮没有宣称安装、冷启动或页面截图已验证。登录后的超级管理员验收仍需设备重新连接后执行。

## 备份管理本轮补充

- 新增独立原生备份页和真实 API，后台及系统概况均可进入 `/admin/system/backups`，限定超级管理员；策略包含自动备份、执行时间、时区状态、本地留存 1–365 天、远端留存 1–3650 天、OSS/R2 参数和凭据保留/清除，连接测试仅针对已保存配置，不会覆盖未保存表单。
- 数据库备份支持立即生成并刷新、系统文件保存、单条/批量删除确认、校验结果与失败原因、恢复前检查及输入完整文件名确认；恢复成功时保留服务端警告，仅在接口返回扫描 ID 时提示存储检查已启动。
- 媒体任务支持发起、活动任务轮询和限高滚动详情，展示完整清单与日志；未配置远端服务的失败结果仍由服务端校验，不伪造备份成功。
- 配置包导出使用 `application/json` 保存窗口；导入只读取不超过 5 MB 的文件，先校验当前格式/版本，再展示配置覆盖范围、分类标签合并数量和加密密钥要求，用户确认前不调用导入接口；不会回显包内凭据。
- 验证结果：8 项单元测试全部通过，覆盖配置包范围/敏感信息不回显、异常条目、格式、版本、空数据、留存上限和聊天列表索引；Kotlin 编译、APK 构建和差异空白检查通过。最新 APK 已安装到 Android 11 实例并完成冷启动回归。生产配置导入、数据库恢复和备份删除均未执行。

## 聊天定位与搜索本轮补充

- 聊天消息定位现在会计入“读取更早消息”顶部操作行，避免懒加载开启时按消息数组下标滚动造成一行偏移；读取更早消息后按原消息 ID 恢复滚动锚点，避免新增历史记录把当前可见内容推走。
- 聊天搜索结果改为限高可滚动列表，不再只渲染前 8 条；服务端返回更多结果时可继续读取，选择任意结果都会复用消息上下文接口并显示 2 秒定位高亮。
- 验证结果：`compileDebugKotlin`、`testDebugUnitTest`、`assembleDebug` 通过；最新 APK 已成功安装到 `127.0.0.1:5555`（Android 11 实例），冷启动 `Status: ok`，首页 UI 层级读取正常，最近日志没有 `FATAL EXCEPTION`。由于模拟器当前没有有效登录会话，搜索结果、懒加载定位和置顶定位的真实聊天成功路径仍需登录后验收。

## 阅读历史与标题颜色本轮补充

- 发现页深链已按 PC 路由分流：普通用户的 `/articles` 进入文章模式，只展示文章；普通用户的 `/topics` 进入专题模式；`/collections` 进入合集模式；底部“发现”仍保持综合推荐模式。站点管理员打开 `/topics` 或 `/admin/topics` 时进入专题管理页。首次进入专题、合集或文章模式会强制重新读取对应分页接口；新增 `NativeDiscoveryVisibility` 单元测试，避免三类内容在深链入口中混合展示。本轮 APK 已安装到 `127.0.0.1:5555` 并完成冷启动首页回归；设备策略阻止了命令行直接注入 HTTPS 深链，因此三个入口的设备端页面切换仍需在模拟器浏览器或系统链接选择器中手动验收。
- 匿名话题的公开入口与管理入口已拆分：`/voices` 始终使用公开话题接口，即使当前账号是管理员；`/admin/voices` 使用独立管理目标，普通账号显示权限提示，不会降级为公开列表。新增纯函数测试覆盖公开、管理员和拒绝三种分流；管理入口在首次打开时仍需管理员会话验收。本轮 `testDebugUnitTest` 共 25 项通过、0 失败，Kotlin 编译、APK 构建、APK 安装和冷启动回归均成功。
- 修复首页“从一篇好文章开始”卡片的空点击回调：登录用户进入新文章编辑器，未登录用户进入登录流程。
- 原生写作工具栏新增取消链接：支持 Markdown 和 HTML 链接包装，保留显示文字及选区；选中链接文字或光标位于链接内部时可用，普通文本下按钮禁用。
- 后台入口对照检查确认管理首页卡片均对应原生分流目标；单独的 `/admin/backgrounds` 深链复用原生站点设置中的背景管理，不会落到浏览器回退。
- 修正 `/articles/reading?tab=history` 的原生路由映射，使其进入“阅读历史”而不是“稍后阅读”；收藏、点赞、未知参数的既有路由行为保持不变。
- 文章编辑页支持标题颜色输入和即时色块预览；颜色随自动/手动保存、版本快照、管理员/文章预览、正式阅读及离线内容序列化传递。预览只接受空值或六位十六进制颜色，非法内容不会写入 CSS。
- 新增单元测试覆盖阅读 tab 映射、标题颜色合法性、文章解析/预览安全，以及 Markdown/HTML 取消链接和选区保持。`testDebugUnitTest`、`compileDebugKotlin`、`assembleDebug` 成功；最新单测报告为 16 项通过、0 失败，APK 已生成于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。当前 `adb devices -l` 未列出设备，因此未安装本轮 APK，也未完成设备端写作入口、取消链接、编辑保存/重开、公开阅读和离线阅读回归。

### 设备验收步骤

1. 安装最新调试 APK，登录超级管理员，在“我的 → 个人工作台 → 后台管理 → 备份管理”进入；也可从“系统概况 → 备份管理”打开。普通账号不应看到管理写操作，直接访问时应显示权限提示。
2. 查看自动备份、时间、保留天数与现有 OSS/R2 状态；先不修改生产策略。输入不合法的留存天数后保存应显示错误，不应静默改成默认值。未保存表单时测试连接应提示先保存。
3. 点击数据库“立即备份”，完成后列表应即时出现新归档；点击校验查看真实状态，点击下载应打开系统保存窗口。只用本轮专用测试备份验证删除：点击删除先弹确认，取消不改变列表；批量删除也需确认。
4. 点击恢复，只执行恢复前检查；文件名未完整填写或检查失败时不可确认。生产库不要直接执行恢复，实际恢复成功路径需在隔离环境验证。
5. 点击配置包导出，系统窗口应保存为 JSON；选择该 JSON 导入，应先展示范围，点击取消不能更改配置。损坏 JSON、错误版本、无配置内容或超过 5 MB 文件应报错；实际覆盖导入需在隔离环境完成。
6. 若已配置 OSS/R2，保存后测试连接，再发起媒体备份；列表应自动更新活动状态，任务详情能滚动查看全部文件和日志。未配置时应显示服务端错误，不能显示完成。远端成功路径仍受 OSS/R2 配置条件限制。

## 写作 HTML 可视编辑本轮补充

- Android 编辑页现在提供“源码 / 可视编辑”切换。可视编辑通过受限 WebView 编辑白名单 HTML，支持粗体、斜体、下划线、删除线、标题、普通列表、任务列表、引用、链接、代码块语言选择、分割线，以及 WebView 内撤销/重做；源码模式保留原生完整写作工具栏。
- 本轮补齐任务列表跨编辑模式一致性：源码工具栏在 HTML 模式生成 PC/Tiptap 可识别的 `taskList/taskItem` 结构，可视 WebView 增加任务列表切换按钮并同步复选框勾选状态；清洗器统一 `data-checked` 与 `checked` 属性，预览和重新编辑不会丢失完成状态。同时补齐可视 WebView 的正文层级、字号、清除格式、积分资源、附件、AI 写作助手、取消链接、移除资源和已有代码块改语言入口；资源/附件/AI 结果会通过保存的 WebView 选区回插，仍走原生弹窗、上传接口和 HTML 白名单清洗。新增任务列表生成/状态同步及可视工具栏单测，当前 Android 单测共 23 项通过。最新 APK 已重新安装到 `127.0.0.1:5555`，冷启动无应用崩溃；真实选区插入、附件上传和 AI 供应商调用仍需登录账号与可用配置验收。
- Markdown 草稿进入可视编辑时会先通过现有 CommonMark 渲染器转换成 HTML，再切换正文格式为 HTML；这是明确的格式转换，后续保存按 HTML 正文处理。编辑内容经 Jsoup 白名单净化后才进入 Compose 草稿/自动保存状态；粘贴采用纯文本，禁用文件和网络访问，危险标签、脚本、事件属性和危险 URL 不会被保留。
- HTML 正文清洗器补充保留浏览器格式命令生成的 `b`、`i`、`del` 和 `strike` 标签，防止视觉编辑后这些格式在保存或预览时退化为纯文本。
- 本轮新增 HTML 页面净化及浏览器格式标签单测；`testDebugUnitTest` 共 21 项通过、0 失败，`compileDebugKotlin` 和 `assembleDebug` 成功。APK 已生成，但 `adb devices -l` 当前无在线设备；因此可视编辑输入、格式按钮、粘贴、草稿自动保存和重开尚未完成模拟器验收。
- 后续设备验收：分别以 Markdown 和 HTML 新建草稿；Markdown 点击“可视编辑并转为 HTML”，确认标题/段落/列表/表格预览保持；在 HTML 可视模式测试粗体、标题、列表、代码语言、链接和撤销/重做；粘贴含脚本/事件属性的 HTML 片段并确认只作为纯文本插入；等待自动保存后返回草稿列表重新打开，确认格式和正文仍在。再切回源码模式核对 HTML 与预览。

## Android 建议与举报治理续接

- 公开建议首页预览、列表、详情和随机关键词无匹配状态已在 BlueStacks Android 11 验证；本轮测试未登录，未创建或修改生产建议数据。线上正向搜索“撒旦”返回 1 条，无匹配词返回 0 条。
- 本轮补齐建议私有模式：原生 API 接入 `/suggestions/mine`、`/suggestions/inbox`、状态更新和管理员回复；建议页使用公开/我的/管理收件箱模式切换，管理收件箱仅超级管理员会话显示。`testDebugUnitTest`、`compileDebugKotlin` 和 `assembleDebug` 已通过，最新 APK 已安装到 `127.0.0.1:5555` 并完成冷启动；当前模拟器没有有效登录会话，因此我的建议、收件箱以及真实状态/回复写操作尚未使用生产账号执行。
- 举报中心现在包含“举报队列”“规则统计”“规则与自动化”视图。统计和规则命中只读；自动规则、回复模板、处理时限与提醒保存/删除受超级管理员权限控制，删除有确认。举报处理和批量处理支持套用已启用且状态匹配的回复模板。
- `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 均通过，现有单测 21 项通过；最新 APK 已安装在 `127.0.0.1:5555`，冷启动成功，Logcat 无应用 `FATAL EXCEPTION`。模拟器没有有效管理员会话，故统计真实数据、403 权限边界以及配置保存/删除仍待管理员账号验收；本轮没有更改线上治理配置。

## 公开建议搜索本轮补充

- 首页公开建议预览、建议列表和详情已接入真实线上数据；提交成功后会直接进入新建议详情。列表搜索按标题/正文查询，输入时防抖并回到第一页，清除关键词可恢复全量列表；请求代次保护避免较慢的旧查询覆盖最新结果。
- 线上正向查询验证：关键词“撒旦”返回 1 条；随机不存在的关键词返回 0 条。Android 11 模拟器中已验证首页建议预览、打开详情、“查看全部”进入列表，以及随机词搜索显示“公开建议 · 0 条”和“没有匹配的建议。”；本轮没有登录或创建/修改建议数据。
- 本轮设备：BlueStacks Android 11，`127.0.0.1:5555`。空结果路径在设备上通过 UI hierarchy 确认；单元测试报告合计 21 项、0 失败。建议提交、私有反馈搜索和管理员回复仍需有效登录账号验收。

## 共享移动端输入样式本轮补充

- `HlovetUi` 新增统一的 `fieldColors()` 令牌，集中管理玻璃输入框的容器透明度、焦点/非焦点边框、标签、光标和禁用态颜色。
- 登录、写作、搜索、资源、社交、集成以及管理后台页面的重复输入框颜色实现已改为复用该令牌；资源和社区仍可通过参数保留语义焦点色，默认视觉保持不变。
- 本轮通过 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`；23 项 Android 单测通过。调试 APK 已重新安装到 `127.0.0.1:5555`，冷启动和登录页 UI 层级读取正常，Logcat 未发现应用 `FATAL EXCEPTION`。
- 当前仍需有效账号才能继续验收登录后的写操作、双账号聊天/通话、管理员操作和外部 AI/FCM 服务；本轮没有执行线上部署。

## 发现页个性化推荐补充

- Android 发现页在登录后接入 `/discovery/recommendations?batch=`，展示专题、合集、作者和群聊推荐，以及服务端返回的推荐理由；未登录状态显示登录入口，不请求个性化接口。
- 推荐项支持刷新下一批、标记“不感兴趣”、专题/合集/作者订阅；群聊推荐支持申请加入并填写备注，已加入群聊可直接打开会话。专题、合集和作者分别复用现有详情、社交订阅和群聊接口。
- 本轮新增推荐类型/理由解析单测。真实推荐数据、订阅、反馈和入群申请仍需使用有效登录会话验收，避免将无会话的空状态误判为线上功能通过。

## 文章附件管理本轮补充

- API 新增 `DELETE /articles/:id/attachments/:attachmentId`，沿用文章编辑权限校验；删除时同时清理附件数据库记录和服务器存储文件。
- Android 编辑页在编辑已有文章时读取附件列表，支持移除单个附件；Markdown 图片/链接、HTML 图片/音频/视频/文件链接中的对应引用会同步删除，其他正文保持不变。
- 本轮通过 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 API `nest build`；Android 单测共 34 项通过，APK 已安装到 `127.0.0.1:5555` 并冷启动成功，前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。
- 当前模拟器没有有效登录会话，因此附件上传、按权限删除、服务端存储文件清理和重新打开文章的真实业务路径仍需登录后验收；本轮没有执行线上附件删除或部署。

## 文章正文阅读渲染本轮补充

- Android 文章详情的 Markdown/HTML 正文不再降级为普通文本，新增受限 `WebView` 渲染：标题、段落、表格、任务列表、代码块语言、引用、链接、图片、音频、视频和积分资源区块按正文结构展示；Markdown 的 CommonMark 任务列表会统一转换为站内 `taskList/taskItem` 结构。
- 正文 HTML 继续经过 Jsoup 白名单清洗，禁止脚本、事件属性、危险 URL、文件访问和跨文件访问；正文媒体请求复用账号隔离的 32 MB 本地媒体缓存，图片点击后使用原生预览弹窗。
- 本轮通过 `:prototype:testDebugUnitTest`（37 项通过）、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`；APK 已安装到 `127.0.0.1:5555`，冷启动前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。
- 当前模拟器没有有效登录会话，受保护文章、登录后离线保存的正文媒体和真实图片预览仍需后续用账号验收；本轮未执行线上部署或文章写操作。
- 运行时回归中发现 Android 11 模拟器的 GPU WebView 合成会触发 RenderThread `SIGTRAP`，正文 WebView 已切换软件渲染层；使用公开文章 `test260909`（长 HTML/代码内容）验证后，正文区域可以完整撑开并滚动，未再发生崩溃。

## 站点设置背景预览本轮补充

- Android 站点设置中的背景管理已补齐点击预览：背景缩略图和列表行都可打开统一玻璃风格预览弹窗，预览支持关闭、使用当前背景和删除确认；删除与使用仍由服务端超级管理员权限和当前背景规则最终校验。
- `/admin/backgrounds` 继续复用 `/admin/settings` 的原生背景管理，不再回退到网页；未登录访问仍停留在原生登录门槛。
- 本轮通过 `:prototype:testDebugUnitTest`（38 项通过、0 失败）、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`；最新 APK 为 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`，已安装到 `127.0.0.1:5555`，冷启动无应用崩溃。
- 由于当前没有有效应用管理员会话，本轮只完成未登录门槛和构建/启动验证，未执行背景使用或删除等线上写操作；后台背景预览、使用和删除仍需登录超级管理员后验收。

## 文章申诉本轮补充

- 普通用户在“我的文章”中遇到受限文章时可以打开申诉弹窗，填写不超过 1000 字的申诉理由并提交到真实接口；提交成功后显示等待管理员处理，失败会保留当前输入并提示原因。
- 管理员在 `/admin/articles` 的文章检查器中可以查看该文章的申诉记录、申诉理由和处理状态，并通过“通过申诉”或“驳回申诉”填写处理说明；处理成功后会刷新文章状态和申诉列表。
- Android API 已接入 `POST /articles/:id/appeals`、`GET /articles/admin/appeals` 和 `PATCH /articles/admin/appeals/:id`，文章/作者嵌套字段缺失时使用安全默认值，不会因列表数据不完整崩溃。
- 本轮新增 3 项申诉解析单测和 2 项文章举报输入单测，完整 `:prototype:testDebugUnitTest` 共 43 项通过，`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均通过；最新 APK 已安装到 `127.0.0.1:5555`，冷启动前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。
- Android 构建暂使用 Kotlin 1.9 语言级别兼容模式；当前 Kotlin 2.1 K2 对超大 `MainActivity.kt` 做全量 FIR 分析时会超过本机可用堆，兼容模式不改变业务 API，且已通过同一套编译、单测和 APK 验证。
- 当前模拟器没有有效普通用户或管理员会话，因此真实申诉提交、管理员通过/驳回及文章状态变化仍需登录后验收；本轮未执行线上申诉写操作。

## 文章中心统计本轮补充

- Android 个人页的“内容管理”现在读取与 PC 文章中心相同的统计接口：未登录使用 `/articles/center/summary`，登录后使用 `/articles/visible/center/summary`，不会把无权查看的文章计入发现、收藏、点赞、稍后读和阅读历史。
- “我的文章”“我的收藏”“我点赞的”“稍后阅读”“阅读历史”和“我的订阅”入口会显示服务端返回的当前数量；统计接口失败时仍保留原有入口，不会阻塞个人页打开。
- 新增中心统计解析测试，覆盖完整字段和缺省字段；本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 均通过，共 45 项单测通过。
- 最新调试 APK 已安装到 `127.0.0.1:5555`，冷启动进入 `MainActivity`，个人页未登录空状态可正常展示，Logcat 未发现应用 `FATAL EXCEPTION`；登录后的可见数量仍需有效账号验收。

## 文章模板权限与预览本轮补充

- Android 文章模板管理现在与 PC 保持一致：创建和编辑模板会保存标题颜色、可见范围和指定角色；新增“指定角色”选项，并在保存前要求至少选择一个角色，避免模板套用后丢失文章访问限制。
- 模板管理页读取真实角色列表；角色接口暂时不可用时仍可正常查看和编辑非角色限制模板，不会阻塞模板列表。
- 模板详情弹窗改为复用文章预览 WebView，按 Markdown/HTML 渲染正文并应用标题颜色，同时展示可见范围和角色信息；预览继续禁用脚本、网络和文件访问，并沿用正文 HTML 清洗规则。
- 本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 均通过；最新 APK 已安装到 `127.0.0.1:5555`，冷启动进入 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。模板创建、角色限制保存和详情预览的真实成功路径仍需有效登录账号验收。

## 账号安全本轮补充

- Android 隐私与数据页的“登录保护”已接入账号安全提醒开关：登录提醒、邮件提醒、新设备提醒均通过 `PATCH /auth/me/security/preferences` 保存；邮件服务未启用时邮件提醒显示为不可用并保持关闭。
- 可信设备列表已支持确认后取消信任，调用 `DELETE /auth/me/security/trusted-devices/:deviceId`；成功后立即从本地列表移除，取消当前设备信任时保留当前会话并明确提示下次登录需要重新验证。
- `NativePrivacyApi` 已解析服务端 `mailServiceEnabled`，可信设备显示 IP 和最近使用时间，列表不再只截取前 5 条。
- 本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 均通过；最新 APK 已安装到 `127.0.0.1:5555` 并冷启动到 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。当前模拟器没有有效登录会话，开关保存、邮件服务禁用态和取消设备信任仍需登录后端到端验收。

## 公开主页设置本轮补充

- Android 编辑个人资料页已补齐 PC 端公开主页设置：好友申请接收范围、陌生私信策略、群聊邀请策略、站内搜索开关、公开字段开关，以及代表文章和代表合集选择。
- 代表文章从 `/articles/mine?status=published` 读取，代表合集从 `/discovery/collections/mine` 读取；保存时将 `pinnedArticleId` 和 `pinnedCollectionId` 一并提交到 `/discovery/profile/settings`，选择“暂不设置”会明确发送 `null`。
- 本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 均通过；最新 APK 已安装到 `127.0.0.1:5555` 并冷启动到 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。真实账号下的策略保存和公开主页展示结果仍需登录后验收。

## 账号外观与登录恢复本轮补充

- Android 个人资料外观编辑已与账号外观模型对齐：主题预设、卡片透明度、磨砂程度、磨砂透明度、强调色、卡片底色、主文字、辅助文字和磨砂颜色均可编辑；颜色输入统一校验为 `#RRGGBB`，错误值不会提交，输入行显示实时色块。
- 登录页的“忘记密码”现在直接进入原生找回流程，不再把用户送到浏览器；原生流程支持站点策略、人机验证、发送找回邮件、邮件中的 Android 深链重置和过期/一次性 token 错误，邮件仍保留网页备用链接。
- 本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 均通过；APK 已安装到 `127.0.0.1:5555`，模拟器冷启动无应用 `FATAL EXCEPTION`。通过 UI hierarchy 验证登录页进入“找回密码”后显示邮箱、人机验证和“发送重置邮件”，未启动外部浏览器。
- 当前没有有效登录会话，因此外观保存、密码找回邮件发送和深链重置成功路径仍需使用测试账号及邮件环境验收；本轮未执行线上账号写操作。

## Android 外观校验回归本轮补充

- 个人资料外观编辑使用统一的 `#RRGGBB` 校验函数，界面实时错误提示和保存前校验共用同一规则，避免显示端允许的颜色被保存端拒绝，或非法 CSS 文本进入账号外观配置。
- 新增合法大小写、缺少 `#`、颜色位数错误、CSS 名称、空格和样式注入文本的单元测试；本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 均通过，共 47 项单测通过。
- APK 已安装到 `127.0.0.1:5555` 并冷启动进入 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`；当前模拟器无有效站内会话，因此外观保存成功路径仍需登录后验收。

## Android 账号语言偏好与 AI 语言链路本轮补充

- Android 个人资料编辑页新增账号级“界面语言”选择，支持中文和 English，并通过 `PATCH /auth/me/locale` 保存；保存成功后同步更新会话缓存，重新打开应用仍沿用账号偏好。
- AI 对话、创建文章草稿工具和文章助手会读取当前会话语言并传给真实 API；因此账号选择 English 时，已支持多语言的 AI 输出会按英文偏好生成。Android 原生页面的大部分固定文案仍是中文，尚未宣称完成完整 UI 国际化。
- 本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 均通过，共 50 项单测通过；APK 已安装到 `127.0.0.1:5555` 并冷启动进入首页，Logcat 未发现应用 `FATAL EXCEPTION`。
- 本轮需使用有效登录会话验收语言保存和 AI 返回语言；未登录时只完成编译级验证，不伪造线上写入结果。

## Android AI 消息跟随滚动本轮补充

- AI 对话消息区域现在只在用户原本位于列表底部时跟随新消息；用户查看历史消息时，发送或收到新回答不会强制把列表滚回底部。打开已有对话和新建对话仍会定位到最新消息。
- 新增空列表、底部和历史位置三种滚动策略单元测试；真实登录后的 AI 请求仍沿用账号权限和供应商配置，不改变接口行为。
- 本轮单测、Kotlin 编译和 APK 打包均通过，共 50 项单测通过；最新 APK 已安装到 `127.0.0.1:5555`，冷启动日志显示 `MainActivity` 正常展示且没有应用 `FATAL EXCEPTION`。没有有效登录会话时，真实 AI 历史滚动和回答流仍需登录账号验收。

## Android 离线账号 owner 稳定化本轮补充

- 离线文章、专题、合集和首页预览缓存不再以可修改的 `@username` 作为新数据的账号隔离键；登录账号现在优先使用不可变的 `user:<userId>` owner，避免修改用户名后离线内容看起来丢失或与旧账号混用。
- 首次恢复登录、正常登录以及资料修改用户名后，会把当前旧用户名索引和文件复制到稳定 owner；新索引写入成功后才删除旧文件，目标 owner 已有相同内容时会合并并去重，迁移可重复执行。媒体缓存继续使用既有大小上限策略，旧媒体文件允许自然淘汰，不做全量扫描迁移。
- 本轮新增 owner 规则单测；`:prototype:testDebugUnitTest` 共 53 项通过，`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均通过。最新 APK 已安装到 `127.0.0.1:5555`，冷启动前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。
- 当前模拟器没有有效登录会话，因此“修改用户名后仍能打开此前保存的离线文章/专题/合集”仍需使用一个已有离线数据的账号做一次真实验证；本轮没有清理或修改线上数据。

## Android 写作默认格式对齐本轮补充

- Android 新建文章和新建文章模板现在默认使用 HTML，与 PC 编辑器的新建默认值一致；已有文章、已有模板以及明确选择 Markdown 的内容不会被改写。
- 默认格式选择集中在 `nativeNewArticleContentFormat`，只接受 `html` 和 `markdown`，未知或空值回退到 HTML，避免新建流程因空模板格式产生跨端差异。
- 新增默认格式和显式格式保留单测；本轮 `:prototype:testDebugUnitTest` 共 55 项通过、0 失败，`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功。
- 最新调试 APK 已安装到 `127.0.0.1:5555`，冷启动前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`；真实登录后的新建、模板保存和文章重开仍需账号会话验收，本轮未执行线上写操作。

## Android 模板富文本本轮补充

- Android 新建模板的正文默认格式与 PC 新建编辑器对齐为 HTML；已有模板、已有文章以及明确选择 Markdown 的内容不会被强制改写。
- 新建文章、新建模板和已有 HTML 内容现在默认直接进入可视富文本编辑，与 PC 的默认编辑体验一致；已有 Markdown 内容继续进入源码模式，只有用户主动选择“可视编辑并转为 HTML”时才转换格式。
- 模板正文编辑与文章正文编辑共用 `NativeRichEditorWebView` 的工具栏和 HTML 清洗规则，避免模板编辑和正式文章编辑出现两套代码块、任务列表或资源区块行为。
- 模板编辑器的 Markdown 模式用于直接编辑源码；切换到“可视编辑并转为 HTML”后，正文会转换成受限 HTML 并在 WebView 中编辑，切换回源码可继续修改 HTML。保存时仍提交模板接口的 `content` 与 `contentFormat` 字段。
- 已覆盖的模板编辑能力包括代码语言选择、代码块基础格式化、任务列表、链接、标题、列表、引用、分割线、撤销/重做和积分资源区块；上传附件和 AI 写作助手只在文章编辑页提供。
- 本轮 `:prototype:testDebugUnitTest` 共 56 项通过，`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功；APK 已安装至 `127.0.0.1:5555` 并完成冷启动，未发现应用 `FATAL EXCEPTION`。因当前模拟器没有有效站内登录会话，模板新建、编辑、保存、重开及套用模板仍需登录后验收。

## Android 代码语法高亮本轮补充

- Android 文章可视编辑、文章/模板预览、正式文章阅读和离线文章阅读统一使用 APK 内置的 `highlight.js 11.11.2`，覆盖编辑器提供的 HTML/XML、CSS、JavaScript/TypeScript、JSON、SQL、Python、Bash、Java、Go、C/C++、C#、PHP、Rust、YAML 和 Markdown；不依赖 CDN 或服务器运行资源。
- 可视编辑器不直接改写 `<code>` 的正文 DOM，而是使用只读镜像层显示 token 颜色；保存和选区导出时会移除镜像层及临时 class，服务端正文仍保持纯 `<pre data-language><code class="language-*">`，避免污染正文、破坏光标或重复高亮。
- 文章与模板共用的可视编辑器不再调用系统原生链接输入框，改为统一 `HlovetAlertDialog`；普通域名自动补 `https://`，HTTP(S)、邮箱和站内路径可用，不安全协议会在提交前拒绝，光标位于已有链接时可直接修改地址。
- 可视编辑器粘贴含 `- [ ]` / `- [x]` 的 Markdown 时会转成与 PC/Tiptap 一致的 `taskList/taskItem` HTML，普通文本仍按纯文本粘贴；转换复用正式阅读的任务列表规范化和 HTML 白名单，避免编辑、预览与发布后结构分叉。
- 本轮 `:prototype:testDebugUnitTest` 共 61 项通过，`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功；APK 已安装至 `127.0.0.1:5555`。通过 Android WebView 调试接口确认运行时已加载 `HlovetSyntax`：JavaScript 示例生成 `hljs-keyword` 和 `hljs-number` token，编辑镜像层存在而序列化结果不含高亮 span；公开文章详情和最新冷启动均正常，日志未发现应用 `FATAL EXCEPTION`、`SyntaxError` 或 `ReferenceError`。真实登录后的链接插入、任务列表粘贴、草稿保存与重开仍需账号会话验收。

## Android 统一弹窗样式本轮补充

- 普通确认、提示和表单弹窗统一改用共享 `HlovetAlertDialog`，覆盖用户端和管理端现有 101 个调用点；弹窗背景读取账号级卡片透明度，前景色、强调色、圆角和阴影统一使用 `HlovetUi` 令牌，不再由 Material 默认主题为各页面生成不同容器样式。
- 本次只统一弹窗容器材质，不改动各弹窗原有按钮、校验、保存、删除或加载逻辑；公告编辑、图片预览、文章预览等需要大空间的自定义弹窗继续保留自己的内部滚动和尺寸约束。
- 统一弹窗改动已通过 56 项单测、Kotlin 编译和 APK 打包；最新 APK 已安装到 `127.0.0.1:5555`。设备端实际打开离线内容的“全部清空”确认框检查了背景遮罩、玻璃透明度、圆角、标题、正文和危险按钮，随后使用系统返回键取消，没有删除 4 项既有离线内容；回归日志没有应用 `FATAL EXCEPTION`。

## Android 共享语言层本轮补充

- 新增共享 `NativeI18n` 语言层，支持中文以及 `en`、`en-US`、`en-GB` 等英文地区标记；底部导航、首页、发现、登录注册链路、消息列表与通知设置、聊天详情、个人中心和通用账号内容页已接入。
- 个人中心入口不再以中文显示文字作为点击分支，改为稳定动作与独立显示标签；切换 English 后，内容、账号隐私、积分资源、AI、帮助入口仍会打开原来的原生页面。
- 文章详情的离线保存、阅读统计、点赞收藏、稍后读、评论回复、附件、举报及积分资源区块，以及专题/合集详情的订阅、RSS 和离线保存已接入共享语言层；服务端返回的文章、评论与通知内容保持原文，不做客户端强制翻译。
- 本轮 `:prototype:testDebugUnitTest` 共 64 项通过、0 失败，`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功。最新 APK 已重新安装到 `127.0.0.1:5555` 的 Android 11 `Rvc64` 实例并冷启动，Logcat 未发现应用 `FATAL EXCEPTION`；账号语言保存及登录态页面仍需有效会话做完整中英文切换验收。
- 聊天详情的连接状态、搜索与定位、历史分页、附件和语音输入、@候选、置顶消息、消息操作与确认、会话设置、转发、群消息举报、语音/视频通话面板、消息气泡、附件下载和图片预览均已接入共享语言层；协议字段与服务端消息正文保持原值。改动通过 64 项单测、Kotlin 编译和 APK 打包，APK 已覆盖安装到 `127.0.0.1:5555` 并冷启动，Logcat 无应用崩溃；当前模拟器没有有效站内会话，因此真实聊天数据、操作结果和双语布局仍保留为登录态验收项。
- 合集浏览与管理页的搜索、分页、订阅、创建/编辑、封面选择、可见范围、文章收录与排序、删除确认和结果提示已接入共享语言层；服务端合集名称、说明、作者和文章标题保持原文。该页改动再次通过 64 项单测、Kotlin 编译和 APK 打包；真实创建、编辑、订阅和删除仍需有效登录会话验收。
- 我的文章管理页的状态筛选、创作数据、资源收益、发布计划、文章卡片、编辑/查看、下架、回收站、永久删除和受限申诉均已接入共享语言层；文章标题、分类、受限原因和服务端错误保持原文。改动通过 64 项单测、Kotlin 编译和 APK 打包；真实文章状态流转和申诉提交仍需有效登录会话验收。
- 隐私与数据页的邮箱/密码修改、注销、TOTP 绑定与解除、数据导出、屏蔽关系、登录提醒、可信设备、Passkey 管理、隐私操作记录及统一强验证弹窗均已接入共享语言层；Passkey、邮箱、密码、TOTP/恢复码验证方式和 6 位自动提交逻辑保持不变。改动通过 64 项单测、Kotlin 编译和 APK 打包；真实敏感写操作仍需有效登录会话及对应验证凭据验收。
- 登录设备页的会话列表、当前设备标记、单个/其他/全部设备退出和确认弹窗，以及个人资料编辑页的昵称、@username、头像、账号语言、主题外观、公开资料范围、互动策略和代表内容均已接入共享语言层；设备类型、策略 ID 和主题配置值保持原协议字段。两页改动通过 64 项单测、Kotlin 编译和 APK 打包；真实会话撤销和资料保存仍需有效登录会话验收。
- 群聊管理页的我的群聊、邀请与申请、群搜索、创建/编辑、申请加入、成员邀请、入群审批、群昵称、头像、角色、禁言、移除、黑名单、群主转让、封禁记录、退出和解散均已接入共享语言层；角色、状态和邀请策略继续使用服务端协议值。改动通过 64 项单测、Kotlin 编译和 APK 打包；当前模拟器没有有效站内会话，因此创建、邀请、审批、角色、禁言、拉黑、转让和解散仍需对应权限账号验收。
- AI 助手页的对话、引用来源、回答质量反馈、受控工具、文章草稿预览与确认、OCR、语音转文字、图片生成、媒体任务状态和结构化工具结果均已接入共享语言层；工具名、能力名、状态码、模型回答和引用内容继续保留服务端原值。改动通过 64 项单测、Kotlin 编译和 APK 打包；真实模型回答、草稿创建、媒体任务与费用记录仍需有效登录会话及对应 AI 供应商配置验收。
- 文章写作页的草稿列表、新建/编辑、自动与手动保存、发布检查、发布计划、附件、分类标签、可见范围、源码/可视编辑、格式工具、代码块、积分资源、AI 写作助手、本地预览、恢复草稿和版本历史均已接入共享语言层；内嵌 WebView 工具栏会按当前账号语言重新生成，文章正文、站点分类标签、角色名称和服务端校验内容保持原文。改动通过 64 项单测、Kotlin 编译和 APK 打包；真实保存发布、附件上传、AI 生成和版本恢复仍需有效登录会话及对应服务配置验收。
- 公告、问题反馈和意见建议页的列表、搜索、分页、详情、提交、回复、管理员进度操作、状态标签、加载/空/错误提示均已接入共享语言层；用户发布的公告、反馈和建议正文以及角色/状态协议值保持服务端原值。改动通过 64 项单测、Kotlin 编译和 APK 打包；未登录门槛及登录后的搜索/提交/回复/管理员更新仍需对应权限账号验收。

## Android 管理端语言覆盖本轮补充

- 集成管理页的只读 API 令牌、外部通知通道、6 位验证码、启停/撤销/删除确认、Google OAuth 管理和 Webhook 投递记录均接入共享中英文案层；权限键、Webhook 事件键、模型/接口返回的错误信息和用户配置内容保持原值。
- AI 配置页的全局模型、备用模型、供应商、模型拉取、API Key、缓存输入价格、并发/限流、RAG、上下文、质量指标、能力卡片、用量费用、工具审计和知识库索引均接入共享中英文案层；模型 ID、能力协议键、服务端状态和服务器返回的模型内容保持原值。
- 运营数据页的时间范围、汇总指标、图表、转化指标、排行标题、统计口径和补算流程按稳定指标 key 提供中英文显示；作者、文章、搜索词等排行业务内容不强制翻译。
- 本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均通过，单测为 64 项；最新调试 APK 已生成于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。本轮执行时 `adb devices -l` 没有在线设备，因此未安装 APK、未做冷启动或 Logcat 验收；上述管理员页面的真实 API 读写和登录态中英文布局仍需设备恢复在线及超级管理员会话后验证。

## Android 消息深链与通知入口本轮补充

- `/messages` 兼容入口现在同时解析 `conversation`、`conversationId`、`messageId`、`messageDeleted`、`friendshipId`、`groupApproval`、`joinRequest` 和 `report`；会话定位优先于其它参数，已删除消息优先提示并阻止跳转。
- 通知中的好友申请会进入好友与请求页；入群申请会进入群管理的邀请与申请页；群举报会打开对应群资料并展示待处理举报，支持处理并删除消息或驳回；普通通知仍按会话、文章评论和其它原生入口处理。
- 新增消息路由纯参数单测，覆盖会话别名、参数优先级、好友入口、入群申请/举报目标和删除标记；本轮 `:prototype:testDebugUnitTest` 共 69 项通过，`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功。当前设备状态仍需以 `adb devices -l` 为准，若无在线设备则不能宣称完成 APK 安装、冷启动、Logcat 或登录态真实验收。

## Android 用户文章列表分页本轮补充

- 我的文章、收藏、点赞、稍后阅读、阅读历史和订阅文章列表已统一支持关键词搜索、每页 12 条、加载更多和按文章 ID 去重；切换搜索词或状态筛选会从第一页重新读取，已加载内容不会因分页请求重复显示。
- `NativeArticleApi` 的相关列表请求支持可选 `search` 参数；列表容器统一使用 `GlassCard`，保留现有登录门槛、文章详情入口和服务端错误提示。
- 本轮 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 均通过，`git diff --check` 通过。设备当前未连接，因此搜索、加载更多和登录态文章操作仍需安装 APK 后在真实账号上验收。

## Android 管理端语言覆盖续接本轮补充（2026-10-10）

- 补齐群聊管理、存储管理、资源与积分、门户内容管理四个后台页面的中英文界面文案；筛选项、状态标签、权限门槛、空/加载/错误提示、确认弹窗、表单标签和操作按钮均根据当前账号语言动态显示。
- 同步修正 AI 配置中的 API Key 提示、缓存/备用价格标签，运营与质量中的审计周期和质量检查按钮，安全管理中的邮件/验证码/风险筛选，站点设置中的通知开关，以及已注销账号和违规作者的统计文案；服务端返回的文章、用户名、模型 ID、权限键和业务内容保持原值。
- 先修复违规作者页一处嵌套字符串模板造成的 Kotlin 语法错误，再完成本轮文案修改；最终 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 均通过，当前单测 43 项通过，APK 输出为 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 本轮 `adb devices -l` 没有在线设备，因此尚未安装 APK、冷启动或进入登录后的后台页面验证；下一步需设备恢复后重点检查 English 下的后台入口、群聊、存储、资源、门户、AI 配置和安全筛选布局，以及超级管理员真实 API 读写权限。

## Android 公告详情与搜索历史本轮补充（2026-10-10）

- 公告详情深链现在直接按公告 ID 请求详情，不再依赖当前分页列表是否已经包含目标公告；搜索结果、通知和 `/announcements/{id}` 入口都能打开同一条详情。
- 公告详情复用统一文章正文渲染能力，支持 Markdown/HTML、标题、列表、任务列表、表格、代码块、图片预览、附件下载和本地媒体缓存；公告确认操作仍沿用服务端权限和接口。
- 全站搜索的已登录用户可以删除单条搜索历史，调用 `DELETE /search/history/{id}` 后立即从当前列表移除；清空全部记录的行为保持不变。
- 增加 HTML/Markdown 内容格式检测单元测试，并完成公告深链、公告富文本渲染和单条搜索历史删除的代码级回归。
- 本轮补齐原生全站搜索页的中英文固定文案，包括搜索范围、排序、分类、结果分组、分页、空/错误状态、历史记录确认和删除操作；文章标题、用户名、分类名、公告正文等服务端业务内容继续保持原文。
- 本轮实际执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`，72 个单元测试全部通过，APK 已生成于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`；本轮 `adb devices -l` 为空，因此只确认构建通过，未宣称 APK 安装、冷启动、公告详情、媒体缓存或登录态写操作已完成设备验证。

## Android 用户语言覆盖续接（2026-10-10）

- 好友与请求页的标题、标签、搜索、好友/陌生消息请求、接受/拒绝、屏蔽/解除屏蔽、弹窗和操作反馈已接入共享中英文案层。
- 资源中心、积分明细、兑换记录和资源收益页的目录筛选、状态、分页、下载/重试、空状态、统计和错误提示已接入共享中英文案层；资源标题、作者、事件类型和服务端返回内容保持原文。
- 站内导航和工具中心的搜索、收藏、首页快捷方式、排序、保存上限和空/错误状态已接入共享中英文案层。
- 文章模板页的列表、新建/编辑/删除、可见范围、角色限制、Markdown/HTML 编辑、积分资源插入、预览和恢复操作已接入共享中英文案层。
- 公开个人主页的订阅、站外订阅、好友申请、消息请求、拉黑、统计、代表内容和分页提示已接入共享中英文案层；聊天 Socket 断线、消息发送和消息操作的默认错误提示同步跟随当前语言。
- 专题管理页的创建/编辑/删除、封面上传、可见范围、角色选择、文章收录排序、预览和空/错误状态已接入共享中英文案层。
- 本轮实际回归 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`，72 个单元测试通过，APK 已更新于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`；`git diff --check` 通过。当前 `adb devices -l` 仍为空，以上改动尚未完成设备安装、冷启动和登录态真实验收。

## Android 用户语言覆盖续接（2026-10-10，工作台与管理辅助页）

- 补齐举报记录、系统概况、匿名话题、个人工作台和首次兴趣选择页的固定中英文案；标题、按钮、加载/空/错误状态、筛选项、举报状态与原因、系统指标标签、备份状态、工作台统计和匿名话题操作会跟随账号语言切换。
- 服务端返回的文章标题、用户名、群组名称、评论正文、错误详情、模型/状态协议值和业务内容保持原文，不把业务数据误当成界面文案翻译。
- 本轮 `:prototype:testDebugUnitTest` 共 72 项通过，失败 0，错误 0；`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功。APK 输出为 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`，`git diff --check` 通过。
- 本轮执行时 SDK 内 `adb` 可用但 `adb devices -l` 没有在线设备，因此未安装 APK、未做冷启动、Logcat 或登录态中英文布局验收；恢复设备并准备有效会话后，应重点检查上述五个页面的 English 文案、长文本布局和真实 API 状态显示。

## Android 用户语言覆盖续接（2026-10-10，主路由与公共状态反馈）

- 主路由中的通知权限、深链错误、删除消息/评论拦截、登录失效、公开内容加载、群聊/RSS 打开失败、管理模块未移植提示，以及文章/专题/合集打开失败的备用文案均接入共享中英文案层。
- 公共预览页重试按钮、注册验证码发送失败、发现页推荐/搜索失败、合集封面和聊天附件上传限制、录音文件/语音大小错误、系统附件打开失败提示同步接入当前语言；服务端返回的错误详情仍保留原文，便于定位真实接口问题。
- 发现页的“推荐/热门/最新/文章/专题/合集”等值继续作为稳定路由状态键保留，只有显示标签走语言层，避免翻译后破坏筛选和接口参数。
- 本轮重新执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`，72 个单元测试通过，Kotlin 编译与 APK 打包成功；APK 输出为 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- `adb devices -l` 当前为空，因此本轮没有宣称 APK 安装、冷启动、英文界面截图或登录态真实 API 验收；设备恢复后应重点回归深链错误、通知权限、离线/加载失败状态和附件错误提示。

## Android 富文本 HTML 粘贴本轮补充（2026-10-10）

- 原生富文本编辑器现在会读取剪贴板的 `text/html`，经过现有 HTML 白名单清洗后保留标题、段落、粗体、列表、链接、代码块等安全结构；事件属性、脚本、危险链接和不支持的容器会被移除。
- 剪贴板 HTML 中的复选框列表会归一化为与 PC/文章正文一致的任务列表结构；没有可用 HTML 时仍按原有 Markdown 任务列表或纯文本路径处理。HTML 与纯文本内容均设置大小上限，避免一次性向 WebView-JS 桥传输过大内容。
- 本轮新增 HTML 粘贴、任务列表归一化、危险标记清洗和纯文本回退单测；`:prototype:testDebugUnitTest` 共 74 项通过，`:prototype:compileDebugKotlin` 与 `:prototype:assembleDebug` 均成功，`git diff --check` 通过。
- 当前 `adb devices -l` 为空，未完成设备端真实粘贴交互验收。剪贴板图片/文件直接上传和拖放上传仍是下一项差异，暂未通过 Base64 一次性传输实现，以避免大文件造成 WebView-JS 桥内存或 IPC 压力。

## Android 富文本剪贴板附件与拖放本轮补充（2026-10-10）

- 富文本编辑器现在识别剪贴板中的图片/文件，使用 WebView `FileReader` 分块传给原生，再复用文章附件上传 API；单文件上限 10 MiB、单次最多 10 个文件，多个粘贴事件在 WebView 侧排队，避免同时占用多份原生缓冲。
- 编辑器支持从文件管理器拖入 URI，原生申请临时拖放权限后复用现有文件读取和上传流程，并在上传结束后释放权限；模板编辑器未提供附件上传回调，因此仍保持原有行为。
- 普通 HTML、Markdown 任务列表和纯文本粘贴的优先级不变；剪贴板文件读取失败时，首次文件事件回退到 HTML/文本粘贴，避免用户粘贴文字后内容消失。
- 本轮增加 WebView 桥接契约断言；`:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功。当前 `adb devices -l` 仍为空，剪贴板文件、拖放授权、真实附件上传和正文插入仍需设备端登录态验收。

## Android 后台路由覆盖续接（2026-10-10）

- 后台首页点击与站内深链现在共用同一套管理路由映射；`/admin/backgrounds` 会复用站点设置页中的全站背景管理，不再落入“管理模块暂未移植”提示，`/admin/settings` 和背景入口的权限门槛保持一致。
- 新增后台入口覆盖测试：逐项检查后台首页标记为已实现的入口都能解析到原生 `AccountTarget`，并覆盖本地化路径、尾部斜杠、系统备份/运营子页面和未知路径拒绝分流。
- 本轮重新执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`，共 78 项单元测试通过，失败 0，错误 0；`git diff --check` 通过。最新 APK 输出为 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 当前 `adb devices -l` 为空，尝试连接 `127.0.0.1:5555` 也没有在线设备，因此本轮未安装 APK、未做冷启动、后台登录态 API 读写或富文本剪贴板/拖放上传的设备验收；这些仍需模拟器恢复在线后按验收清单执行。

## Android 登录安全链路续接（2026-10-10）

- 新设备邮箱验证现在接入 `/auth/login/device-verification/resend`，密码登录、通行密钥登录和 Google 关联触发的新设备验证共用同一套重发按钮、服务端冷却倒计时、旧验证码清空和成功/失败提示；新增响应解析单测覆盖 challenge token 回退和非法冷却值。
- Android 登录策略现在读取服务端 Turnstile 登录开关和失败阈值；服务端返回 428 后才展示人机验证，提交 token 后继续原密码登录流程，不修改服务端安全策略。
- TOTP 登录补齐与 PC 一致的身份验证器/恢复码切换，恢复码支持 6 位字母数字并自动转为大写，验证接口仍由服务端负责一次性消费和权限校验。
- 本轮 `:prototype:testDebugUnitTest` 共 80 项通过，失败 0，错误 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `git diff --check` 均通过。最新 APK 输出为 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 本轮已启动 BlueStacks Rvc64 实例并恢复 `127.0.0.1:5555` ADB 在线；安装、冷启动和登录态新设备重发/TOTP/Turnstile 真实路径仍需在设备上使用相应账号与服务配置继续验收，不能仅凭构建结果宣称全部通过。

## Android 验证码组件统一与构建验收（2026-10-10）

- 新增共享 `HlovetCodeInput` 六格验证码组件，登录、新设备验证、TOTP/恢复码、Google 关联验证、隐私验证和外部通知通道验证码统一复用；支持字母数字过滤、恢复码自动大写、粘贴、指定格编辑、禁用状态和满 6 位自动提交。
- 新增验证码过滤与 Compose 六格组件测试；本轮 `:prototype:testDebugUnitTest` 共 83 项通过，失败 0，错误 0；`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功，`git diff --check` 通过。
- 本轮执行 `:prototype:connectedDebugAndroidTest` 时，BlueStacks `Rvc64` 在设备服务探测阶段被 `ddmlib` 置为 `offline`，Gradle 两次都只启动了 0 项仪器测试并失败；这不是测试断言失败，也不能据此宣称六格组件已完成设备端交互验收。
- 最新调试 APK 已生成于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`，并已通过 `adb install -r` 安装到 `127.0.0.1:5555`；手工冷启动 `MainActivity` 成功，Logcat 未发现 `FATAL EXCEPTION`。登录页 UI dump 与截图确认注册入口、彩色 Passkey 图标和彩色 Google 图标均存在；TOTP/恢复码和隐私验证的真实输入行为仍需在设备服务稳定后单独验收。

## Android 管理员权限对齐补充（2026-10-10）

- 对照 PC 端 `isSiteManager` 权限规则，修正专题管理 `/admin/topics` 和匿名话题管理 `/admin/voices`：站点管理员和超级管理员都能看到并进入，AI、站点设置等超级管理员入口仍只对超级管理员显示。
- 新增权限可见性单测；本轮 `:prototype:testDebugUnitTest` 共 84 项通过，失败 0，错误 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `git diff --check` 均通过。
- 最新 APK 已安装到 BlueStacks `Rvc64` 的 `127.0.0.1:5555`，冷启动前台为 `xyz.hlovet.portal.prototype/.MainActivity`，Logcat 未发现 `FATAL EXCEPTION`。Gradle/直接 `am instrument` 的 Compose 仪器测试仍受该 BlueStacks 实例在测试 APK 安装或服务探测后掉线影响，尚未产生有效测试用例结果。

## Android 后台专题返回栈对齐（2026-10-10）

- `/admin/topics` 现在使用独立的 `AdminTopics` 路由目标，专题管理页返回时回到后台首页；普通用户 `/topics` 仍使用普通专题管理目标并返回原来的账号上下文，避免后台入口误退出整个管理流程。
- 新增后台专题目标回归测试；本轮 `:prototype:testDebugUnitTest` 共 85 项通过，失败 0，错误 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `git diff --check` 均通过。
- 最新 APK 已重新安装到 `127.0.0.1:5555` 并冷启动，前台为 `MainActivity`，Logcat 未发现 `FATAL EXCEPTION`。后台专题真实管理员会话下的页面内容和返回点击仍需账号态验收。

## Android 系统管理返回栈对齐（2026-10-10）

- 系统概况、备份管理、运营与质量、存储管理现在区分“从后台首页进入”和“从系统概况进入”两种来源：从后台首页进入时返回后台首页，从系统概况进入子页时返回系统概况；系统概况从个人工作台进入时返回个人工作台。
- 页面切换和深链清理时会同时重置后台来源标记，避免上一次入口影响下一次系统子页返回。
- 本轮 `:prototype:testDebugUnitTest` 共 85 项通过，失败 0，错误 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `git diff --check` 均通过。最新 APK 已安装到 `127.0.0.1:5555`，冷启动前台为 `MainActivity`，Logcat 无 `FATAL EXCEPTION`。

## Android 动态详情返回上下文补充（2026-10-10）

- 文章、专题和合集详情现在保留进入来源：从发现、离线、个人文章、订阅、资源、专题管理、举报、AI 来源等列表进入文章后返回原列表；从专题/合集进入文章后返回原详情；从文章进入作者主页后返回原文章。
- 管理员文章预览和写作编辑器也保留来源：从文章管理或违规作者预览后返回原管理页，从我的文章编辑后返回文章列表，从模板使用模板后返回模板页；直接通过深链打开时仍返回主界面。
- 统一清理详情、个人主页、编辑器和管理员预览状态，避免上一次深链或登录门槛残留到下一次入口。
- 本轮 `:prototype:testDebugUnitTest` 共 85 项通过，失败 0，错误 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `git diff --check` 均通过。APK 已安装到 `127.0.0.1:5555`，冷启动前台为 `MainActivity`，Logcat 未发现 `FATAL EXCEPTION`。
- 真实账号下的列表进入详情、返回来源、编辑保存/发布和管理员预览写操作仍需按账号权限继续验收；Compose 仪器测试仍受 BlueStacks 测试 APK 探测后掉线限制，不能据此宣称通过。

## Android 富文本任务快捷输入补充（2026-10-10）

- 对齐 PC/Tiptap 的编辑体验：在 Android 可视 HTML 编辑器中直接输入 `- [ ]` 或 `- [x]` 后按空格，会把当前空行转换为任务列表，并保留勾选状态；如果 WebView 已经先把 `- ` 转成普通列表，也能继续识别剩余的 `[ ]` 标记。
- 快捷转换只消费触发转换的空格事件，不再把空格重复插入正文；转换后光标会落在任务项内容区域，任务列表按钮、粘贴 Markdown 和源码/预览路径保持原有行为。
- 本轮通过 `:prototype:testDebugUnitTest --rerun-tasks`：85 项单元测试通过、0 失败、0 错误；`:prototype:compileDebugKotlin` 与 `:prototype:assembleDebug` 同步成功，`git diff --check` 通过。
- 最新调试 APK 已安装到 `127.0.0.1:5555` 的 Android 11 模拟器并完成冷启动，前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。真实登录后打开写作页的键盘输入、自动保存和发布仍需账号会话验收。

## Android 富文本嵌套任务列表补充（2026-10-10）

- 对齐 PC 端 `TaskItem.configure({ nested: true })`：光标位于任务项时按 `Tab` 会把当前项移入上一项的子任务列表，按 `Shift+Tab` 会移回上一级；没有可执行的层级变化时不拦截系统按键。
- 缩进和反缩进只移动当前任务项，不改写勾选状态或其它任务项正文，并继续使用 `data-type="taskList"`、`data-type="taskItem"` 和 `data-checked` 结构。
- 富文本桥接契约测试已覆盖快捷输入和嵌套任务列表分支；本轮实际执行 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks`，85 项单元测试通过、0 失败、0 错误，Kotlin 编译和 APK 打包成功。
- 最新 APK 已安装到 `127.0.0.1:5555` 并完成冷启动，前台为 `xyz.hlovet.portal.prototype/.MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。真实登录后写作页中的键盘输入、Tab/Shift+Tab、自动保存和发布仍需账号会话验收。

## Android 匿名登录入口设备冒烟验证（2026-10-10）

- 在 `127.0.0.1:5555` 上从首页进入“我的”，登录页可以正常打开；页面显示彩色 Passkey、Google 登录入口、注册账号和找回账号入口。
- 从登录页进入注册页后，设备 UI 层可以读取用户名、昵称、邮箱、六格邮箱验证码、密码、确认密码和注册按钮；注册配置会通过真实接口加载，未执行实际账号创建。
- 返回登录页点击 Passkey 入口后应用仍停留在 `MainActivity`，未出现应用 `FATAL EXCEPTION`；Passkey/Google 的成功登录、新设备二次验证和注册写操作仍需对应服务配置与有效账号验收。

## Android 仪器测试设备服务状态（2026-10-10）

- 本轮重试 `:prototype:connectedDebugAndroidTest --rerun-tasks` 时设备最初显示在线，但在 Gradle/`ddmlib` 执行设备服务探测时断开；日志为 `Starting 0 tests`、`No services running` 和 `device offline`，因此没有产生任何测试用例断言结果。
- 该失败属于 BlueStacks ADB/`ddmlib` 连接问题，不代表测试失败，也不能把它记为仪器测试通过；单元测试 85 项通过、APK 构建和手工冷启动证据保持有效。待设备服务稳定后再重跑仪器测试。

## Android 主题透明度与设备回归（2026-10-10）

- 修正 Android 主题应用逻辑：站点配置的 `glassTintAlpha=0` 现在保持完全透明，不再被原生端强制提升到 12%，与 PC 端 `theme-preferences.ts` 的语义一致；其它透明度仍按 0-100 范围归一化。
- 新增主题透明度归一化回归测试，覆盖 0、普通值和超范围值；本轮 `:prototype:testDebugUnitTest` 共 86 项通过，失败 0，错误 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `git diff --check` 均通过。
- 最新 APK 已安装到 BlueStacks `127.0.0.1:5555` 并冷启动；首页背景图、半透明内容卡片、首页内容和底部导航均已实际渲染，Logcat 未发现 `FATAL EXCEPTION`。设备端 Compose 仪器测试仍需单独处理 BlueStacks 在 `ddmlib` 服务探测阶段掉线的问题。

## Android 仪器测试重试结果（2026-10-10）

- 在 ADB 临时恢复在线后重试 `:prototype:connectedDebugAndroidTest --rerun-tasks`；Gradle 在查询设备服务时收到 BlueStacks 的异常服务输出，随后设备转为 `offline`，日志为 `Starting 0 tests`、`No services running`，因此本次没有任何仪器测试用例真正启动。
- 该结果只说明测试基础设施不可用，不代表 Compose 断言失败，也不改变 86 项 JVM 单元测试、APK 构建和手工冷启动的有效结果；后续需要稳定的 Android Emulator/BlueStacks ADB 服务后再执行仪器测试。

## Android 原生入口路由冒烟（2026-10-10）

- 从当前 PC `apps/web/src/app` 页面目录动态收集静态入口，并补充文章、专题、合集、用户和公告动态入口；使用最新调试 APK 逐项通过显式 `MainActivity` Intent 打开。
- 共检查 67 个入口，未发现 `FATAL EXCEPTION`；登录、权限门槛、公开详情和管理入口均能交给原生 Activity 处理，最后一次冷启动也通过。该结果验证的是入口分流与稳定性，不替代登录态写操作和第三方服务端到端验收。

## Android 富文本编辑器 parity 续接（2026-10-11）

- 源码模式的代码语言选择现在与 PC 行为一致：光标或选区位于已有 Markdown/HTML 代码块内时，选择语言会更新当前代码块的围栏、`data-language` 和 `language-*` 类名；只有不在代码块内时才插入新代码块。
- HTML 代码块改语言时保留已编码的代码正文、其它属性和选区偏移；Markdown 代码块保留换行风格；弹窗会标记当前代码语言。
- 文章模板编辑器不再显示 PC 模板页没有提供的附件上传和 AI 助手按钮，避免出现点击无回调的无效工具；普通文章编辑器默认继续显示这两个工具。
- 新增代码语言更新和模板工具栏契约测试；本轮 `:prototype:testDebugUnitTest --rerun-tasks` 通过，构建与 APK 打包通过。最新 APK 已安装到 `127.0.0.1:5555` 并冷启动，前台为 `MainActivity`，Logcat 未发现 `FATAL EXCEPTION`。
- 代码块真实触控、模板登录态保存和发布仍需要在有有效账号会话时继续验收；本轮未宣称 Compose 仪器测试通过。

## Android 通知账号隔离续接（2026-10-11）

- 前台轮询通知和可选 FCM 回调的已见记录改用不可变用户 ID 作为 owner key，与离线内容缓存保持同一账号隔离规则；用户修改 `@username` 后不会重新播报旧通知，也不会把旧用户名的通知去重状态误用于另一账号。
- 新增改名后 owner key 稳定性回归测试；`:prototype:testDebugUnitTest` 共 95 项通过，失败 0，错误 0。对应 APK 已完成编译、打包、安装和冷启动回归，首页 UI 文案正常，Logcat 未发现应用 `FATAL EXCEPTION`。

## Android 聊天 Socket 重新认证补充（2026-10-11）

- 聊天 Socket 现在处理服务端 `chat:reauthenticate` 事件：收到 access token 重新认证要求后，通过主 Activity 复用共享 refresh token 刷新队列，避免聊天连接和全局通话连接同时刷新时产生竞争。
- 刷新成功后在原 Socket 连接上发送 `chat:authenticate`，不重建聊天/通话连接，尽量保持当前会话、消息流和进行中的通话；刷新后的会话与站点外观配置同步保存到本地。
- 刷新或原地认证失败时显示明确的重新登录提示，并清理进行中的认证回调状态，避免重复处理同一事件。
- 本轮 `:prototype:testDebugUnitTest --rerun-tasks` 共 95 项通过，失败 0，错误 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `git diff --check` 均通过。最新调试 APK 已安装到 `127.0.0.1:5555` 并完成冷启动，前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。
- 尚未在真实 access token 到期、双账号聊天长连接和通话进行中的场景完成端到端验收；BlueStacks 的 Compose 仪器测试仍受 ADB/ddmlib 服务探测后掉线影响，不能据此宣称仪器测试通过。

## Android 背景上传与文件读取续接（2026-10-11）

- 背景图选择链路与 PC/API 统一为单张 30 MB、单次最多 5 张；原生文件选择器不再把超过 5 张的选择静默截断，超出批次会明确提示并且不会开始读取或上传。
- 原生上传读取改为带上限的分块读取：已知大小和未知大小的 `content://` 文档都会在超过上限时提前终止，避免 `readBytes()` 无界读取占用过多内存；文章附件读取也复用该限制读取器。
- 新增背景批次校验和流式读取单测；本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 共 104 项单元测试通过、失败 0、错误 0，Kotlin 编译和 APK 打包成功。最新 APK 已安装到 `emulator-5554`，冷启动前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。
- 本轮仍未宣称登录态背景管理、真实 30 MB 文件选择、上传、启用/删除写操作已完成设备端验收；这些需要有效超级管理员会话和实际文件由用户继续验证。

## Android 运营数据展示对齐（2026-10-11）

- 对照 PC `/admin/analytics`，原生运营数据页补齐匿名话题、资源交易两组趋势图；概览从原来的 12 个指标扩展为接口提供的完整 25 个指标，覆盖停用账号、登录风险、匿名互动、通知创建/已读/打开、兴趣引导和资源积分待入账/已到账等数据。
- 90 天筛选不再被原生图表静默截断为最近 30 天，趋势图现在使用当前选择的完整 7/30/90 天范围；新增指标键集合回归测试，确保无重复且覆盖 PC 指标。
- 本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 共 105 项单元测试通过、失败 0、错误 0；最新 APK 已安装到 `emulator-5554`，冷启动前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。

## Android 离线缓存占用展示补充（2026-10-11）

- 离线阅读页的占用概览现在分开显示已保存内容正文、共享媒体缓存和媒体文件数量；媒体缓存明确标注与聊天、AI 结果共用，并显示 32 MB 上限，避免把正文 JSON 大小误认为全部本地占用。
- 刷新、删除单条离线内容和清空全部离线内容后都会同步重新读取媒体缓存概览；该统计只读取应用私有目录，不访问服务器，也不会因为打开离线页产生网络请求。
- 本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 通过，105 项单元测试失败 0、错误 0；APK 已安装到 `emulator-5554`，冷启动和未登录“我的 → 离线阅读”页面冒烟通过，实际 UI 读取到媒体缓存占用与上限，Logcat 崩溃缓冲区为空。

## Android 隐私验证成功态补充（2026-10-11）

- 隐私与数据页的邮箱验证码、TOTP/恢复码和当前密码验证在敏感操作成功后统一关闭验证弹窗、清空本次验证状态、刷新卡片数据并显示成功提示；TOTP 绑定仍保留“验证成功后录入验证器密钥”的后续步骤。
- 本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 共 105 项单元测试通过、失败 0、错误 0；APK 已覆盖安装到 `emulator-5554` 并冷启动，前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。由于当前模拟器没有有效登录会话，敏感写操作仍需账号验证凭据做端到端验收。

## Android 账号邮箱验证入口补充（2026-10-11）

- 隐私与数据页的“登录保护”现在补齐 PC 端账号安全中的未验证邮箱流程：读取邮箱验证状态和邮件服务状态，支持发送验证码、60 秒重发倒计时、6 格验证码输入、填满自动确认、错误提示和验证成功后的即时状态更新。
- 对应接口为 `/auth/me/email-verification/send` 和 `/auth/me/email-verification/confirm`；邮件服务关闭或邮箱已经验证时不会显示发送入口。
- 本轮 APK 已通过 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks`，105 项单元测试失败 0、错误 0，并安装到 `emulator-5554` 冷启动验证。真实邮件发送、验证码确认仍需可用邮件服务和登录账号验收。

## Android 站点背景与外观同步补充（2026-10-11）

- 首页启动时现在先读取公开接口 `/backgrounds/active`，有已启用的上传背景时优先使用它；没有活动背景时才回退到站点设置中的 `defaultBackgroundUrl`，并分别正确解析 API 路径和站点静态资源路径。
- 站点主题的卡片透明度、磨砂程度、磨砂色和磨砂透明度在推荐主题下也会读取服务端配置；只有 `custom` 主题才覆盖自定义前景色、强调色、文字色和卡片表面色，保持与 PC 端主题规则一致。
- 本轮新增背景地址和主题解析回归测试；`testDebugUnitTest` 共 109 项通过、失败 0、错误 0，`compileDebugKotlin` 与 `assembleDebug` 均成功。最新 APK 已安装到 `emulator-5554`，冷启动首页实际显示当前服务器活动背景，Logcat 未发现应用 `FATAL EXCEPTION`。
- 修复首页数据加载完成后无条件应用站点默认主题的问题：未登录时使用站点默认外观，登录后始终保留当前账号的主题、卡片透明度和磨砂配置，刷新首页或断网回退到缓存时也不再覆盖账号外观。

## Android 账号安全事件展示补充（2026-10-11）

- 对照 PC 端账号安全面板，隐私与数据页的“登录保护”现在会展示最近 5 条安全事件，包含风险级别标记、事件类型、服务端摘要和发生时间；没有事件时显示明确空状态。
- 原生端继续复用 `/auth/me/security` 返回的真实事件数据，不新增独立的假数据或缓存分支；事件类型保留未知值的服务端摘要，便于后端扩展新事件类型。
- 新增安全事件本地化标签回归测试；本轮 `:prototype:testDebugUnitTest` 共 111 项通过，失败 0，错误 0，`compileDebugKotlin`、`assembleDebug` 和 `git diff --check` 均通过。
- 最新调试 APK 已安装到 `emulator-5554` 并完成冷启动，前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`；登录后的真实安全事件展示仍需使用有效账号打开“我的 → 隐私与数据”验收。

## Android 媒体占位文案国际化补充（2026-10-11）

- 文章图片预览标题、关闭按钮、图片加载中和图片不可用状态现在统一使用 `NativeI18n`；媒体文件读取器的默认文件名也随界面语言切换，英文界面不再因为这些状态回退到中文。
- 新增中英文媒体占位文案回归测试；本轮 `:prototype:testDebugUnitTest` 共 112 项通过，失败 0，错误 0，`compileDebugKotlin`、`assembleDebug` 和 `git diff --check` 均通过。
- 最新调试 APK 已覆盖安装到 `emulator-5554` 并完成冷启动，前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`；需要登录或外部服务的文章图片、附件和 AI 媒体真实请求仍按原验收条件执行。

## Android 认证回调与展示组件续接（2026-10-11）

- 补齐 Google 登录和密码找回的冷启动深链分流：`hlovet-native://auth/google`、`https://5200918.xyz/native-auth/google`、`hlovet-native://auth/password-reset` 以及邮件网页备用链接都会先进入原生登录流程；解析器也会防御性识别 `www` 变体，但当前自动 App Link 只验证主域名；Google 回调会消费一次性结果，密码重置会进入设置新密码页面；缺少或无效 token 会显示明确错误，不会静默回到首页。
- 深链解析只接受受信任的 HTTPS 主域名、固定认证路径和 `hlovet-native` 认证 host，拒绝 HTTP、陌生域名、伪造 host、用户信息、异常端口和错误路径；普通 `/forgot-password` 页面仍保留原来的申请找回流程。
- 分类、文章状态和社区状态等只读标记统一使用不可点击的 `HlovetBadge`，避免把展示标签暴露成无效按钮，同时统一圆角、最小高度、内边距和省略规则。
- 新增认证深链解析回归测试和徽章无点击行为的 Compose 测试；本轮 `:prototype:testDebugUnitTest` 共 119 项通过、失败 0、错误 0、跳过 0，`:prototype:compileDebugKotlin`、`:prototype:assembleDebug`、`:prototype:assembleDebugAndroidTest` 和 `git diff --check` 均通过。
- 主域名的 Manifest、数字资产声明和链接解析已对齐；当前线上 `5200918.xyz/.well-known/assetlinks.json` 返回正常且声明的是旧 TWA 包 `xyz.hlovet.portal`，原生预览包 `xyz.hlovet.portal.prototype` 仍会显示系统链接选择器，这是包名/签名尚未切换到生产包的预期结果。`www` 当前 TLS 握手失败，不能视为可用 App Link；启用前需要先补齐证书、资产声明和正式原生包签名。
- 最新调试 APK 位于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。本轮执行时 `adb devices -l` 没有可用设备，未进行安装、冷启动或仪器测试；待模拟器/BlueStacks ADB 恢复后，需要重点验证 Google 回调、密码重置链接和登录页标记展示。

## Android Google OAuth 失败回调验收（2026-10-11）

- 服务端会先读取 Redis 中的 OAuth state，仅当 state 标记为 `nativeRedirect: "hlovet-native"` 时，Google 授权失败或取消才回跳原生认证地址；网页 OAuth state 和无效/过期 state 继续回到网页登录页，避免错误状态被错误分流。
- 原生端读取 `error`/`error_description` 后直接在登录页显示错误并消费回调状态，不会拿空 token 请求 `/auth/oauth/result`；成功回调仍按一次性 token 进入登录、设备验证或 Google 账号关联流程。
- API 全量测试为 55 个套件、378 个测试全部通过；Android JVM 测试为 120 个、失败 0、错误 0；Debug APK 与 AndroidTest APK 构建成功。
- 使用 BlueStacks 自带 `HD-Adb` 安装最新 Debug APK 并冷启动，前台为 `xyz.hlovet.portal.prototype/.MainActivity`；注入 `hlovet-native://auth/google?error=access_denied` 后，UI 层显示 `access_denied`，Logcat 未发现应用 `FATAL EXCEPTION`。
- 仍待真实 Google 浏览器授权取消/失败、成功登录、已有邮箱关联以及新设备验证的完整端到端验收；需要可用 Google 配置和有效站内账号，不能用深链注入替代真实 OAuth 验收。

## Android 原生迁移连续回归（2026-10-11）

- API 全量回归再次通过：55 个测试套件、378 个测试全部通过；`nest build` 未受本轮原生 OAuth 改动影响。
- Android JVM 回归通过：23 个测试套件、120 个测试全部通过，失败 0、错误 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 AndroidTest APK 构建均成功，最新 APK 为 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 统一 SDK ADB 后，BlueStacks `Rvc64` 通过 `127.0.0.1:5555` 恢复在线；最新 APK 已覆盖安装并冷启动，前台为 `xyz.hlovet.portal.prototype/.MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。UI hierarchy 确认登录页显示注册账号、Passkey 和 Google 登录入口。
- 注入 `hlovet-native://auth/google?error=access_denied&error_description=User%20cancelled` 后，原生登录页保留并显示 `access_denied`，没有回首页，也没有发起空 token 登录请求。
- `:prototype:connectedDebugAndroidTest` 仍被 BlueStacks 的服务探测兼容问题阻塞：测试设备在插件初始化阶段变为 `offline`，最终启动 0 个仪器测试；这不是业务测试断言失败，不能记录为仪器测试通过。
- 真实 Google 浏览器授权成功/取消、Passkey、登录后二次验证、文章/聊天写操作、双设备通话、FCM、AI 外部供应商和 OSS/R2 仍需相应账号、设备或服务配置验收。

## Android 公开深链入口回归（2026-10-11）

- 使用显式原生 Activity 逐一发送 `/`、`/articles`、`/topics`、`/collections`、`/search?q=test260909`、`/announcements`、`/feedback`、`/suggestions`、`/voices`、`/nav`、`/tools`、`/install`、`/offline`、`/ai`、`/dashboard`、`/articles/write`、`/profile` 和 `/articles/resources` 18 个入口。
- 18 个入口均返回 `Status: ok`，前台保持 `xyz.hlovet.portal.prototype/.MainActivity`；最后一个资源中心页面的 UI hierarchy 显示“资源中心”、登录门槛、搜索框、筛选项和真实资源列表，未登录权限边界按预期展示。
- 本轮设备端 Logcat 未发现 `FATAL EXCEPTION` 或原生进程崩溃；这项回归证明的是公开入口分流和未登录门槛，不替代登录态写操作、真实第三方服务和双设备功能验收。

## Android 受保护入口门槛回归（2026-10-11）

- 无会话状态下逐一打开合集、我的文章、隐私与数据、消息定位、文章写作、AI 助手、个人工作台、兑换记录和后台管理 9 个入口。
- 9 个入口均显示原生 `登录 HLOVET` 登录页，并保留 Passkey 登录入口；没有跳回网页，也没有出现应用崩溃。
- 这项回归只证明登录门槛和入口分流正确；登录后的真实会话恢复、表单写入、权限拒绝和第三方服务仍需有效账号及对应配置继续验收。

## Android 离线深链回退补充（2026-10-11）

- 站内文章、专题和合集链接在网络请求失败时现在会按当前账号读取本地已保存副本；文章保留原来的评论定位参数，专题和合集继续进入统一离线详情页，互动按钮仍明确提示需要网络。
- 这条回退覆盖通知、站内导航、搜索结果和系统分享等最终交给 `MainActivity` 的原生入口，不改变服务端权限判断；没有对应本地副本时仍显示原始加载错误，不会把未保存内容伪造成离线可用。
- 本轮通过 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`，当前 Android 单元测试共 120 项通过；Debug APK 已成功安装到在线的 BlueStacks `127.0.0.1:5555` 并完成冷启动，Logcat 未发现应用 `FATAL EXCEPTION`。
- 当前设备命令行对带 `am start` 深链参数的调用被本机安全策略拦截，因此本轮未重复执行逐项深链脚本；上一轮 67 个公开、受保护、认证和管理入口的回归结果仍然有效。真实断网后从通知/分享链接读取已保存副本，仍需在设备上按验收步骤复测。

## Android 仪器测试设备服务重试（2026-10-11）

- 本轮 `:prototype:assembleDebugAndroidTest` 成功，说明 AndroidTest APK 和测试代码仍可编译。
- 随后执行 `:prototype:connectedDebugAndroidTest --rerun-tasks` 时，BlueStacks 在 Gradle/ddmlib 查询设备服务阶段返回异常的 `Found services:`，之后设备变为 `offline`；任务最终显示 `Starting 0 tests`，没有任何仪器测试断言真正执行。
- 该结果继续归类为 BlueStacks ADB 服务兼容性阻塞，不代表 `HlovetBadgeTest` 或 `HlovetCodeInputTest` 失败；需要 Android Emulator 或修复后的 BlueStacks ADB 服务后，才能把两项 Compose 仪器测试纳入有效回归证据。

## Android 站点来源配置（2026-10-11）

- 原生端的 API 请求地址仍通过 `previewApiBaseUrl` 配置；相对媒体、站内深链、Turnstile 基址和 OAuth/密码回调统一从同一站点来源派生，不再把当前生产域名散落写死在路由逻辑中。App Links 构建会同时声明站点主机名和对应的 `www` 主机名，两者都需要发布正式签名对应的 `assetlinks.json` 才能免选择器打开原生客户端。
- 当 API 与网页不在同一域名时，可额外传入 `previewPortalBaseUrl`。构建脚本会据此生成 Android App Links 的主机名和 `asset_statements` 声明。
- 这只解决 APK 内的来源配置；新服务器仍需要发布 `/.well-known/assetlinks.json`，并填入正式包名及正式签名指纹，才能让 HTTPS 分享链接自动进入原生客户端。

## Android 认证公开入口回归（2026-10-11）

- 通过 `/register`、`/forgot-password` 和 `/login` 深链检查认证页面：注册入口显示“注册账号”，找回入口显示“找回密码”，登录页同时保留注册入口。
- 三个入口均在原生 `MainActivity` 内展示，没有打开网页备用页；Google/Passkey 的真实成功路径和邮件服务仍需外部配置及有效账号验证。

## Android App Links 双主机声明（2026-10-11）

- 构建清单现在会同时声明 `previewPortalBaseUrl` 对应的主机名和对应的 `www` 主机名，覆盖站内页面、Google 回调和退订链接，避免用户通过另一种常用主机名访问时回退到浏览器选择器。
- `asset_statements` 同时列出两个主机名的 `/.well-known/assetlinks.json`；自定义构建使用 `app.example.com` 验证了两个主机名和两个声明地址都写入合并 Manifest。
- 默认生产配置已重新构建、安装到 `127.0.0.1:5555` 并冷启动；前台为 `xyz.hlovet.portal.prototype/.MainActivity`，最近日志没有应用 `FATAL EXCEPTION`。默认配置单元测试 121 项全部通过。

## Android 原生组件仪器测试（2026-10-11）

- `:prototype:assembleDebugAndroidTest` 成功生成主 APK 和 AndroidTest APK。Gradle 的 `connectedDebugAndroidTest` 仍会因 BlueStacks 与 SDK ADB 服务版本不一致，在设备能力探测阶段报 `Found services:` 并启动 0 个测试；该结果不是测试断言失败。
- 使用 BlueStacks 自带的 `HD-Adb.exe` 直接安装两个 APK 并调用 `AndroidJUnitRunner`，完整执行 5 项仪器测试，包含徽章无点击行为、六格验证码尺寸、前导零、恢复码字母替换和禁用输入，结果为 `OK (5 tests)`。
- 测试结束后再次冷启动应用，前台为 `xyz.hlovet.portal.prototype/.MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。这项结果只覆盖共享组件，不替代有效账号、双设备和第三方服务验收。

## Android 深链与未登录门槛复测（2026-10-11）

- 使用最新调试 APK 在 BlueStacks Android 11（`emulator-5554`）上，通过显式 `MainActivity` Intent 复测 18 个公开入口：`/`、`/articles`、`/topics`、`/collections`、`/search`、`/announcements`、`/feedback`、`/suggestions`、`/voices`、`/nav`、`/tools`、`/install`、`/offline`、`/ai`、`/dashboard`、`/articles/write`、`/profile` 和 `/articles/resources`。
- 文章、专题、合集入口分别选中对应发现模式；搜索、公告、建议、匿名话题、导航、工具、安装、离线和资源中心均进入原生页面。资源中心等待完整加载后展示了真实资源列表，而不是只显示加载占位。
- 无会话复测文章管理、隐私与数据、消息、积分和后台入口：受保护入口统一显示原生登录页并保留 Passkey、Google 和注册入口；`/messages` 按设计显示原生消息页和登录提示，不回退到网页。
- 认证深链 `/register`、`/forgot-password`、`hlovet-native://auth/google?error=access_denied` 和空密码重置 token 均进入对应原生流程；Google 取消错误会显示在登录页，空重置 token 明确提示链接无效，不会静默进入首页。
- 本轮没有使用账号、没有写入业务数据，也没有伪造 Google/Passkey 成功结果；设备端没有发现应用 `FATAL EXCEPTION`。登录后的写操作、双账号通话、真实 OAuth/Passkey、FCM 和外部 AI 服务仍需有效账号或外部配置验收。

## Android 代码格式化引擎统一（2026-10-11）

- 源码模式和可视 HTML 编辑器现在共用 APK 内置的离线格式化引擎，不再使用会误改字符串内容的正则切分；支持 HTML/XML、CSS、JavaScript/TypeScript、JSON、SQL、Java、YAML 和 Markdown，XML 会映射到 HTML 格式化器。
- 格式化结果只在用户显式点击“格式化”后写回当前代码块；空代码、语法错误、不支持的语言、超过 200 KB 和引擎不可用都会显示对应提示，不会覆盖原文。模板编辑器也复用同一套可视编辑回调。
- 本轮实际通过 Node 离线包验证 JSON、JavaScript、HTML、XML、SQL、Java 和非法 JSON；`:prototype:testDebugUnitTest` 通过，累计 121 项测试无失败；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 通过，APK 已安装到 `emulator-5554`，冷启动、写作入口和 Logcat 检查未发现应用 `FATAL EXCEPTION`。可视编辑器真实代码块选中、格式化回写和草稿保存仍需有效登录会话验收。
- 新增可重复脚本 `apps/android/tools/test-code-formatter.mjs`，实际覆盖 10 种语言和 4 种失败边界；执行结果为 `offline formatter contract passed: 10 languages + 4 failure cases`。

## Android 输入框设计令牌收口（2026-10-11）

- 群聊创建/编辑/入群申请/成员搜索/群昵称、好友申请/陌生人消息、专题编辑和公开主页编辑中的输入框已统一接入 `HlovetUi.fieldColors()`，不再回落到 Material 默认边框和底色；相关组件继续读取用户外观配置。
- 变更通过 `:prototype:testDebugUnitTest` 和 `:prototype:assembleDebug`，测试结果 121 项通过、0 失败；新 APK 已安装到 `emulator-5554`，冷启动 UI 可读且 Logcat 无 `FATAL EXCEPTION`。

## Android 本地格式化器的渲染保护与设备验证边界（2026-10-11）

- 隐藏的格式化 WebView 现在与文章正文 WebView 一样强制使用软件渲染，并使用调用页面的 Activity context，规避 Android 11 模拟器硬件合成导致的 renderer 崩溃；超时仍会回收 WebView，不会阻塞编辑器。
- 新增 `NativeCodeFormatterTest`，在标准 Android Emulator 或真机上会实际覆盖 APK 内置 JS 的成功和失败结果；该测试在当前 BlueStacks Rvc64 环境暂时标记为跳过，因为启动包含 WebView 的 instrumentation 会让模拟器重启，不能把该环境故障当作格式化断言通过。
- 当前可重复证据：Node 离线契约为 10 种语言加 4 个失败边界；Android JVM 单测 121 项通过；`assembleDebug` 与 `assembleDebugAndroidTest` 通过；主 APK 冷启动前台为 `MainActivity`，Logcat 未发现应用 `FATAL EXCEPTION`。已有共享 Compose 仪器测试 5 项曾在同一设备的无 WebView 场景通过；格式化 WebView 的设备级成功路径仍需标准 Android Emulator/真机复测。

## Android WebView 渲染保护统一（2026-10-11）

- 对照正文 WebView 的实际崩溃证据，文章预览、可视编辑器、Turnstile 人机验证和本地代码格式化器现在统一使用软件渲染；这样同类 HTML/JavaScript 容器不会因页面是否处在半透明玻璃层上而采用不同的渲染策略。
- 变更通过 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`；121 项 JVM 单测全部通过。最新 APK 已覆盖安装到 `emulator-5554` 并冷启动，前台为 `MainActivity`，最近 Logcat 没有应用 `FATAL EXCEPTION`。可视编辑器真实登录态输入、预览和格式化回写仍需账号会话验收。

## Android HTML 切换列表保真回归（2026-10-11）

- HTML 切回 Markdown 时现在保留有序列表的 `start` 起始编号，不会把例如 `3. ...` 强制重排成 `1. ...`；HTML 白名单同步保留安全的 `ol[start]` 属性。
- 任务列表中的嵌套 `ul`/`ol` 会从任务正文中正确拆出并按 Markdown 缩进写回，避免嵌套内容贴到顶层或丢失；普通列表、任务列表、嵌套列表的勾选状态和代码语言仍保持原有转换规则。
- 新增回归覆盖：任务列表嵌套、从 3 开始的有序列表、标题/内联格式/链接/图片、代码语言、积分资源区块、表格和不安全 HTML 清理。`:prototype:testDebugUnitTest --rerun-tasks` 实际结果为 125 项通过、0 失败、0 错误；`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug --rerun-tasks` 均成功。
- 本轮构建产物为 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。随后使用 BlueStacks 自带的 `HD-Adb` 覆盖安装到 `emulator-5554`，冷启动前台为 `xyz.hlovet.portal.prototype/.MainActivity`；首页真实读取并渲染当前服务器内容、背景图和玻璃卡片，最近 Logcat 未发现应用 `FATAL EXCEPTION`。Firebase Messaging 仅报告外部 Installations 服务暂不可用，不影响本次应用启动；真实后台推送仍需 Firebase 配置后验收。

## Android 写作页未保存离开保护（2026-10-11）

- 写作页顶部返回、底部返回和 Android 系统返回现在共用同一套未保存修改确认；没有未保存修改时直接返回，有未保存修改时提供“保存并返回”和“放弃并返回”。
- “保存并返回”复用现有手动保存接口，保存失败会保留编辑页和错误提示；“放弃并返回”只清除当前账号与文章对应的本机草稿，不会删除服务端已经保存的文章或草稿。
- 本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 实际结果为 125 项通过、0 失败、0 错误，`git diff --check` 通过。最新 Debug APK 已生成于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 本轮执行时 BlueStacks/Android Emulator 没有在线设备，因此没有宣称安装、冷启动或 UI 点击验证；下一次设备在线时需重点验证新建文章输入内容后分别点击顶部返回、底部返回和系统返回，确认三者都出现同一确认弹窗。

## Android 账号寄语与 PC 文案一致性（2026-10-11）

- Android 个人中心的账号寄语现在完整复用 PC 端的 32 条开头和 32 条结尾，共 1024 种稳定组合；同一账号由账号 ID、用户名和加入时间决定组合，不会因刷新或切换语言随机变化。
- 加入 HLOVET、相伴时长和账号寄语均从真实资料摘要渲染，并支持中文/英文显示；新增目录数量单测，避免后续只补一部分文案。
- 本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 成功，测试报告为 129 项通过、0 失败、0 错误；`git diff --check` 通过。最新 Debug APK 位于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 本轮构建后未检测到 BlueStacks/Android Emulator 在线设备，因此没有进行安装、冷启动或个人中心点击验证；设备恢复在线后需确认真实账号的加入时间、相伴时长和寄语显示，并切换语言确认只改变语言、不改变寄语组合。

## Android 文章管理旧入口对齐（2026-10-11）

- 修正 `/articles/manage` 的原生深链映射：PC 端该地址实际复用管理员文章管理页，Android 现在进入 `AdminArticles`；`/articles/mine` 和 `/profile/articles` 仍进入普通用户的“我的文章”。管理员权限仍由原生入口和服务端共同校验，普通账号不会因此获得管理能力。
- 新增路径单测覆盖中文/英文前缀与尾部斜杠；本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 成功，测试报告为 130 项通过、0 失败、0 错误；`git diff --check` 通过。
- 本轮设备列表为空，未进行安装、管理员登录或页面点击验收；设备在线后需用管理员账号从 `/articles/manage` 验证进入管理员文章列表，并用普通账号确认服务端拒绝管理接口。

## Android 管理文章页举报对照补齐（2026-10-11）

- 管理文章页现在复用举报中心的真实队列接口，按当前选中文章展示文章举报和评论举报记录；待处理记录支持驳回、保留处理、屏蔽内容和删除内容，处理反馈通过相同的文章/评论举报 PATCH 接口提交。
- 处理语义与 PC 和原生举报中心保持一致：驳回写入 `rejected`，其它处理写入 `resolved`，屏蔽/删除分别把目标内容更新为 `blocked`/`deleted`；空记录时文章举报和评论举报标题也分别正确显示。
- 新增 4 项动作映射单测；本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 通过，Android JVM 单测共 134 项通过、失败 0、错误 0、跳过 0，`git diff --check` 通过。Debug APK 位于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 本轮未完成管理员页面端上点击验收：当前 ADB 服务在 SDK 平台工具 41 与 BlueStacks 客户端 36 之间版本不一致，且 `127.0.0.1:5555` 未监听；需要设备恢复在线后使用管理员账号验证举报列表读取、四种处理动作和服务端结果刷新。

## Android 用户内容深链筛选对齐（2026-10-11）

- `/articles/mine` 和 `/profile/articles` 现在会读取 PC 链接中的 `status`、`q` 参数，进入原生“我的文章”后保持对应状态筛选和搜索词；仅接受草稿、已发布、已下架、受限、回收站五种状态，未知值回退到全部。
- `/articles/subscriptions` 现在会读取 `sort=unread` 或 `sort=popular`，进入原生订阅动态后保持未读或热度排序；未知值回退到最新。返回页面时会清理深链参数，普通个人中心入口不会继承上一次深链筛选。
- 新增路由参数归一化单测；本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 通过，Android JVM 单测共 136 项通过、失败 0、错误 0、跳过 0，`git diff --check` 通过。Debug APK 位于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 当前 ADB 设备列表为空，因此本轮未进行安装和端上点击验收；设备恢复后需分别打开带 `status=deleted&q=...` 的我的文章链接，以及带 `sort=unread` 的订阅动态链接，确认筛选初始状态和返回后的普通入口状态。

## Android 合集入口默认视图对齐（2026-10-11）

- `/articles/collections` 现在默认进入“浏览合集”，与 PC 端公开合集入口一致；个人中心“我的合集”仍进入“我的合集”。返回后会清理入口视图状态，避免下次从普通入口继承上一次的筛选视图。
- 新增 `normalizeNativeCollectionView()` 及路由视图单测，非法或缺失视图值会回退为浏览合集。
- 本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 成功，测试报告为 137 项通过、0 失败、0 错误、0 跳过；`git diff --check` 通过。最新 Debug APK 位于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 当前 ADB 设备列表为空，本轮未进行安装、冷启动或 UI 点击验收；设备恢复后需分别从 `/articles/collections` 和个人中心“我的合集”进入，确认默认视图不同且返回后不会继承上一次入口状态。

## Android PC 页面入口覆盖审计（2026-10-11）

- 对照 `apps/web/src/app` 的页面入口复核了认证、首页、发现、文章中心、专题/合集、公告、用户主页、消息、资源、AI、匿名话题、个人中心和全部管理后台路径；动态文章、专题、合集、用户、公告和退订链接也都有原生解析分支。
- 本轮未发现新的页面路径会误落到“管理模块暂未移植”或网页回退；`/admin/backgrounds` 继续复用站点设置的原生背景管理，`/admin/topics` 与 `/topics` 的管理/公开入口保持分离。
- 入口覆盖审计属于代码级检查，不替代登录后的权限、写操作、真实 OAuth/Passkey、双账号通话、FCM、AI 供应商和 OSS/R2 验收。当前 ADB 设备列表为空，因此这些端上路径本轮没有重新安装和点击验证。

## Android 入口与 API 差异复核（2026-10-11）

- 复核 PC `apps/web/src/app` 的全部页面入口与 Android 路由后，没有发现新的页面会落入网页回退或“管理模块暂未移植”；`/admin/voices` 与 PC 一样进入匿名话题管理，`/admin/backgrounds` 复用站点设置页面。
- 密码修改、公开/可见个人主页、举报汇总/队列、群邀请、AI 受控工具、文章草稿预览确认和媒体任务均已有 Android 原生接口与页面流程。PC API 中的 `subscribeTag` 目前只有 API 导出，没有 PC 用户可见的创建订阅入口；Android 继续保持已有标签的频率修改和取消订阅，不增加无对应产品入口的按钮。
- 本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 成功，实际测试 `137` 项通过、失败 `0`、错误 `0`、跳过 `0`；`git diff --check` 通过。Debug APK 位于 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`。
- 当前 `adb devices -l` 为空，因此本轮仍未宣称安装、冷启动或端上点击验收；真实账号权限、双账号聊天/通话、Google/Passkey、FCM、AI 供应商和 OSS/R2 仍需设备或外部服务恢复后验证。

## Android 设备恢复后的冷启动复核（2026-10-11）

- BlueStacks `Rvc64` 已恢复为 `emulator-5554`，最新 Debug APK 覆盖安装成功；应用冷启动后的前台 Activity 为 `xyz.hlovet.portal.prototype/.MainActivity`。
- 设备层级显示首页、推荐列表、背景图、玻璃卡片和底部导航均已渲染；应用最近启动日志没有 `FATAL EXCEPTION` 或原生进程崩溃。
- 尝试安装 AndroidTest APK 并直接运行仪器测试时，BlueStacks ADB 服务断开，设备随后重连；这与该模拟器此前的测试服务兼容问题一致，不能作为测试断言结果。主 APK 的设备冷启动验证有效，仪器测试仍需标准 Android Emulator 或真机复测。

## Android 公开入口与认证门槛端上冒烟（2026-10-11）

- 在 `emulator-5554` 上从底部导航实际打开发现、写作、消息和个人中心：发现页显示搜索、筛选和推荐内容；写作页显示“登录后开始写作”；消息页显示登录门槛以及好友、通知、群聊入口；个人中心显示账号、内容管理和离线阅读入口。
- 从个人中心进入登录页后，层级中同时出现“使用通行密钥登录”“使用 Google 登录”“没有账号？注册账号”和“忘记密码？找回账号”，认证公开入口没有被遗漏。
- 本轮只验证页面分流和未登录门槛，没有提交账号、文章、消息或其它业务写操作；有效账号登录后的写操作、双账号聊天/通话和第三方服务仍需专门验收。

## Android 原生端当前构建复核（2026-10-11）

- 重新执行 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks`，Android JVM 单测共 137 项通过，失败 0、错误 0、跳过 0；Kotlin 编译和 Debug APK 打包成功。
- 最新 APK 已覆盖安装到 `emulator-5554`，冷启动后的前台 Activity 为 `xyz.hlovet.portal.prototype/.MainActivity`；设备层级和启动日志未发现应用崩溃。
- 本轮继续确认 PC 页面入口、文章/社交 API 与 Android 原生页面的对应关系，没有发现新的页面入口会落入网页回退或“管理模块暂未移植”。
- 该结果仍不替代有效账号写操作、双账号聊天/通话、真实 Google/Passkey、FCM、AI 供应商和 OSS/R2 的端到端验收；这些项目需要相应账号或外部服务条件。

## Android 原生端继续核对（2026-10-11）

- 重新对照 PC `apps/web/src/app` 的页面入口、`apps/web/src/lib` 的主要业务接口和 Android 原生路由/API：搜索历史与热门搜索、订阅邮件日报、资源下载/重试、群邀请、推送 token 注册/注销、公开用户主页和 Google 关联均已有原生入口或对应接口。
- 写作页剪贴板附件链路已落在当前代码中：HTML/Markdown/纯文本粘贴仍按正文转换处理，图片/文件粘贴使用 WebView 分块桥接，文件管理器拖放使用临时 URI 权限并复用文章附件上传；这不是未实现的差异。模板编辑器没有附件回调，仍按 PC 模板页面能力保持禁用。
- 最新 APK 已覆盖安装到 `emulator-5554` 并冷启动，前台 Activity 为 `xyz.hlovet.portal.prototype/.MainActivity`；最近启动日志未发现应用 `FATAL EXCEPTION`。本轮没有伪造账号写操作、双设备通话、Google/Passkey、FCM、AI 供应商或 OSS/R2 的成功结果。

## Android 备份导入英文文案补齐（2026-10-11）

- 配置包导入预览中由客户端生成的 AI 能力数量、文章分类和标签数量摘要现在按当前语言显示；中文仍保持原有“按名称合并”说明，英文不再混入中文。
- 新增英文摘要回归测试；`:prototype:testDebugUnitTest` 共 138 项通过、失败 0、错误 0、跳过 0，`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功，`git diff --check` 无空白错误。
- 该修复不改变导入包格式、敏感信息处理或服务端覆盖逻辑；真实超级管理员配置导入仍需按备份验收步骤在隔离环境执行。

## Android 备份错误提示语言补齐（2026-10-11）

- 留存天数校验、备份管理请求失败和备份下载失败的客户端兜底提示现在按当前语言显示，英文界面不会因为本地校验或无结构化错误响应而混入中文。
- 新增英文留存范围校验回归；`:prototype:testDebugUnitTest` 共 139 项通过、失败 0、错误 0、跳过 0，`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功。

## Android 原生端当前整体验证（2026-10-11）

- 在当前工作树重新执行 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks`：Android JVM 单测 139 项通过，失败 0、错误 0、跳过 0；Kotlin 编译和 Debug APK 打包成功。`git diff --check` 无新增空白错误。
- API `npm.cmd test` 结果为 55 个套件、378 项测试全部通过；API `npm.cmd run build` 和 Web `npm.cmd run build` 均成功，Web 生产构建包含当前 PC 端全部页面入口。
- 最新主 APK 已通过 BlueStacks `HD-Adb.exe` 覆盖安装到 `emulator-5554` 并冷启动；设备截图确认首页真实推荐内容、站点背景、玻璃卡片和底部五栏导航均已渲染，启动日志没有 `FATAL EXCEPTION`。
- 尝试安装 AndroidTest APK 后，BlueStacks 在仪器测试服务探测阶段断开，设备随后离线；这与此前同一实例的 `ddmlib`/测试服务兼容问题一致，不能算测试断言失败，也不能据此宣称 Compose 仪器测试通过。主 APK 的安装和冷启动证据有效，仪器测试应改在标准 Android Emulator 或真机复测。
- 当前仍未把没有条件验证的项目伪报为成功：有效账号写操作、Google/Passkey 成功回调、双账号聊天/通话、FCM 后台到达、AI 供应商调用和 OSS/R2 远端备份仍需要对应账号、设备或第三方配置。

## Android 文章编辑操作补齐（2026-10-11）

- 原生文章编辑页现在提供文章操作菜单：已发布文章可执行“下架文章”，已有文章可执行“移入回收站”；两项操作均使用统一确认弹窗，并复用服务端文章权限校验。
- 下架成功后会更新当前文章状态、清理对应本机草稿并刷新文章列表；移入回收站成功后会清理本机草稿、刷新列表并返回上一级。Android 系统返回在菜单展开时会先关闭菜单，避免误退出编辑页。
- 本轮 `:prototype:testDebugUnitTest :prototype:assembleDebug --rerun-tasks` 成功，Android JVM 单测共 139 项通过、失败 0、错误 0、跳过 0；`git diff --check` 通过。最新 Debug APK 已安装到 `emulator-5554` 并冷启动，首页和启动日志未发现应用 `FATAL EXCEPTION`。
- 下架和移入回收站的真实服务端写操作仍需有效账号在文章编辑页中验收；本轮没有伪造账号或改动线上文章数据。

## Android 文章管理举报队列补齐（2026-10-11）

- Android 文章管理页现在读取举报摘要和待处理队列，在文章搜索/状态工具栏中显示文章与评论的待处理数量，并提供可滚动的举报入口列表。
- 待处理举报入口菜单设置了移动端最大高度并支持内部滚动，不再只显示前 12 条；举报数量较多时仍可逐条定位到文章或评论。
- 点击文章举报会读取对应文章并定位到文章检查器；点击评论举报会读取对应文章、切换到评论与回复页并加载评论列表，沿用已有的举报记录和处理动作，不会在定位时自动处理内容。
- 本轮 `:prototype:testDebugUnitTest :prototype:assembleDebug --rerun-tasks` 成功，Android JVM 单测共 139 项通过、失败 0、错误 0、跳过 0；`git diff --check` 通过。最新 Debug APK 已覆盖安装到 `emulator-5554` 并冷启动，前台为 `MainActivity`，日志未发现应用 `FATAL EXCEPTION`。
- 举报队列的真实数量、管理员账号权限和点击后服务端文章/评论加载仍需使用管理员会话在 Android 端验收；本轮没有伪造举报数据或执行处理动作。

## Android 管理文章待处理队列隔离（2026-10-11）

- 文章管理页的文章/评论详情仍读取全部举报记录；顶部待处理菜单改为独立请求 `status=pending`，不会因历史已处理记录占满第一页而漏掉当前待处理举报。
- 待处理菜单仍保留 50 条移动端批量上限、内部滚动和文章/评论定位入口；服务端返回的统计数字继续作为菜单计数，列表只展示文章和评论来源。
- 本轮 `:prototype:testDebugUnitTest` 共 139 项通过，失败 0、错误 0、跳过 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `git diff --check` 均通过。最新 APK 已覆盖安装到 `emulator-5554` 并冷启动，前台为 `MainActivity`，最近日志未发现应用 `FATAL EXCEPTION`。
- 当前模拟器没有管理员有效会话，因此待处理数量、文章/评论定位及四种举报处理动作仍需管理员账号在 Android 端完成真实点验；本轮没有修改线上举报数据。

## Android 公开入口与未登录保护冒烟（2026-10-11）

- 在 `emulator-5554` 上逐项打开 `/`、`/articles`、`/topics`、`/collections`、`/search`、`/announcements`、`/feedback`、`/suggestions`、`/voices` 和 `/install`；10 个入口都由 `xyz.hlovet.portal.prototype/.MainActivity` 承载，并在 UI 层级中出现对应页面标题。
- 未登录打开 `/profile/privacy` 和 `/messages` 会显示登录门槛；`/articles/write` 与 `/admin` 会进入统一登录流程，不会直接显示受保护内容或管理操作。
- 本轮只验证公开读取和认证门槛，没有提交文章、消息、反馈或管理写操作；受保护业务、管理员动作、双账号通话和第三方服务仍需有效账号/设备条件继续验收。

## Android/PC 当前构建回归（2026-10-11）

- API 全量回归通过：55 个测试套件、378 个测试全部通过。
- Web 生产构建通过：Next.js 成功生成 65 个页面入口，包含当前 PC 端公开、账号、资源、AI 和全部管理路径。
- 本轮没有修改 API 或 Web 代码；验证用于确认原生端继续移植期间没有破坏 PC 端接口和页面构建。

## Android 动态公开深链回归（2026-10-11）

- 使用生产公开数据在 `emulator-5554` 上验证了文章 `/articles/article-25280583`、专题 `/topics/是大飒飒`、合集 `/collections/6`、公告 `/announcements/3` 和用户主页 `/users/admin`；这些链接均由原生 `MainActivity` 接管，并显示对应的真实标题、统计或内容。
- 本轮重新执行 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks`，139 项 Android JVM 单测全部通过，失败 0、错误 0、跳过 0；APK 覆盖安装和冷启动成功，最近应用日志未发现 `FATAL EXCEPTION`。
- 动态公开读取和离线回落路径已完成代码级/端上冒烟；管理员举报处理、用户写操作、Google/Passkey 成功回调、双账号聊天与通话、FCM、AI 供应商和 OSS/R2 仍需要相应账号、设备或第三方配置，不能用公开数据冒充通过。

## Android 集成管理 Google 账号绑定补齐（2026-10-11）

- 个人“集成管理”原生页新增 Google 账号绑定入口，沿用 PC 端的安全流程：Google OAuth 成功后，如果邮箱已存在站内账号，页面会显示 Passkey、邮箱 6 位验证码、TOTP 或密码四种验证方式；验证成功后调用 `/auth/google/bind` 完成绑定，不会自动合并账号。
- 原生 OAuth 回调现在携带安全的 `from=/profile/integrations` 返回目标。成功、取消和失败回调都能回到集成管理页；普通登录仍进入原生登录流程。绑定用途额外带有 `purpose=link`，服务端不会在集成管理流程中因为邮箱不存在而静默创建新账号。
- 新增 Android OAuth 返回目标解析测试和 API 原生集成回调失败测试；本轮 Android JVM 单测共 140 项通过，API `auth.e2e-spec.ts` 共 32 项通过，API 构建和 Android Debug APK 构建均成功。
- 最新 APK 已覆盖安装到 BlueStacks `emulator-5554` 并冷启动，主界面正常渲染，最近日志未发现应用 `FATAL EXCEPTION`。真实 Google 浏览器授权、邮箱投递、Passkey 成功验证和绑定写入仍需用户账号及相应外部配置验收；本轮没有伪造 OAuth 成功结果，也没有绑定测试账号。
- 后续复核：生产 `/auth/providers` 确认 Google 已启用；使用 Android 集成绑定参数请求 `/auth/google/start` 返回 `302`，授权地址包含原生回调、`from=/profile/integrations` 和 `purpose=link`。本机 APK 注入 Google `access_denied` 回调后仍停留在原生登录页并显示错误，没有误进入首页；真实授权成功和登录态绑定仍待有效站内账号完成。
- 本轮再次执行 Android `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 成功，APK 覆盖安装并冷启动；API `auth.e2e-spec.ts` 的 32 项测试和 Web 生产构建通过。完整 Android 构建需使用 JDK 17 与 `D:\app\android-build\android-sdk`；仪器测试仍受 BlueStacks 测试服务兼容性限制。

## Android 原生富文本自动链接补齐（2026-10-11）

- 原生 HTML 富文本编辑器现在与 PC TipTap 链接自动识别能力对齐：用户在 URL 后输入空格或回车，或粘贴一段 URL 后，编辑器会将 `http://`、`https://`、`www.` 和常见域名转换为链接；尾随标点保留在链接外，光标继续位于原输入位置。
- 自动识别仅处理安全的 HTTP/HTTPS URL，并跳过代码块、已有链接和积分资源块；不会把 `javascript:`、`mailto:` 或不完整域名写入正文。新增候选 URL 规范化测试和编辑器页面脚本回归断言。
- 本轮 Android JVM 单测共 142 项通过，失败 0、错误 0、跳过 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 成功。Debug APK 已覆盖安装到 BlueStacks `emulator-5554` 并冷启动，前台为 `MainActivity`，最近日志未发现应用 `FATAL EXCEPTION`。
- 真实编辑器输入、粘贴和保存仍建议在有有效登录会话的 Android 端点验；本轮没有提交或修改线上文章数据。

## Android 原生富文本 Markdown 快捷输入补齐（2026-10-11）

- 可视 HTML 编辑器现在补齐常用 Markdown 快捷输入：输入 `#`、`##`、`###`、`-`/`*`/`+`、`1.`、`>`、`---`/`___`/`***` 后按空格，会分别转换为标题、无序列表、有序列表、引用或分割线。
- 输入成对的 `**粗体**`、`__粗体__`、`*斜体*`、`_斜体_`、`~~删除线~~` 或 `` `行内代码` `` 后按空格，会转换为对应行内格式；输入三反引号并可带语言后按空格，会创建带语言属性的代码块。
- 快捷转换仅在普通空段落、光标位于末尾且不在已有列表/引用/代码/资源区块中触发；普通列表项可继续输入 `[ ]` 或 `[x]` 转为任务列表，代码语言复用站点支持列表，未知语言回落为纯文本，不覆盖已有正文。
- 本轮 `:prototype:testDebugUnitTest` 共 142 项通过，失败 0、错误 0、跳过 0；`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和编辑器 JavaScript 语法检查均通过。Debug APK 已覆盖安装到 BlueStacks `emulator-5554` 并冷启动，未发现应用 `FATAL EXCEPTION`。
- 真实账号下的键盘输入、自动保存、预览和发布仍需在 Android 编辑器中手动点验；本轮没有提交线上文章。

## Android 模板编辑器可选工具回归（2026-10-11）

- 模板编辑器在没有附件和 AI 回调时会省略对应工具按钮；编辑器脚本对这两个可选按钮使用空值保护，不会因为按钮不存在而阻止其它编辑功能初始化。
- 从 `NativeWriteScreen.kt` 提取实际工具绑定脚本，在外部 Chrome 的最小 DOM 中省略附件和 AI 按钮后运行通过；脚本初始化结果为 `PASS`。
- 新增 `templateEditorCanOmitOptionalButtonsWithoutUnsafeBindings` 单测，确认按钮确实省略且两个可选事件仍保留空值判断。
- 本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug` 成功，Android JVM 单测共 143 项通过、失败 0、错误 0、跳过 0；Debug APK 已覆盖安装到 BlueStacks `emulator-5554` 并冷启动，前台为 `MainActivity`，最近日志未发现应用 `FATAL EXCEPTION`。
- 真实账号下的模板套用、保存和模板列表回读仍需有效登录会话验收；本轮没有写入线上文章或模板数据。

## Android 文章图片上传压缩对齐（2026-10-11）

- 文章附件上传现在会在 Android 端复用 PC 的压缩策略：超过约 1.5 MB 的 JPEG/WebP 图片在上传前按最长边 2400 像素、质量 84 尝试压缩，只有压缩结果更小才替换原文件；JPEG EXIF 旋转/镜像会先应用到图像像素，避免重编码后方向错误。
- PNG、GIF 和 SVG 不做有损重编码；图片无法解码或压缩失败时回退到原文件，上传接口和服务端大小校验保持不变。
- 新增候选判断、无损格式排除和无效图片回退单测；压缩发生在 IO 调度器中，不阻塞编辑器界面。
- Android JVM 单测 146 项通过，Kotlin 编译、主 APK 和 AndroidTest APK 构建通过。主 APK 与测试 APK 已安装到 BlueStacks；普通大图压缩仪器用例通过，主界面冷启动到 `MainActivity` 且未见 `FATAL EXCEPTION`。EXIF 仪器用例启动时 BlueStacks 实例退出，缩小测试图片后仍复现，因此 EXIF 设备侧结果未取得，不能标记为通过；需要在标准 Android Emulator 或真机复测。

## Android 原生格式化器标准模拟器验收（2026-10-11）

- 本轮修复了本地格式化器使用脱离 Activity 层级的临时 WebView 导致的 renderer 崩溃：格式化器现在使用当前 Activity context，把 1×1 透明 WebView 挂载到 `android.R.id.content`，完成或超时后移除并销毁，不改变页面布局。
- 使用 SDK 自带的标准 Android Emulator `emulator-5554` 覆盖安装主 APK 和 AndroidTest APK 后，`:prototype:testDebugUnitTest` 共 146 项通过，`compileDebugKotlin`、`assembleDebug`、`assembleDebugAndroidTest` 均成功。
- Android 仪器测试共 9 项通过、失败 0、错误 0，包含 2 项代码格式化器测试：JSON/HTML/SQL 成功格式化，以及非法 JSON、不支持语言、超长输入分别返回预期失败结果；代码格式化器不再返回 `Unavailable`。
- 清空 Logcat 后冷启动主 APK，前台 Activity 为 `xyz.hlovet.portal.prototype/.MainActivity`，未发现应用 `FATAL EXCEPTION`、ANR 或 WebView renderer 崩溃。真实账号下的可视编辑代码块选择、格式化回写、草稿保存和发布仍需登录态手动验收。

## Android 后台输入框设计令牌补齐（2026-10-11）

- 审计日志搜索、运营与质量页的压测并发/时长、审计留存天数输入框现在统一使用 `HlovetUi.fieldColors()`，与反馈、建议、登录和其它后台表单保持相同的玻璃底色、边框、标签和光标颜色。
- 本轮通过 `:prototype:testDebugUnitTest`（146 项通过）、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `git diff --check`；新 APK 已覆盖安装到标准 `emulator-5554` 并冷启动，清空 Logcat 后未发现应用 `FATAL EXCEPTION`、ANR 或 WebView renderer 崩溃。

## Android PC 路由覆盖回归（2026-10-11）

- 新增可重复脚本 `apps/android/tools/check-route-parity.mjs`：扫描 `apps/web/src/app` 的实际 `page.tsx` 页面入口，并检查 Android 原生源码中的静态、动态、后台和认证深链映射；开发调试页面不计入产品覆盖范围。
- 本轮执行 `node apps/android/tools/check-route-parity.mjs`，结果为 `route parity passed: 70 PC routes have Android mappings`，未发现新的页面入口会落入网页回退或“管理模块暂未移植”。

## Android 原生复选框设计令牌收口（2026-10-11）

- 新增共享 `HlovetCheckbox`，统一勾选色、未勾选边框、勾选符号、禁用态和玻璃主题的强调色；通知/消息选择、备份、缓存、存储、门户权限、匿名话题、专题/合集、运营与质量、审计、举报规则、外部集成和群聊管理中的复选框均已统一接入，页面源码不再直接使用 Material 默认复选框。
- 本轮 `:prototype:test`、`:prototype:assembleDebug`、`:prototype:connectedDebugAndroidTest` 均成功；Android JVM 单测保持 146 项通过，标准模拟器仪器测试为 9 项通过、0 失败、0 跳过。最新 APK 已覆盖安装到 `emulator-5554` 并冷启动，清空 Logcat 后未发现应用 `FATAL EXCEPTION`、ANR 或 WebView renderer 崩溃。
- 本轮仍未把真实账号写操作、Google/Passkey 成功回调、双账号聊天/通话、FCM 后台到达、AI 供应商调用和 OSS/R2 远端存储标记为已验证；这些需要对应账号、设备或第三方服务配置。

## Android 原生开关设计令牌收口（2026-10-11）

- 新增共享 `HlovetSwitch`，统一启用态、未启用态和禁用态的轨道、滑块、边框颜色，并跟随当前账号外观的强调色、玻璃底色和文字色。
- 安装包管理、AI 配置、文章置顶、备份策略、外部集成、门户内容、后台安全、站点设置、消息订阅、聊天设置、个人公开主页和普通集成管理中的开关均已接入共享组件；页面源码不再直接引用 Material 默认 `Switch`。
- 组件只收口视觉令牌和无障碍点击行为，不改变现有状态保存、接口请求或权限校验。
- 本轮 `:prototype:test`、`:prototype:assembleDebug` 和 `git diff --check` 通过；真实管理员写操作、个人设置写操作仍需有效会话进行端到端验收。

## Android 原生代码块独立控件回归（2026-10-11）

- 可视文章编辑器现在为每个代码块生成独立的卡片头：语言下拉框和格式化按钮只作用于当前代码块；移除了容易误作用于其它代码块的全局语言/格式化控件。
- 保存正文、复制选区和预览前会移除卡片头、语言控件和格式化状态文本，只保留安全的 `<pre data-language>`、`<code class="language-*">` 及代码内容；重新进入编辑器时会再次生成对应控件。
- 代码语言切换、HTML/Markdown 代码块元数据、格式化成功与失败状态均已有 JVM/仪器回归覆盖。当前 Android JVM 单测 146 项全部通过，标准模拟器仪器测试 9 项全部通过；APK 已安装到 `emulator-5554` 并冷启动，清空 Logcat 后未发现 `FATAL EXCEPTION`、ANR 或 WebView renderer 崩溃。
- 本轮同时执行 `node apps/android/tools/check-route-parity.mjs`，结果为 `route parity passed: 70 PC routes have Android mappings`，并通过 `git diff --check`。真实账号下的代码块插入、多个代码块分别选语言、单块格式化、草稿保存/重新编辑和发布仍需有效登录会话手动验收；本轮没有写入线上文章。

## Android/PC 跨端构建回归（2026-10-11）

- API 生产构建成功，E2E 测试共 55 个套件、379 项全部通过；Web 生产构建成功，生成 65 个页面入口。
- Android 标准模拟器回归继续通过：JVM 单测 146 项、仪器测试 9 项全部通过，Debug APK 已安装并冷启动，Logcat 未发现应用崩溃。
- 本轮没有修改线上业务数据，也没有把真实账号写操作、双账号通话、Google/Passkey 成功回调、FCM 后台到达、AI 供应商或 OSS/R2 标记为已验证；这些仍需要对应的登录会话、设备或外部配置。

## Android 最新 APK 导航与设备回归（2026-10-11）

- 最新 Debug APK 已覆盖安装到标准 Android Emulator `emulator-5554`，冷启动前台为 `xyz.hlovet.portal.prototype/.MainActivity`；清空 Logcat 后未发现 `FATAL EXCEPTION`、ANR 或 WebView renderer 崩溃。
- 端上实际点击底部导航确认发现页能加载搜索、筛选和推荐内容；消息页在无会话时显示登录门槛；个人中心能显示账号、内容管理、工具和安全入口；返回首页后真实推荐文章正常渲染。
- 本轮复跑 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --rerun-tasks` 成功，Android JVM 单测 147 项通过；复跑 `:prototype:connectedDebugAndroidTest --rerun-tasks` 成功，标准模拟器仪器测试 9 项全部通过。
- 以上是公开页面、未登录门槛和客户端组件回归，不替代有效账号写操作、双账号聊天/通话、Google/Passkey 成功回调、FCM 后台到达、AI 供应商调用和 OSS/R2 远端存储验收。

## Android P22 浏览器验收入口补齐（2026-10-11）

- 运营与质量页的“生产质量”卡片新增 Android 原生“浏览器验收”入口；它以只读方式检查与 PC 一键验收一致的发布契约（健康探针、站点地图、RSS、双语入口、Manifest、Service Worker），并在桌面 1440px 与移动 390px 视口加载公开页面。
- 页面验收通过隐藏 WebView 检查主页面加载、横向溢出、失败图片和浏览器脚本错误；结果按发布契约、桌面/移动公开页面分组显示，不写入文章、用户、聊天或运营记录。每次页面检查结束都会移除并销毁临时 WebView。
- 新增页面指标解析和结果聚合单测；本轮 Android JVM 单测为 150 项通过，代码已通过 `:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，标准模拟器仪器测试保持 9 项通过。
- 当前模拟器没有管理员有效会话，因此没有伪造点击生产质量或浏览器验收的端上成功结果；取得管理员会话后进入“个人中心 → 管理后台 → 运营与质量”，点击“浏览器验收”即可进行真实验收。OSS/R2 仍只由服务端质量检查标记配置状态，不会被 Android 浏览器验收伪造成通过。

## Android 媒体备份文件目录与恢复补齐（2026-10-11）

- Android 备份管理新增媒体文件目录，接入服务端 `GET /admin/system/media-backups/files`，支持按分类筛选、按存储文件名或来源搜索、分页查看文件总数、来源、大小、最后发现时间、最后备份时间和恢复状态。
- 对已有远端备份的文件提供“恢复”入口，恢复前必须输入完整存储文件名；Android 调用 `POST /admin/system/media-backups/files/:id/restore`，由服务端选择可用的 OSS/R2 清单并执行恢复，成功后立即刷新目录。
- “未备份”文件不会显示可点击恢复按钮；Android 不自行猜测提供商或伪造恢复成功。没有媒体目录记录时，页面会提示先完成媒体备份或存储扫描。
- 新增媒体文件目录 JSON 解析单测；仍需超级管理员会话、已完成媒体备份以及 OSS/R2 配置，才能进行真实远端恢复验收。本轮没有执行线上恢复写操作。

## Android 原生端最新全量回归（2026-10-11）

- 聊天语音录音上限已与 PC 端统一为 5 分钟；录音达到上限时自动停止并发送，手动取消仍会删除临时文件。
- Android JVM 单测 152 项全部通过，失败 0、错误 0；标准 Android Emulator `emulator-5554` 上的 9 项仪器测试全部通过。
- 最新 Debug APK 已覆盖安装并完成冷启动，首页真实推荐内容、站点背景、玻璃卡片和底部导航正常渲染；清空 Logcat 后未发现 `FATAL EXCEPTION`、ANR 或 WebView renderer 崩溃。
- PC 端 API 测试 55 个套件、379 项全部通过；API 和 Web 生产构建均成功；Android 路由审计通过，70 个 PC 页面路由和 24 个后台入口均有原生映射。
- 本轮没有伪造或写入真实业务数据。有效账号写操作、双账号聊天/通话、Google/Passkey 成功回调、FCM 后台到达、AI 供应商调用、OSS/R2 远端存储和管理员写操作仍需对应账号、设备或第三方配置后单独验收。

## Android 匿名话题附件边界修复（2026-10-11）

- 匿名话题选择附件时现在会在读取文件前检查剩余名额；超过 9 个附件会直接显示中英文错误提示，不读取、不追加，也不再使用 `.take(9)` 静默截断。读取完成后保留同一规则的二次保护，避免异步期间状态变化导致超限。
- 附件数量判断已抽为纯函数并补充 9 个、10 个以及已有 8 个再选 2 个的边界测试；Android JVM 单测共 158 项通过，标准 Android Emulator 仪器测试 9/9 通过，Debug APK 安装到 `emulator-5554` 后冷启动正常，Logcat 未发现崩溃、ANR 或 WebView renderer 异常。
- 路由审计仍为 70 个 PC 路由和 24 个后台入口全部有 `MainActivity` 原生映射；API 测试 55 个套件/379 项通过，API 与 Web 生产构建成功。当前未写入真实业务数据。

## Android 通知上下文与行内处理回归（2026-10-11）

- 通知解析现在保留 PC 通知上下文中的群名、好友申请备注、陌生消息请求正文、评论引用、处理状态和群举报原消息；通知卡片按上下文展示这些内容，不再只显示通用 body。
- 好友申请、陌生人消息请求、群邀请、入群申请和群举报继续支持行内同意/拒绝或处理/驳回；成功后删除对应通知、刷新列表和未读数。
- 本轮新增通知上下文解析测试；`testDebugUnitTest`、`compileDebugKotlin`、APK 构建和标准模拟器回归完成后，再以真实账号验证服务端权限和写操作结果。

## Android 玻璃卡片颜色传递回归（2026-10-11）

- 修复主 Activity 兼容卡片包装器丢弃调用方颜色的问题：默认卡片继续使用账号外观的玻璃底色，首页特色入口和个人资料强调卡片会保留显式配置的强调色；阴影仍由共享设计系统统一关闭。
- `testDebugUnitTest` 共 161 项通过，`compileDebugKotlin` 和 `assembleDebug` 成功；标准模拟器仪器测试 9/9 通过。最新 APK 已安装到 `emulator-5554`，冷启动后首页 UI hierarchy、视觉截图和前台 Activity 均正常，清空日志后未发现应用崩溃、ANR、安全异常或 WebView renderer 崩溃。

## Android 用户 API 差异审计收口（2026-10-12）

- 新增可重复脚本 `apps/android/tools/check-api-parity.mjs`，按 PC 用户 API 模块抽取路径，并将 Android 的动态路径、跨文件实现和合并接口单独归类，避免把管理员接口或字符串模板误报为用户端缺失。
- 本轮严格审计结果为 `137` 个精确/跨模块匹配、`10` 个有明确说明的跨端实现别名、`0` 个确认缺失；`240` 个剩余候选全部属于管理端或静态提取噪声，不作为缺失功能。
- 已确认的实现差异包括：图片上传统一走文章附件接口、AI 生成图通过认证媒体地址下载、密码修改走安全验证后的隐私接口、群邀请合并在群审批响应中、Android 推送使用原生 token/通知设置接口、我的举报使用当前 moderation 接口。后续新增用户 API 时应先运行该脚本，再根据结果补页面或别名说明。

## Android/PC 功能审计验证收口（2026-10-12）

- PC/API 测试共 55 个套件、379 项全部通过；API 生产构建和 Web 生产构建均成功，Web 生成 65 个页面入口。
- 路由审计通过：70 个 PC 页面路由和 24 个后台入口均有 Android 原生映射；严格 API 差异审计为 137 个精确/跨模块匹配、10 个明确别名、0 个确认缺失。
- `git diff --check` 通过，仅报告现有文件的 CRLF/LF 转换提示，没有发现空白错误；本轮没有推送、部署或清理工作区。

## Android/PC 严格映射与公开路径回归（2026-10-12）

- 收紧 `apps/android/tools/check-api-parity.mjs` 的匹配边界：API 必须出现在该 PC 模块声明的 Android 映射文件中，不能被任意管理员或无关文件里的同名路径掩盖；补充了公告、模板、账号资料、隐私、背景、反馈、站点设置和建议等跨文件映射。
- 严格审计结果为 `137` 个精确/跨模块匹配、`10` 个明确实现别名、`0` 个确认缺失；这比旧脚本更严格，剩余候选仍全部归入管理端或静态提取噪声。
- 标准模拟器 `emulator-5554` 已重新安装最新 Debug APK；Android JVM 单测、仪器测试分别为 `161` 项和 `9/9` 通过，冷启动前台为 `MainActivity`。
- 设备公开路径回归通过：真实首页推荐、发现页、关键词 `test260909` 搜索、搜索结果进入文章详情和受限正文 WebView；清空 Logcat 后未发现应用崩溃、ANR 或 WebView renderer 异常。登录写操作、双账号通话、FCM 后台到达、AI 外部供应商和 OSS/R2 仍需对应配置，不能用公开路径结果替代验收。

## Android 用户 API 审计覆盖补全（2026-10-12）

- 将 `moderation-api.ts` 和 `reputation-api.ts` 纳入严格映射审计，分别绑定已有的 `NativeReportsApi.kt` 与 `NativeResourceApi.kt`；随后又纳入用户管理、分析、Android 发布、审计、缓存、AI 管理、公告管理、匿名话题管理、文章治理、集成管理、备份、运营质量和存储管理等后台模块。
- 当前严格审计结果为 `388` 个精确/跨模块匹配、`21` 个明确实现别名、`0` 个确认缺失；剩余 `11` 个候选均属于动态路径或解析器只能标记、无法仅凭静态文本确认的调用，不作为已确认缺失功能。
- 当前审计覆盖 `27/27` 个 PC API 模块。脚本新增映射覆盖守卫：PC 新增或删除 `*-api.ts`、映射指向不存在的 Android 文件时会直接失败，避免审计范围静默漂移。
- 文章/评论举报的独立 PC 列表与汇总接口在 Android 中统一复用带来源筛选的 moderation 队列；匿名话题管理列表使用同一管理路径的动态查询模板，这两类差异均记录为明确别名。
- `node apps/android/tools/check-api-parity.mjs`、`node apps/android/tools/check-route-parity.mjs` 和 `git diff --check` 均通过。本轮只补充审计映射和文档，没有推送、部署或清理工作区。

## Android/PC 全量回归复核（2026-10-12）

- API 差异审计复跑通过：当前 `27/27` 个 PC `*-api.ts` 模块均被纳入映射，结果为 `388` 个精确/跨模块匹配、`21` 个明确实现别名、`11` 个动态/解析器候选、`0` 个确认缺失；路由审计为 `70/70` 个 PC 页面和 `24/24` 个后台入口均有 Android 原生映射。
- PC API 测试为 `55` 个套件、`379` 项全部通过；Web 生产构建成功并生成 `65` 个页面入口。
- Android JVM 单测为 `161` 项通过、失败 `0`、跳过 `0`；标准 Android Emulator 仪器测试 `9/9` 通过；Debug APK 构建成功并覆盖安装到 `emulator-5554`。
- 冷启动后的前台 Activity 为 `xyz.hlovet.portal.prototype/.MainActivity`；清空 Logcat 后未发现应用 `FATAL EXCEPTION`、ANR 或 WebView renderer 崩溃。上述结果验证构建、公开入口和原生组件稳定性，不替代有效账号写操作、双账号通话、真实 Google/Passkey、FCM、AI 外部供应商和 OSS/R2 的端到端验收。

## Android 会话恢复与受保护深链回归（2026-10-12）

- 修复 Android 冷启动竞态：原生入口现在会等会话恢复完成或确认没有可恢复会话后，才消费待处理的站内 deep link；已保存会话不会再因为启动时序被误判为未登录而丢失目标页面。
- 将消费条件抽为 `canConsumeNativePortalIntent` 并补充空链接、未完成恢复和正常恢复三种 JVM 回归断言；Android JVM 单测、Kotlin 编译和 Debug APK 构建均通过。
- 使用本地预览参数 `-PpreviewApiBaseUrl=http://10.0.2.2:3001 -PpreviewPortalBaseUrl=http://10.0.2.2:3000` 构建并安装到 `emulator-5554`，登录本地测试管理员后冷启动验证 `/admin/articles`；页面直接进入“文章管理”，并复验 `/admin/ai`、`/admin/system`、`/admin/system/backups`、`/profile/privacy` 和热启动 `/admin/system`。
- 另通过严格 API 审计：`27/27` 个 PC API 模块、`388` 个精确/跨模块匹配、`21` 个明确别名、`0` 个确认缺失；路由审计保持 `70/70` 个 PC 页面和 `24/24` 个后台入口映射。生产 OAuth、FCM、AI 供应商、OSS/R2、双设备通话和真实业务写入仍按外部条件单独验收。

## Android 有效会话真实功能验收（2026-10-12）

- 使用 `emulator-5554` 的 `android_parity_admin` 会话完成个人中心、隐私与数据、文章编辑、文章管理、文章详情、消息、通知设置、阅读历史、我的订阅和离线阅读入口验收；测试产生的数据保留在本地数据库中，没有执行清理。
- 文章链路通过：新建文章、填写标题/正文、保存草稿、重新打开读取、发布后状态即时变为“已发布”；已发布文章阅读计数从 `0` 变为 `1`，收藏从 `0` 变为 `1`，稍后阅读显示“已加入”，个人中心的阅读历史显示该文章和 `1%` 阅读进度。
- 离线链路通过：文章详情点击“保存离线”后进入离线列表；关闭模拟器网络后仍能打开本地文章，正文、作者和互动状态可读，并显示“评论和互动暂不可用”的明确提示；随后已恢复模拟器网络。
- 消息链路通过：消息页读取真实通知，当前会话显示 `8` 条新设备登录通知；进入通知选择模式后可见全选、标为已读、删除和取消选择；通知设置弹窗可打开并显示 Android 系统提醒、系统消息、订阅更新、互动消息和订阅日报配置。
- 订阅动态入口通过：能进入“我的订阅”并显示“还没有订阅动态”的空状态。当前测试账号没有第二个可用公开作者，作者/专题订阅写入、跨账号订阅动态和聊天/通话仍不能据此标记为通过。
- 自动化收口通过：Android JVM 单测 `163` 项通过；标准模拟器仪器测试 `9/9` 通过；Debug APK 使用 Java 17 和 `D:\app\android-build\android-sdk` 构建并覆盖安装成功，前台为 `xyz.hlovet.portal.prototype/.MainActivity`，清空 Logcat 后未发现应用 `FATAL EXCEPTION`、ANR 或 WebView 崩溃。
- 本轮未验证或不具备条件的项目：第二账号订阅/好友/聊天、双设备 WebRTC 通话、Google/Passkey 成功回调、FCM 后台到达、AI 外部供应商调用、OSS/R2 远端存储恢复，以及管理员写操作；这些需要额外账号、设备或第三方配置，不能用空状态或代码映射代替真实通过。

## Android 双账号社交与聊天真实验收（2026-10-12）

- 使用 `android_peer2_20261012`（用户 ID `9`）与 `android_peer3_20261012`（用户 ID `10`）完成跨账号社交链路：peer2 订阅 `android_parity_admin` 后，peer3 的订阅动态出现 `android_parity_draft_20261012`；peer2 发起好友申请后，peer3 在消息页同意，刷新后显示已成为好友。
- peer2 发起陌生消息请求后，peer3 在消息页看到请求并同意；刷新后消息页显示 `2 个会话`。peer3 在会话中发送 `peer3 Android chat message 20261012` 和 `peer3 Android chat reply 20261012`，聊天页均即时显示。
- 返回消息页后，首个会话显示最新正文 `peer3 Android chat reply 20261012` 和时间 `21:48`，消息页显示 `0 条未读消息`；重新打开该会话后正文仍可读取，说明会话列表刷新、已读状态和重新进入会话均正常。
- 本轮测试数据保留在本地数据库中，没有清理。双设备 WebRTC 通话、Google/Passkey 成功回调、FCM 后台到达、AI 外部供应商调用、OSS/R2 远端存储恢复和管理员写操作仍未标记为通过，分别需要第二台设备或对应第三方配置。

## Android 可视编辑保存同步回归（2026-10-12）

- 修复可视 HTML 编辑器快速点击“保存草稿”时正文仍被 Compose 判定为空的竞态：保存前由 Android 端直接读取 WebView 当前安全 HTML，并在同步完成后再执行手动保存；实时输入桥接仍保留用于自动保存和编辑状态更新。
- 使用本地预览 API/站点地址构建并安装到 `emulator-5554`，真实输入标题 `native_sync_test_20261012` 和正文 `Native source body%20261012`，切换到可视编辑后点击保存，页面显示“草稿已保存”。返回草稿列表可见该草稿，重新打开后标题和正文仍可读取。
- `:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均通过；覆盖安装后前台页面正常，未发现应用崩溃或 WebView 渲染崩溃。本轮测试草稿保留在本地数据库中，未执行清理、推送或部署。

## Android 匿名公开路径与长正文回归（2026-10-12）

- 最新 APK 在 `emulator-5554` 上冷启动后进入原生首页；无有效会话时点击“我的”显示原生登录门槛，登录页同时提供密码登录、Passkey、Google、注册和找回密码入口。
- 发现页在线读取真实专题和合集列表，列表显示专题/合集类型、文章数、订阅数、订阅入口和详情入口；搜索框输入 `test260909` 后返回真实文章结果，点击结果进入原生文章详情，没有回退到网页。
- 文章详情真实读取作者、缺省头像、标题、分类和正文；`test260909` 中的长 SQL/DDL 正文在 WebView 内容区域内按可用宽度换行，没有发现横向溢出或遮挡。详情页显示保存离线入口，匿名状态下互动仍按权限显示登录门槛。
- 注册页真实读取当前站点注册策略，并显示邮箱验证码、Turnstile 人机验证和密码确认字段。当前生产策略要求先完成 Turnstile 才能发送注册验证码，因此本轮没有伪造验证结果或创建新的线上账号；这不是注册页面缺失。
- 本轮通过 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug`、路由审计和 API 审计；结果分别为 JVM 单测通过、构建成功、`70/70` 路由与 `24/24` 后台入口映射、`27/27` API 模块覆盖且 `0` 个确认缺失。前台为 `MainActivity`，Logcat 未发现 `FATAL EXCEPTION`、`ANR` 或 WebView renderer 错误。
- 仍未把以下项目标记为通过：有效登录后的敏感写操作、Google/Passkey 成功回调、FCM 后台到达、AI 外部供应商调用、OSS/R2 远端恢复和双设备 WebRTC；这些需要对应账号、设备或第三方配置。

## Android 预览构建与站点地址隔离修复（2026-10-12）

- 修复预览构建 API 与站点来源分离时的地址解析：API 资源继续使用 `previewApiBaseUrl`，站点背景等页面资源改用 `previewPortalBaseUrl`；生产构建仍保持原有域名行为。
- 预览参数 `http://10.0.2.2:3001` / `http://10.0.2.2:3000` 下，Android JVM 单测 `163/163` 通过，仪器测试 `9/9` 通过，Kotlin 编译和 Debug APK 构建成功。
- 最新 APK 已覆盖安装到 `emulator-5554` 并冷启动；前台为 `xyz.hlovet.portal.prototype/.MainActivity`，清空 Logcat 后未发现应用 `FATAL EXCEPTION`、ANR 或 WebView renderer 崩溃。覆盖安装后的本轮冷启动没有恢复旧登录会话，因此不把它计作会话恢复验收；上一轮有效账号和双账号真实验收结果仍保留。

## Android 登录态页面真实验收补充（2026-10-12）

- 使用本地测试账号 `android_e2e_20261012` 在 `emulator-5554` 上继续验收，隐私与数据页成功读取账号凭据、当前邮箱、邮箱状态、注销入口、双因素认证、数据导出和屏蔽关系，没有出现验证成功后跳回首页或登录态丢失。
- 写作链路通过：打开写作页、新建文章、输入标题 `android_native_e2e_20261012n` 和正文 `native_body_e2e_20261012`、保存草稿、返回列表重新打开；页面显示“草稿已保存”，重开后标题和正文仍在。点击“预览”后进入“HTML · 本地预览”，预览 WebView 能显示该标题和正文。
- AI 助手页成功打开并显示“权限过滤已启用”；受控工具和站内问题输入区域可见。由于本地未配置外部模型，OCR、语音转文字和图片生成能力均保持关闭，页面没有伪造调用成功或崩溃。
- 消息页成功读取 `0 条未读消息`、`0 个会话`、通知统计和一条本地新设备登录通知；无会话时显示明确空状态，刷新、好友/请求、通知设置和群聊管理入口均正常展示。
- 本轮测试草稿和通知数据均保留，没有清理本地数据库；未执行生产推送或部署。Google/Passkey 成功回调、FCM 后台到达、AI 外部供应商调用、OSS/R2 远端恢复、双设备通话和管理员写操作仍需对应外部条件验收。

## Android 语言偏好与冷启动恢复回归（2026-10-12）

- 修复语言首帧与会话恢复的竞态：Android 启动时先读取本机最近一次语言偏好，账号会话恢复完成前不绘制首页；恢复到有效会话后再以服务端账号语言为准，并同步保存本机偏好。
- 使用预览 API/站点地址重新构建并覆盖安装到 `emulator-5554`，注入中文本机偏好后冷启动首页稳定显示“首页、发现、写作、消息、我的”等中文入口；未注入偏好时仍按模拟器系统语言展示匿名首页。
- Android JVM 单测、Kotlin 编译、Debug APK 构建和标准仪器测试均通过：本轮仪器测试 `9/9`，清空 Logcat 后未发现 `FATAL EXCEPTION`、ANR 或 WebView renderer 错误。
- 本轮只验证语言偏好和启动时序，没有改变服务器业务数据；Google/Passkey 成功回调、FCM 后台到达、AI 外部供应商、OSS/R2、双设备通话和管理员写操作仍需外部条件单独验收。

## Android 登录供应商状态与生产入口回归（2026-10-12）

- 修复原生登录页把 Google 供应商读取失败误当成“未启用”的问题：供应商状态现在区分读取中、已启用、未启用和读取失败；读取失败时保留可见的重试入口，不再静默隐藏 Google 登录。Passkey 入口不再依赖 Google 配置状态，避免登录页布局和功能入口随异步请求跳动。
- 生产接口 `GET /api/auth/providers` 返回 Google 已启用；生产 `GET /api/auth/google/start?native=android&returnTo=%2Fdashboard` 返回 `302`，目标主机为 `accounts.google.com`、路径为 `/o/oauth2/v2/auth`，证明 Android 专用 OAuth 起始分支已被服务端识别。
- 使用 Java 17、Android SDK 对当前源码执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug` 均成功；标准 `HlovetAndroid15` 模拟器仪器测试 `9/9` 通过。
- 最新 Debug APK 重新安装到 `emulator-5554` 后独立冷启动成功，前台为 `xyz.hlovet.portal.prototype/.MainActivity`；登录页真实层级同时包含密码登录、彩色 Passkey、彩色 Google、注册和找回密码入口；清空 Logcat 后未发现 `FATAL EXCEPTION`、ANR 或 WebView renderer 错误。
- 本轮没有伪造 Google 授权、邮箱验证码或 Passkey 成功凭据，也没有改变账号和业务数据。真实 Google 浏览器回调、已有 Google 邮箱关联、新设备二次验证、Passkey 成功登录仍需有效账号、设备凭据和浏览器授权完成端到端验收。

## Android 富文本编辑实时快照回归（2026-10-12）

- 新增 `NativeEditorSnapshot`，文章编辑器和模板编辑器在保存、发布、预览、定时发布、切换源码、离开页面及模板保存前直接读取 WebView 当前正文，不再依赖尚未完成防抖的 Compose 状态；保存失败时不会继续发布旧正文。
- 编辑器销毁后，旧 WebView 的异步回调不会回写到新页面；对应 JVM 单测覆盖快照优先级、空正文处理、异步结果过期和页面销毁场景，AndroidTest 覆盖真实 WebView 快照读取与编辑器生命周期。
- 最新验证结果：`testDebugUnitTest` 通过 `182` 项；标准 Android Emulator `HlovetAndroid15` 仪器测试 `13/13` 通过；Kotlin 编译、Debug APK 和 AndroidTest APK 构建成功。
- 最新 APK 已安装到 `emulator-5554` 并冷启动到 `xyz.hlovet.portal.prototype/.MainActivity`；清空 Logcat 后未发现应用 `FATAL EXCEPTION`、ANR 或 WebView renderer 错误。API 审计为 `27/27`，路由审计为 `70/70`，后台入口为 `24/24`。
- 本轮没有推送部署，也没有清理工作区既有测试数据和验证产物。Google/Passkey 成功回调、FCM 后台到达、AI 外部供应商、OSS/R2 远端恢复、双设备 WebRTC 及管理员写操作仍需外部条件单独验收。

## Android 全量站内深链冒烟（2026-10-12）

- 在 `emulator-5554` 上用显式 Android App Link 启动公开首页、发现、专题/合集、公告、匿名话题、搜索、导航、工具、反馈、安装、离线、登录注册、消息、AI、阅读历史、收藏/点赞、订阅、模板、资源、积分、集成、隐私、举报、建议、推荐、文章管理和后台入口，共 `34/34` 条路由均回到 `xyz.hlovet.portal.prototype/.MainActivity`。
- 本轮没有路由把控制权交给浏览器，也没有发现应用 `FATAL EXCEPTION` 或 `ANR`。连续切换大量 WebView 页面时模拟器出现 Permissions-Policy 未识别提示和 tile memory limits exceeded 渲染告警，属于 Chromium/模拟器环境告警，未导致 Activity 退出；正式真机仍需单独观察长时间多页面切换的内存表现。
- 该冒烟只证明深链分流和进程稳定性，不替代登录态写操作、真实 OAuth/Passkey、FCM 后台到达、双设备通话、AI 外部能力、OSS/R2 恢复及管理员写操作的业务验收。

## Android/PC 跨端生产构建回归（2026-10-12）

- API 回归测试重新执行通过：`55` 个测试套件、`379` 项测试全部通过；API `nest build` 通过。
- Web 生产构建通过：Next.js 成功生成 `65/65` 个页面入口，包含登录、原生 Google 回调、文章/发现、消息、AI、PWA 诊断和全部管理入口。
- Android 当前源码的最新设备验证仍以本文件上一节记录的 `182` 项 JVM、`13/13` 仪器测试、`34/34` 深链冒烟为准；本次只修改文档，没有改变 Android 业务代码或测试数据。

## Android 首页缓存优先与请求取消回归（2026-10-12）

- 首页预览现在先读取当前账号隔离的本地缓存，再在后台刷新服务端内容；已有缓存时不会因为网络慢而阻塞首页首帧。没有缓存时网络请求最多等待 35 秒，超时会显示可重试错误；刷新失败不会覆盖已有缓存。
- 首页刷新使用可取消的 OkHttp 请求。切换账号、退出页面或取消协程时会取消实际的网络调用，不会把旧账号的结果回写到新账号页面；对应 JVM 单测覆盖缓存先行、超时、刷新失败保留缓存和请求取消。

## Android 富文本编辑器格式状态回归（2026-10-13）

- 修复原生 HTML 编辑器字号依赖旧版浏览器命令、选区字号可能丢失的问题；字号现在会写入当前选区，光标处设置后继续输入也会继承该字号，并限制为与 PC 一致的 12/14/16/18/20px 安全集合。
- 编辑器在光标或选区变化后会同步正文/字号/粗体/斜体/下划线/删除线、标题和列表按钮状态；清除格式只处理当前选区，并把当前标题块恢复为正文，不会改动其它段落。
- 新增 4 个 WebView 仪器场景，覆盖选区字号、光标后输入、工具栏状态切换和清除格式；全量 Android 仪器测试 `17/17`、JVM 单测 `182/182`、Kotlin 编译和 Debug APK 构建均通过。
- 最新 Debug APK 已覆盖安装到 `emulator-5554` 并冷启动到 `MainActivity`；首页截图和 UI 层级正常，清空 Logcat 后未发现应用崩溃、ANR 或 WebView renderer 崩溃。API 审计仍为 `27/27`、路由审计为 `70/70`，后台入口 `24/24`。
- 使用 Java 17 与 `D:\app\android-build\android-sdk` 执行 `:prototype:connectedDebugAndroidTest`，标准 Android Emulator 的 `9/9` 项通过；`testDebugUnitTest`、`compileDebugKotlin` 和 `assembleDebug` 也全部通过。
- 最新 Debug APK 已安装到 `emulator-5554`。清空 Logcat 后冷启动前台为 `xyz.hlovet.portal.prototype/.MainActivity`，未发现 `FATAL EXCEPTION`、ANR 或 WebView renderer 崩溃；登录页实机层级包含密码登录、彩色 Passkey、彩色 Google、注册和找回密码入口。
- 关闭模拟器 Wi-Fi 和移动数据后强制停止并冷启动应用，首页仍显示缓存背景、`HLOVET` 和缓存文章 `需求文档`；离线 UI 层级仍包含首页导航和推荐内容。检查结束后已恢复 Wi-Fi 与移动数据。
- 本轮 API 审计仍为 `27/27` 个模块、`388` 个精确/跨模块匹配、`21` 个明确别名、`0` 个确认缺失；路由审计仍为 `70/70` 个 PC 路由和 `24/24` 个后台入口有 Android 映射。Google/Passkey 成功回调、FCM 后台到达、AI 外部供应商、OSS/R2、双设备通话及管理员写操作仍需外部条件单独验收。

## Android 离线持久化与媒体状态回归（2026-10-13）

- 正文与离线索引改用原子文件写入，保存、读取、删除和账号迁移串行保护；并发保存不会互相覆盖索引，中断写入可恢复旧版本。补齐文章可见性、角色限制、置顶顺序和阅读进度的序列化，账号 A 无法通过账号 B 的删除入口移除离线文件。
- 从旧用户名迁移到不可变用户 ID 时，同时搬迁已保存文章、专题/合集和首页预览引用的媒体缓存；已有稳定账号副本保留，重复迁移不会丢记录，游客缓存不会混入账号缓存。
- 文章 WebView 在账号、令牌或离线状态变化时同步更新媒体读取器；离线媒体缺失返回明确缓存未命中，不再回退网络。修复正文高度 JavaScript 桥接方法与回调同名导致的主线程自投递循环，该问题由新增真实 WebView 测试与设备线程栈定位。
- 图片、音视频和附件仍在本机共用 32 MB 媒体缓存；文章保存最多预取 6 个媒体，每个最多 4 MB，超出预算的媒体可淘汰，但不会删除另行保存的正文。专题/合集与 PC 一样保存详情及列表，不自动下载其中每篇文章全文，完整正文仍需分别保存。
- 站外媒体下载不携带本站登录令牌；每次重定向重新检查目标来源，并阻止 HTTPS 降级，保留下载大小和重定向次数限制。
- 新增 2 项 JVM 来源校验和 10 项 Android 设备场景，覆盖正文/专题/合集往返、账号隔离、并发保存、中断恢复、媒体离线读取、旧账号迁移、容量淘汰、超限清理及真实 WebView 的账号/离线状态切换。全量结果为 JVM `184/184`、Android 仪器 `27/27`，预览配置和生产配置均通过，Kotlin 编译及 Debug APK 构建成功。
- 生产配置 APK 已覆盖安装到 Android 15 模拟器 `emulator-5554`，API 为 `https://5200918.xyz/api`。真实打开生产文章“需求文档”并保存后，关闭 Wi-Fi/移动数据、强制停止并冷启动，仍可从缓存首页打开文章并读取正文；恢复网络并重新进入后，离线索引仍保留该文章。测试离线副本保留，网络已恢复，Logcat 未发现应用崩溃。
- 再次执行 API/路由审计：`27/27` 模块、`388` 个精确/跨模块匹配、`0` 个确认缺失；`70/70` PC 路由和 `24/24` 后台入口已映射。这些是代码覆盖检查，不代替真实业务验收。
- 本轮未推送、部署或清理既有工作区/业务测试数据。全量移植目标仍未完成验收闭环：Google/Passkey 成功路径、FCM 后台到达、双设备 WebRTC、外部 AI/OCR/语音/图片供应商、OSS/R2 远端恢复及管理员写操作继续保留为待验收，不标记为通过。

## Android 管理表单反馈与重试回归（2026-10-13）

- 修复公告、专题、门户分类/条目、资源交付和积分调整弹窗把校验或接口错误写到页面底层的问题。页面加载错误与表单提交错误分开保存；正在打开的表单使用统一 `HlovetFormFeedback` 显示反馈，字号 12sp、行高 18sp，并提供无障碍实时提示。公告保存草稿后弹窗保持打开，成功提示显示在弹窗内。
- 门户分类/条目和资源积分表单使用固定标题与操作区，中间内容单独滚动；公共 `HlovetAlertDialog` 及本轮管理表单补齐键盘避让。设备截图确认专题表单在键盘弹出时仍能看见错误提示、取消和保存按钮。
- 公共弹窗及本轮自定义管理弹窗统一使用 `HlovetUi.dialogSurface`：沿用账号表面颜色，不透明度至少 94%。Android Dialog 是独立窗口，不能直接继承页面背景的模糊层，因此不能直接复用低透明度卡片底色；本轮没有改变页面卡片透明度和账号外观配置。
- 公告“保存后发布”在保存请求成功后立即保留草稿 ID，发布失败后的重试改为更新该草稿，不会再创建一份。专题保存、文章增删/排序和封面上传在每个成功步骤后保留最新服务端状态，后续失败不会在重试时重复已经完成的文章移除；专题表单状态按账号令牌隔离。
- 四个管理页面补齐权限入口保护：普通账号不会发起对应后台读取请求，也不能使用新建/刷新入口；积分调整仍仅开放给超级管理员。服务端权限校验不变，前端入口检查不代替服务端授权。
- 新增 `NativeAdminFormTest` 的 15 项真实 Compose + HTTP 客户端设备场景，覆盖校验错误可见、接口失败可见、重试、公告草稿 ID 复用、专题部分完成重试、交付失败/退款反馈、积分调整成功及四个页面的普通账号权限门槛。
- 隔离接口构建的全量仪器测试为 `42/42`（原有 27 项 + 新增 15 项），无失败或跳过；JVM 单测 `184/184` 通过。仪器测试直接运行实际页面和 HTTP 客户端，但接口响应来自本机 `MockWebServer`，不计作真实数据库写入验收。报告保留在 `tmp-android-admin-form-results-20261013`，本轮可读性截图保留在 `tmp-android-admin-form-evidence-20261013`。
- 恢复生产构建后再次通过 JVM `184/184`、基础仪器测试 `27/27`；15 项隔离接口场景按构建地址检查主动跳过，未计为生产接口通过。Debug APK 构建成功并安装到 `emulator-5554`，确认 API 地址为 `https://5200918.xyz/api`、站点地址为 `https://5200918.xyz`；冷启动进入原生首页，Logcat 未发现应用崩溃、ANR 或 WebView 崩溃。API 核对仍为 27/27 模块、388 个匹配、0 个确认缺失；路由为 70/70，后台入口为 24/24。这些映射结果仍不代替业务验收。
- 本机 Docker Desktop 启动失败，日志指出 `dockerInference` 监听路径不可访问；没有重置 Docker、删除卷或改动数据库。真实管理员业务写入、Google/Passkey 成功路径、FCM、双设备 WebRTC、外部 AI/OCR/语音/图片和 OSS/R2 仍保留为独立待验收项。

复跑管理表单测试（PowerShell，在 `apps/android` 中执行；只连接模拟器中的隔离接口）：

```powershell
$env:JAVA_HOME = 'D:\app\android-build\jdk17'
$env:ANDROID_HOME = 'D:\app\android-build\android-sdk'
.\gradlew.bat :prototype:connectedDebugAndroidTest -PpreviewApiBaseUrl=http://127.0.0.1:39871 -PpreviewPortalBaseUrl=http://127.0.0.1:39871 --console=plain
```

测试类检查构建地址，只在上述隔离地址运行，生产构建会主动跳过这 15 项，防止测试凭据被发送到真实服务器。测试结束后恢复生产构建：

```powershell
.\gradlew.bat :prototype:testDebugUnitTest :prototype:connectedDebugAndroidTest :prototype:assembleDebug --console=plain
```

## Android AI 管理控件与审计回归（2026-10-13）

- 主模型、备用模型和独立能力复用同一模型选择控件。选择框使用剩余宽度，拉取按钮宽 48dp、高 56dp，与选择框等高；模型名称过长时省略，不挤掉下拉箭头或拉取按钮。下拉菜单沿用账号表面色及公共弹窗的高可读性底色。
- API Key 的查看/隐藏和清除图标都放在输入框内末尾。没有已保存密钥时不预留清除图标位置；清除可以再次点击取消，输入新密钥也会取消待清除状态。清除仅在保存时提交，页面不读取或回显服务端已保存密钥；服务端未配置加密时禁止修改密钥。
- 主/备用输入价、缓存输入价和输出价统一为三行两列，并保留六位小数与整数微单位传输。数字配置最多两列，避免窄屏使用三四列和过小字号。主模型支持套用服务端返回的匹配价格预设，只修改主模型价格和币种，不覆盖备用模型价格。
- 模型列表按账号隔离。切换供应商、接口地址或输入凭据后不沿用旧列表；延迟响应只有在对应来源和凭据仍有效时才写回。已有模型选择保留，模型为空时才自动选择拉取结果第一项；失败和空结果在选择框附近提示，保存/连接测试反馈在对应卡片操作区提示。
- 切换供应商只替换空地址或已知官方默认地址，不覆盖管理员填写的自定义中转地址；供应商选项使用服务端已支持的 OpenAI、DeepSeek、通用第三方、Anthropic 和 Google。独立能力中未在 PC 表单开放的币种、单位名称和输入大小等设置按服务器原值保留，不在保存时丢失。
- 修复成功率和缓存命中率重复乘以 100 的显示错误，费用使用十进制微单位格式化。调用记录提供模型、状态、tokens、缓存输入、耗时、费用、时间和失败信息；工具审计显示所有已读取记录的元数据，不展示工具输入/输出正文。两类记录使用公共玻璃弹窗，最大内容高度 420dp，内容独立滚动。
- 新增 4 项 JVM 价格/接口默认地址测试、6 项设备控件几何/状态测试和 15 项隔离接口设备场景。接口场景直接运行原生页面与 HTTP 客户端，只连接显式指定的设备本地 MockWebServer；不把模拟响应计作真实供应商调用或生产数据库写入验收。
- 最终源码验证：JVM `188/188` 通过；隔离接口构建的全量设备测试 `63/63`，无失败或跳过。恢复生产接口构建后，设备报告包含 63 个唯一用例，其中基础场景 `33/33` 通过，30 个隔离接口场景按地址检查跳过，无失败/错误。Gradle 控制台因跳过事件重复计数显示 `93/63`，以 XML 的 63 个唯一用例为准，不将重复事件计入通过数。
- 生产 Debug APK 已重新安装到 Android 15 模拟器 `emulator-5554`，确认 API 为 `https://5200918.xyz/api`、站点为 `https://5200918.xyz`。独立冷启动进入 `MainActivity`，真实首页显示公开文章和背景图，清空 Logcat 后未发现应用崩溃、ANR 或 WebView 渲染进程崩溃。本轮未推送、部署或修改生产 AI 配置。
- 测试报告保留在 `tmp-android-ai-results-20261013`，模型控件、密钥操作、价格布局及两种审计弹窗截图保留在 `tmp-android-ai-evidence-20261013`；冷启动截图/UI 层级为 `tmp-android-ai-final-20261013.png`/`.xml`。再次执行覆盖核对为 27/27 API 模块、388 个匹配、0 个确认缺失，以及 70/70 路由、24/24 后台入口；这些核对仍不等于实际业务全部通过。
- 后续验收仍包括真实管理员配置写入及外部 AI/OCR/语音/图片供应商测试。知识库文档列表及刷新体验已在下方“Android 知识库管理回归”中补齐并验证；全部 Android 功能移植目标仍不标为完成。

手动核对入口与预期（使用超级管理员账号）：

1. 使用超级管理员登录后，打开“我的 → 个人工作台”，在“管理待办”中点击“后台管理”，再进入“AI 配置”。在主模型、启用的备用模型和各个独立能力中查看模型选择框，右侧拉取图标应完整显示并与选择框等高。
2. 填写可用的接口地址和 API Key 后点击拉取。成功应在选择框旁显示模型数量，下拉可选择返回的模型；没有模型或失败应显示对应提示。尚无外部接口时无需伪造密钥，这项保留待验收。
3. 输入框内查看图标只显示当前输入的密钥；清除图标用于标记保存时删除，再次点击取消。尚未点击保存前不会删除服务端密钥。验证时不要对真实配置误点保存，可使用隔离服务。
4. 查看价格区：第一行主/备用输入价，第二行主/备用缓存价，第三行主/备用输出价。匹配到服务端价格预设后，主模型价格区出现“套用价格”；应用后备用价格应保持不变。
5. 滚动到对应卡片底部点击保存，成功或错误必须在按钮附近可见。连接测试使用已保存配置，不使用尚未保存的输入内容。
6. 滚动到“用量、费用与审计”，点击“调用记录”或“工具审计”。弹窗可内部滚动查看最后一条记录，并可关闭返回原页面；服务端返回 25%/75% 时不得显示 2500%/7500%。

隔离接口回归命令（PowerShell，在 `apps/android` 中执行）：

```powershell
$env:JAVA_HOME = 'D:\app\android-build\jdk17'
$env:ANDROID_HOME = 'D:\app\android-build\android-sdk'
.\gradlew.bat :prototype:testDebugUnitTest :prototype:connectedDebugAndroidTest '-PpreviewApiBaseUrl=http://127.0.0.1:39871' '-PpreviewPortalBaseUrl=http://127.0.0.1:39871' --console=plain
```

接口测试检查构建地址，生产构建会主动跳过；运行后应去掉两项预览地址参数，重新构建并安装生产接口 APK。

## Android 知识库管理回归（2026-10-13）

- 知识库文档不再只显示前 20 篇。页面按 PC 同等接口读取最多 100 篇，点击“索引文档”后在公共玻璃弹窗中滚动查看全部已读取文档；这不表示服务端超过 100 篇的数据已经分页读取。
- 文档行显示关键词/向量/待生成向量/失败状态、片段和向量数量、已配置的 Embedding 模型、索引时间和错误信息。空元数据不显示字符串 `null`；没有 Embedding 时的关键词就绪提示不再显示成索引失败。
- 单篇重建按服务端同步结果反馈，不再误报“已加入队列”。源文章不存在或未发布时，确认返回的失效索引立即从列表移除，即使随后的统计刷新失败也不重新保留该行。
- 批量重建显示扫描、向量就绪、关键词就绪、待处理和失败数量。索引操作和刷新按钮具有忙碌状态及重复提交保护，单篇操作显示对应行的加载图标。
- 知识库统计/列表初始读取与主配置加载分离。知识库接口错误不会阻止主模型配置使用；后续知识库刷新和索引只更新知识库状态，不清空未保存的模型、接口地址、API Key、清除标记、价格或模型选项。
- 操作反馈在知识库卡片和已打开的文档弹窗中可见。操作完成后若读取最新状态失败，会同时保留操作结果与刷新失败提示，允许手动重试。弹窗内容最高 420dp、文档列表最高 360dp、错误反馈最高 112dp，长错误和文档分别可滚动，不遮住关闭按钮。
- 新增 13 项隔离接口设备场景：100 条文档/空元数据、最后一条滚动、关键词与向量同步完成、批量部分失败、初始读取失败恢复、未保存表单保留、移除后的读取失败、索引后的读取失败恢复、索引失败重试与防重复、批量忙碌保护、待向量与索引失败区分、长错误弹窗、英文空状态与按钮布局。均运行真实原生页面/HTTP 客户端，服务仅为设备本地 MockWebServer，不视作真实 Embedding 调用或生产管理员写入验收。
- 最终源码验证：JVM `188/188` 通过；隔离接口构建的全量设备测试 `76/76`，无失败、错误或跳过，其中 AI 管理类包含原有 15 项及新增 13 项，共 28 项。恢复生产接口构建后，XML 报告包含 76 个唯一用例，基础场景 `33/33` 通过，43 个隔离接口场景按地址检查跳过，无失败或错误。Gradle 控制台因跳过事件重复计数显示 `119/76`，不将重复事件计入通过数，以 XML 为准。
- 生产 Debug APK 已覆盖安装到 Android 15 `emulator-5554` 并独立冷启动。构建地址确认 API 为 `https://5200918.xyz/api`、站点为 `https://5200918.xyz`；实际首页正常显示公开文章与背景图，前台为 `MainActivity`，清空 Logcat 后未发现应用崩溃、ANR 或 WebView 渲染进程崩溃。`output/android/hlovet-native-preview.apk` 已更新，并核对 SHA-256 与构建输出一致。
- 报告保留在 `tmp-android-knowledge-results-20261013`，知识库各状态、100 篇文档末行和长错误弹窗截图保留在 `tmp-android-knowledge-evidence-20261013`，生产冷启动截图/UI 层级为 `tmp-android-knowledge-final-20261013.png`/`.xml`。API 核对仍为 27/27 模块、388 个匹配、0 个确认缺失；路由为 70/70，后台入口为 24/24。这些映射结果不替代实际业务验收。
- 本轮没有推送、部署、修改线上 AI 配置或清理既有业务数据。真实管理员配置/索引写入、Google/Passkey 成功路径、FCM、双设备 WebRTC、外部 AI/OCR/语音/图片及 OSS/R2 仍需独立验收，全部 Android 移植目标保持进行中。

手动核对入口与预期（超级管理员账号）：

1. 打开“我的 → 个人工作台 → 管理待办 → 后台管理 → AI 配置”，滚动到“RAG 知识库”。统计应区分向量就绪、关键词就绪、待向量和失败，检索可用性应与服务端返回的状态一致。
2. 点击“索引文档（数量）”，向下滚动到最后一篇。每行应有状态、片段/向量数量和重建图标；仅有实际数据时显示模型、索引时间和错误信息。
3. 点击一篇文档右侧的刷新图标。操作期间该行显示加载状态，其它重建按钮也禁用；完成后直接反馈“关键词可用”“向量可用”“待生成向量”或“索引失败”，不是“已排队”。未配置 Embedding 时可获得关键词索引，不等于已有向量检索。
4. 关闭文档弹窗，点击知识库卡片中的“建立/刷新索引”。完成后查看扫描与各类结果数量；部分失败必须显示失败数，不将整批写成全部成功。该操作会真实修改知识库，并可能调用已配置的 Embedding API，使用生产配置时需留意供应商计费。
5. 在主模型或能力卡片修改字段但不保存，再滚动到知识库点击刷新或建立索引；回到对应配置卡片，输入内容和模型选项应仍在。未点“保存”前，这些配置草稿不应提交到服务器。
6. 当服务暂不可用时，错误应在知识库卡片/弹窗中提示；主模型页面仍可用。恢复服务后点击知识库刷新，正常状态应恢复，原配置草稿仍保留。不要为测试随意停用生产服务，可复用上文的本地隔离接口测试命令。

## Android 备份管理状态与重试回归（2026-10-13）

- 媒体目录的页码、分类、搜索词和重试独立触发接口读取，修复只改变页码而不加载下一页的问题。目录读取失败只影响对应卡片，保留重试入口，不阻塞备份策略编辑。
- 列表刷新、目录查询、数据库备份和媒体任务完成后不覆盖未保存的策略及凭据。策略保存使用服务端确认结果更新表单，已提交凭据随后清空，不回显服务端密钥。
- OSS/R2 测试使用已保存配置，表单未保存时会明确提示；连接成功或失败反馈显示在对应供应商按钮附近。数字字段最多两列，输入框和开关复用公共样式。
- 数据库备份创建成功后立即加入列表；后续刷新失败仍保留已确认的新备份。媒体备份启动后立即显示任务，执行中每两秒刷新，已打开的详情同步更新，任务完成后重新读取媒体目录。
- 数据库/媒体恢复、批量删除和配置导入失败时保留确认弹窗及输入，错误在弹窗内显示，允许重试；提交期间禁止重复操作。恢复前检查禁止恢复时，即使没有服务端警告也显示说明，并禁用文件名输入和确认按钮。
- 备份页面各个列表区块使用稳定键，修复顶部反馈变化造成页面从数据库备份突然跳到媒体目录的问题。校验成功后对应行和结果仍在当前区域可见，不需要重新读取策略。
- 页面状态及操作协程按当前令牌和超级管理员权限隔离。退出、切换账号或权限撤销后清除敏感弹窗及待保存内容；迟到的恢复检查结果不能重新打开已失去权限的弹窗。这不表示已经发送给服务端的操作能被撤销。
- 设备测试运行真实 Compose 页面和 HTTP 客户端，但备份恢复、删除和远端连接响应只来自模拟器内 `MockWebServer`。系统文件选择器的配置包导入/导出、真实数据库恢复和 OSS/R2 远端读写仍需单独验收，不能把这些本地场景计作线上成功。
- 本轮新增 15 项备份设备场景，覆盖目录翻页/搜索/分类、读取失败重试、策略草稿与凭据保留、保存失败重试、留存数字校验、已保存供应商测试及错误反馈、批量删除失败重试、数据库/媒体恢复失败重试、恢复前检查阻断、媒体详情轮询、权限撤销及迟到结果、校验行刷新与位置保持。隔离构建全量设备测试 `91/91` 通过，无跳过、失败或错误；JVM `188/188` 通过。
- 恢复生产接口构建后，XML 包含 91 个唯一设备用例，其中基础测试 `33/33` 通过，58 个隔离接口场景按地址检查跳过，失败/错误为 0；JVM 仍为 `188/188`。控制台因跳过事件重复计数显示 `149/91`，不作为通过数。构建地址已确认 API 为 `https://5200918.xyz/api`、站点为 `https://5200918.xyz`。
- 生产接口 Debug APK 已覆盖安装到 Android 15 `emulator-5554`，独立冷启动进入 `MainActivity`，首页正常显示公开文章与背景图；清空 Logcat 后未发现应用崩溃、ANR 或 WebView 渲染进程崩溃。`output/android/hlovet-native-preview.apk` 已更新，SHA-256 与构建输出一致。
- 本轮报告保留在 `tmp-android-backup-results-20261013`，备份场景截图保留在 `tmp-android-backup-evidence-20261013`，生产冷启动截图/UI 层级为 `tmp-android-backup-final-20261013.png`/`.xml`。API/路由审计仍为 27/27 模块、388 个匹配、0 个确认缺失，以及 70/70 路由、24/24 后台入口；这些代码映射不代替真实业务验收。
- 本机 Docker API 仍不可用，没有重置 Docker、删除卷或修改其配置。未推送、部署或改变生产业务数据；真实管理员写入、系统文件选择器导入/导出、Google/Passkey 成功路径、FCM、双设备 WebRTC、外部 AI/OCR/语音/图片和 OSS/R2 继续单独待验收，完整移植目标仍在进行中。

手动核对入口与预期（超级管理员账号）：

1. 打开“我的 → 个人工作台 → 管理待办 → 后台管理 → 备份管理”；也可从“系统概况”的备份区域进入“备份管理”。普通账号只能看到权限提示，不应读取备份内容。
2. 在“备份策略”修改执行时间或保留天数但不保存，滚动到“媒体文件目录”搜索或切换分类。记录超过 20 条时点击下一页，文件和页码应一起更新；回到策略区，未保存内容应仍在。
3. 点击 OSS/R2 的“测试连接”，未保存策略时先显示保存提示。保存后再测试，成功或错误应在该供应商区块下方可见；不要为测试清除真实凭据，尚未配置远端时不要求连接成功。
4. 点击数据库备份行的盾牌图标进行校验。对应行应更新状态，成功或失败提示在数据库卡片内可见，页面不能突然跳到媒体目录。校验失败不等于恢复可用。
5. 媒体任务存在时打开“详情”，执行中应自动更新状态、文件数、清单和日志。没有已配置远端时可以核对空状态，不应假装上传成功。
6. 恢复、删除和配置覆盖只在隔离测试环境中验证：恢复必须通过预检查并填写准确文件名；请求失败时弹窗和确认内容保留，错误可见。生产环境不要为了验证界面执行恢复、导入或删除。
7. 配置导出应打开系统保存位置选择器；导入应先展示配置包内容范围，确认后才覆盖设置。此项仍需系统文件选择器和可恢复的隔离服务器共同验收。

只复跑本轮隔离设备场景（在 `apps/android` 中执行）：

```powershell
$env:JAVA_HOME = 'D:\app\android-build\jdk17'
$env:ANDROID_HOME = 'D:\app\android-build\android-sdk'
.\gradlew.bat :prototype:connectedDebugAndroidTest '-PpreviewApiBaseUrl=http://127.0.0.1:39871' '-PpreviewPortalBaseUrl=http://127.0.0.1:39871' '-Pandroid.testInstrumentationRunnerArguments.class=xyz.hlovet.portal.prototype.NativeAdminBackupTest' --console=plain
```

测试类只允许设备本地地址，生产构建会主动跳过。运行结束后必须去掉预览参数，重新构建并安装生产接口 APK。

## Android 运营与质量状态回归（2026-10-13）

- 页面按当前令牌和超级管理员权限隔离。普通管理员不读取运营接口；退出、切换账号或撤销权限会清除弹窗和页面协程，迟到的操作结果不能重新显示。这不代表已发给服务器的操作可以撤销。
- 运营概览与生产质量分别读取、分别显示错误。刷新、任务轮询及审计清理不会覆盖未保存的留存策略；审计天数和压测并发/时间按服务端范围严格校验，不再用默认值或裁剪后的值代替无效输入。数字输入最多两列，使用共享字段样式。
- 告警确认和解决使用接口返回结果立即更新对应行，无需等待整页刷新。新运行记录也立即进入列表，即使后续概览读取失败仍保留已确认结果。反馈位于对应操作区域，失败时确认弹窗与输入保留，执行中禁止重复提交。
- 执行中的任务每两秒读取最近 20 条运行记录，支持服务端直接返回 JSON 数组；已打开的详情同步更新，临时读取失败会提示并继续重试，401/403 时停止自动重试。任务完成后重新读取概览，留存策略草稿仍保留。
- 运行记录和依赖版本不再截断为前 12 项；全部已读取项目可滚动查看。运行详情不再限制为 14 行，内容限高并独立滚动，底部指标和关闭按钮可访问。告警行不再在卡片内嵌套卡片。
- 生产质量、压测目标和脚本名称保留服务端英文标签。浏览器验收先确认再执行，通过真实受限 WebView 读取本地公开页面，覆盖 9 个 HTTP 资源检查和 8 个页面的桌面/移动尺寸；这不代替桌面 Chrome 的完整交互验收。
- 浏览器验收修复两种漏报：主页面返回 HTTP 错误不能算作通过；WebView 将过宽页面自动缩小后，检测仍以设定视口为上限，不能因布局视口扩大而掩盖溢出。允许 1px 的密度取整差异，结果显示页面和实测视口宽度，错误说明提供中英文版本。
- 新增 6 项 JVM 测试与 17 项隔离设备场景，覆盖普通管理员门槛、独立读取失败重试、草稿保留、告警立即更新、失败确认保留及重复保护、压测数字校验、任务轮询/数组响应/详情更新、刷新失败后运行保留、恢复阻塞与重试、审计保存/清理、质量检查失败、权限撤销、完整依赖/运行列表、长详情和浏览器成功/HTTP 错误/溢出识别。所有写操作只连接显式指定的设备本地 MockWebServer，不视作生产数据库写入或实际备份恢复通过。
- 验证按阶段记录：全量隔离设备回归 `108/108` 通过；此后补充负数、混合字符和超长数值的粘贴校验，并针对最终代码复跑全部运维设备场景 `17/17` 通过。这 17 项是重复验证，不累计成 125 个独立用例；最终 JVM 单测 `194/194` 通过。
- 恢复生产接口构建后，XML 包含 108 个唯一设备用例，基础场景 `33/33` 通过，75 个隔离接口场景按构建地址主动跳过，失败/错误为 0。控制台的 `183/108` 为跳过事件重复计数，不作为通过数量。生产 API 为 `https://5200918.xyz/api`，站点为 `https://5200918.xyz`。
- 生产 Debug APK 已覆盖安装到 Android 15 `emulator-5554`，独立冷启动进入 `MainActivity`，公开首页文章和背景图正常显示；清空 Logcat 后未发现应用崩溃、ANR 或 WebView 渲染进程崩溃。`output/android/hlovet-native-preview.apk` 已更新，SHA-256 与构建输出一致。
- 报告保留在 `tmp-android-operations-results-20261013` 的 `isolated-full`、`isolated-final`、`production` 三个子目录，截图保留在 `tmp-android-operations-evidence-20261013`；冷启动截图/UI 层级为 `tmp-android-operations-final-20261013.png`/`.xml`。API 核对仍为 27/27 模块、388 个匹配、21 个明确别名、11 个动态/解析器候选、0 个确认缺失；路由为 70/70，后台入口为 24/24。这些代码映射不替代真实业务验收。
- 本轮没有推送、部署、改变生产配置或清理既有业务数据。真实运维写操作、备份恢复、系统文件选择器导入/导出、Google/Passkey 成功路径、FCM、双设备 WebRTC、外部 AI/OCR/语音/图片和 OSS/R2 仍需独立验收；完整 Android 移植目标保持进行中。

手动检查入口与预期（超级管理员账号）：

1. 打开“我的 → 个人工作台 → 管理待办 → 后台管理 → 运营与质量”；也可从“系统概况”右上角的设置图标进入。普通账号应显示权限提示，不应读取运营数据。
2. 在“审计留存”修改天数但不保存，点击页面刷新，再查看输入内容，应保留未保存值。并发设为 `0` 后点击“开始只读压测”，应直接在压测区域提示合法范围，不应打开确认框或发起压测；完成检查后恢复原输入。
3. 使用隔离测试环境的告警执行“确认/解决”：状态立即改变，解决后该行移出未解决列表。服务失败时弹窗保留并显示错误；执行中确认按钮禁用。不要为了验证界面处理尚未排查的生产告警。
4. 在允许压测的隔离服务器上选择只读接口，设为 `2` 并发、`10` 秒并确认启动。运行立即显示在“最近运行记录”，打开详情应自动从执行中更新为最终状态；不要对生产站点盲目提高并发。
5. 点击“依赖评估”并确认，查看完整的已读取版本列表；点击一条运行记录，长详情可滚动到最后一项指标，关闭按钮仍可使用。依赖读取失败与依赖安全漏洞不是同一个概念。
6. 点击“浏览器验收”并确认，在同一卡片中查看发布资源及桌面/移动页面的逐项结果。任一 HTTP 错误、图片失败或横向溢出都应标记问题，而不是显示全部通过；该检查只读公开页面，不写文章或配置。
7. 审计清理和恢复演练只在可恢复的隔离服务器验证。未配置 OSS/R2 时对应按钮禁用；即使本地演练显示通过，也不等于真实数据库恢复和业务恢复全部通过。

只复跑本轮隔离设备场景（PowerShell，在 `apps/android` 中执行）：

```powershell
$env:JAVA_HOME = 'D:\app\android-build\jdk17'
$env:ANDROID_HOME = 'D:\app\android-build\android-sdk'
.\gradlew.bat :prototype:testDebugUnitTest :prototype:connectedDebugAndroidTest '-PpreviewApiBaseUrl=http://127.0.0.1:39871' '-PpreviewPortalBaseUrl=http://127.0.0.1:39871' '-Pandroid.testInstrumentationRunnerArguments.class=xyz.hlovet.portal.prototype.NativeAdminOperationsTest' --console=plain
```

去掉最后一项测试类参数可运行全部隔离设备回归。测试结束后必须去掉两项预览地址参数，重新构建并安装生产接口 APK。

## Android 系统概况与缓存维护（2026-10-13）

- 系统概况补齐 MySQL 版本、容量、迁移数量及最近迁移，以及 Redis 版本、键数、内存上限和连接数。可靠性显示已覆盖/总文件数、成功备份来源和各类异常计数；未读取的指标保持“无法读取”，不伪装为零。
- 慢请求、API 错误和前端错误分别展示路径、时间和错误详情，不再混合后只保留前五项。RSS 内存和磁盘使用率使用接口采样绘制趋势，磁盘图包含预警线；没有采样时显示等待状态。
- 两页以令牌和超级管理员权限为状态边界。撤销权限或切换账号会销毁页面协程和弹窗；分批请求会在批次间检查取消状态，不继续发送后续批次。已送到服务端的单次请求不能撤销。
- 系统立即备份失败时，错误位于确认框内，输入和重试入口保留，执行中阻止重复提交。成功返回后先更新备份列表、文件数及数据库/媒体总大小，再刷新；刷新失败不能抹掉已经确认的备份结果。
- Redis 概览与缓存键独立读取、独立重试。搜索、分类、类型和扫描数量仅重新查询缓存键，不重复读取概览；切换查询会清除旧批次选择，刷新仍保留当前查询。概览补齐内存占比，未配置上限时显示未限制；命中率按服务端的 0~1 比例转换成百分数。
- 缓存列表支持全选当前扫描批次。删除与批量 TTL 按服务端最多 20 个键分批处理，不再静默截掉第 21 项及以后。部分失败保留已确认结果与剩余项目，重试不重复已确认批次，最终提示累计完成数量。若失败批次已经发生服务端变化但没有返回确认，客户端不能声称该批次未执行。
- TTL 原始输入保留，负数、混合字符、空值和超长整数直接报错，合法范围为 60~31536000 秒；认证缓存没有手动 TTL 入口。失败反馈位于当前弹窗内，批量失败仍保留所填数值。
- 缓存详情只滚动内容，标题和关闭按钮固定可见；弹窗高度在软键盘弹出后按剩余空间重新计算，不把顶部挤出屏幕。不再在弹窗内部套一张值卡片，详情和下拉菜单使用统一 `HlovetUi.dialogSurface`，避免透明卡片使底层文字透入。
- 新增 3 项 JVM 解析/备份结果测试和 19 项隔离设备场景。设备写请求仅允许精确的 `http://127.0.0.1:39871` 构建地址，不把模拟返回当成生产数据库、Redis 或实际备份操作通过。
- 本轮按阶段保留报告：首次系统/缓存专项 `16/16` 通过；两次全量隔离回归分别为 `125/127` 和 `126/127`。第一轮暴露公告等待超时和同名英文标题选择器问题，第二轮仅缓存长详情在软键盘出现后关闭按钮不可见；公告及英文选择器已复跑通过。另一轮 20 项专项中的失败来自全选坐标未触发，改为语义点击并断言选择数后验证通过。键盘布局修复后的最终系统/缓存专项为 `19/19` 通过，JVM 为 `197/197`；重复场景不累计，也不宣称最终全量 `127/127` 已通过。
- 去除预览参数后的生产接口构建成功；设备 XML 包含 127 个唯一用例，其中 33 个基础场景通过、94 个隔离接口场景主动跳过、失败/错误为 0，JVM 仍为 `197/197`。控制台 `221/127` 为跳过事件重复计数，不采用该数字作为通过数。构建地址已确认 API 为 `https://5200918.xyz/api`、站点为 `https://5200918.xyz`。
- 生产 Debug APK 已覆盖安装到 Android 15 `emulator-5554`，独立冷启动进入 `MainActivity`，公开首页文章和背景图正常显示；清空 Logcat 后未发现应用崩溃、ANR 或 WebView 渲染进程崩溃。`output/android/hlovet-native-preview.apk` 已更新，与构建输出 SHA-256 相同：`2EA0738A13DDF1C6AF2009E8C3E22F9451D74575419BC173F52D506C64DD38C0`。
- 报告保留在 `tmp-android-system-cache-results-20261013`，最终专项和生产报告分别为 `isolated-final`、`production`；截图保留在 `tmp-android-system-cache-evidence-20261013`。最终冷启动截图/UI 层级为 `tmp-android-system-cache-final-20261013.png`/`.xml`。API 映射为 27/27 模块、388 个匹配、21 个明确别名、11 个动态/解析器候选、0 个确认缺失；路由为 70/70，后台入口为 24/24，仍不代替业务验收。
- 经用户授权关闭 Docker 可选推理及 AI 助手开关，原设置备份为 `%APPDATA%/Docker/settings-store.before-disable-inference-20261013.json`。不可访问的运行时 socket 目录仅改名保留，未重置 Docker、删除卷或迁移数据；WSL 数据位置仍为 `D:/files/DockerDesktop/wsl`。Docker 已恢复，本地 MySQL/Redis 为 healthy，原 API/Web 容器正常运行；真实 `/health/ready` 返回 200 且数据库/Redis 检查均为 true，`/site-settings/public` 返回 200，无令牌访问系统及缓存管理接口均返回 401。可选开关关闭不影响本项目远端 AI API 配置。
- 上述 Docker 检查只证明本地环境恢复和公开读取/无令牌门槛正常；真实管理员备份、Redis 批量删除/TTL、数据库恢复、系统文件选择器导入/导出、Google/Passkey 成功路径、FCM、双设备 WebRTC、外部 AI/OCR/语音/图片和 OSS/R2 仍待独立验收。本轮未推送、部署或改变生产业务数据，完整移植目标仍在进行中。

手动检查入口与预期（超级管理员账号）：

1. 打开“我的 → 个人工作台 → 管理待办 → 后台管理 → 系统概况”，查看数据库迁移、Redis 内存及连接数；向下查看分开的错误列表和两张资源趋势图。切换英文后应使用对应英文标题，错误详情保留服务端原文。
2. 只在可恢复的隔离环境点击“立即备份”并确认。失败时弹窗仍在，错误可见；成功后最近备份立即更新，后续读取失败仍保留已确认的结果。
3. 打开“后台管理 → 缓存管理”，搜索或切换类型，概览不应重复闪动；扫描数量可选 10/20/50/100。Redis SCAN 的 count 是扫描提示，不保证每批恰好等于这个数量。
4. 全选当前批次，在隔离环境批量修改业务缓存 TTL。输入 `-60`、`60x` 或 `31536001` 后保存应显示错误且不发送写请求；输入合法值后失败可重试。认证键不得提供 TTL 修改。
5. 打开缓存详情，长内容可滚动，关闭按钮仍可见，底层页面文字不应与详情叠在一起。复制的内容以服务端脱敏结果为准。
6. 缓存删除会立即影响登录会话和业务缓存，只在隔离环境验证。超过 20 项应全部分批处理，失败时可以只继续未确认项；不要为了验证 UI 清理真实用户的登录缓存。

只复跑本轮设备场景（PowerShell，在 `apps/android` 中）：

```powershell
$env:JAVA_HOME = 'D:\app\android-build\jdk17'
$env:ANDROID_HOME = 'D:\app\android-build\android-sdk'
.\gradlew.bat :prototype:testDebugUnitTest :prototype:connectedDebugAndroidTest '-PpreviewApiBaseUrl=http://127.0.0.1:39871' '-PpreviewPortalBaseUrl=http://127.0.0.1:39871' '-Pandroid.testInstrumentationRunnerArguments.class=xyz.hlovet.portal.prototype.NativeSystemCacheTest' --console=plain
```

测试结束后必须去掉预览地址参数，重新构建并安装生产接口 APK。完整 Android 功能目标仍在进行中，静态映射和隔离场景不替代真实业务验收。

## Android 安全管理表单与记录回归（2026-10-13）

- 配置和三类记录独立读取、独立重试。配置读取失败不阻止记录显示，记录失败不影响配置编辑；搜索、状态筛选、分页和切换记录类型只查询记录，不重新读取或覆盖表单。
- 页面与协程以当前令牌、管理员和超级管理员权限为边界。普通管理员可读取但不能编辑或测试 SMTP；普通用户不发送安全管理请求。账号切换、撤销权限及超级管理员降为普通管理员后，旧表单、密钥、反馈和记录详情全部销毁，迟到请求不能重新显示；已经送达服务端的请求不能撤销。
- 刷新保留配置草稿、两项新密钥和数字原始输入。表单没有修改时才采用最新服务端设置；密钥是否已配置、加密可用性和更新时间继续取最新返回值。执行保存/测试期间禁用字段和重复操作；成功保存用服务端确认值更新表单，并清空本次提交的密钥。
- SMTP 端口严格限制为 1~65535，登录失败阈值为 1~5。负数、混合字符、空值及超长整数保持原样并报错，不还原为旧值或静默裁剪。SMTP 和 Turnstile 开启时检查所需配置，未配置加密时禁止输入新密钥；邮件禁用且发件邮箱为空时省略该字段，并使用服务端返回值确认实际设置，不把空字符串当作合法邮箱提交。
- SMTP 连接测试只使用已保存设置。有未保存内容时先提示保存，不把旧设置测试成功误报为当前草稿有效。配置保存、测试和记录读取错误分别出现在相应区域；服务端返回的校验错误数组按行显示，不直接展示 JSON 数组。
- 记录不再在外层卡片中嵌套行卡片。状态菜单使用 `HlovetUi.dialogSurface`；完整主题、投递错误和来源信息可点开统一详情，内容限高滚动，关闭按钮保持可见。空的后续分页仍提供上一页；客户端不会把 JSON null 显示成“null”，也不会读取或展示验证码明文、密码和加密字段。
- 补齐设备登录验证、订阅日报、解除双因素、移除通行密钥和敏感操作验证的中英文名称。字段、开关、无边框命令按钮、密钥查看图标及表单反馈沿用公共设计系统。
- 新增 5 项 JVM 单测及 23 项安全管理设备场景；最终专项 `23/23` 通过，JVM 总计 `202/202` 通过。前几轮报告中的菜单选择歧义、异步等待不足及点击旧按钮节点均保留在 `tmp-android-security-results-20261013`，修复的是测试选择与同步方式，没有削弱应用的错误处理或重复提交保护。最终专项报告为 `isolated-final`，截图在 `tmp-android-security-evidence-20261013/isolated-final`。
- 随后完整隔离设备回归 `150/150` 通过，XML 中 150 个唯一用例、0 跳过、0 失败/错误，报告保留在 `isolated-full`。该轮包含此前完成的系统/缓存键盘修复，取代旧的 `126/127` 作为最新全量结果。此后只调整保存错误截图的滚动位置，单项再次 `1/1` 通过；补拍报告与可见错误截图分别在 `isolated-evidence` 和 `tmp-android-security-evidence-20261013/isolated-evidence`。专项和单项均为重复回放，不累计到 150 个独立用例中。
- 本地 Docker 真实 API 检查 `13/13` 通过：超级管理员读取配置和三类记录、各类筛选后第二页查询、匿名读取返回 401、普通用户读取/保存/SMTP 测试返回 403。配置响应未包含明文密钥，风险列表当时总数为 33，第一页返回 10 条。结果保留在 `tmp-android-security-api-check-20261013.json`。
- 上述真实 API 检查在原本地容器内使用现有账号生成 120 秒测试令牌，令牌未打印或持久化，不是密码或二次验证登录测试；没有超级管理员写入、配置修改或外部 SMTP 连接。本地没有已有普通管理员账号，该服务端角色场景明确跳过，普通管理员只读界面另由隔离设备场景核对。原 MySQL/Redis/API/Web 容器均正常，`/health/ready` 的数据库及 Redis 检查通过，数据库卷未重建。
- 正式接口恢复构建后的 JVM 单测仍为 `202/202`；设备 XML 包含 150 个唯一用例，其中 33 个基础场景通过、117 个隔离场景因地址检查主动跳过、0 个失败/错误。控制台显示的 `267/150` 来自跳过事件重复计数，不是通过数。报告在 `tmp-android-security-results-20261013/production`；构建地址确认是 `https://5200918.xyz/api` 和 `https://5200918.xyz`。
- `output/android/hlovet-native-preview.apk` 已更新并覆盖安装到 Android 15 `emulator-5554`；随后独立冷启动，窗口焦点为 `MainActivity`，公开首页文章及背景图正常显示。清空后的 Logcat 未发现应用崩溃、ANR 或 WebView 渲染进程崩溃。冷启动截图与 UI 层级为 `tmp-android-security-final-20261013.png`/`.xml`；预览副本与构建输出的 SHA-256 相同：`F705CF263E9391FD768AB9814E7A0BC5E59CC8A68C3D395DA310E0B1B3BF8963`。
- 本轮未推送、部署或修改生产业务数据，也未清理既有业务数据或测试报告。真实管理员成功写入、SMTP 连接、文件选择器导入/导出、Google/Passkey 成功登录、FCM、双设备 WebRTC、外部 AI/OCR/语音/图片和 OSS/R2 仍需独立验收；完整 Android 移植目标保持进行中。

手动核对入口与预期：

1. 打开“我的 → 个人工作台 → 管理待办 → 后台管理 → 安全管理”。普通管理员只读，超级管理员可保存配置和测试 SMTP，普通账号应看到权限提示。
2. 修改 SMTP 主机或端口但不保存，点击右上角刷新，再查看输入内容，应保留草稿。切换“邮件任务/验证码/风险事件”，配置也不应被重置。
3. 端口输入 `-587`、`587x` 或 `65536`，点击“保存配置”，应在按钮上方提示合法范围，并保留原输入；阈值输入 `6` 也应提示错误。检查后恢复正确值，不对生产配置盲目保存。
4. “测试 SMTP”需要服务端邮件已启用；修改内容未保存时点击应提示先保存。连接失败应显示原因，允许重试，不应假装已经发出测试邮件；该接口检查连接，不是给用户发送一封邮件。
5. 在可恢复的隔离服务器保存配置：失败后草稿和新密钥保留，成功后采用服务器确认值，本次密钥输入清空。已保存密钥不回显；留空不会覆盖原密码或 Secret。
6. 在记录区域选择状态、输入关键词和翻页，查看数据及页码一起更新。没有匹配结果时应显示空状态，不应隐藏仍可返回的上一页按钮。
7. 点开一条记录，查看完整主题、错误或来源。长内容在详情内滚动，底层页面不能误触，关闭按钮不应被挤出屏幕；详情不应包含实际验证码和服务器密钥。
8. 切换英文后查看记录类型、验证用途和详情按钮。错误详情保留服务端原文；客户端 HTTP 错误兜底、字段校验和已知业务类型使用所选语言。

复跑本轮设备场景（PowerShell，在 `apps/android` 中执行）：

```powershell
$env:JAVA_HOME = 'D:\app\android-build\jdk17'
$env:ANDROID_HOME = 'D:\app\android-build\android-sdk'
.\gradlew.bat :prototype:testDebugUnitTest :prototype:connectedDebugAndroidTest '-PpreviewApiBaseUrl=http://127.0.0.1:39871' '-PpreviewPortalBaseUrl=http://127.0.0.1:39871' '-Pandroid.testInstrumentationRunnerArguments.class=xyz.hlovet.portal.prototype.NativeAdminSecurityDeviceTest' --console=plain
```

测试写请求只允许精确的设备本地地址，生产构建会主动跳过；结束后必须去掉预览地址参数，重新构建并安装生产接口 APK。真实 SMTP 服务连接和生产设置变更仍需单独验收。

## Android 外部集成配置与投递回归（2026-10-13）

- Google 配置、Webhook 端点和投递记录独立读取、独立显示错误及重试。操作端点或投递只刷新相关列表，不重新读取 Google 表单；页面刷新保留未保存的 Google 字段和新 Secret，未修改时才采用最新服务器值。
- 页面、弹窗和协程以访问令牌及超级管理员权限为边界。切换账号或失去权限会清空草稿、Secret、详情和反馈；迟到保存不能显示到新账号。普通管理员与普通用户均没有外部集成管理权限，不发送管理请求。已送到服务器的单次操作无法由客户端撤销。
- Google 保存校验加密配置、启用所需字段、回调协议及字段长度。空 Secret 不提交，成功采用服务器确认值并清空本次 Secret；失败保留字段并显示具体原因，执行中禁用重复提交。长输入原样保留并报错，不静默截短。
- Webhook 创建使用统一玻璃弹窗，固定标题和操作区、限高滚动表单，并按软键盘剩余空间布局。名称、HTTPS 地址、16~255 位签名 Secret 和事件选择均校验；取消清空未保存密钥，失败保留弹窗和输入供重试。
- 创建、启停和删除先更新服务端已确认的本地行，再读取列表；后续读取失败不会撤销已确认结果。端点行不再嵌套卡片；详情提供完整地址、事件、数量和错误。删除确认明确说明端点及其投递记录会一并删除。
- 测试事件和投递重放均需确认，会影响真实外部系统。服务端测试事件的空 HTTP 201 是合法成功；读取接口空响应则显示错误。重放返回成功仅表示请求完成，不等于外部投递成功，必须查看最终投递状态。
- 显示服务端返回的全部最近记录（最多 100 条），不再只显示前 30 条。待投递状态每五秒自动更新，已打开详情同步更新；遇到 HTTP 401/403 停止自动轮询。详情补齐下次尝试和投递成功时间，长内容限高滚动，关闭按钮保持可见。
- 输入框、开关、复选框、无边框命令按钮、密码可见性图标和反馈沿用共享组件；Google 图标复用彩色资源。已知状态、客户端校验和错误兜底支持中英文，服务器错误正文保留原文。
- 新增 7 项 JVM 用例及 29 项隔离设备场景；本轮 JVM 总计 `209/209` 通过。设备写请求只允许精确的 `http://127.0.0.1:39871` 构建地址，不把模拟保存和投递算作生产配置或真实外部连接验收。
- 真实本地 Docker API 检查 `20/20` 通过：超级管理员读取三类数据且配置/端点响应没有明文 Secret，匿名请求返回 401，普通用户读取及所有写入路线返回 403，无效 Google/Webhook 草稿返回 400，不存在的重放返回 404，没有符合条件端点时测试请求合法返回空 HTTP 201；安全及 Google 配置前后完全相同。报告为 `tmp-android-integrations-api-check-20261013.json`。
- 本地没有已有普通管理员账号、没有配置密钥加密，因此真实普通管理员角色检查及加密 Webhook 成功写入两类场景明确未执行。脚本仅在容器内为现有账号生成 180 秒测试令牌，未打印或持久化，不代表密码、二次验证或 Google 登录验收；没有创建测试端点，也没有对外投递。
- 前两轮外部集成专项分别为 `15/29`、`27/29`；失败涉及密码掩码断言、对固定按钮执行滚动、时区写死、虚拟时钟没有推进，以及打开长详情前没有等待独立投递读取完成。测试辅助方法和等待方式已修正，未关闭错误处理或削弱断言；三项定向回放 `3/3` 通过，阶段报告保留在 `isolated-first`、`isolated-second`、`isolated-focused`。
- 首轮计划 179 项的全量回归在第 114 项中止，实际 113 项通过、1 项失败；外部集成 29 项全部通过。失败是安全管理测试 Activity 销毁时 Compose `SlotWriter.moveSlotGapTo` 的数组越界，根因尚未确认，不宣称已修复。原安全管理 23 项随后复跑全部通过，并新增一项包含八轮进入、读取失败、重试及返回操作的组合销毁回归，该项单独通过。崩溃与复跑报告分别保留在 `isolated-full-first`、`isolated-security-repeat`、`isolated-security-cycle`。
- 第二轮完整隔离回归跑完 180 项：176 项通过、4 项失败、0 跳过/错误，报告保留在 `isolated-full-second`。4 项均在外部集成测试的 `field()` 等待中超时；测试结束后截图和界面节点显示 Google 表单已加载，但结束后截图不能证明超时当刻的状态。本轮没有再次发生组合销毁崩溃，仍不能认定之前的崩溃已修复。
- 随后的两轮专项为 `28/29` 和 `26/29`，报告为 `isolated-third`、`isolated-fourth`；定向诊断回放 `5/5` 通过。最终辅助方法按稳定区域 key 定位，再独立等待输入框，不在等待过程中反复扫描整个列表；文字查找先使用已存在节点，并在超时当刻保留截图和节点。轮询测试在详情就绪后才允许模拟接口改变状态，继续断言五秒更新、403 后仅一次拒绝请求及停止轮询，不把初始化期间推进的虚拟时间误当成测试起点。业务断言和十秒查找超时没有放宽。
- 上述调整后的最终外部集成专项 `29/29` 通过，0 跳过、0 失败/错误，XML/HTML/截图保留在 `tmp-android-integrations-results-20261013/isolated-final`；专项为重复回放，不累计成新的独立用例。调整后尚未再次跑全量 180 项，最新全量仍为 `176/180`，不能用专项通过替代完整回归。先前 Compose 组合销毁数组越界的根因仍未确认。
- 去掉预览参数后的正式接口构建成功，JVM 仍为 `209/209`；设备 XML 包含 180 个唯一用例，其中 33 个基础场景通过、147 个隔离场景按地址检查跳过、0 失败/错误。控制台 `327/180` 是跳过事件重复计数，不是通过数；报告保留在 `tmp-android-integrations-results-20261013/production`。构建地址确认是 `https://5200918.xyz/api` 和 `https://5200918.xyz`。
- 最新 APK 已更新到 `output/android/hlovet-native-preview.apk` 并覆盖安装到 Android 15 `emulator-5554`。独立冷启动为 `MainActivity`，真实公开文章与背景图正常显示，清空后的 Logcat 没有应用崩溃、ANR 或 WebView renderer 崩溃；截图和 UI 层级为 `tmp-android-integrations-final-20261013.png`/`.xml`。副本与构建输出的 SHA-256 均为 `8B4947E64ECCB9304593EADB9B9CABE8C59F9E0984DD7639B5E9F262E6923FD7`。
- 额外的正式后台 HTTPS 深链冒烟命令被本机执行策略拦截，未执行，也没有换方式绕过。未登录和非超级管理员的页面门槛计入隔离专项，不把这个正式深链场景算作通过。本轮未推送、部署、清理既有文件或改变生产业务数据；真实 Google/Passkey 授权、管理员成功写入、系统文件选择器、FCM、双设备通话和外部供应商仍待独立验收，完整移植目标保持进行中。

手动核对入口与预期（超级管理员账号）：

1. 打开“我的 → 个人工作台 → 管理待办 → 后台管理 → 外部集成”。确认分别显示 Google 登录、Webhook 端点、最近投递；普通账号应仅显示权限提示。
2. 修改 Client ID 但不保存，点击页面刷新，输入应保留；新增 Secret 也应保留。检查后可返回页面放弃草稿，不对生产配置盲目保存。
3. 只在有加密配置的隔离服务器验证 Google 保存：输入超过 255 字符的 Client ID 或非 localhost 的 HTTP 回调应直接报错；接口失败时保留输入，成功后字段使用服务器确认值，Secret 输入清空，原已保存 Secret 不回显。
4. 点击 Webhook 区域新增图标，输入名称、HTTPS 地址和至少 16 位 Secret，选择事件；软键盘打开后可滚动到最后一个事件，顶部关闭与底部保存都应可用。点击关闭后重开，未保存字段和 Secret 应为空。
5. 只使用允许测试的接收地址创建端点。创建/启停成功后立即显示相应结果；发生失败应在当前操作区域或弹窗显示错误，可重试，不应显示成功。Google 未保存表单不应被端点操作覆盖。
6. 启用订阅 integration.test 的测试端点后，“发送测试事件”才可用。第一次点击仅打开确认；取消不发送，确认才发起真实请求。投递记录中查看待投递、重试、错误和最终成功状态；重放可能造成接收方重复操作，请确认接收方幂等处理。
7. 点开投递详情，完整错误在内容区滚动，关闭按钮保持可见；待投递的打开详情应随轮询更新。列表最多是服务端最近 100 条，并非所有历史记录；删除端点会同时删除对应投递记录。
8. 切换英文后查看表单、确认框、投递状态和详情。退出或切换账号后不得保留前一个账号的密钥草稿、详情或保存提示。

复跑外部集成设备场景（PowerShell，在 `apps/android` 中）：

```powershell
$env:JAVA_HOME = 'D:\app\android-build\jdk17'
$env:ANDROID_HOME = 'D:\app\android-build\android-sdk'
.\gradlew.bat :prototype:testDebugUnitTest :prototype:connectedDebugAndroidTest '-PpreviewApiBaseUrl=http://127.0.0.1:39871' '-PpreviewPortalBaseUrl=http://127.0.0.1:39871' '-Pandroid.testInstrumentationRunnerArguments.class=xyz.hlovet.portal.prototype.NativeAdminIntegrationsDeviceTest' --console=plain
```

该测试类只接受精确设备本地地址，不会对真实 Google 配置或外部系统发送写请求；结束后去掉预览地址重新构建并安装正式接口 APK。真实 Google 授权和真实 Webhook 接收方仍需独立验收。

## Android 可信设备持久化与真实本地账号检查（2026-10-13）

- 修复原生可信设备 Cookie 仅在内存保存的问题。`MainActivity` 在网络初始化前安装专用处理器，只接受服务端的 `hlovet_trusted_device`，不保存其他 Cookie，也不把它当作访问令牌。
- 凭据使用 Android Keystore AES-GCM 加密并放入 `noBackupFilesDir`，不参与系统备份。协议、域名和有效端口组成独立来源，来源同时参与密文认证；切换服务器不会发送原服务器的凭据，密文复制到其他来源不能解密。
- 接受的 Cookie 必须是合法的 32~128 字符令牌、根路径及当前域名；持久化最长一年，过期或服务端 `Max-Age=0` 时清除。会话 Cookie 只留在内存，Secure Cookie 不在 HTTP 中接收或发送。并发存储和 Keystore 建钥有共享锁，磁盘或密文错误按未信任处理，不回退到明文。
- 同来源 Activity 重建复用当前处理器；进程重新初始化时从加密文件加载。退出登录只清除加密登录会话，不主动删除设备 Cookie，是否仍然信任该设备由服务端账号与指纹记录决定。取消信任的 API 修改服务端记录，不要求清除客户端 Cookie；本轮没有完成真实取消信任后再登录的端到端验收。
- 新增 19 项 JVM 用例全部通过，JVM 总计 `228/228`。11 项 Android 15 专项全部通过，覆盖加密文件回读、无明文、损坏文件、来源交换、过期/删除、并发实例、切换服务器、退出会话，以及真实 `HttpURLConnection` 的 Cookie 收发、处理器重建、端口隔离和 Google 类 302 响应。重建处理器是进程初始化的模拟，不替代真实 Google 授权或已登录设备强制停止后的业务验收。专项报告保留在 `tmp-android-trusted-device-results-20261013/focused`。
- 新增只允许 `http://127.0.0.1:3001` 构建地址的真实本地 API 测试，使用 ADB 端口转发连接现有 Docker，不伪造访问令牌。注册、密码登录、刷新令牌、读取账号/隐私、修改资料/@username/语言、安全提醒偏好、错误密码、无验证令牌、验证令牌用途隔离/一次性、修改邮箱/密码、审计与登录会话记录、退出后刷新令牌失效，共 16 个检查点通过。拒绝路径断言具体服务端校验错误，不能用网络失败充当校验通过。
- 上述真实检查是一条 JUnit 业务用例中的 16 个检查点，不计为 16 条独立设备用例。首次夹具昵称超出 24 字符被服务器拒绝，缩短夹具后第二轮及收紧错误断言的最终轮均通过；报告分别保留在 `local-first`、`local-second`、`local-final`。成功产生的本地账号 ID `12`、`13` 均保留，用户名为 `native_api_15939077ef27_u`、`native_api_49a407748e7a_u`，昵称为 `Android API checked`；账号、资料、安全/隐私审计记录可在本地站点查看，随机密码和访问令牌不打印、不写入报告。
- 本地现有邮件服务、人机验证及新设备邮件验证均未启用，测试按现有策略执行，没有改变这些策略。取得“仅配置本地测试密钥”的授权后，生成独立凭据加密密钥并保存在已忽略的 `output/android/local-api-testing/credential.env`，通过同目录的 `docker-compose.credential-key.yml` 传入本地 API；根 `.env` 和线上配置均未修改。只重建原 Docker 项目 `lingxi_portal` 的 API 容器，未重建数据库卷，随后 `/health/ready` 通过。
- 加密配置就绪后真实本地业务两条 JUnit 用例全部通过，0 跳过/失败/错误：账号凭据 16 项，双因素 9 项，共 25 个检查点。双因素覆盖密码强验证后绑定、真实 TOTP 确认、六位恢复码生成、TOTP 强验证、字母恢复码大小写与一次性、错误密码不能解绑、正确密码解绑及审计、解绑后普通登录。报告保留在 `tmp-android-trusted-device-results-20261013/local-encrypted`，账号 ID `14`（`native_api_be7be9835e2d_u`）、`15`（`native_api_647b4f8b46e3`）及业务记录均保留；密码、TOTP Secret、恢复码和令牌不写入报告。
- 本地测试密钥需要保留并在后续 Compose 重建时继续使用；删除或轮换可能使本轮加密测试数据无法读取。此次 Compose 提示 `REFRESH_TOKEN_SECRET` 未设置，操作前没有保存完整容器环境基线，因此不宣称所有环境变量逐字相同；真实登录、刷新、密码修改及退出失效均通过重建后的检查。该配置不应用于生产。
- 新增可信设备后的首轮完整隔离回归计划 193 项，实际执行 66 项：65 通过、1 失败，剩余 127 项未执行。失败发生于外部集成 `unavailableEncryptionDisablesSecretAndSave` 测试 Activity 销毁，Compose 报 `Must run runDetachLifecycle()` 并终止测试进程；报告保留在 `isolated-full-first`，不把中断后的项目算作通过。原有 `SlotWriter.moveSlotGapTo` 数组越界与此次异常根因均尚未确认。
- 本地容器使用生产 Cookie 策略，HTTP 不可用于真实可信设备或登录挑战的验收；测试没有放宽 Secure。Google/Passkey、真实新设备验证、文件选择器、管理员成功写入、FCM、双设备通话及外部供应商继续单独验收。上述原生 API 检查也不替代 Compose 页面点击、成功提示和错误提示的 UI 验收。

手动核对可信设备（正式 HTTPS 站点，有效账号）：

1. 使用密码登录并按服务端要求完成新设备验证，进入“我的 → 个人工作台 → 隐私与数据”，确认当前设备已在可信设备列表；如果未产生可信设备记录，不将该账号当作此场景的前提。
2. 从 Android 系统强制停止应用并重新打开，再退出登录、用同一账号重新登录。已经信任的设备不应因为应用进程重启而重新变成新设备；账号已绑定的双因素认证仍按当前服务端策略执行。
3. 在可信设备列表取消当前设备信任，然后退出再登录。启用新设备验证时应重新要求验证，客户端保留的 Cookie 不能绕过服务器取消信任。
4. 修改邮箱/密码时选择密码验证，错误密码应在当前弹窗显示错误；正确密码后继续显示对应操作界面，操作成功应有提示，不跳回登录页面。该 UI 场景仍需真实页面独立核对。

复跑专项（PowerShell，在 `apps/android` 中）：

```powershell
$env:JAVA_HOME = 'D:\app\android-build\jdk17'
$env:ANDROID_HOME = 'D:\app\android-build\android-sdk'
.\gradlew.bat :prototype:testDebugUnitTest :prototype:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=xyz.hlovet.portal.prototype.NativeTrustedDevicePersistenceTest' --console=plain
```

真实本地账号业务检查需要现有 Docker API、注册开启、邮件/Turnstile 验证未启用，不会代为更改这些策略。每次运行会保留凭据场景账号；启用双因素场景时另保留一个账号。先在仓库根目录复用已生成的本地密钥启动 API，再建立端口转发：

```powershell
docker compose --env-file .env --env-file output/android/local-api-testing/credential.env -p lingxi_portal -f docker-compose.yml -f output/android/local-api-testing/docker-compose.credential-key.yml up -d --no-deps --no-build api
& 'D:\app\android-build\android-sdk\platform-tools\adb.exe' -s emulator-5554 reverse tcp:3001 tcp:3001
```

切到 `apps/android` 并设置上面的 Java/Android 环境变量，再执行：

```powershell
.\gradlew.bat :prototype:connectedDebugAndroidTest '-PpreviewApiBaseUrl=http://127.0.0.1:3001' '-PpreviewPortalBaseUrl=http://127.0.0.1:3000' '-Pandroid.testInstrumentationRunnerArguments.class=xyz.hlovet.portal.prototype.NativeLocalAccountApiTest' --console=plain
```

双因素业务用例额外要求预先确认本地服务端凭据加密已正确配置，才可添加 `-Pandroid.testInstrumentationRunnerArguments.localCredentialEncryptionConfigured=true`。本轮已按上述本地覆盖配置执行并通过；这个参数只是测试前提，不配置密钥，也不能绕过服务端校验。测试完成必须去掉预览地址参数，重建并安装正式接口 APK。

## Android 本地真实隐私界面回归（2026-10-14）

- 新增 `NativeLocalPrivacyDeviceTest`，只接受 `http://127.0.0.1:3001`、既有邮件及 Turnstile 验证未启用的本地策略和明确的加密配置检查参数。每条用例新注册一个账号，不伪造访问令牌、不写生产站点、不删除测试账号。共享 TOTP 计算与本地策略读取放在 `NativeLocalAccountFixtures`，密码、令牌、TOTP Secret 和恢复码不写入报告。
- 首轮四条本地真实用例为 `3/4`：两条 API 业务用例的 25 个检查点通过，双因素 Compose 用例通过，凭据 Compose 用例在初次加载时超时，尚未进行邮箱或密码修改。失败证据在 `tmp-android-trusted-device-results-20261014/local-ui-first`。
- 后续保留 `local-ui-credential-replay`、`local-ui-threads-replay`、`local-ui-request-replay`、`local-ui-long-wait` 的原始失败记录。初始界面停在加载文案，但四个 HTTP 请求均已响应；带耗时的回放中四个响应在约 0.4 秒内完成，60 秒等待仍失败，线程没有阻塞在 HTTP 调用。不能据此把失败称为服务端凭据修改失败，也没有通过提高超时认定通过。
- 调整测试宿主：先创建主题和 Activity 的 Compose 宿主，待其空闲后再挂载隐私页，模拟应用初始化后进入页面的顺序；仍使用 20 秒等待，不点击刷新绕过失败，不更换真实接口或削弱业务断言。两条 Compose 用例 `2/2` 通过，首次账号加载分别约 2.1 秒和 0.6 秒，10 个检查点全部通过；报告为 `local-ui-host-entry`。此修正针对测试挂载方式，不宣称验证了 MainActivity 导航或修复了生产应用加载问题。
- 凭据界面覆盖：打开邮箱强验证选择、错误密码在当前弹窗内显示且邮箱未改变、正确密码后关闭弹窗并持久化邮箱及显示成功、密码修改同样显示成功、使用新密码登录并核对邮箱/密码审计。双因素界面覆盖：密码验证继续绑定、六格数字 TOTP 输入完成自动启用、六格小写字母恢复码输入完成自动解绑、接口状态及启停审计一致。
- 最终联合回放 `4/4` 通过，0 失败/错误/跳过：两条真实 API 用例 25 个检查点，两条 Compose 用例 10 个检查点，共 35 个检查点；重复回放不累计为新的独立用例。报告在 `tmp-android-trusted-device-results-20261014/local-final`。保留账号 ID `28`（`native_api_37fad6e9a12e_u`）、`29`（`native_api_ea46be190490`）、`30`（`native_ui_60834d8cffdb`）、`31`（`native_ui_1a3251c33534`）及对应本地审计记录；此前失败和成功回放的临时账号也未删除。
- 最新完整隔离回归仍未通过：第二轮计划 194 项，实际执行 61 项，59 通过、2 失败、133 项未执行。失败是专题网络错误文案等待超时，以及积分调整用例销毁 Activity 时的 `SlotWriter.moveSlotGapTo` 数组越界；报告为 `tmp-android-trusted-device-results-20261013/isolated-full-second`。集成/安全/表单测试增加了先卸载组合并等待空闲再关闭服务的销毁顺序；3 条反复进入/退出专项和全部 15 条表单专项分别通过，不能代替完整回归，也不能认定 Compose 销毁崩溃根因已修复。
- 静态检查仍为 70 条 PC 路由、24 个后台入口全部有原生映射，27/27 PC API 模块已核对，388 个匹配、21 个别名、11 个动态候选、0 个确认遗漏。这些数字不是功能端到端通过率。
- 去掉预览参数后的 JVM 单测重新通过 `228/228`。正式地址设备报告含 196 个唯一用例：44 个基础场景通过、152 个因本地接口保护跳过、0 失败/错误，报告保留在 `tmp-android-trusted-device-results-20261014/production`。控制台 `348/196` 是跳过事件重复计数，不是 348 个用例通过；此运行不能替代完整隔离业务回归。
- 正式地址 APK 为 `https://5200918.xyz/api` / `https://5200918.xyz`，已更新 `output/android/hlovet-native-preview.apk` 并覆盖安装到 Android 15 `emulator-5554`。构建输出与预览副本 SHA-256 一致：`AEE5EEAF424A243B7E9DF092E868A93506D8FD7616D6B6153A23A49013C2473A`。第一次 8 秒截取仍是加载页，不计为成功；重新独立冷启动并等待 20 秒后，真实公开文章及背景正常展示，UI 层级可读取，按有效启动时间检查没有新应用崩溃、ANR 或 WebView renderer 崩溃。证据为 `tmp-android-trusted-device-final-20261014.png` / `.xml`，初始加载截图也保留。

复跑本地真实 API 与 Compose 界面（先按上一节启动本地加密覆盖并建立 ADB 3001 端口转发，再在 `apps/android` 执行）：

```powershell
$env:JAVA_HOME = 'D:\app\android-build\jdk17'
$env:ANDROID_HOME = 'D:\app\android-build\android-sdk'
.\gradlew.bat :prototype:connectedDebugAndroidTest '-PpreviewApiBaseUrl=http://127.0.0.1:3001' '-PpreviewPortalBaseUrl=http://127.0.0.1:3000' '-Pandroid.testInstrumentationRunnerArguments.class=xyz.hlovet.portal.prototype.NativeLocalAccountApiTest,xyz.hlovet.portal.prototype.NativeLocalPrivacyDeviceTest' '-Pandroid.testInstrumentationRunnerArguments.localCredentialEncryptionConfigured=true' --console=plain
```

真实 Google/Passkey 成功、HTTPS 可信设备取消信任再登录、系统文件选择器、FCM、双设备 WebRTC、外部供应商、管理员成功写入和 PC 完整富文本能力仍单独待验收。后续登录会话来源隔离及真实登录恢复结果见下一节。本轮未推送、部署、清理既有文件或修改生产数据，完整移植目标保持进行中。

## Android 登录会话来源隔离与恢复（2026-10-14）

- `NativeSessionStore` 按协议、主机和有效端口分别保存会话，使用 Android Keystore AES-GCM 加密，服务器来源同时作为认证附加数据。文件以来源摘要命名，通过 `AtomicFile` 写入 `noBackupFilesDir/native-sessions`；密码不持久化。修改密文、跨来源复制、非法 URL 和损坏记录均不能恢复账号，退出只清理当前来源，不清除其它服务器会话或可信设备 Cookie。
- 保留旧版未绑定来源的 SharedPreferences 记录，但不会自动恢复或向任何服务器发送该记录的令牌。首次遇到旧数据且当前来源没有有效会话时提示重新登录，通知状态会持久化，只提示一次。登录成功但持久化失败会明确提示重启后需重新登录，不把保存失败伪装成成功。
- 新增 13 项真实 Android Keystore 设备专项；与 11 项可信设备存储专项联合 `24/24` 通过，JVM `228/228` 通过。报告保留在 `tmp-android-session-origin-results-20261014/focused`。专项使用独立目录和偏好命名空间，不读取或覆盖已安装用户的凭据。
- 新增 `NativeLocalMainSessionTest`，仅接受精确的本地 Docker 地址和原有开放注册、邮件/Turnstile 未启用的策略；已有当前来源会话时跳过。通过实际 MainActivity 表单登录新注册账号，核对加密文件、兴趣引导、个人页和 `ActivityScenario.recreate()`，不是把 API 返回的会话直接注入 UI。
- 第一轮因测试标识误放在评论登录入口而超时；第二轮完成登录和引导后，因用户名在合并控件树中不可查询而超时。修正标识及未合并控件树读取后，完整用例 `1/1` 通过，6 个检查点通过；三轮原始报告分别为 `local-main-first`、`local-main-second` 和 `local-main-final`。账号 ID 32–34 保留，成功账号为 `34`（`native_restore_fa84e606cbbb`）。仅通过界面退出第二轮生成的测试账号，以便重跑，不清理数据库账号或审计记录。
- 测试退出后独立 ADB 强制停止、冷启动成功恢复账号 34，个人页显示对应用户名且没有登录表单，启动前清空的 crash buffer 未出现新崩溃。证据为 `tmp-android-session-origin-local-final.png` / `.xml` 及 `local-main-final/cold-verification.json`。Activity 重建和进程冷启动是两项分别验证的行为。
- 第一轮 Gradle 默认会在测试结束后卸载 APK，因此其设备内报告未保留；后续命令显式使用 `android.injected.androidTest.leaveApksInstalledAfterRun=true`。复跑不得通过删除会话来绕过已有会话保护；可以正常退出自己创建的测试账号，或使用独立模拟器。
- 当时发现的后续事项：`NativeOfflineOwner` 仅以 `public` 或 `user:<id>` 区分账号，首页和条目文件尚未绑定服务器来源，同包名切换服务器时可能误读同 ID 的离线内容。此缺口已在下文“Android 离线缓存与草稿来源隔离”补齐；本节的会话测试本身不能证明离线内容隔离。

在 `apps/android` 复跑真实登录恢复（需要 ADB 3001 端口转发和当前来源未登录）：

```powershell
$env:JAVA_HOME = 'D:\app\android-build\jdk17'
$env:ANDROID_HOME = 'D:\app\android-build\android-sdk'
$env:ANDROID_SERIAL = 'emulator-5554'
.\gradlew.bat :prototype:connectedDebugAndroidTest '-PpreviewApiBaseUrl=http://127.0.0.1:3001' '-PpreviewPortalBaseUrl=http://127.0.0.1:3000' '-Pandroid.testInstrumentationRunnerArguments.class=xyz.hlovet.portal.prototype.NativeLocalMainSessionTest' '-Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true' --console=plain
```

## Android 会话隔离后的完整回归（2026-10-14）

- 第一轮完整隔离回归有 210 个唯一用例：204 通过、5 个真实本地 API 场景按来源保护跳过、1 个缓存详情 TTL 错误反馈用例失败，未发生测试进程崩溃。错误文本存在但位于长详情上方，不满足用户能看到反馈的要求。结果保留在 `tmp-android-session-origin-results-20261014/isolated-full-first`。
- 缓存详情把错误/成功反馈移至固定标题下方，不随详情内容滚走；两个 TTL 字段采用数字键盘，完成动作隐藏键盘并清除焦点。测试保留真实请求次数、输入值、错误/成功可见性与最终 TTL `3601` 断言，最终严格专项 `1/1` 通过。原始失败和回放在 `cache-feedback-before-fix`、`cache-feedback-first`、`cache-feedback-fixed`。
- 第二轮完整回归仍为 210 个唯一用例：204 通过、5 跳过、1 个 AI 迟到响应场景失败，缓存场景通过且没有测试进程崩溃。固定 1200ms 响应延迟可能早于设备上的供应商切换完成，不能建立“切换后才收到旧响应”的测试前提。测试改用 `CountDownLatch` 控制，确认 OpenAI 已选中后才释放响应，并确认响应及原有保存断言，专项 `1/1` 通过。第二轮完整结果在 `isolated-full-second`，受控专项在 `ai-controlled-replay`。
- 第三轮完整隔离回归为 210 个唯一用例：203 通过、5 跳过、2 个缓存等待场景失败，未发生测试进程崩溃；AI 受控时序和 TTL 反馈通过。概况与列表独立响应时，列表可见并不代表概况错误和重试按钮已经进入组合树；另一个失败发生在筛选请求默认 1 秒等待。记录在 `isolated-full-third`。测试改为先保持概况响应、确认列表可见后释放，再等待实际错误和重试入口；异步请求使用既有 10 秒等待预算，懒加载查询按对应语义状态等待，原有请求次数和结果断言保留。
- 缓存、AI 时序和会话存储联合专项首轮 33 项：30 通过、3 失败，记录在 `cache-async-first`。筛选用例的文字匹配同时命中可编辑字段和结果行；备份处理中断言仍依赖固定延迟；部分删除等待超时的单次根因未确定。修正展示文字匹配、受控备份响应和懒加载节点等待，保留第二批删除请求次数及部分失败反馈断言，并在销毁前保存失败证据。三项针对性回放 `3/3` 通过，记录在 `cache-async-replay`；不把专项成功替代完整回归。
- 第四轮完整隔离回归最终为 210 个唯一用例：205 通过、5 跳过、0 失败/错误，运行约 44 分钟，未发生测试进程崩溃。缓存、AI 时序和会话存储全组均通过；5 项跳过只包含精确本地地址保护的两项账号 API、两项隐私界面和一项 MainActivity 登录恢复，不表示这些场景已在模拟服务验证。原始 XML、HTML、JVM、附加截图和源码哈希保留在 `tmp-android-session-origin-results-20261014/isolated-full-fourth`；JVM 为 `228/228`。控制台 215 个事件中的重复跳过不计为新增用例，前三轮失败证据不删除。
- 随后连接现有 Docker 重新运行真实账号 API 与隐私界面：`4/4` 通过，0 跳过/失败/错误，共 35 个检查点。报告及测试账号摘要在 `tmp-android-session-origin-results-20261014/local-final`。账号 `35`（`native_api_fac21b796ea3_u`）、`36`（`native_api_fb1b60ac8bcc`）、`37`（`native_ui_47e9f3b3c09a`）、`38`（`native_ui_afcd77f84cee`）和此前全部测试账号、审计记录保留。随机密码、访问令牌、TOTP Secret、恢复码及本地加密密钥不写入报告；已有本地专用密钥未旋转，线上配置和数据库卷未改动。
- 真实接口回放后另行强制停止并冷启动 MainActivity，个人页仍恢复此前成功登录的账号 34，未显示登录输入表单。加密来源文件保持存在，截图、UI 层级及检查结果保留在上述 `local-final` 目录；此检查没有删除或注入会话，也没有重跑带已有会话保护的登录用例。
- 每次执行完成后归档唯一用例 XML、HTML、JVM 结果及 `connected_android_test_additional_output` 的截图，再启动下一轮；控制台重复的跳过事件不累计为通过用例。会话存储和本轮测试修正已补充涉及范围的中文职责、方法和业务步骤说明，不改全仓库历史方法。完整回归通过不等于此前 Compose 销毁崩溃的根因已确定。
- 重新执行静态检查仍为 70 条 PC 路由、24 个后台入口、27/27 API 模块，388 个匹配、21 个有意别名、11 个动态候选、0 个确认遗漏。静态覆盖不是端到端通过率；离线内容来源隔离和外部条件验收仍见上一节。
- 去掉预览参数后重新构建正式地址 APK，JVM `228/228`，编译和打包成功；最新 `output/android/hlovet-native-preview.apk` 已覆盖安装到 Android 15 `emulator-5554`。API 为 `https://5200918.xyz/api`，站点为 `https://5200918.xyz`，构建输出与预览副本 SHA-256 一致：`8B157CFF0655C5E106D977CFE4ACD72D61C7BBF070108F3086A2DA69FE50714F`。
- 正式地址版本独立强制停止后冷启动，真实首页包含生产文章“需求文档”，截图确认背景及列表正常。个人页显示“登录账号”，没有恢复本地账号 34；本地来源的加密会话文件仍存在，没有通过清理用户数据来实现隔离。按设备启动时间核对日志，未出现新的应用崩溃、ANR 或 WebView renderer 崩溃。当前证据在 `tmp-android-session-origin-results-20261014/production-final`：`build-verification.json`、`cold-verification.json`、`home.png`/`.xml`、`profile.png`/`.xml` 和启动错误日志。
- 本次正式恢复没有重跑仪器测试，生产归档只保存本次 JVM、构建和冷启动证据，不复制先前本地的设备测试报告。此前正式地址 `44` 项基础通过、`152` 项保护跳过属于上文历史记录，不能冒充本次完整业务回归。真实 Google/Passkey、HTTPS 设备信任撤销、系统文件选择器、FCM、双设备 WebRTC、外部供应商、管理员成功写入和完整富文本能力仍待相应条件验收；随后开始补齐离线内容和草稿来源命名空间，具体结果见下一节。本轮未推送、部署、清理旧证据或修改生产业务数据，完整移植目标继续进行。

## Android 离线缓存与草稿来源隔离（2026-10-14）

- 新增 `NativeOfflineOrigin`，复用登录和可信设备的来源规则：协议、规范化主机及有效端口确定站点，同域名默认端口和 API 路径的差异不拆分来源。正文、首页、媒体和草稿各自的业务键与来源共同生成 `v2-` 摘要；非法来源不回退生产站点。账号维度继续使用不可变 ID，名称只作为同来源迁移输入。
- 离线文章、专题、合集的正文和索引按来源及账号独立保存。查询、保存状态、单条删除、清空和用户名迁移都限制在当前来源；同 ID 的另一站条目不能被读取或删除。索引里的文件名必须与来源账号键、内容类型和稳定 ID 完全匹配，复制其它来源索引或写入外部相对路径都不能引用原文件。清空使用 `AtomicFile.delete()` 同时清理当前来源的主文件和原子副本，防止 `.bak` 使删除后的内容复现。
- 匿名及登录首页同样隔离来源，原子写入并记录来源元数据；拷贝到另一来源文件名也不自动接受。媒体键包含来源，即使 URL 和账号 ID 完全一致也不共用受保护文件。相对媒体地址跟随对应 API 解析；默认构建保留网页/API 分域时已有的 `/api` 媒体地址规则。同来源账号更名只迁移本站的正文、首页和已引用媒体，不进行网络下载。
- 本地未提交草稿使用来源、账号 ID 和文章 ID（新文章为 `new`）生成键，保存来源元数据。读取旧版键、损坏数据或另一来源 JSON 均返回没有可恢复草稿；保存成功和放弃操作只删除对应新版键，不清空整份草稿偏好文件。上下文重建后真实偏好回读已加入专项；此存储验证不替代实际编辑页断网后强制停止应用的完整流程。
- 旧版未记录来源的正文、索引、首页、媒体和草稿均保留，不凭同 ID 自动迁到当前站点，也不作为离线兜底读取。离线页使用共享玻璃组件显示“来源不明的旧版缓存已保留，暂不可读取”和旧媒体占用，不暴露其它站的标题或账号。新版媒体跨所有来源、聊天和 AI 共用 32 MB 淘汰预算，而非每个站点各占 32 MB；留存旧媒体单独统计，不被新版淘汰清理，所以升级后磁盘总占用暂时可能超过 32 MB。
- 新增 8 项 JVM 来源/草稿键用例，首轮 JVM `236/236`。首次设备编译因多余的 `assertDoesNotExist` 导入失败，尚未执行设备用例；修正导入及运行类名后首轮联合设备 `55/55` 通过，0 跳过/失败/错误，包含 13 项新来源场景、9 项既有离线存储、1 项离线 WebView、8 项编辑器快照和 24 项会话/设备 Cookie。证据保留在 `tmp-android-offline-origin-results-20261014/compile-first`、`device-first`；新增来源测试使用独立文件目录和偏好命名空间，不清理用户会话和实际缓存。
- 后续增加第 14 项来源场景，核对网页/API 分离时相对媒体在账号更名后的回读；56 项联合设备回归 `56/56` 通过，0 跳过/失败/错误，报告为 `tmp-android-offline-origin-results-20261014/device-final`。使用 `http://127.0.0.1:3001` / `http://127.0.0.1:3000` 仅作为构建和缓存来源，媒体仍由临时 MockWebServer 提供，不伪造登录、访问生产供应商或调用管理员写接口。这份报告早于下面的正文高度修复，最新专项为 59 项。

## Android 离线阅读实机与正文高度回归（2026-10-14）

- 首次正式地址实机路径保存公开文章“阿斯蒂芬”，核对保存成功反馈及离线列表。开启飞行模式并关闭 Wi-Fi/移动数据后，系统活动网络为 `none`，探测返回 `Network is unreachable`；随后强制停止并冷启动应用，从“我的 → 离线阅读”打开正文。来源缓存读取成功，但截图发现第二行正文被截断，不能把这次检查当作完整阅读通过。原始截图和 UI 层级保留在 `tmp-android-offline-origin-results-20261014/production`，网络随后恢复。
- 原因是阅读 WebView 返回 CSS 像素，`width=device-width` 下应按 dp 布局，却又按物理像素除以设备密度。此设备密度为 2.625；新增任务列表布局用例末段下沿约 145 CSS px，视口却只有 60 CSS px。此前离线 WebView 测试的铺满父容器布局掩盖了短正文高度问题。
- 新增 `NativeArticleBodyLayoutTest`，按真实列表的非铺满高度挂载组件，验证两行 HTML、Markdown 任务列表末段完整可见，以及长正文的 620dp 上限与滚动到底。修复前 `1/3` 通过、两项短正文失败；修复后同样的断言全部通过，任务列表视口为 157 CSS px。失败报告、布局指标和截图保留在 `layout-before-fix`，不删除或用放宽断言替代。
- 最终联合专项为 `59/59` 通过、0 跳过/失败/错误：14 项来源存储、9 项离线存储、1 项离线 WebView、8 项编辑器快照、13 项会话、11 项设备 Cookie、3 项正文布局。JVM `236/236` 通过。完整 XML、HTML、附加截图及当前源码摘要在 `tmp-android-offline-origin-results-20261014/layout-and-offline-final`。之前 210 项完整隔离回归早于本次改动，本轮未重跑该完整套件。
- 去掉所有预览参数后重新构建正式 API `https://5200918.xyz/api` / 站点 `https://5200918.xyz`，JVM `236/236`、编译与打包成功；预览副本和构建输出 SHA-256 均为 `ECC13F97F97C2D4ED2735AE59BCFAD642EE323CFC5F5FEDC0C5A03F4E2DD178B`，已覆盖安装到 Android 15 `emulator-5554`。
- 最新 APK 独立重做断网冷启动：来源绑定的首页和离线库都能读取，文章显示明确离线提示，截图中两行正文完整可见且不再截断。恢复原网络设置后刷新离线列表，文章仍在；重新打开文章后读取在线评论，离线提示消失。正式地址个人页显示登录入口，没有带入本地账号 34，其原本地来源的加密会话文件仍在。启动时间之后没有新的应用崩溃、ANR 或 WebView renderer 崩溃。
- 最新正式构建和真实页面证据在 `tmp-android-offline-origin-results-20261014/production-final`，包括 `build-verification.json`、`cold-verification.json`、`device-baseline.json`、网络状态、正文截图及 UI 层级。页面首次进入时 ADB UI 层级可能返回空根，重试成功后才归档，不使用旧 XML 冒充新页面。此目录没有复制历史仪器测试报告；本轮正式构建未执行正式地址仪器测试。
- 本轮不清理未知来源的旧内容和草稿，不删除实际离线条目、测试账号、数据库卷或本地加密密钥，也未旋转密钥。没有推送、部署或执行生产写接口；读取公开文章可能按站点既有规则更新阅读统计。真实媒体和附件、编辑页离线强制停止后的完整草稿恢复、管理员成功写入及外部条件场景仍分别验收。

手动复验离线阅读：

1. 在当前 APK 联网打开一篇可见文章，点击右上角下载图标，确认出现“文章已保存到本机，可在断网时打开”。旧版未知来源条目需要联网重新保存，不按同 ID 自动认领。
2. 打开“我的 → 离线阅读”，确认该标题出现。专题和合集可用各自详情页的下载图标按同样路径保存。
3. 关闭 Wi-Fi 和移动数据，确认设备已断网。从 Android 系统强制停止应用，再重新打开。
4. 再进入“我的 → 离线阅读”并打开刚保存的文章，确认离线提示和完整正文；短正文末行不应截断，长正文可以在正文区域内滚动。
5. 恢复网络，返回离线列表并点击刷新。保存条目不应消失，重新打开文章可以加载在线评论；无需清空应用数据或卸载。
6. 图片/附件只有成功预取并仍在缓存预算内才能离线打开，不能把“正文已保存”理解为全部媒体都已缓存。真实系统下载和文件选择器需要另行核对。

## Android 编辑器离线草稿恢复（2026-10-14）

- 本轮从真实本地 MainActivity 开始：账号 34 新建 `native_offline_20261014_before`，服务器分配文章 ID 8。去掉 ADB API 转发并断网后，通过模拟器实际键盘输入 `OfflineMarker20261014`。本地副本存在，但仍写在 `new` 键下，没有跟随服务器编号；原始界面和记录保留在 `tmp-android-editor-recovery-results-20261014/before-fix`。这次复现不能算作完整恢复通过。
- 保存回包不再完整替换表单，只更新文章编号、状态、附件和排期信息。回包抵达后重新读取可视编辑器实时正文，与提交快照比较；请求期间新增的输入继续留在界面和本地副本，并在请求结束后再次自动保存。本地输入落盘不因远程请求进行中而暂停，防抖任务也不再取消已经发出的保存请求。
- 草稿键在执行时读取当前文章编号，首次分配编号后先写入最新副本，再移除 `new` 副本。相同失败版本不会每 1.4 秒无限重试；继续输入或手动保存可重新提交。仅移动光标不产生新的草稿版本。
- 既有文章读取失败仍保留“发现未提交的本地草稿”入口；明确选择恢复后，可以按原正文格式和权限继续编辑。原文未读取、又未选择恢复时禁止远程保存，防止空白表单覆盖既有文章。丢弃只清理当前文章副本，不影响其它文章、账号、来源或旧版记录。
- 写作首页先读取本地副本，服务器加载中或断网也显示“未提交的本地草稿”。新记录附带账号和文章编号，入口按来源、账号和重新计算的键校验身份，单独展示，不混入服务器分页统计。旧版 v2 新建副本可以按确定的本站账号键精确恢复；缺少文章身份的其它历史副本不猜测编号，也不清除。底部“保存草稿”使用单行紧凑样式。
- 第一轮两项设备用例因独立 Context 没有 ActivityResultRegistryOwner 而在挂载阶段失败，未执行业务断言，报告为 `fixture-host-first`。修正测试宿主后，六项用例四项通过、两项失败：一项尚未切到源码控件；另一项真实发现旧落盘任务会重建 `new` 键。修正源码切换及动态键读取后，七项专项 `7/7` 通过，JVM `236/236`，报告为 `fixture-seven-pass`；之前失败证据保留在 `fixture-first`。随后新增光标用例并联合其它离线、会话和编辑器专项复验，最终结果以下方最新记录为准。
- 最新联合设备专项 `67/67` 通过，0 跳过/失败/错误：8 项编辑恢复、14 项来源存储、9 项离线存储、1 项离线 WebView、8 项编辑器快照、13 项会话、11 项设备 Cookie、3 项正文布局；JVM `236/236`。原始 XML、HTML 和 JVM 报告在 `tmp-android-editor-recovery-results-20261014/combined-final`。最初增加光标用例时遗漏 ExperimentalTestApi 标记导致设备测试编译失败，补齐后通过；联合命令中的旧类名在执行设备测试前已修正，不把那次命令算作已执行用例。此前 210 项完整套件未在本轮重跑，不与这份专项合并成完整验收。
- 实机验证继续使用本地账号 34 和文章 ID 8，保留此前 `new` 副本，避免为新测试丢弃旧输入。通过实际键盘先写入 `OnlineVerified20261014`，确认在线自动保存到数据库，再去掉 ADB 3001 转发并断网，活动网络确认为 `none`；输入 `OfflineRecovered20261014` 后副本记录来源、账号 34 和文章 8。强制停止后冷启动，从写作首页的本地列表打开文章并恢复，HTML 可视正文完整包含新增内容。恢复原网络与转发后，点击“保存草稿”看到成功反馈，数据库和重新打开的服务器草稿均保留新增正文；本篇已提交副本消失，此前 `new` 副本不变。14 个检查点及截图/UI 层级在 `local-final`，本地 APK SHA-256 为 `CD66D1000DEE8B4EC95B5A126EDBA4AFB04145C3E866E6AE4FCF15CFB4B1669C`。冷启动初次 UI 层级延迟到写作页才返回，已在报告说明，不以它作为首页截图证据。既有文章的真实联调与首次编号迁移的受控专项分别记录。
- 最后移除预览构建参数，确认生成配置为 API `https://5200918.xyz/api`、站点 `https://5200918.xyz`；正式构建、打包和 JVM `236/236` 通过。预览副本和构建 APK SHA-256 一致，均为 `492D963533879A67FD9C2550F8FD3851132CAD1A6D1F0A71211B96ED381E0859`，已覆盖安装到 Android 15。强制停止后启动，个人页和写作页只显示正式站点登录入口，不展示本地账号或其草稿；本地来源加密会话文件仍存在。正式地址首次首页 UI 层级连续空根，未生成首页 XML，不用旧文件替代；之后个人页和写作页取得新层级并完成来源检查。正式构建证据在 `production-final`，未在该地址运行仪器测试；本地测试 APK 单独保留。
- 所有夹具使用精确的 `http://127.0.0.1:39871` 构建来源和独立偏好；真实账号操作只连接本地 Docker。原本地加密密钥继续沿用，未重新生成或旋转，线上配置、数据库卷、测试账号和既有缓存不清理。本轮未推送或部署，完整 Android 移植目标仍在进行中。

手动复验离线写作：

1. 登录后打开底部“写作”，新建一篇有独特标题的文章，填写正文，等到“已自动保存”；也可编辑一篇已有草稿。
2. 断开设备网络后继续输入一段容易识别的新内容，等出现未保存或保存失败状态。本地 Docker 验证时还要移除 ADB API 端口转发，否则飞行模式下仍可能连接本机 API。
3. 从系统强制停止应用，再打开。进入“写作”，在“未提交的本地草稿”中找到该标题并点击。
4. 点击“恢复”，核对标题、正文、格式和可见权限，确认断网时输入的内容存在。不要点“丢弃”，它只会删除这一篇的本地副本。
5. 恢复网络并点击“保存草稿”，确认保存成功；返回写作列表并重新打开该服务器草稿，确认新增内容仍在。本地副本只在对应快照真正保存成功后清除，不需要卸载或清空应用数据。

## Android 文章附件上传与认证预览（2026-10-14）

- 文章附件不再复用聊天普通文件的 20 MB 限制：按真实附件 API 校验每批最多 9 个、文章累计最多 50 个、整批最多 50 MiB；图片原件沿用站点配置，压缩后不超过 8 MiB，音频不超过 20 MiB，视频和普通文件不超过 50 MiB。系统选择器允许常用文档类型，由扩展名补全缺失 MIME，脚本、可执行文件和不支持格式在读取前拒绝，服务端仍校验真实文件签名。
- 系统选择和文件拖放在读取前检查数量；未知大小文档最多读到剩余批次预算外一个字节即停止。文件读取、压缩和上传共用串行锁；取消不创建空白远程草稿，失败保留正文，上传与删除期间暂停自动保存。剪贴板分块桥接仍保留单文件 10 MiB 上限，大文件使用系统选择器。
- 删除附件前读取实时正文，接口回包后再次读取，保留请求期间的新输入；HTML 引用用 Jsoup 按准确 URL 删除，支持同段文字及 source 子节点；Markdown 文件名的转义中括号也可处理。服务端附件删除和后续正文保存是两个操作，不宣称跨客户端事务原子性。
- 编辑器、当前预览与历史版本预览只加载当前文章仍存在的图片、音频和视频附件，复用按来源及账号隔离的有界媒体下载；令牌不写入 HTML。未知媒体、站外来源、其它 API 和页面导航均阻断。历史版本引用的已删除附件不会重新放行；普通文件以链接保留，不作为 WebView 子资源执行。
- 媒体接入的首轮联合测试没有通过，实际确认拦截器误阻断了 `loadDataWithBaseURL` 生成的 `data:` 主文档，页面落入 `chrome-error://chromewebdata/`。修正仅放行不联网的本地主文档，保留其余资源限制。前一轮预览检查还依赖 WebView 返回的 URL 格式，测试改为按独立弹窗窗口识别；真实图片解码断言未移除。失败证据分别保留在 `tmp-android-attachment-results-20261014/fixture-final/combined-instrumentation.txt`、`diagnostic-instrumentation.txt`、`fixed-attachment-instrumentation.txt`，不计为通过。
- 当前 JVM 专项 `251/251`，0 跳过/失败/错误；包含 11 项上传限制/引用删除和 4 项媒体地址允许列表新增用例。接口静态核对为 27/27 模块、388 个精确或跨模块匹配、21 个有明确实现说明的别名、11 个提取候选、0 个明确缺失；这不是所有界面和业务行为已经完成验收。
- 最新联合设备专项 `78/78`，0 跳过/失败/错误，包含 11 项附件、8 项编辑恢复及 59 项既有来源、离线、会话、编辑器和正文布局测试；图片在编辑器、当前预览与历史版本预览均核对真实解码。结果在 `tmp-android-attachment-results-20261014/fixture-final/history-combined-instrumentation.txt`，JVM 报告为同目录 `jvm-history`；这不是全量 PC 功能已验收。
- 真实本地附件首轮失败：文章 ID 9 的数据库保留了图片、文本和音频，但文章响应缺少附件列表，保存的 HTML 还丢失音频节点。服务端共用文章查询现同批读取有序附件元数据，只有作者和内容管理员的完整编辑响应返回列表，其余用户返回空列表，避免暴露锁定资源的名称和地址。HTML 仅增加安全的 audio/video/source 播放节点和必要属性，继续过滤事件、自动播放及脚本协议。修复前 37 项中 3 项失败，修复后相关三套测试 `45/45`、API 编译与范围内 ESLint 通过；前后证据在 `local-final/backend-before.txt`、`backend-after.txt`。
- 使用保留的本地账号 34 重新验证，真实设备 API 专项 `1/1`、0 跳过/失败/错误。文章 ID 10 `native_attachment_20261014_69182530` 的图片、文本、音频上传、保存回包、再次读取和认证下载字节一致；匿名下载草稿附件返回 404。小型 WAV 用于文件完整性，不作为长音频播放验收。报告为 `local-final/retest-instrumentation.txt`、`local-article-attachment-report.json`；此前错误安装导致的来源保护跳过和真实失败记录仍保留，不计为通过。
- 实际 MainActivity 系统选择器另外通过取消、选取图片和文本、插入正文、自动/手动保存、预览、强制停止后冷启动及同篇重开。取消前后数据库正文与附件完全相同；两个系统文件分别上传为附件 7、8，文章 10 最终保留 5 个附件及全部准确引用。预览截图中的两张绿色图片真实可见，音频控件和两个文件链接保留。图片和文本分别选择，这份记录不声称已通过系统多选批次。数据库及界面证据在 `local-final/picker-saved.json`、`preview-ready.png`、`cold-editor.xml`，测试账号、文章 9/10 和系统文件不清理。
- 构建期间模拟器出现一次 MainActivity 启动无响应，日志保留在 `local-final/launch-anr.txt`；后续启动和冷启动重开成功，不据此认定性能根因已解决。UI 层级多次返回空根，只有实际取得的新层级才作为证据，不用旧文件替代。最新本地 JVM 重跑 `251/251`，报告为 `local-final/jvm-retest`。本地容器只重建 API，复用原密钥与卷，没有运行 seed/bootstrap、修改线上配置或部署生产。
- 剪贴板文件/拖放的真实系统权限、文件下载打开、较大音视频和历史版本真实媒体仍待各自验收。受控媒体解码和系统选择器单文件通过不替代这些条件；完整 Android 移植目标保持进行中。
- 自查另外确认积分附件下载和缩略图原先只校验文章可见性，缺少所在资源块的兑换检查。现在两个入口共用校验：作者/内容管理员免兑换，同一附件若由作者在公开段落引用则公开；仅出现在积分块中的附件要求本账号、本篇文章、匹配资源块的兑换记录，不接受其它块凭据。普通非资源附件不增加积分查询。最新文章相关回归 `48/48`、编译和范围 ESLint 通过，结果为 `local-final/resource-access-final.txt`；最初新增夹具遗漏 HTML 积分块正文说明的失败也保留在 `resource-access-after.txt`，修正的是夹具，不放宽资源块校验。
- 最新本地真实 HTTP 权限验证保留文章 ID 11 `native_resource_attachment_20261014_71166746` 和附件 9，账号 34 为作者、38 为读者。匿名及未兑换读者访问锁定原文件和缩略图均为 403，作者下载字节一致，读者文章响应无编辑附件元数据；作者增加公开引用后，匿名原文件及缩略图均为 200。报告为 `local-final/resource-access-http.json`，可复验脚本在 `output/android/local-api-testing/article-resource-access.cjs`。短期本地测试令牌只验证接口权限，不代表登录交互；测试账号积分为零，本轮没有补分或伪造兑换记录，真实兑换成功分支尚未验证，匹配/不匹配块的成功和拒绝已由隔离回归覆盖。
- 第二次本地 API 镜像更新在两轮导出解包阶段均返回 EOF，失败日志完整保留。镜像实际已生成，随后仅重建 API 并确认运行代码含资源校验、原测试密钥仍配置、数据库/Redis ready 为正常；上述真实 HTTP 用例是在这个更新后的容器通过。没有删除卷、重置 Docker 或运行初始化脚本，不能把失败的构建命令标成成功。
- 最新正式地址 APK 编译、打包与 JVM `251/251` 通过，预览副本 SHA-256 为 `D86A4E0DE6024C5DC771335DEF741A4BA3BC0A20561074FCF609296F51ADC221`，已覆盖安装到 Android 15。正式启动期间再次出现 ANR，日志为 `production-final/launch-anr.txt`，不作为稳定性通过；后续独立冷启动能加载生产首页，并实际进入个人页和写作页，均为登录入口，没有本地账号 34 或草稿，本地来源加密会话文件仍存在。实际新层级为 `stable.xml`、`profile-confirmed.xml`、`write-confirmed.xml`，早期空根未生成首页 XML，不用旧文件替代。启动无响应原因仍待专项处理；正式地址没有重跑仪器测试，API 修复仅在本地 Docker，未推送、部署或修改生产业务数据。

手动复验文章附件：

1. 登录后打开底部“写作”，新建或编辑一篇独立草稿，填写标题和正文；HTML 可视模式和源码模式均可测试。
2. 点击原生“附件”按钮或可视工具栏的附件图标，在系统文件选择器中选一份文本/PDF 和一张 PNG/JPEG。取消应回到编辑页，不新增附件或远程空草稿。
3. 选择成功后应显示上传反馈，附件名称进入列表，正文出现对应文件链接和图片。点右上角“预览”，核对图片可见、正文与文件名保留；历史版本预览只能显示仍存在的当前文章附件。
4. 点击“保存草稿”，返回列表再打开，附件及正文引用应保持。可以再强制停止并冷启动，核对登录会话与同一草稿仍能恢复；不需要卸载或清空应用数据。
5. 点击一个附件标签的移除图标，成功后列表及准确引用消失，相邻文字不丢失。删除期间可继续输入，回包后新文字应保留；失败时应显示错误且原附件/引用不变。
6. 每次选择超过 9 个、文章累计超过 50 个、空文件、不支持后缀及超大小的文件应有明确拒绝提示，不把静默截断当成功。服务器拒绝上传时正文不被覆盖。选择器、剪贴板和拖放属于不同入口，不能用某一个入口通过代替其它入口的系统权限验收。

## Android 启动主线程专项（2026-10-14）

- 两份原始 ANR 已完整保留在 `tmp-android-startup-results-20261014/local-anr.txt` 和 `formal-anr.txt`。第一份明确停在主线程 `PreviewApi.<clinit>` → `OkHttpClient.Builder`；第二份停在 Compose 布局测量，不能仅凭第一份的修复认定两次 ANR 都已解决。
- 首页在线刷新现在在 IO 线程执行，包括首次调用前的同步初始化和 JSON 映射。缓存先发布，保存及状态发布仍回到收集协程；已有缓存不因超时/网络失败消失，账号切换继续传播取消并取消实际 HTTP 调用。
- `PreviewApi` 的客户端改为延迟初始化，相对请求入口在 IO 线程求值；地址和外观工具不会因首次访问对象就初始化 OkHttp。JSON 请求自身的构造、`newCall` 和 `enqueue` 也在后台执行，避免只移动响应回调而遗漏请求设置阶段。
- 新增两项 JVM 回归：受控同步初始化阻塞时收集线程仍可响应、缓存及保存/发布的线程边界不变；用同步 `EventListener.callStart` 检查请求设置线程，而不是把后台拦截器误当作初始化证据。最终 JVM `253/253`，0 跳过/失败/错误，编译和两套 APK 打包通过，报告为 `fix-final/jvm` 和 `fix-final/build.txt`。
- 系统追踪另外显示首页启动提前执行了 `WebViewChromiumAwInit.startChromiumLocked`。调试开关已从 Activity 启动移走；阅读、可视编辑、预览、人机验证、代码格式化和浏览器质量检查共用 `nativeCreateWebView`，仅实际创建业务视图时初始化浏览器并启用调试检查。没有更改玻璃设计、媒体权限或放宽离线策略。
- 正式地址设备上受影响的阅读/浏览器回归 `6/6`，0 跳过/失败/错误：短 HTML、Markdown 任务行、长正文限高和滚动、既有视图切换账号/离线媒体来源、代码格式化成功及错误边界。报告为 `fix-final/webview-regression-instrumentation.txt`；不作为 Google/Passkey 或全量功能验收。
- 第一次修复后的独立冷启动能展示生产首页，但耗时约 18.3 秒。系统追踪记录了 DEX 加载/校验、Activity 初始化和重组的显著耗时；嵌套阶段不能相加。有效原始追踪及解析摘要为 `fix-first/startup-atrace.txt`、`trace-summary.json`。两次方法采样输出为空，不作为有效证据。
- 最终调试 APK 重启 Android 系统之前的五次进程冷启动均未通过严格检查：系统启动等待均超时，只有第 4 轮取得了新的首页层级；各轮都未发现新的应用 ANR 或崩溃，截图实际可显示首页，但不能以此替代启动通过。原始启动输出、层级导出失败、截图和系统/应用日志为 `fix-final/cold-*`，汇总为 `cold-results.json`。Android 系统设置页对照启动也超时，WHPX 可用且实际渲染器为 AMD Radeon；不能根据 AVD 配置中的默认值误称正在软件渲染，也不能据此排除应用自己的布局成本。
- 本地 `/health/ready` 的 MySQL/Redis 检查正常，运行容器的原凭据加密密钥已配置且为有效 32 字节。没有重新生成或轮换密钥，没有初始化/清空数据库、调用生产写接口、推送、部署或清理既有测试数据。启动性能和布局 ANR 根因仍需后续验收；系统下载、多选、剪贴板/拖放权限及此前列出的外部服务验收项继续保留。
- 随后只重启模拟器的 Android 系统，保留应用及数据并恢复 ADB 3001 转发。重启后的三次冷启动同样未通过；新层级明确为 `System UI isn't responding`，系统蓝牙服务也反复 SIGABRT。应用自身日志仍未发现新的崩溃/ANR，但系统异常妨碍可靠验收，不能将系统异常和应用异常混合计数。证据为 `fix-final/reboot-cold-*`、`reboot-cold-results.json`、`reboot-system-crashes.txt` 和 `reboot-final-system.txt`；已询问是否允许临时关闭模拟器蓝牙，未取得答复前未更改蓝牙状态。
- 最新正式地址预览 APK SHA-256 为 `AC693C325A55C94E6F14A3D097D12E20ADDDB5B10E0D0C1168A147B8175FFCAD`，已安装且更新 `output/android/hlovet-native-preview.apk`。上一版 APK 另存 `fix-final/previous-attachment-preview.apk`，本地测试版不覆盖。路由审计仍为 70 个 PC 路由、24 个管理入口均有映射，静态映射不代表功能验收完成。
- 最后在已取得的新系统弹窗层级中选择“等待”，首页恢复并取得新的 `last-state.xml` / `.png`；随后实际点击个人页和写作页，新层级均为未登录入口，没有显示本地测试账号或文章草稿，证据为 `profile.xml` / `.png` 和 `write.xml` / `.png`。这说明后续交互能恢复，不替代上面八轮未通过的启动检查，也不认定系统蓝牙或布局性能问题已修复。汇总及本次源码摘要为 `fix-final/verification.json`。

## Android 附件系统打开与另存为（2026-10-14）

- 文章正文、聊天/评论普通附件和公告附件下载成功后，共用 `NativeAttachmentActionsDialog`。面板使用既有 `HlovetAlertDialog` 和账号主题，提供“打开”“另存为”，不新增另一套背景或字段样式；图片原有预览入口保持不变。只有下载成功才展示文件操作，账号变化会销毁旧文件面板状态。
- FileProvider 继续仅允许原媒体缓存目录，增加原文件名的显示元数据及 `ClipData`，只向实际查看器授予该 URI 的临时读取权限，不授予写入或长期读取权限。不以受包可见性限制的提前查询判定设备是否有查看器；系统拒绝打开时反馈在原面板中，另存为仍可使用。
- “另存为”使用系统 `ACTION_CREATE_DOCUMENT`，默认名称来自附件原名称。路径片段与控制字符过滤后才传给系统，不把内部缓存摘要作为默认文件名。用户取消后返回原面板，不误报成功；确定目标后在 IO 线程有界复制已有文件，不再次下载、不申请整个存储空间权限。缺失、空文件和超过 50 MiB 的源在写目标前拒绝，协程取消继续传播，失败不擅自删除用户目标文件。
- 32 MiB 永久缓存预算及来源/账号隔离不变；超过该预算的下载仍只使用临时文件。临时文件后缀由 `.txt.tmp` 改为 `.tmp.txt`，保证系统提供器可识别真实类型；33 MiB 下载专项确认没有进入永久预算，提供器识别为 `text/plain`。这不是较大音视频播放或所有 MIME 查看器验收。
- JVM `258/258`、0 跳过/失败/错误，包含 5 项新增名称及类型边界。联合设备 `63/63`、0 跳过/失败/错误，包含 11 项文件操作及 52 项既有来源缓存、离线存储、会话、可信设备、正文布局与格式化专项。真实独立 UID 查看器可读取授予文件且无写权限，不授予读取时被系统拒绝；真实系统图片查看器有绿色夹具像素；真实 DocumentsUI 默认名称、保存反馈和系统 Downloads 字节一致均通过。测试查看器只存在于测试 APK，不进入业务 APK。
- 设备首轮 `7/9`，独立查看器因测试 APK 不含目标 APK 的 Kotlin 运行库而崩溃，改为仅依赖系统 Java 类后授权两项通过。第二轮 `10/11`，系统保存返回的第一帧尚无 Compose 语义根；改为等真实宿主窗口恢复，空根继续等待而不作为成功。失败日志分别保留在 `instrumentation-first.txt`、`crash-first.txt`、`instrumentation-final.txt`，最终联合报告为 `combined-final.txt`，不覆盖或累计历史通过数。
- 真实本地 `NativeLocalAttachmentDownloadTest` 最终 `1/1`、0 跳过/失败/错误，共 4 个检查点。复用账号 34、草稿文章 10 和附件 5 `native_notes_69182530.txt`，经 MainActivity 来源/会话恢复、实际文章正文链接、原生下载面板及真实系统文件选择器保存。默认名称与服务端一致；为避免覆盖已有下载，用系统文件名输入改成唯一测试名称，保存后 31 字节与真实认证 HTTP 响应逐字节一致，SHA-256 为 `2ff6462a8c9ae05cb94111401ea91cce3ece706a1d2e8a2866a39a67dec34562`。报告及真实页面截图为 `local-download-report.json`、`local-download-success.png`。
- 真实本地前两轮没有通过，不计为下载验收：原始链接定位未按正文的绝对 URL 规则处理；等待 WebView 的纯休眠循环没有推进 Compose 测试时钟，截图实际停在登录恢复首帧。修正定位和使用 Compose 等待循环后，仍经过真实存储、认证和界面流程，没有注入会话、跳过认证或直接调用下载入口。失败日志及截图保留在 `local-real-instrumentation.txt`、`local-real-retest.txt`、`local-last-state.png`，成功报告为 `local-real-final.txt`。
- 所有报告及 APK 旧版归档位于 `tmp-android-attachment-actions-results-20261014`。本地原专用凭据加密密钥仍配置有效且未旋转，数据库/Redis ready 正常；只读取现有文章并刷新保留测试会话，不发布、覆盖或删除文章。测试账号、系统保存记录、原离线缓存和证据均保留，没有推送、部署、seed/bootstrap、重建卷或修改生产配置。
- 最后仅补齐主阅读与公告方法的中文职责注释，正式地址重新编译、打包并重跑 JVM `258/258`，附件设备专项再次 `11/11`，0 跳过/失败/错误。日志为 `build-production-final.txt`、`jvm-production-final` 和 `production-retest.txt`，不把此前 63 项称作这次重建后的全量重跑。最新正式预览 APK SHA-256 为 `BF23D7E737584BB54194C9CD2014461EAA3508A1A00CC36987450E3996FC5CCE`，已安装到 Android 15；APK 内实际地址确认为 `https://5200918.xyz/api` 与 `https://5200918.xyz`，测试独立查看器 Activity 不在其清单中。本地测试 APK 单独更新并保留旧版，不混用两种来源。
- 最后重新打开正式版应用，取得新的首页和个人页层级；首页显示生产文章，个人页为“登录账号”，没有本地账号 34 的用户名。原本地来源加密会话文件仍存在，证据为 `formal-final.xml`、`formal-profile-final.xml`。这是来源隔离及后续交互核对，不替代此前严格启动性能结论。范围内新文件和已跟踪差异没有新增空白格式问题；两个原未跟踪文件的无关旧尾部空白保留，不为本轮功能顺带清理。
- 本节完成普通文件共享面板、真实文章入口及系统文件链路，不等于全量移植已验收。真实聊天/公告下载入口、系统选择器多选、剪贴板文件/拖放权限、较大音视频、资源附件真实兑换成功、Google/Passkey/HTTPS 信任撤销、管理员成功写入、FCM、双设备通话和外部供应商仍待各自验证。此前严格冷启动失败结论继续保留；本轮功能测试不代替启动性能复测，完整目标保持进行中。

手动复验：

1. 在原生应用中登录有文章权限的账号，进入文章正文，点击一个文本/PDF 等普通附件链接。应该显示原文件名及“打开”“另存为”的统一面板，不能把仅有图片预览当成普通附件下载通过。
2. 点击“打开”，有匹配查看器时由系统打开文件。没有匹配应用时，应在面板显示明确提示，仍可点击“另存为”。
3. 点击“另存为”，系统窗口中的默认文件名应该与附件名称一致。选择保存目录并确认，返回面板后显示保存成功，在系统文件管理器的所选位置能够找到该文件。
4. 再次点击“另存为”后取消，应返回可继续操作的面板，不显示新的成功提示、不重新下载文件。
5. 评论/聊天普通附件行和公告正文文件链接应使用同一面板；这两个真实业务入口仍需独立复验，不能用文章入口的成功代替各自权限和数据验收。

## Android 社区附件真实入口与系统多选（2026-10-14）

- 补齐文章/公告普通文件的 MIME 推断：文本、PDF、办公文档和压缩包不再全部变为 `application/octet-stream`，既有图片/音视频映射保留，参数和片段不影响后缀识别。新增两项 JVM 边界用例，本地 JVM `260/260`、0 失败/错误/跳过。真实文本文件的系统保存 Intent 已确认 `text/plain`；没有安装的 PDF/办公查看器仍按已有错误反馈处理，不宣称所有第三方查看器都已验证。
- `NativeLocalCommunityAttachmentTest` 从真实 MainActivity 完成评论、群聊、公告三个入口。评论通过真实上传接口追加到独立公开测试文章，群聊通过真实上传及 Socket.IO 发送保留消息，公告由实际管理接口创建为登录可见、不开推送。三个入口均经实际文件行/正文链接、统一玻璃面板、真实 DocumentsUI 保存，原文件名、成功反馈、系统目录字节与认证 HTTP 响应一致。
- 权限检查独立通过：公开评论文件匿名和登录均可读；群附件匿名为 401，另行真实注册的非群成员读取消息及文件均为 403；登录可见公告匿名为 404，普通用户读取管理详情为 403。额外测试账号只注销其临时 API 会话，保留账号、群、文章和设备当前会话，不通过更改角色、关闭策略或直接写数据库绕过权限。
- `NativeLocalEditorMultiSelectTest` 在真实系统 Downloads 新增独立 PNG/文本，通过实际编辑页取消选择、再进入 DocumentsUI 长按多选、回到编辑页上传及点击固定“保存草稿”按钮。文章 ID 16 最终有附件 13/14 和两个准确正文引用，原文保留；46 字节文本和 133 字节图片与真实认证下载逐字节一致。四个检查点通过，不用 API 直接上传或模拟 ActivityResult 回包替代系统多选。UiAutomator 仅为测试依赖，不进入业务 APK。
- 本地最终联合设备 `15/15`、0 失败/错误/跳过：4 个真实业务用例和 11 个既有文件操作用例，真实业务报告包含 19 个已断言检查点。日志为 `tmp-android-community-attachments-results-20261014/device-final.txt`，各场景 JSON、选择器/编辑页/保存截图均在同目录。此前的 63 项及其它功能回归没有在本轮全部重跑，不能累计成全量验收结果。
- 失败记录全部保留：首轮弹窗标题和背景文件行匹配重名；第二轮非成员昵称超过服务器长度限制；多选首轮系统未导出长按无障碍动作，随后手写触摸未进入选择态；使用标准 UiAutomator 后系统选择完成，但测试误对固定保存按钮执行滚动。修正的是测试定位和真实系统操作，不放宽服务器校验；这些失败不计为通过。详情分别为 `device-first.txt`、`device-retest.txt`、`device-combined.txt`、`device-mime-fix.txt` 和 `multiselect-uiautomator.txt`。
- 真实数据保留：测试管理员 7、阅读账号 34、公开文章 12、登录可见公告 1；最后成功群 ID 5、会话 8、消息 16、群附件 5、非成员账号 41；多选草稿 16、文章附件 13/14。较早失败/重试建立的独立群、评论、草稿和系统文件也保留。公告准备脚本在 `output/android/local-api-testing/community-attachment-fixture.cjs`，精确限制到现有本地测试账号，通过短期本地测试令牌调用管理 API；它不代表管理员真实登录或原生公告创建界面已经验收。
- 本地数据库/Redis ready 正常，原 `BACKUP_ENCRYPTION_KEY` 按服务端 hex/base64 规则确认有效 32 字节，没有生成、旋转或修改线上密钥。没有数据库初始化、清卷、补积分、伪造兑换、推送、生产部署或清理测试数据。APK 与最后正式地址回归记录在同目录；正式和本地构建分开保留，不混用会话来源。
- 本轮关闭的是普通社区文件入口和系统多选验收项。剪贴板文件/拖放真实授权、较大音视频和真实资源兑换仍未验收；代码复核还确认聊天/评论音视频目前走系统附件打开，尚未达到 PC 的行内播放器体验，评论定位卡片仍有边框，需继续统一。真实 Google/Passkey/HTTPS 信任撤销、管理员成功写入界面、FCM、双设备通话、外部供应商、更复杂编辑及此前严格启动稳定性问题继续保留，完整移植目标未完成。

本地手动复验：

1. 安装本地测试 APK 后进入文章 12 `native_community_attachment_20261014_78576244`，打开带 `native_comment_` 文本附件的评论，点击文件行，再点击“另存为”。系统默认名称应与原名一致，保存后应有成功提示；文件管理器中能找到该文件。
2. 在消息页进入账号 34 的 `native_attachment_` 测试群，打开 `native_chat_` 文件，重复保存并检查反馈。另一未加入群的账号不能读取该群或通过附件地址下载文件。
3. 打开公告 1 `native_announcement_download_20261014_78576244`，点击正文的 `native_announcement_78576244.txt`，应使用相同面板。退出登录后该公告不可见，普通账号不能进入其管理详情。
4. 在写作列表编辑草稿 16 `native_multiselect_20261014_c84e5956`，应已有文本与绿色图片。新增附件时先取消，原文和附件不变；再次打开系统选择器，长按一份文件进入多选，再选第二份并确认，两份都应进入附件列表和正文，点击“保存草稿”后重新打开仍保留。
5. 不要把普通文件通过当作音视频播放、真实兑换、系统剪贴板/拖放或全量功能已经通过；上述项目继续按遗漏清单分别验收。

社区附件专项正式构建收尾：去掉本地构建参数后 JVM `260/260`，正式地址设备附件操作与正文布局专项 `14/14`，均无失败或跳过。正式预览 APK SHA-256 为 `E4B0ECBADBB3691F68D4AC9B1E51327D4C8CA22CA8AB568276712387696577B2`；本地测试版为 `947E9815AE56FA1C333FFCDD8B6754F4CD2D3439F0C9B916AE9B408E7A71AC72`，上一版副本保留。冷启动命令成功，7.247 秒；第一次层级空根不算通过，随后重新获取的 `formal-home.xml` 显示正式站点文章，`formal-profile.xml` 显示未登录入口且无本地账号，本地来源的原加密会话文件仍存在。汇总为本专项的 `verification.json`。单次成功启动不替代此前启动稳定性验收，也未推送、部署、清理或更换本地密钥。

## Android 评论定位与社区行内音视频（2026-10-14）

- 评论与聊天音视频复用 `NativeInlineMediaAttachment`，基于 Android 系统 MediaPlayer 和真实视频 Surface，支持播放/暂停、进度拖动、时长和错误重试。图片仍使用原预览，普通文件仍使用原下载行；音视频保留下载、系统打开及另存为。所有控制沿用共享主题和无边框图标按钮，不在消息里增加另一套弹窗。
- 只有用户点击播放才下载；下载复用原有认证白名单、来源/账号隔离和 32 MiB 共享媒体预算，单次上限仍为 50 MiB。播放器只接收本地文件，不自行联网或保存令牌，不自动预取聊天记录。切换账号或附件销毁时释放解码器，页面转入后台或视频 Surface 消失时暂停；其它媒体/通话取得真实音频焦点后暂停，恢复前台或焦点后不自动继续。
- 评论定位去掉额外边框，只保留两秒背景及短暂无障碍状态。真实入口测试发现固定行号仍为旧布局八项，当前实际只有六项，导致跳到较早评论；修正固定行号并包含动态提示项。正文阅读位置只恢复一次，有显式评论目标时不抢占定位，后续窗口和正文几何变化不重复拉回保存位置。
- 本地 JVM `263/263` 无失败/错误/跳过，新增三项进度文案边界；本地联合设备专项 `27/27` 无失败/跳过，范围为九项真实系统播放器与共享组件、两项列表恢复、两项真实评论/Socket 群聊入口、十一项文件操作与三项正文布局。完整日志为 `tmp-android-inline-media-results-20261014/device-local-final.txt`。本轮不重跑之前所有设备专项，也不把静态路由映射当作完整验收。
- 首轮夹具在 Compose 线程解析 MockWebServer 地址，三项 UI 测试被系统拒绝，播放器基础四项通过；修正后音频用例仍因立即阻塞读取服务请求而未推进 Compose 帧。真实入口同时发现评论行偏移，并确认测试需要读取未合并语义树及正确的 `conversation` 路由参数。这些失败报告保留在 `device-fixture-first.txt`、`device-local-second.txt`，没有删除失败断言后宣称通过。
- 另加实际业务窗口的视频像素检查。精确等待恰好 `0:01` 的首轮采样漏过了该秒，失败截图实际已显示视频末帧；改为任意正进度并显式推进测试时钟。期间一次测试编译失败和两次无效运行均保留：`build-local-frame-retest.txt` 缺少语义读取扩展，`device-real-frame-final.txt` 误启动了旧测试后主动停止，`device-real-frame-clock-final.txt` 在测试 APK 尚未安装完成时启动而被包替换打断。这些不计入最新通过数，不作为新的业务应用崩溃结论。
- 小型自生成静音 WAV/红色视频只打包在测试 APK 资产中，不进入业务 APK，不调用外部供应商。较大音视频、非标准编码/画幅、全屏视频体验、系统剪贴板/拖放、真实资源兑换、真实管理员写入和外部服务仍各自验收。此前启动稳定性未通过的结论不被本专项替代，完整移植目标继续保持进行中。

增强后的真实业务复验 `2/2`、0 失败/跳过，最新日志为 `device-real-frame-completed.txt`；评论与群聊均确认实际窗口中有红色视频像素、原生播放进度推进、手动暂停以及原系统文件面板。共 11 个检查点，评论 11 位于文章 12，文件为 `native_inline_57d5153a.wav` / `.mp4`；群 11、会话 14、消息 28 的文件为 `native_inline_e5211cbd.wav` / `.mp4`。最新 JSON 与截图使用 `native-local-inline-*` 名称，27 项联合回归的先前副本为 `combined-native-local-inline-*`；此前失败、编译错误、主动终止和安装时序无效运行均保留，不与这次结果合并。静态路由审计仍为 70 个 PC 路由、24 个管理入口，API 审计 27/27 模块、388 匹配、21 别名、11 动态候选、0 已确认缺失，这些是结构检查而非全量功能验收。本地 Docker 健康检查 MySQL/Redis 正常，仍复用原有效 32 字节加密密钥，没有重新生成或轮换。

本地手动复验：

1. 安装本地测试 APK，使用已保留的账号 34，从文章 12 打开评论 11。点击 WAV 播放图标，等待进度推进，再暂停、拖动进度及继续播放；原右侧下载图标应仍能打开“打开/另存为”面板。
2. 点击同一评论 MP4 的播放图标，确认红色测试画面显示且时间推进；暂停后不继续播放。切到其它页面或后台时应暂停，不自动恢复。
3. 从评论定位链接进入文章，目标评论应被定位并短暂显示背景，约两秒后背景消失，没有附加边框且位置不跳到较早评论。
4. 在消息页进入 `native_inline_e3d7f231` 群，重复音视频操作。正式 APK 不读取此本地账号或其群，需要安装本地测试版并保留 ADB 3001 转发才能复验。
5. 本轮只确认小型 WAV/MP4 及既有文件操作，不能据此宣称所有媒体编码、长文件、全屏播放或全量 Android 移植均已通过。

行内媒体专项正式构建收尾：

- 去掉本地参数后正式地址编译、打包和 JVM `263/263` 通过。正式 APK 内地址实际为 `https://5200918.xyz/api` / `https://5200918.xyz`，两份测试音视频资产不在业务 APK 文件列表中。正式预览 SHA-256 为 `BC8F57F23641115C89850561F47D09E19FC16E84EF388A6F505D2425C970EB6A`，本地测试版为 `D1D9B0989E9B9A3FB999416CF23B23923A948140761A8A5EBA9A657191499329`；旧 APK 单独保留，当前模拟器安装的是正式版。
- 正式联合设备首轮没有通过：25 个计划用例只执行到第 11 个，9 个通过、2 个失败，其余 14 个没有执行。视频用例仍要求精确一秒采样；阅读恢复用例从测试线程直接操作列表，触发测量过程重入并中止进程。报告为 `device-formal-final.txt`，这些失败不计入最终通过数，也不据此认定业务启动问题已解决。
- 测试修正为任意正视频进度、实际窗口像素断言，以及在 Activity 的 UI 协程执行列表滚动并等待位置。测试 APK 编译、安装完成后才重新运行，最新 `device-formal-retest.txt` 为 `25/25`、0 失败/跳过，覆盖九项行内播放器、两项阅读恢复、十一项文件操作和三项正文布局。业务 APK 未因测试驱动修正而改变；本轮没有重跑所有其它专项或写入生产业务数据。
- 普通 MainActivity 启动等待仍返回 timeout，等待 17.837 秒，原始结果为 `formal-launch.txt`。首页和个人页首次层级均为空根，不作为通过；后续独立重取的新 `formal-home.xml` / `.png` 显示生产文章，新 `formal-profile.xml` / `.png` 显示“登录账号”且没有本地用户名，没有因空根反复重启。原本地来源加密会话文件仍存在。这只是后续功能与来源隔离核对，启动稳定性仍未通过。
- 本地数据库/Redis ready 和原有效 32 字节凭据密钥再次核对正常，没有生成、轮换密钥、重置数据库、seed/bootstrap、生产部署、推送或清理。最终汇总为本专项 `verification.json`；完整移植目标继续保持进行中，剩余媒体、系统权限、管理员写入和外部条件按前述清单继续验收。

## Android 视频全屏与真实媒体回放（2026-10-15）

- 评论和聊天的视频使用同一全屏工作区及无边框控制图标，保留原行内播放、暂停、拖动、下载与系统文件操作。全屏采用黑底、系统安全边距和高对比控件；真实视频宽高决定画幅，竖屏视频不拉伸。全屏和行内共享同一播放器与认证缓存文件，切换不重新下载、不清零进度，原先暂停的媒体不自动播放。
- 切换窗口时暂停输出并保留播放意图，使用 Surface 版本和 holder 身份隔离迟到回调；旧窗口销毁不能夺回画面或暂停新窗口。全屏独立窗口的 Surface 层级已修正，API 26 以上使用精确帧定位重绘暂停画面，播完后重绘最后一帧。退后台暂停且恢复前台不自动继续；账号变化关闭全屏并释放旧播放器；全屏下载先退出并暂停，再打开原文件面板。
- 本地与正式构建 JVM 均 `266/266`，0 失败/错误/跳过，新增三项真实画幅计算边界。正式地址联合设备专项 `30/30`、0 失败/跳过，覆盖五项全屏、九项行内媒体、两项阅读位置恢复、十一项附件操作与三项正文布局；最新日志为 `tmp-android-video-fullscreen-results-20261015/device-formal-combined.txt`。这些是本轮专项，不累加历史结果，也不代表全部移植已经验收。
- 失败证据全部保留：首次运行与尚未完成的安装冲突，无有效测试结果；下一次进程因启动 ANR 被结束，没有测试用例通过。之后实际执行五项，三项通过、播放和暂停的全屏画面均黑屏。Surface 层级修复后画面恢复；系统返回测试又误把 UiAutomator 的“一秒内收到无障碍事件”返回值作为业务结果，改为实际核对窗口关闭和原媒体状态。另一次立即截图遇到系统解码首帧未到达，现限时等待真实截图像素，并保留超时黑屏，不用 Compose 时间或元数据冒充画面。修正后五项单独复验及三十项联合复验均通过，返回行内后的实际像素也已检查。
- 真实本地评论和 Socket 群聊 `2/2` 通过，含 17 个检查点，日志为 `device-local-real.txt`，JSON 与截图在同目录 `local-business`。保留账号 34、文章 12 的评论 12、评论附件 18/19（`native_inline_690bc202.wav` / `.mp4`）；新群 12 `native_inline_40953352`、会话 15、消息 30、群附件 18/19（`native_inline_9ac07b75.wav` / `.mp4`）。实际验证认证下载字节、匿名访问群附件被拒绝、原生行内/全屏/返回画面、暂停状态、评论定位高亮消失和原系统文件面板；没有删除旧数据或测试数据。
- 本机 Docker 启动时再次遇到过期 Unix socket 无法访问，非数据库故障。可选推理与 AI 助手原本已经关闭，未重复修改设置；退出失败进程后保留 Docker `run` 目录及仅含 `engine.sock` 的运行目录，让程序重建 socket，旧目录均保留。恢复后 MySQL/Redis ready 正常，原有效 32 字节测试密钥仍复用，没有生成/轮换、数据库初始化、seed/bootstrap 或卷删除，也没有更改模拟器蓝牙。
- 小型横屏/竖屏 MP4 与 WAV 只进入测试 APK；较大视频、其它编码、旋转和更长播放不能由这些夹具替代。系统剪贴板/拖放真实授权、资源兑换成功、管理员写入、真实 Google/Passkey/HTTPS 信任、FCM、双设备通话、外部供应商及丰富编辑仍按原清单继续验收。启动稳定性仍未通过，完整移植目标保持进行中；本轮没有推送、线上部署或清理。
- 最终正式地址重建后 JVM 仍 `266/266`，串行安装业务和测试 APK 完成后联合设备再次 `30/30`、0 失败/跳过，报告为 `device-formal-restored.txt`。正式预览 SHA-256 为 `A35896DE1112786BC3EB008675F7BAF27DBF88B4DB53D19441CA9F800940CCEF`，本地测试版为 `86A118A51563D407B5F90662019B465D71C1CD17321B78B6EE534BEC2CAD9EDD`，两份输出副本已更新，旧版分别保留为 `previous-preview.apk` / `previous-local-test.apk`。业务 APK 不包含测试媒体或测试查看器；构建参数确认为正式 `https://5200918.xyz/api` 与 `https://5200918.xyz`。
- 随后独立强制停止再启动成功，系统 WaitTime 为 2651 毫秒。新的 `formal-home.xml` 显示生产文章、`formal-profile.xml` 显示“登录账号”且没有本地用户名，原本地来源加密会话文件仍存在；这说明本轮启动和来源隔离核对通过，不能据一次成功否定先前 ANR 或认定启动稳定性已完成。最终汇总为同目录 `verification.json`。

本地复验步骤：

1. 安装 `output/android/hlovet-native-local-test.apk`，保持本地 API 运行，并执行 ADB `reverse tcp:3001 tcp:3001`。该版本只读取本地来源的账号，不会读取正式站点会话；当前设备已保留账号 34 的本地登录。
2. 打开文章 12 `native_community_attachment_20261014_78576244`，找到评论 12 中的 `native_inline_690bc202.mp4`，点击播放。应出现红色视频、正播放进度与暂停图标；红色是自生成测试视频本身，不是报错背景。
3. 点击全屏图标，画面应等比显示，进度继续且不重新下载。先暂停再进入全屏时应保持暂停并显示原帧；点击退出图标或系统返回，应回到原评论且暂停状态和画面保持。
4. 打开消息中的群 `native_inline_40953352`，在消息 30 的视频重复上述操作。音频同样可播放/暂停，不提供视频全屏入口；点击下载仍显示统一“打开/另存为”面板。
5. 播放时切到后台再回来，应保持暂停，不隐形继续；全屏点击下载应先退出并暂停。切换账号或退出页面后，旧播放器不得接续播放。
6. 正式地址 APK 仍为 `output/android/hlovet-native-preview.apk`；不要把本地测试群、账号或文章编号当成生产站点数据。最终 APK 摘要、恢复安装及启动核对见本专项 `verification.json`。

## Android 系统文件拖放与剪贴板验收（2026-10-15）

- 富文本编辑器新增系统内容 URI 入口：真实 Ctrl+V、输入法粘贴命令与系统选区菜单可交给原生文件读取；普通文字/HTML 仍交给浏览器原有净化流程。浏览器 File 对象的分块桥接保留，不用裸文件路径或 URI 字符串冒充上传成功。文件粘贴链路尚未通过真实设备验收，不能将这些代码入口等同于功能可用。
- 跨应用拖放由编辑器外层 Compose 目标统一接收，避免 AndroidView 内的浏览器先吞掉事件。仅含真实 `content://` 地址的落下事件进入共享上传流程；数量、单文件、批次、认证、正文插入及保存规则不另建一套。系统授予临时只读能力，上传完成、失败或页面取消均释放；权限所有者立即进入 `try/finally`，避免协程尚未启动就取消时漏回收。
- 测试来源是独立 UID 的私有提供器，标准 `ClipData.newUri`，不提前授予读取或写入能力。设备通过真实原生相邻分屏和 UiAutomator 指针拖动，验证实际字节、只读授权和释放后的实际拒绝读取，不伪造 DOM drop/paste，也不直接调用上传回调。仅调试测试宿主响应尺寸变化；真实 MainActivity 仍正常重建，没有为测试关闭业务重建。
- 真实本地最终联合测试 `2/2`、0 失败/跳过，共 8 个检查点：系统拖放上传、点击保存草稿、服务端正文回读及认证下载字节一致、临时权限收回；以及 DocumentsUI 取消不改变内容、真实图片/文本多选、上传保存及字节一致。报告为 `tmp-android-editor-system-input-results-20261015/device-local-business-combined.txt`，JSON 和页面截图使用 `combined-local-` 前缀。
- 账号 34 保留；最终拖放草稿 20 `native_system_drop_20261015_f50805b6`、附件 16 `native_system_local_f50805b6.txt`（62 字节）；多选草稿 21 `native_multiselect_20261014_f799ef37`、附件 17/18（46 字节文本、133 字节图片）保留。此前失败草稿 17/18、首次成功草稿 19、测试来源文件和系统 Downloads 也都保留，不清理或覆盖原文章。
- 本地最初两轮真实业务测试未通过：应用级上下文启动来源窗口没有建立分屏；改为当前 Activity 后，又在分屏重建完成前读取到旧编辑器位置。现在等待真实业务实例和窗口尺寸连续稳定，再读取正文可见落点，且明确检查 Android 拖放结果。失败日志、截图和仅含已完成检查点的报告分别保留为 `device-local-business-drop.txt`、`device-local-business-task-fix.txt`、`local-business-before-task-fix.json`、`local-business-task-fix.json`，不计入最终通过数。更早剪贴板和拖放诊断失败也原样保留。
- 正式地址重新编译、打包和 JVM `266/266` 通过。正式地址候选包联合设备 `42/42`、0 失败/跳过，包含编辑器快照 8 项、代码格式化 2 项、真实文字粘贴/拖放 2 项及既有媒体、阅读恢复、附件操作和正文布局 30 项；日志为 `device-formal-combined-final.txt`。这些专项不代替全量功能验收，也不把本轮与历史结果累加。
- 文件剪贴板两项仍未通过：真实图片 Ctrl+V 和系统菜单粘贴。诊断中来源写入图片 URI 后，剪贴板很快变成无 URI 的文本。用户授权后尝试以 Android Emulator 的 `-feature -Clipboard` 临时关闭剪贴板共享并重启；该开关同时停用了来宾系统剪贴板服务，两个用例均在等待图片剪贴板描述阶段超时，因此不能用它判断是否为主机共享同步造成。未修改 AVD 配置、蓝牙或模拟器数据；随后已恢复原启动参数和正式地址预览 APK。具体日志见 `tmp-android-editor-system-input-results-20261015/clipboard-sharing-retest-20261015.txt`，文件剪贴板状态仍为未验证。
- 新包只作为候选文件保存：`candidate-formal-system-input.apk`、`candidate-local-system-input.apk`，位于本专项目录；SHA-256 分别为 `7CBEC8AAC6C86D0B1FB2F94EE2A7DA5FB56DF356D626E141E725A9A052A6C3F7`、`8AE23BC2C3C175DEC480833849C47091757DF675389B5064824815E7C06B4362`。剪贴板未验收前没有覆盖 `output/android` 两份已验证预览 APK。模拟器已恢复原正式预览包，启动 WaitTime 3007 毫秒，新首页层级显示生产内容，新个人页显示“登录账号”且没有本地用户名；本地来源原加密会话文件仍存在。单次启动成功不关闭此前启动稳定性问题。最终汇总为本专项目录的 `verification.json`。
- 本地 MySQL/Redis ready 正常，运行容器继续使用原有效 32 字节专用凭据密钥，没有重新生成或轮换。测试提供器/来源 Activity 不在候选业务 APK 中，正式地址配置仍为 `https://5200918.xyz/api` 与 `https://5200918.xyz`。没有推送、生产部署、清理、数据库初始化或卷删除；完整移植目标仍进行中。

本地复验步骤：

1. 要复验新增系统拖放，请安装本专项目录的 `candidate-local-system-input.apk`，而不是尚未替换的 `output/android/hlovet-native-local-test.apk`。保持本地 API 和 ADB 3001 转发，复用保留的账号 34。
2. 打开草稿 20，应同时保留原段落和 `native_system_local_f50805b6.txt` 文件引用；保存后重新打开仍应保留，附件下载与原文件一致。
3. 使用支持原生分屏拖放的文件管理器，与写作页分屏，在正文可见时把小型文本文件拖入正文。应上传并插入文件引用，不应只粘贴 `content://` 字符串；点击“保存草稿”后重新打开核对。
4. 打开草稿 21，确认图片/文本两项附件。再次选择附件并取消，正文和附件集合应不变；再用系统多选选取两份新文件，应按同一批次上传并保留原文。
5. 纯文本 Ctrl+V 应保留原文并安全转义；文件 Ctrl+V、系统粘贴菜单仍待共享剪贴板干扰排查，不将文本成功当作文件粘贴成功。恢复共享设置的授权未明确前，不调整模拟器设置。

## Android 资源真实兑换、下载及异常交付权限（2026-10-15）

- 本轮使用已有本地加密读者会话 34，以及经正常注册 API 创建的独立作者；没有伪造兑换、直接修改余额或重置数据库。读者原有积分足够，未补发积分。阅读页实际点击兑换、系统 DocumentsUI 另存为、订单下载登记、失败重试和退款错误反馈均使用真实 MainActivity 路由，不挂载替代业务页面。
- 实际确认并修复共用 API 权限缺陷：交付失败和已退款记录原先仍能解锁正文、原文件与缩略图，只有下载登记接口拒绝。修复前真实 HTTP 报告为 `backend-http-before.json`，可见隐藏正文仍返回、原文件/缩略图均为 200。现在正文和附件统一只认 `unlocked` / `downloaded`；`failed` 需走交付重试，`refunded` 不能再次兑换，不新增扣分或免费恢复权限。作者/内容管理员及作者明确公开引用的附件继续沿用原有权限。
- 最新三条设备用例分开运行，合计 `3/3`、0 失败/跳过、10 个已断言检查点：正常兑换/实际保存文件/订单状态事件 5 项，真实失败重试 3 项，已退款阅读错误提示 2 项。日志分别为 `device-normal-final.txt`、`device-retry-ui.txt`、`device-refunded-ui.txt`，对应 JSON 与截图前缀为 `native-local-resource`、`native-local-resource-retry`、`native-local-resource-refunded`。不累加中间重复运行。
- 最终正常样例为文章 24 `native_resource_20261015_31fc7b95`、作者 46 `native_resource_31fc7b95`、兑换 5、文本附件 23 和图片附件 24。第一块 1 积分已兑换并登记下载，第二块 2 积分仍锁定；读者积分 8 → 7，作者待结算积分 0 → 1，重复两次兑换没有再次扣分或新增交付。作者收益 API 与交付一致，待结算时间大于 71 小时；没有快进时钟或提前结算。系统保存 `hlovet-resource-e53c8b28-8322-42d6-992d-44c8e825f36c.txt` 的 35 字节与原上传完全一致。
- 文章 23 `native_resource_20261015_940705b2` 保留两种异常样例：第一块兑换 2 已退款，实际阅读点击后显示“该资源已退款，不能再次兑换。”并继续锁定；第二块兑换 3 经本地管理 API 标记失败后，在安卓订单页点击“重试”恢复为已解锁，次数/事件即时更新且积分保持 8 不重复扣除。准备夹具时的本地短期管理令牌只用于 API 权限和状态测试，不代表管理员登录或管理界面验收。
- 真实 HTTP 完整检查还覆盖失败 → 重试 → 退款、普通读者不能标记失败/退款、重复退款只返还一次积分、原文件和缩略图恢复/撤销权限，最终 `backend-http-full-fixed.json` 为通过。文章 22 的旧退款记录在更新后也被正确撤权，见 `backend-http-refunded-fixed.json`。
- 经正常注册得到的零积分读者 45 `native_resource_zero_d499190b` 兑换返回 400，积分仍为 0，数据库无半条兑换记录；隐藏正文不返回、原文件/缩略图 403、其它买家的下载/重试记录 404。报告为 `backend-http-zero-balance-completed.json`，账号保留，仅注销本次临时会话。此前夹具昵称超过 24 字、误将注册 200 期待为 201 的失败报告均保留，不算业务通过；额外创建的测试账号 44 不删除。
- 首次设备运行在交付事件文案匹配处超时，且复用 ActivityScenario 的收尾失败；当时已完成前四个检查点，不算通过。修正事件子串匹配，订单页使用独立真实 ActivityScenario，再对最终测试 APK 重跑正常分支通过。`device-normal-first.txt`、`first-native-local-resource-*` 原样保留。一次并行 `uiautomator dump` 因仪器测试已占用 UiAutomation 注册而失败，不作为业务应用崩溃；后续不并行抢占该服务。
- Android JVM `266/266`、0 失败/错误/跳过，报告为 `jvm`；API 相关三套 `51/51`，全量 `55` 套、`390/390`、0 失败/跳过，完整 JSON 为 `backend-all-tests.json`。API 编译和范围 ESLint 通过。新增回归覆盖四种状态在正文/原文件/缩略图的一致性，以及失败/退款重复兑换不转移积分。编译通过不代替上述真实业务结果。
- 本轮仅将编译后的 `articles.service.js` 更新到现有本地 API 容器并重启该容器，运行文件与本地编译文件 SHA-256 均为 `D89285D484869B7CC8D74E8E7582D707CB8110F528C539C355D900ADA505F5AC`；旧运行文件也保留。没有重新生成镜像，后续重建 API 容器前需从当前源码重新构建。数据库/Redis ready 正常，原有效 32 字节专用密钥继续沿用，没有轮换、seed/bootstrap 或卷删除。
- 所有本轮证据位于 `tmp-android-resource-redemption-results-20261015`。本地候选 `candidate-local-resource.apk` SHA-256 为 `6E683F2CF7CD4FB8CE600B0E21FC072A3F835E7DA4688FCF130E1FAF60274B1E`，配套测试 APK 单独保留；未覆盖 `output/android` 两份已验证预览包。文件剪贴板环境授权、Google/Passkey/HTTPS 信任、FCM、双设备通话、外部供应商、真实管理界面和此前启动稳定性继续独立验收，完整移植目标未完成。本轮不推送、生产部署或清理数据。
- 收尾已恢复原正式地址预览包，SHA-256 为 `A35896DE1112786BC3EB008675F7BAF27DBF88B4DB53D19441CA9F800940CCEF`，冷启动 WaitTime 为 2624 毫秒；新抓取的首页显示生产内容，“我的”显示“登录账号”，没有混入本地读者登录状态。本地按来源隔离的加密会话文件仍保留。恢复证据为 `formal-restored-start.txt` 和 `formal-restored-home/profile` 的 XML/截图；单次恢复启动不代表此前启动稳定性问题已验收。

本地手动复验：

1. 安装本专项目录 `candidate-local-resource.apk`，保留应用数据，并确保本地 API 运行及 ADB 3001 反向转发；现有本地账号 34 会按来源恢复，不需要卸载应用。正式地址预览包看不到这些本地测试数据。
2. 在“发现”搜索 `native_resource_20261015_31fc7b95`，打开文章 24。第一块应直接显示文件及图片，第二块仍显示 2 积分兑换按钮。不要为核对第一块而兑换第二块，避免改变保留样例。
3. 点击第一块 `native_resource_31fc7b95.txt`，在文件面板选择“另存为”，系统先显示原名称；改成新的唯一名称并保存。确认成功提示和系统 Downloads 中的文件，不覆盖已有验证文件。
4. 进入“我的 → 积分与资源 → 兑换记录”，文章 24 应为“已下载”，展开“交付记录”可查看兑换、解锁和下载事件；再次点击下载登记不会再次扣分。真实文件由文章正文链接下载，订单按钮与 PC 一样是下载登记。
5. 搜索文章 23 `native_resource_20261015_940705b2`。第一块仍锁定，点击兑换显示已退款错误且不扣分；第二块显示已恢复的正文。订单中对应第一块为“已退款”、第二块为“已解锁”，第二块事件包含失败和用户重试。
6. 若要重现重试按钮，需只对本地专用文章 23 的兑换 3 再次标记失败，然后刷新安卓兑换记录并点击“重试”；现有脚本 `output/android/local-api-testing/resource-delivery-access.cjs` 的 `prepare-native-retry` 模式可准备此夹具。不要把管理员 API 夹具准备等同于管理页面已经验收。

## Android 作者收益和资源管理真实页面（2026-10-15）

- 对照 PC 页面和服务器守卫补齐三处行为：积分补发/扣分保留接口 `applied` 布尔结果，重复事件提示“该事件键已经处理过。”而非声称再次入账；普通管理员资源页只读，不展示仅超级管理员可用的失败、退款和积分调整动作；作者最近兑换展示服务器预计/实际到账时间，并明确“累计兑换积分”统计单位。页面继续复用 `HlovetUi`、`GlassCard` 和统一弹窗，没有新增单页组件体系。
- 新增 `NativeLocalResourceManagementTest`，只在精确本地 API `http://127.0.0.1:3001` / 门户 `http://127.0.0.1:3000` 下执行。作者经正常注册取得真实会话，文章经真实发布及买方兑换建立；通过实际 MainActivity 路由、实际表单输入和按钮点击完成操作，没有替代业务页面、直接改余额或交付表。最后一次真实设备用例 `1/1`、10 个检查点、0 失败/跳过；日志为 `device-real-final.txt`。
- 管理页面采用本地现有测试超级管理员 7 的 15 分钟容器签发令牌，服务器仍校验实际账号和角色；传递文件由测试读取后立即删除，令牌不进入报告或主机文件。该结果证明管理页面及真实 API 联调，不证明密码、二次验证或管理员交互登录；报告明确 `adminInteractiveLoginTested=false`。没有创建管理员、修改角色或轮换凭据。
- 真实检查覆盖作者收益空状态、汇总/买家/预计到账时间、从兑换明细打开正确文章；管理表单空值及不存在账号的错误反馈、真实补发和重复事件、违规扣分、失败原因校验/交付行即时更新/正文重新锁定、确认退款及作者页重新进入后的汇总，以及作者积分页面的两条实际调整流水。
- 成功样例为作者 49 `native_earnings_383667da`、文章 27 `native_earnings_20261015_383667da`、兑换 8。买方 34 本轮积分 5 → 4 → 5；作者发布后原可用积分 10，补发 3 → 13，同事件重提仍 13，违规扣分 1 → 12。兑换待入账 1，标记失败不新增收益；退款后待入账 0、累计兑换 1、已退款 1、已到账 0。数据库只读快照 `backend-final-snapshot.json` 再次确认余额、唯一的 +3/-1 两条调整和 `redeemed/unlocked/failed/refunded` 交付事件。没有快进时钟或提前结算。
- 隔离 HTTP 构建另跑资源相关表单回归 `5/5`、0 失败/跳过：重复事件、失败/退款弹窗错误保留、普通管理员只读、普通用户不能读取管理记录、积分表单错误后重试成功。日志为 `device-mock-final.txt`。普通管理员场景使用 MockWebServer 的明确角色和接口响应，不当作数据库中的实际普通管理员角色验收。
- 当前本地构建 JVM `266/266`、48 套、0 失败/错误/跳过，XML 保留于 `jvm`；本地与隔离构建均成功。5 份本轮源码的格式/冲突标记及哈希检查保留于 `source-checks.json`。本轮未修改 API 源码，也没有把上一轮 API `390/390` 当成本轮重跑。
- 两次早期测试失败原样保留：第一次期待秒级时间，而页面统一显示到分钟；修正测试预期后，第二次在尚未创建屏幕外语义节点的情况下直接定位调整记录。现改为从真实懒加载列表查找并滚动，等待刷新结果；最终完整流程重跑通过。早期文章 25/26、作者 47/48、兑换 6/7 和第二次已完成的补发记录保留，不清理或凑算通过次数。早期报告/截图带 `first-` / `second-` 前缀，第二次日志为 `device-real-second.txt`。
- 本轮证据目录 `tmp-android-resource-management-results-20261015` 保存真实页面截图、数据库快照、构建与设备日志及 `verification.json`。本地候选 `candidate-local-resource-management.apk` SHA-256 为 `C145BDB1343892971A89E7A7DB8443C04C2229D335845B5C317E2CAE839E6885`，配套测试 APK 为 `CF9124A222CD3F054AD95933F9DA4526AC28F7DF2F0121C44A7930424D38627F`。正式/本地两份 `output/android` 预览副本均未覆盖；当前 Gradle 输出为隔离 HTTP 构建，不能混配本地候选测试包。
- 已恢复模拟器原正式地址 APK `A35896DE1112786BC3EB008675F7BAF27DBF88B4DB53D19441CA9F800940CCEF`，独立冷启动 WaitTime 为 3029 毫秒；新首页层级含生产文章，点击“我的”后显示“登录账号”，没有本地测试用户名。本地加密读者会话仍保留，原密钥及数据库卷不变。没有推送、生产部署、清理数据或修改模拟器蓝牙/剪贴板共享设置。单次冷启动恢复不代表此前稳定性问题已经验收，完整移植目标仍未完成。

手工复验建议：

1. 核对保留证据时，先打开本节的 `native-local-resource-management-report.json`、`backend-final-snapshot.json` 和 `author-empty/pending/refunded`、`admin-topup/failed`、`author-point-ledger` 截图；它们对应同一成功样例，不是演示数据。
2. 若手工操作本地页面，使用本专项目录的本地候选 APK，保留应用数据并开启 ADB 3001 转发；正式地址 APK 看不到本地夹具。以自己的本地作者账号新建含 1 积分资源块的文章，用另一个有积分的账号兑换，再返回作者“我的 → 积分与资源 → 资源收益”，核对累计/待入账、买家和预计时间；点最近明细应打开对应文章。本轮独立作者密码未保存，不提供虚构的可登录凭据。
3. 以自己的本地超级管理员会话进入“资源与积分”管理，右上角“积分调整”填写目标 `@username`、正整数积分、唯一事件键及备注。首次提交应显示“积分账本已更新。”并新增记录；以相同目标、动作和事件键重提，应提示“该事件键已经处理过。”且余额/记录不再变化。扣分使用独立事件键。
4. 对新建测试兑换点击“记录失败”，空原因应留在弹窗提示，填写后行状态应变为交付失败、资源重新锁定；退款需确认，完成后行状态为已退款，买方仅退回一次积分，作者重新进入收益页时待入账减少、退款统计增加。不要为复验改动本节已有记录或真实用户资源。
5. 普通管理员应能查看列表，但看不到积分调整、记录失败和退款图标；普通用户不能打开管理数据。已有真实管理员登录、自然等待 72 小时后的到账和不同实际角色仍需独立验收，不用隔离场景替代这些结论。

## Android 富文本任务交互与真实保存回读（2026-10-15）

- 先对照 PC 实际扩展和工具栏：PC 没有表格插入/编辑按钮，本轮只验证已有 HTML 表格保存和显示，不擅自添加表格编辑功能。沿用现有本地 WebView、Jsoup 白名单、统一原生页面和玻璃弹窗。
- 真实 Android 回车确认了旧问题：新任务缺少复选框且继承已完成状态；顶层空任务退出后留下空复选框；嵌套空任务没有提升。现统一按选区拆分，保留行内格式，新任务默认未完成；空任务退出时保留前后列表顺序，嵌套空任务只提升一级。复选框标签不参与正文编辑，加载时恢复实际勾选属性，回车自动链接继续保留。
- `beforeinput/insertParagraph` 共用同一任务规则。硬键盘由真实 Android 事件验收；软键盘分支由可取消的 `beforeinput` 事件验收，不将此结果宣称为所有中文输入法已验证。组合输入不拆段，Shift+Enter 保留浏览器原行为；跨任务选区仍走现有浏览器行为，未宣称完整等同于 Tiptap 引擎。
- 另修正 HTML 已保存正文载入时的序列化差异：服务端 `input` 自闭合格式与 Jsoup 格式统一后再建立编辑基线。现在只打开预览不再错误标记“有未保存修改”；Markdown 原文不改写。
- 最终本地构建成功，JVM 48 套 `266/266`、0 失败/错误/跳过。设备组件联合 `19/19`、0 失败/跳过，包括任务交互 9 项、既有快照/字号 8 项和离线代码格式化 2 项；日志 `device-component-final.txt`。代码块初次加载控件单独验证通过；首轮截图只等待正文脚本而过早截取，现等待实际代码卡片后截图，没有据此改写生产初始化逻辑。
- 真实本地 MainActivity 流程 `1/1`、6 个检查点通过：独立草稿、真实 Android 回车、实际“保存草稿”按钮、API 回读、关闭后重新打开、真实预览及预览不产生虚假未保存状态。用例不挂载替代业务页面，不直接调用更新 API 代替按钮保存。API 与只读数据库快照再次核对正文完全一致，表格、JSON 代码、链接、粗体、下划线和两项任务保留。
- 最终样例为已有本地账号 34 的草稿 29 `native_rich_editor_20261015_8f85d470`；前一轮草稿 28 `native_rich_editor_20261015_6d25fb7f` 也保留。测试记录不删除，不改角色、余额、密钥、线上配置或数据库卷。本轮未修改 API，也未将历史 API 测试算作本轮重跑。
- 首次诊断中测试未等待网页实际收到键盘事件，且回读未经过生产使用的 Jsoup 清洗，不能作为业务根因证据。修正后取得的真实旧结构保留在 `baseline/`、`device-before-fix.txt`；更早片段保留在 `first-attempt/`。首轮修复的 17 项组件和草稿 28 不累计到最终通过数。JSON 报告、实际截图和数据库快照位于 `tmp-android-rich-task-results-20261015`。
- 匹配本地候选为 `candidate-local-rich-editor.apk`，SHA-256 `CD788D6EAEA7E011717BAB1AB5C6A9C60FE45640BB38FF346115862D83C601C3`；配套测试包 `candidate-local-rich-editor-androidTest.apk` 为 `4815DF6F42818300DADBC200E2FDA393630234D05B7696F364215D91F8E24A2A`。原 `output/android` 两份预览副本不覆盖。
- 另用精确隔离来源 `http://127.0.0.1:39871` 构建匹配的业务/测试包，既有保存恢复用例 `8/8`、0 失败/跳过：保存期间新输入保留并再次保存、未读取文章不能被离线副本覆盖、纯光标移动不生成草稿、新草稿恢复、账号隔离、联网读取失败恢复、保存失败后重建和首次保存后的 ID 迁移。日志 `device-recovery-final.txt`；这是真实设备加隔离 HTTP 场景，不算额外真实数据库联调。当前 Gradle 输出及测试 APK 为这套隔离构建，复验本地业务需使用上面的匹配候选包。
- 模拟器已恢复原正式地址预览 APK，独立冷启动 WaitTime 3015 毫秒；新个人页显示“登录账号”，不含本地用户名，原本地加密会话文件仍在。原两份导出包哈希不变，未推送、部署、清理数据或更改模拟器蓝牙/剪贴板共享设置。完整 Android 移植目标仍未完成，文件剪贴板、复杂跨任务编辑、外部服务和此前启动/登录验收边界不因本轮通过而关闭。最终汇总为本专项目录 `verification.json`。

手工复验步骤：

1. 安装本专项目录的本地候选 APK，保留应用数据，维持本地 API 和 ADB 3001 转发；正式地址 APK 不能读取本地草稿。
2. 使用保留的本地账号进入“我的文章”，找到草稿 `native_rich_editor_20261015_8f85d470` 并编辑；应有 `alpha`、`beta` 两个独立复选框，下面 JSON 代码块带语言下拉框和格式化图标。
3. 在自己新建的测试任务中间回车，应拆成两个任务；上一项已勾选时，新项仍未完成。空任务再回车应回到普通段落；嵌套空任务应先提升一级。
4. 点击“保存草稿”，退出后重新打开，核对任务、粗体、下划线、链接、代码和原有表格。点击右上角预览再关闭，未编辑的文章应仍显示“草稿已同步”。不要用已有成功样例反复编辑而破坏保留证据。

## Android 富文本统一撤销/重做专项（2026-10-15）

- 可视编辑器不再把浏览器原生撤销和任务、代码、资源等直接 DOM 操作分成两套历史。工具栏、Ctrl/Meta+Z/Y、`beforeinput(historyUndo/historyRedo)` 和 Android WebView 输入现在共用一条有界历史；连续普通输入在 800 毫秒内按输入类型合并，移动光标、结构化操作、粘贴和异步插入会开始新的历史步骤。
- 历史保存净化后的业务 HTML 与双端选区书签，代码卡片标题、语言下拉框、高亮层和格式化状态不进入正文；撤销/重做会恢复任务勾选、任务拆分、代码语言、代码格式化、资源积分属性、跨段选区和反向选区。外部源码切换、版本回读和文章重新加载会建立新基线，不会把另一篇文章的历史带回来。
- 历史最多保留 80 个状态，并以约 8 MiB UTF-16 字符预算淘汰旧状态；重做分支在新输入后立即失效。历史恢复不依赖服务器，保存时仍沿用原有 Jsoup 白名单和文章保存接口。
- 修改后 JVM `266/266`、设备组件 `35/35`、真实本地文章页面 `1/1` 通过，0 失败/跳过。设备专项测试和日志位于 `tmp-android-editor-history-results-20261015`；真实本地账号 34 新建文章 30 `native_rich_editor_20261015_9f1b6e98`，文章、测试记录、截图和本地加密会话均保留。真实页面验证了任务撤销/重做、代码语言撤销、异步正文插入撤销、保存、关闭重开和预览。
- 本地候选 APK 是当前 `apps/android/prototype/build/outputs/apk/debug/prototype-debug.apk`，配套测试 APK 是当前 `apps/android/prototype/build/outputs/apk/androidTest/debug/prototype-debug-androidTest.apk`；本轮未覆盖 `output/android` 既有预览包，没有推送、生产部署或清理数据库。文件剪贴板、复杂跨任务编辑、真实管理员写操作、外部服务和全量 PC/Android 功能仍是独立验收边界。

手工复验步骤：

1. 使用当前本地候选 APK，保持本地 API 和 ADB `3001` 反向转发；进入“我的文章”，打开一篇草稿或新建文章。
2. 在任务正文中间回车后点击撤销、重做，确认两个任务和光标恢复；勾选任务后撤销，确认勾选状态恢复。
3. 在代码块中切换语言、点击格式化，再分别点击撤销/重做，确认语言下拉框、代码内容和代码卡片仍正常。
4. 插入积分资源或通过 AI/附件入口插入正文，点击撤销/重做，确认资源节点及属性整体恢复；输入新内容后重做按钮不应恢复旧分支。
5. 保存草稿、退出并重新打开，再进入预览并关闭；确认正文保持一致且没有无操作造成的“未保存修改”。

## 普通用户外部集成与只读令牌验收（2026-10-15）

本节是外部集成专项的当前状态，不代表全部 PC 功能已经完成移植。当前模拟器安装的是本地测试 APK，API 为 `http://127.0.0.1:3001`，门户为 `http://127.0.0.1:3000`；不是 `output/android` 中的正式地址预览副本。

本轮调整：

- 令牌和通知通道独立读取；单项失败保留另一项结果，刷新失败保留此前已显示的数据，不把读取错误显示为“暂无数据”。
- 令牌创建、通道创建/验证/删除及令牌撤销的失败提示保留在当前弹窗。长表单错误固定在滚动区域上方，键盘展开时仍能看到；失败保留草稿并允许重试。
- 表单提交同步加锁防重复；日期先校验并统一为 UTC，无时区日期按设备时区解释；通知地址校验 HTTPS。密码和通道 Secret 不再明文展示。令牌列表区分有效、过期和撤销。
- 创建、验证、撤销和删除依据服务端确认结果立即更新列表，不依赖第二次列表读取才能反映成功；完整令牌关闭成功弹窗后不再显示。
- 页面按账号和会话隔离，切换或退出时销毁旧弹窗、草稿、验证凭据和一次性令牌；旧协程回包不进入新会话。
- 修复共享只读 API 的文章元数据权限缺口：已发布不等于所有人可见。查询现在按令牌所有者的最新权限同时过滤公开、登录可见、本人私密和匹配角色；搜索条件与权限取交集，过滤发生在分页前。超级管理员也不读取未发布文章。空白令牌名称由 API 拒绝。

本轮验证证据位于 `tmp-android-user-integrations-results-20261015`：

- Android JVM：48 套 `266/266`，无失败/错误/跳过，最终结果在 `local/jvm`。
- API 构建和定向 ESLint 通过；API 全量隔离回归 55 套 `395/395`，报告 `api-tests.json`。这部分不作为真实数据库验收。
- Android 15 真实 Compose + 隔离 HTTP 专项 `11/11`，最终日志 `device-second.txt`。涵盖两类读取失败/恢复、弹窗日期及网络错误、一次性显示、撤销/删除失败重试、六位验证码自动提交、退出状态和账号切换后的延迟创建回包隔离。
- 本地真实 MainActivity + API + MySQL：`2/2`，共 10 个检查点，最终日志 `device-local-final.txt`。真实按钮创建/撤销、权限复选框、文章/资料/通知三个 scope 的成功路径、缺少 scope 的拒绝路径、正常会话接口拒绝、最近使用时间、列表不返回完整令牌和撤销后的 401 均通过。
- 真实文章权限测试保留文章 31–37：31/32/33/35 可见，34/36/37 不可见；与 `/articles/visible` 返回的当前用户可见结果一致。通知 105 属于读者 34，通知 106 属于其他用户；读者令牌仅返回本人通知。
- 令牌记录 1–4 保留且全部已撤销，最近使用时间已写入，最终独立数据库核对在 `local/database-final.json`。原本地读者会话、加密密钥、数据库卷和原有业务数据未删除或轮换。
- 首轮隔离测试的 `10/11` 及首轮真实流程失败日志保留。前者发现校验提示被键盘/滚动遮挡并已修复；后者错误地使用固定游客接口 `/articles` 作对照，已改为 `/articles/visible`。最终统计不累加重复执行结果。

本地候选包为 `tmp-android-user-integrations-results-20261015/local/prototype-debug.apk`，SHA-256 为 `C31E25C88B9D5BEA2706B014824B2596C132A46AA9B1E5A15D1ADF002DD5542F`。匹配测试包在同目录；隔离服务包单独放在 `isolated`，不得用它验证真实 API。两份原 `output/android` 导出包没有覆盖。

手工复验步骤：

1. 保持本地 Docker API、MySQL、Redis 运行和 ADB `3001` 反向转发，使用当前模拟器本地包及已保留的读者账号。从“我的”进入“集成管理”；列表能看到本轮 `native_readonly_20261015_...` 和 `native_all_scopes_20261015_...` 的已撤销记录。
2. 点击“只读 API 令牌”右侧加号，填写测试名称；日期先填 `not-a-date` 再创建。错误应在弹窗顶部可见，名称保留且不会产生凭据。清空日期后再创建，完整令牌只出现一次；不需要测试时不要复制到共享剪贴板。
3. 关闭成功弹窗，确认新行立即出现；点击该行撤销图标并确认，行立即显示“已撤销”，撤销按钮禁用。退出重进后状态仍保留。新建凭据只为复验使用，结束后务必撤销。
4. 再创建一枚令牌时勾选“公开资料只读”和“通知只读”，关闭弹窗后检查行内显示三个权限名称；撤销后仍保留历史记录。系统报告中的令牌 4 已验证这三个真实只读接口，不能因为勾全权限就访问令牌管理等普通登录接口。
5. 点击“外部通知通道”加号，输入 `http://example.com/test` 后发送，弹窗应提示必须使用 HTTPS，原地址保留。不要用随机外部地址测试真实投递；通道成功收码/投递需要自己控制的 HTTPS 接收端。

仍未计入验收：真实 Google 浏览器授权及关联、真实 Passkey 成功验证、真实外部 HTTPS Webhook 的收码/投递、网络中断时服务端已写入但客户端未收到响应的恢复，以及更广泛的 PC/Android 功能遗漏项。本轮没有伪造第三方成功，没有推送、生产部署或清理。只读权限修复已构建并同步到当前本地 API 容器；重建容器时应从当前源码构建镜像，不能依赖容器内编译文件。

## 举报附件预览与真实权限边界（2026-10-15）

本节仅覆盖“我的举报”和后台“举报中心”的群消息详情，不代表所有举报入口或完整 Android 移植已经完成。证据目录为 `tmp-android-report-media-results-20261015`。

本轮实现：

- 新增共享消息预览组件，展示发送者、时间、完整正文和附件；本人举报和后台举报中心复用现有聊天图片预览、行内音视频、下载、系统打开及另存为，不建立第二套播放器或文件权限路径。
- 本人举报按账号/会话销毁旧页面及协程；刷新失败保留已有记录并明确提示。图片原图失败可重试；文件和音视频下载错误显示在附件旁，长弹窗会把新增错误滚入可视区，测试同时断言提示真正可见。
- 附件访问继续由下载接口判断当前权限。退群不清理已经取得的缓存或已另存为文件；本轮证明的是未缓存新附件请求被拒绝，不宣称可撤销用户已经保存的副本。

最终验证：

- 本地和隔离来源均构建成功，JVM 各为 48 套 `266/266`、0 失败/错误/跳过；结果分别保存在 `local/jvm` 与 `isolated/final/jvm`，不把两次重跑累计为 532 项。
- Android 15 本地真实 MainActivity/API/MySQL 流程 `1/1`、6 个检查点通过：真实举报提交/列表回读、认证附件字节与匿名 401、原图、音视频实际解码/暂停、系统保存字节核对、退群后新附件 403 及可见错误。视频还核对了实际红色测试画面像素，不只检查播放图标。日志 `device-local-final.txt`。
- 最终样例为本地读者 34、群 14 `native_report_media_20261015_694e49aa`、会话 17、消息 32、举报 2、附件 25–29。读者最终已退群，举报仍待处理；系统保存的 TXT 为 65 字节，SHA-256 与服务端附件 28 相同。独立只读数据库快照在 `local/database-final.json`，截图和六项检查在 `local/native-local-report-media-report.json` 及同前缀 PNG。
- 真实页面测试的退群动作用现有 API 调用完成，未把它表述为退群按钮交互验收；媒体和系统另存为来自实际 MainActivity 页面点击。后台举报中心只在隔离服务下验证了详情文件操作，未使用真实管理员会话验证本轮媒体权限。
- 最终设备隔离专项 `7/7`、0 失败/跳过，覆盖图片、图片错误重试、文件拒绝/重试、音视频、账号切换后的迟到下载隔离、列表失败及刷新保留、后台举报详情。日志 `device-isolated-final.txt`；服务在模拟器内监听 39871，不能对同端口再配置 ADB 反向转发。
- 本地最终包的共享媒体/全屏/文件操作回归 `25/25`、0 失败/跳过，日志 `device-shared-final.txt`。70 个 PC 路由和 24 个后台入口映射审计通过，路由存在不代表对应全部业务验收通过。本轮没有修改 API 源码，也没有把历史 API `395/395` 算作本轮重跑。
- 首轮隔离测试因误加 ADB 39871 转发导致 7 项失败，修正环境后完整重跑通过；本地首轮误把目录名称控件当作文件名，已限定系统编辑框类型后重跑。前一组群 13/消息 31/举报 1、失败日志和截图全部保留，第二次已通过但截图等待/错误可见性尚未增强的证据在 `local/second-run`；最终新夹具及稳定截图为本节权威结果，不累加重复成功次数。

当前模拟器已恢复本轮匹配的本地 API 包和测试包，地址为 `http://127.0.0.1:3001` / `http://127.0.0.1:3000`，保留 ADB 3001 转发、既有本地读者加密会话、专用加密密钥和数据库卷。候选包为 `tmp-android-report-media-results-20261015/local/app.apk`，SHA-256 `C1D8BE27C51A406FBAE3EB8F5A305B816322CBAF53442944B00E48EDED5D9A07`；匹配测试包 `local/test.apk` 为 `B60E74BCB21316AA579EC00512BACC2176C28478FD2F56E1416CED2EDA350258`。隔离包单独保存在 `isolated/final`，当前 Gradle 输出属于隔离来源，不能混配使用。原 `output/android` 正式/本地预览副本没有覆盖；没有推送、生产部署、清理测试记录或改动模拟器蓝牙/剪贴板共享设置。

手工复验步骤：

1. 使用当前模拟器或本节的本地候选包，保持本地 API 和 ADB 3001 转发；从“我的”打开“我的举报”，找到包含 `694e49aa` 的群消息举报。查看状态、消息正文和附件；记录虽已退群仍应存在。当前首次截图和成功下载记录也可直接在证据目录核对。
2. 点击图片查看原图并关闭；音频和视频点击播放后应有进度和暂停操作，视频显示红色测试画面。它们已在验收时缓存，退群后还能回读不表示服务端允许再次读取新附件。
3. 点击末尾大小为 63 B、文件名以 `-4.txt` 结尾的附件，应在该行附近看到“附件下载失败，请检查网络后重试。”，不能打开系统文件面板。这是已退群且未缓存附件的保留拒绝样例。
4. 若要重新验证首次成功下载，使用自己的本地账号创建独立测试群，发送图片、音视频、普通文件并举报；在“我的举报”详情点击普通文件，“另存为”打开系统选择器，保存后应显示成功且真实文件可读取。不要为重复验收把本节已退群的成员或举报状态改回去。
5. 本地管理员可在“举报中心”查看对应群消息详情；本轮媒体布局已复用共享组件，但管理员对真实群附件是否获准仍由现有服务端权限决定，不将隔离用例替代管理员真实登录和权限验收。

本节时点的剩余项：群内管理的待处理举报卡片（`NativeGroupScreen.kt`）和后台群聊管理的举报弹窗（`NativeAdminGroupsScreen.kt`）尚未接入媒体；后续补齐结果见下一节，不将本节历史测试结果改写为后续验收。真实 Google/Passkey、FCM、双设备通话、外部 AI/OSS、文件剪贴板和完整启动稳定性等原有边界继续保留。完整移植目标保持进行中。

## 群管理举报媒体与最小附件权限（2026-10-15）

本轮补齐群内管理的待处理举报卡片与后台群聊管理的举报详情。四个举报入口复用同一消息预览和既有聊天媒体组件，不新建播放器、权限接口或虚构治理举报。证据目录为 `tmp-android-group-report-media-results-20261015`。

实现与边界：

- 群举报直接使用 `NativeChatMessage`；消息解析保留群昵称、独立账号标识和可空头像。群内管理及后台群聊管理随账号/令牌变化销毁页面状态、协程和媒体，迟到的旧下载不能打开新账号的文件面板。
- 后台群举报详情内容限制最大高度并可内部滚动，处理按钮保留在滚动内容外。图片可看原图，音视频可行内播放，普通文件复用系统打开/另存为面板；设计令牌仍使用现有 HLOVET/Glass 组件。
- 没有修改本轮 API 源码。现有服务端允许站点管理员读取已举报群消息的附件，但不因此允许其读取同群未举报消息附件；普通成员不能查询群管理举报。缓存及已保存副本不承诺远程撤销。

本轮验证：

- 本地和隔离来源均构建成功，JVM 各 49 套 `268/268`、0 失败/错误/跳过，不累计重复运行；XML 分别在 `local/jvm` 和 `isolated/jvm`。
- Android 15 隔离设备专项 `14/14`、0 失败/跳过，包含前轮七项回归、两个新增页面的图片/文件/音视频、拒绝后重试、退出登录或换账号的迟到下载隔离，以及普通成员不请求管理举报或媒体。日志为 `device-isolated-first.txt`。
- 本地真实 MainActivity/API/MySQL `1/1`、四个检查点通过：群主真实提交/回读举报、群主页面的原图和音视频及文件面板、非群成员管理员的有限下载权限、后台群聊举报页的实际媒体操作。日志为 `device-local-first.txt`；视频核对了实际红色画面像素，普通文件还核对当前账号缓存与真实接口字节一致。
- 已举报消息的四份附件在群主和管理员授权下均为 200，匿名访问为 401；管理员访问同群未举报文件为 403。管理员使用容器签发的短期本地授权，临时授权文件读取后删除，结束后恢复既有读者会话；不算管理员交互登录成功验收。
- 当前匹配本地包的共享媒体、全屏、系统文件操作回归 `25/25`、0 失败/跳过，日志为 `device-shared-media.txt`。其中共享组件包含真实系统保存用例；本轮两个群举报页面只验证打开/另存为面板和缓存字节，没有从这两个入口点击系统保存，不混淆两个范围。
- 本地保留群 15 `native_group_report_20261015_43ecac38`、会话 18、消息 33/34、待处理举报 3 和附件 30–34。账号 34 仍为群主、账号 1 为成员，管理员 7 不属于该群；没有处理举报或删除消息。五份附件的大小及 SHA-256 与创建时一致，只读快照为 `local/database-final.json`。
- 70 个 PC 路由和 24 个后台入口映射审计通过，不代表所有业务完成验收。本轮没有重跑历史 API 全量用例，没有推送、生产部署、清理测试数据或轮换密钥/卷，也没有调整模拟器蓝牙或剪贴板共享。

当前模拟器安装本轮 `local/app.apk` 和匹配 `local/test.apk`，安装哈希已核对；API/站点为 `http://127.0.0.1:3001` / `http://127.0.0.1:3000`，ADB 3001 转发及原本地读者加密会话保留。业务包 SHA-256 为 `EA2F01D9A686AFD1B1EC4065919E9F6C43B01B172BCE3AE3EC06FD30D082954F`，测试包为 `CAFEDF84158770E27DD639E482278409A0287E81FFE0062F746A6EE55509EC2C`。本轮没有覆盖 `output/android` 原正式/本地预览副本；当前 Gradle 输出属于本地来源，隔离包保存在 `isolated`，复验不要混配。截图为 `local/native-local-group-report-*.png`，汇总为本专项 `verification.json`。

手工复验：

1. 使用当前模拟器和保留的本地账号，从“消息”进入群聊管理，打开名称含 `43ecac38` 的群。群详情应有“待处理举报 · 1”，可看到发送者、正文、图片、音频、视频和普通文件。
2. 点击蓝绿色图片查看原图并关闭；播放音频检查进度、暂停，播放视频检查红色画面。点击末尾 `-3.txt` 文件，应出现“打开”和“另存为”面板；关闭后仍停留本举报。不要点击“处理并删除”或“驳回”，以便保留样例。
3. 后台入口需使用自己的有效本地管理员会话：进入“群聊管理”并切换“举报”，找到该群的待处理记录，点击“查看详情”。长媒体内容在弹窗内部滚动，底部处理按钮不随内容滚走；原图、音视频和文件操作与群主入口一致。测试临时授权已结束，不作为可复用登录凭据。
4. 权限拒绝结果直接核对 `local/native-local-group-report-report.json` 的四项检查及 `local/database-final.json`；不为复验修改既有账号角色或把管理员加入群中，也不把旧已退群夹具改回 active。

仍待独立验收：后台举报中心的真实管理员会话、实际管理员交互登录与更广泛管理写操作、较大/其他编码媒体、真实 Google/Passkey、FCM、双设备通话、外部 AI/OSS、文件剪贴板和完整启动稳定性。完整 Android 功能覆盖目标继续进行中。

## 举报队列真实处理与失败恢复（2026-10-15）

本轮只完善 `NativeAdminReportsScreen.kt` 的处理队列，不修改治理规则、既有 API、站点配置或生产数据。证据目录为 `tmp-android-report-actions-results-20261015`；本节更新上一节中后台举报中心的验收边界，不改写旧记录。

实现内容：

- 页面按账号、令牌和后台权限隔离；退出或切换账号销毁旧表单和协程，普通用户不会请求后台队列/治理数据。
- 单条与批量处理必须填写反馈，与 PC 保持一致；失败在当前弹窗顶部可见，保留输入与处理方式。批量部分成功只移除成功选择，保留失败项和逐条错误，再次提交仅发送失败编号。
- 统一复选框只允许勾选当前页、待处理、同来源记录；刷新后移除失效选择。处理成功重新读取队列和汇总，详情正文/反馈完整显示，不在第五行截断。

真实本地验收已通过 `1/1`、15 个检查点，日志 `device-local-final.txt`：

- 使用真实 MainActivity、API 和 MySQL，匿名队列读取为 401，普通读者 34 为 403；管理员为已有超级管理员 7 的十分钟短期授权，未修改角色，不算管理员交互登录验收。
- 9 次单条操作覆盖文章屏蔽/删除/驳回、评论保留/屏蔽/删除、群消息保留/驳回/删除；3 次同来源批量操作各处理 2 条并保留内容。15 条反馈及状态经接口与独立只读数据库核对。
- 最终样例标识为 `native_report_actions_20261015_719b7219`：独立普通作者 51、文章 50–54、评论 18–22、群 17/会话 20、消息 40–44。消息 42 被真实删除；其余四条消息及处理审计保留。待处理从 18 变为 3，全部从 32 变为 31；实际页面指标同步显示，举报人收到 15 条结果通知。
- 现有服务端删除群消息会级联删除该条举报，因此群消息删除不承诺留在已处理列表；5 条群处理活动日志仍保留，只有 1 条标记实际删除。文章和评论采用原有软状态，处理记录、管理员和时间均保留。
- 后台举报中心实际打开待处理举报 3 的原图、音频、视频和文件面板；视频核对解码红色像素，普通文件核对当前账号缓存与真实接口字节。没有从本页面点击系统保存，不把面板出现宣称为已另存为成功。群 15/消息 33/举报 3 仍为 pending，前轮媒体样例不变。
- 第一组样例 `native_report_actions_20261015_11006de1`、作者 50、文章 45–49、评论 13–17、群 16/会话 19 同样保留；15 条操作和数据库核对已通过，但首轮页面汇总测试选择器匹配多个“待处理”节点而停止。修正专属指标标签后使用新样例完整重跑，未重置旧记录，首轮证据在 `local/first-run`。

最终回归及安装状态：

- 本地与隔离来源均编译/打包成功，JVM 各为 49 套 `268/268`、0 失败/错误/跳过，XML 分别在 `local/jvm` 和 `isolated/final/jvm`；不累加重复构建结果。
- 最终设备隔离专项 `21/21`、0 失败/跳过，日志 `device-isolated-final.txt`，覆盖新增 7 项举报操作恢复/权限/账号隔离及既有 14 项举报媒体回归。模拟器内部服务监听 39871，没有对该端口配置 ADB 反向转发，不把隔离数据当成真实业务写入。
- 70 个 PC 路由、24 个后台入口映射审计通过；不代表对应全部业务验收通过。本轮未重跑历史 API 全量测试。
- 模拟器已恢复本轮匹配本地包 `local/app.apk` / `local/test.apk`，API/站点为 `http://127.0.0.1:3001` / `http://127.0.0.1:3000`。业务包 SHA-256 为 `3D5C32E5836DF5F39D08C20BF57FB8C180786A2256C08D961F6CDF18828C5385`，测试包为 `676C2D4FB34F9C78A3D1FC96ED3E895E3D7B4A55FFAA524E33B40241EDD2A652`。当前 Gradle 输出是隔离来源，应使用专项目录匹配包复验；Gradle daemon 已停止。

手工复验：

1. 当前模拟器使用本地测试包，保持本地 Docker 和 ADB 3001 转发。用自己的有效本地管理员会话进入“管理后台 → 举报中心”；测试短期授权不是可复用登录凭据。
2. 切换“已处理/已驳回”和对应来源，在记录中查找标识 `719b7219`；打开详情检查处理反馈、处理时间与状态。文章/评论删除后仍有举报记录，群消息 42 的删除结果改在对应群活动审计中核对，不应要求已删除举报仍存在。
3. 本地读者从“我的举报”可复查对应处理结果及通知；数据库逐条核对在 `local/database-final.json`，真实页面操作、汇总和媒体截图在 `local/native-local-report-actions-*.png`。
4. 若要再测试写操作，请创建独立本地样例，不要将现有已处理记录改回待处理。打开待处理记录点击处理，空反馈应在弹窗内提示；填写反馈后按所选方式提交，成功关闭弹窗并更新列表/汇总。

本轮没有推送、生产部署、清理记录或覆盖 `output/android` 两份原预览包。原读者加密会话、本地专用加密密钥和数据库卷保留；没有调整模拟器蓝牙或剪贴板共享。仍待独立验证普通管理员实际角色、交互登录、治理规则/模板/提醒配置写入，以及真实 Google/Passkey、FCM、双设备通话、外部 AI/OSS、文件剪贴板和完整启动稳定性。完整 Android 移植目标保持进行中。

## 系统文件输入专项复测补充（2026-10-15）

本次只修正仪器测试的系统窗口收尾时序，不修改正式应用的附件、剪贴板或拖放业务代码：

- 系统附件操作测试在外部图片查看器返回后等待测试宿主窗口恢复，避免系统任务栈把下一条 Compose 点击误投到已销毁的测试根；定向回归 `11/11` 通过，包含系统查看器渲染、系统另存为真实字节、取消保存和无查看器错误反馈。
- 编辑器系统输入定向回归 `4` 项中普通文本粘贴和跨应用拖放通过；两项图片文件剪贴板用例均因模拟器当前剪贴板没有保留 `image/png` 而跳过，未计为通过。测试会记录窗口焦点与实际 MIME，不再把模拟器前置条件失败误报为应用代码失败。
- Android 15 完整仪器回归按 XML 的唯一用例统计为 `366` 项：`128` 通过、`238` 跳过、`0` 失败、`0` 错误。Gradle 控制台出现 `604` 条执行记录是测试平台重复输出跳过事件，不是 `604` 个独立用例；跳过项主要依赖本地 API、管理员会话、外部服务或文件剪贴板前置条件。
- JVM `266/266` 仍通过。完整 XML 位于 `apps/android/prototype/build/outputs/androidTest-results/connected/debug/TEST-HlovetAndroid15(AVD) - 15-_prototype-.xml`；本轮定向证据和剪贴板诊断在 `tmp-android-editor-system-input-results-20261015`。

本次没有推送、生产部署、清理数据、删除测试记录、修改 AVD 持久配置或改变剪贴板共享设置。文件剪贴板图片 Ctrl+V 与系统菜单粘贴仍需实体 Android 设备、能够保持跨应用图片 MIME 的独立模拟器，或更细粒度的主机剪贴板控制后才能完成验收。

## Android 启动稳定性复验（2026-10-15）

本轮针对历史启动 ANR 和系统等待超时单独复验当前源码构建，不把测试工具等待失败或系统窗口异常混入应用结论：

- 使用当前源码构建的 Debug APK 安装到 Android 15 `emulator-5554`，通过真实组件 `xyz.hlovet.portal.prototype/.MainActivity` 连续执行 5 次强制停止、冷启动和首页层级读取；5/5 次 `am start -W` 成功，`LaunchState=COLD`，`WaitTime` 分别为 2211、2232、2249、2149、2192 ms。
- 每轮等待首页加载后导出 UI 层级，均包含 HLOVET 首页入口和底部导航；5 轮 Logcat 均未发现该应用的 `ANR in`、`FATAL EXCEPTION`、`Input dispatching timed out` 或 AndroidRuntime 应用异常。
- 本轮只覆盖当前 APK、当前模拟器和公开首页启动，不代表双设备通话、后台写操作、外部供应商或系统级服务已经验收；历史 ANR 与系统级异常证据继续保留，不能删除或改写为从未发生。

本轮仅安装 Debug APK 并保留模拟器应用数据，没有清除账号、离线内容、测试数据或数据库卷；没有推送、生产部署或清理工作区。启动稳定性在当前环境下已完成一次可重复的 5 轮复验，后续若更换正式签名包、服务器来源或系统镜像，仍需重新执行同一组检查。

## 系统文件粘贴 URI 降级兼容（2026-10-15）

- 编辑器系统粘贴入口现在兼容部分桌面/模拟器同步服务把 `content://` 文件地址降级为纯文本的情况。只有完整、无空白、长度不超过 2048 的 `content://` 地址会进入既有文件读取/上传流程；普通文字、网页地址、本地路径和带描述的多行文本仍交给 WebView，未扩大读取权限。
- 新增 JVM 回归覆盖合法 URI、普通文字、其它 scheme、混合描述、多行和超长输入；当前 `:prototype:testDebugUnitTest` 为 `271/271`，`compileDebugKotlin` 和 `assembleDebug` 成功。
- `NativeEditorSystemFileInputTest` 定向设备回归在 Android 15 为 4 项：普通文字粘贴与跨应用拖放通过，2 项图片剪贴板因模拟器共享机制未保留 `image/png` 按前置条件跳过，0 失败；Android 11 因该类的 API 门槛未运行。未将跳过项计为图片粘贴通过。
- 新 APK 已安装到 `emulator-5554` 和 `emulator-5556`，两台设备冷启动 `Status: ok`，未发现应用崩溃；现有账号、测试数据和剪贴板设置均保留。

本轮没有推送、生产部署或清理。真实图片文件 Ctrl+V 和系统粘贴菜单仍需要能够保留跨应用 `image/png` MIME 的设备或模拟器环境继续验收；这不影响普通文字粘贴和系统拖放已通过的结论。

## 系统文件粘贴菜单去重与图片剪贴板复验（2026-10-15）

- 修正 `NativeEditorSystemInput.kt` 的系统选择菜单：Android 15 在文件剪贴板场景可能同时提供普通粘贴和“粘贴为纯文本”，两项展示为同名“粘贴”；现在创建菜单和刷新菜单时均只保留一个粘贴入口，缺失时才补充标准入口。
- 在模拟器 `emulator-5554` 上临时关闭宿主剪贴板共享后，真实系统输入专项 `4/4` 通过、0 失败/跳过：普通文字 Ctrl+V、图片文件 Ctrl+V、系统长按菜单图片粘贴、跨应用文件拖放均通过。图片检查确认实际 MIME、字节长度、PNG 尺寸和编辑器未插入 `content://` 文本；菜单检查确认同名粘贴项只出现一次。
- 测试结束后在模拟器扩展设置中将 `Enable clipboard sharing` 恢复为 `On`，关闭扩展控制窗口；没有修改 AVD 数据、应用数据、账号或数据库。Android 11 未重复运行该 API 33 专项，不能据此宣称 Android 11 的图片剪贴板通过。
- `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug` 和 `:prototype:assembleDebugAndroidTest` 均成功；API/路由/代码格式化静态审计继续通过。当前 Debug APK 和测试 APK 仅安装到模拟器，没有覆盖 `output/android` 预览包，也没有推送、生产部署或清理。

本轮之后，文件剪贴板图片 Ctrl+V 与系统粘贴菜单在当前 Android 15 模拟器环境已通过；实体设备、Android 11、较大媒体、外部服务和其它既有完整移植边界仍需独立验收。

## Android 当前源码与系统输入回归（2026-10-16）

- 当前源码重新执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebugAndroidTest`，全部成功；同时重新执行 `check-api-parity.mjs`、`check-route-parity.mjs` 和离线格式化契约检查，结果分别为用户 API `27/27`、PC 路由 `70/70`、后台入口 `24/24`、格式化 `10` 种语言加 `4` 个失败边界。
- 最新 APK 已安装到 Android 15 `emulator-5554` 和 Android 11 `emulator-5556`，两台设备均冷启动到 `MainActivity`；本轮启动日志未发现应用 `FATAL EXCEPTION` 或 ANR。APK SHA-256 为 `51FC5E865558BDD48474E0AD5559146B198E8CFC3C6B897D2752F0035E9EFC1F`。
- 系统文件输入定向回归使用正确的 `NativeEditorSystemFileInputTest` 类名在 Android 15 执行：普通文字 Ctrl+V 和跨应用文件拖放通过，图片剪贴板 Ctrl+V 与系统长按菜单用例因恢复默认剪贴板共享后未保留 `image/png` MIME 而按前置条件跳过，0 失败；Android 11 因 API 33 门槛未运行该类。此前临时关闭剪贴板共享取得的 `4/4` 证据仍保留，但不替代当前默认设备设置下的复测结果。
- Docker Desktop 进程仍在运行，但 Docker Server 查询连续超时，宿主 `3000/3001` 没有监听端口；本轮未重启 Docker、未修改容器、数据库卷或配置，因此本地真实 API/数据库业务测试暂不能执行，也未将其标记为通过。

本轮没有推送、生产部署、清理工作区或删除任何账号/业务测试数据；两台模拟器的应用数据和剪贴板共享设置均保留原状。

## Android 本地组件回归补充（2026-10-16）

- 在 Android 15 `emulator-5554` 和 Android 11 `emulator-5556` 上执行正文布局、离线来源存储、编辑器恢复、会话持久化、可信设备持久化、富文本交互、媒体控件、系统缓存和图片压缩等不依赖 Docker/账号的组件回归。XML 按唯一用例统计为每台 `133` 项：`106` 通过、`27` 跳过、`0` 失败、`0` 错误；跳过项是本地 API、后台权限或外部服务前置条件不足，未计入通过。
- 该结果来自 `apps/android/prototype/build/outputs/androidTest-results/connected/debug/TEST-HlovetAndroid11(AVD) - 11-_prototype-.xml` 和 `TEST-HlovetAndroid15(AVD) - 15-_prototype-.xml`，不使用 Gradle 控制台中重复显示的执行计数。

本轮仍未推送、生产部署或清理工作区；没有删除账号、文章、离线内容、模拟器数据或数据库卷。

## Android 15 剪贴板共享关闭复测（2026-10-16）

- 按用户授权停止 `HlovetAndroid15`（`emulator-5554`），在不删除 AVD 数据的前提下使用 `-avd HlovetAndroid15 -no-snapshot-load -no-boot-anim -feature -Clipboard` 临时启动；持久化 AVD 配置未修改。
- `NativeEditorSystemFileInputTest#imageClipboardUsesSystemPasteAndActualFileBytes` 与 `NativeEditorSystemFileInputTest#imageClipboardUsesActualContextualPasteMenu` 均正常执行到前置条件检查，但因系统只报告 `text/plain`、没有 `image/png` 而跳过，0 失败。该开关同时关闭来宾剪贴板服务，不能据此判断应用的图片文件处理逻辑失败或通过。
- 测试 APK 已卸载；实例已恢复原始参数 `-avd HlovetAndroid15 -no-snapshot-load`，正式 Debug APK 已重新安装，`MainActivity` 成功前台运行。应用数据、账号、离线内容、数据库卷及其它模拟器均保留。

本次复测没有新增业务代码，也没有推送、生产部署或清理工作区。图片文件 Ctrl+V 仍需要能保留 `image/png` 的实体设备或更细粒度的模拟器剪贴板控制才能完成真实验收。

## PC/Android 交叉构建回归补充（2026-10-16）

- API `pnpm.cmd --filter @hlovet/api build` 和 Web `pnpm.cmd --filter @hlovet/web build` 均成功；Web 生产构建实际生成 65 个页面入口，覆盖用户页面、认证入口、消息、文章、AI、离线和后台页面。
- API lint 通过且无错误；Web lint 通过且无错误，现有 38 条 warning 仅涉及图片优化、Next 内部跳转建议和 Hook 依赖提示，不影响构建产物。本轮没有为了消除非阻断 warning 扩大改动范围。
- 本地 Docker Server 仍未恢复，API E2E、真实数据库写操作和依赖本地容器的 Android 用例继续保持未验收状态；生产公开 `/api/health/ready` 仍返回 200。

## 本地 Docker 阻塞原因补充（2026-10-16）

- 读取 Docker Desktop 4.82.0 日志确认：即使设置 `EnableInference=false`，后端启动仍会初始化 Inference manager，并尝试处理 `C:\Users\mk\AppData\Local\Docker\run\dockerInference`；该路径是无目标的 Windows ReparsePoint，后端因 `The filename, directory name, or volume label syntax is incorrect` 退出，随后 Docker 引擎主动停止。
- 已尝试优雅停止并重新启动 Docker Desktop；错误可稳定复现。系统策略不允许当前会话释放占用该运行时链接的 WSL 服务或删除该 socket，因此没有执行恢复出厂、重置 WSL、重建卷或删除任何运行时/业务数据。
- 该阻塞只影响本地 Docker API/数据库真实联调，不影响生产公开 API、PC/Web 构建、Android 编译和不依赖服务的设备回归；待 Docker Desktop 修复/清理该运行时 socket 后，应从 `/health/ready`、Compose 状态和本地 Android 真实账号用例重新开始验收。

## Android 当前源码复核补充（2026-10-16）

- 本轮再次执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebugAndroidTest`，Gradle `BUILD SUCCESSFUL`；API 模块、页面路由、后台入口和离线格式化契约审计仍分别为 `27/27`、`70/70`、`24/24` 和 `10` 种语言加 `4` 个失败边界。
- 当前 Debug APK 在 Android 15 `emulator-5554` 与 Android 11 `emulator-5556` 均完成一次强制停止后的冷启动，`MainActivity` 前台启动成功，首页层级包含 `HLOVET`、`Home`、`Discover`；两台设备本轮均未发现应用进程的 `FATAL EXCEPTION`、ANR 或输入超时。`AndroidRuntime` 日志中的 ADB/UIAutomator 启动记录不属于应用异常。
- 公开生产接口 `/api/health/ready`、`/api/site-settings/public`、`/api/articles?limit=1` 和 Android App Links 的 `/.well-known/assetlinks.json` 均返回 HTTP 200；Android 发现页在匿名状态读取到真实专题、合集和文章入口，搜索栏、筛选项、订阅门槛和“加载更多”节点均正常呈现。本轮没有执行需要登录或写入数据的操作。
- 在同一匿名会话中从发现页打开真实文章“需求文档”，详情页显示文章作者、摘要、分类、标签和正文入口，未发现路由崩溃；评论发布、点赞、收藏、举报等写操作仍按登录会话边界保留未验收状态。
- 本轮构建产物 Debug APK SHA-256 为 `CF47BBB1E2335E67349FA26A766A81A66B6C469E208832A288BCCC518C1BABEB`；未覆盖 `output/android` 预览副本。

本轮仍未推送、生产部署或清理工作区；没有删除账号、文章、离线内容、模拟器数据或数据库卷。Docker、本地真实数据库写操作、有效账号敏感流程、FCM、双设备通话和外部供应商验收边界保持上一节结论不变。

## 正式地址包恢复与双设备冷启动复核（2026-10-16）

- 当前源码正式地址 Debug APK 已重新执行 `:prototype:assembleDebug`，Gradle `BUILD SUCCESSFUL`；APK SHA-256 为 `2C0A79D0129D4A76290227DC2D5D2775064F173D20C421E80B014953F1898FD4`。
- 该 APK 已使用 `adb install -r -d` 重新安装到 Android 15 `emulator-5554` 和 Android 11 `emulator-5556`，没有卸载应用、清除数据或覆盖模拟器账号/离线内容。
- 两台设备执行 `am start -W -n xyz.hlovet.portal.prototype/.MainActivity` 均返回 `Status: ok`、`LaunchState: COLD`；Android 15 等待约 `2930 ms`，Android 11 等待约 `2762 ms`。Android 11 直接读取到 HLOVET、Home、Discover、Profile 首页节点。
- Android 15 首次层级检查被另一个前台 Telegram 窗口遮挡，停止该前台应用后重新启动 HLOVET，首页显示真实推荐内容；两台设备的应用日志均未发现 `FATAL EXCEPTION`、`ANR in` 或 `Input dispatching timed out`。Telegram 只作为模拟器前台干扰处理，没有修改其数据。
- 本次继续保留剪贴板共享原设置。此前经用户授权进行的临时关闭共享专项已恢复原始启动参数并重新安装正式包；图片文件剪贴板仍按前文结论保留设备条件边界，不能用普通启动成功替代该专项验收。

本轮没有推送、生产部署、清理工作区或删除业务/模拟器数据；Docker、本地真实 API/数据库写操作、有效账号敏感流程、FCM、双设备通话和外部服务验收边界不变。

## 正式包匿名只读链路复核（2026-10-16）

- 在 Android 11 `emulator-5556` 的正式地址包中，从发现页读取真实推荐/专题/合集数据，搜索 `test260909`，打开搜索结果文章详情，均完成原生路由跳转；详情层级显示作者、用户名、阅读时长、标题、分类和正文入口。
- 文章详情截图 `tmp-current-validation/android-article-formal-20261016.png` 已保留。截图显示站点背景、玻璃卡片、正文排版和代码块均正常渲染，长代码内容在正文区域内继续滚动，没有以系统外部页面代替。
- 该链路只覆盖匿名公开读取，未把评论、点赞、收藏、举报、离线保存或管理写操作计为通过；这些仍需有效账号和相应权限继续验收。

## Android 15 正式包匿名只读复核（2026-10-16）

- Android 15 `emulator-5554` 同样完成发现页、搜索 `test260909` 和文章详情链路。文章详情层级包含作者、用户名、标题、分类、正文和评论入口；真实长正文继续在原生内容区域滚动。
- 截图 `tmp-current-validation/android15-article-formal-20261016.png` 已保留，检查到站点背景、玻璃卡片、正文换行和 SQL 代码内容均在屏幕内容区域内，没有发现横向溢出。
- 本次操作仍是匿名公开读取，不把评论、点赞、收藏、举报、离线保存或管理写操作计为通过；与 Android 11 结果一致，登录态和权限边界仍需有效账号继续验收。

## Android Mock 全量回归与正式包恢复（2026-10-16）

- 在 Android 15 `emulator-5554` 上使用隔离 Mock API `127.0.0.1:39871` 完成当前五组关键回归：`NativeAdminAiTest`、`NativeAdminFormTest`、`NativeCollectionsDeviceTest`、`NativeEditorRecoveryTest` 和 `NativeOfflinePersistenceTest`。第二轮完整运行按 XML 唯一用例统计为 `72/72` 通过、`0` 失败、`0` 跳过；结果文件为 `apps/android/prototype/build/outputs/androidTest-results/connected/debug/TEST-HlovetAndroid15(AVD) - 15-_prototype-.xml`。此前首轮的两个时序/同步抖动失败在单独重跑和第二轮完整重跑中均未复现，因此不作为可重复业务缺陷。
- 回归覆盖 AI 管理页面、管理文章表单重试、合集/专题加载与旧分页响应丢弃、编辑器恢复、离线内容持久化等已实现的隔离行为。该结果只证明 Mock 契约和设备交互通过，不替代真实 API、MySQL、外部 AI、OSS/R2、Google/Passkey、FCM 或双设备通话验收。
- 回归结束后重新执行不带 `previewApiBaseUrl` 和 `previewPortalBaseUrl` 的 `:prototype:assembleDebug`，Gradle `BUILD SUCCESSFUL`。正式地址 Debug APK SHA-256 为 `2C0A79D0129D4A76290227DC2D5D2775064F173D20C421E80B014953F1898FD4`，与本轮安装包一致。
- 正式包使用 `adb install -r -d` 恢复到 Android 15 `emulator-5554` 和 Android 11 `emulator-5556`，没有卸载应用、清除账号、离线内容、测试数据或数据库卷。两台设备均冷启动 `xyz.hlovet.portal.prototype/.MainActivity` 成功，首页层级包含 HLOVET/首页内容，最近日志没有发现应用 `FATAL EXCEPTION`、`ANR in` 或输入超时；当前截图保留在 `tmp-current-validation/emulator-5554-formal.png` 和 `tmp-current-validation/emulator-5556-formal.png`。
- 本轮未推送、生产部署或清理工作区；Docker Server 仍不可用，因此本地真实 API/数据库写操作继续保持未验收状态。正式包当前已恢复，之后继续做真实账号/权限流程时不应把 Mock 地址包重新安装到模拟器。

## 双设备 Instrumentation 全量回归与正式包复核（2026-10-16）

- 执行 `:prototype:connectedDebugAndroidTest --no-daemon`，并行覆盖 Android 15 `emulator-5554` 与 Android 11 `emulator-5556`。最终 XML 唯一用例统计：Android 15 为 `366` 项，其中 `128` 项通过、`238` 项因本地 Docker/真实 API、管理员会话、外部服务、系统权限或文件剪贴板前置条件不足而跳过，`0` 失败、`0` 错误；Android 11 为 `361` 项，其中 `126` 项通过、`235` 项跳过，`0` 失败、`0` 错误。结果文件分别为 `apps/android/prototype/build/outputs/androidTest-results/connected/debug/TEST-HlovetAndroid15(AVD) - 15-_prototype-.xml` 和 `apps/android/prototype/build/outputs/androidTest-results/connected/debug/TEST-HlovetAndroid11(AVD) - 11-_prototype-.xml`。控制台中的重复进度数字不作为统计依据。
- 运行结束后重新执行 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug --no-daemon --console=plain`，Gradle `BUILD SUCCESSFUL`；JVM XML 合计 `271/271` 通过。`node apps/android/tools/check-route-parity.mjs` 报告 `70` 个 PC 路由和 `24` 个后台入口均有原生映射；`node apps/android/tools/test-code-formatter.mjs` 报告 `10` 种语言和 `4` 个失败边界通过；`git diff --check` 无错误。
- 正式地址 APK SHA-256 仍为 `2C0A79D0129D4A76290227DC2D5D2775064F173D20C421E80B014953F1898FD4`，已用 `adb install -r -d` 恢复安装到两台模拟器。两台设备包版本均为 `0.1.0`，进程正常运行，冷启动后的首页截图保留在 `tmp-current-validation/emulator-5554-formal-post.png` 和 `tmp-current-validation/emulator-5556-formal-post.png`；窗口层级和最近 500 条日志没有发现应用崩溃、ANR 或输入超时。
- 本轮仍没有清理工作区、卸载应用、删除账号/离线内容/测试数据或数据库卷，也没有推送或生产部署。上述跳过项不是失败，但在 Docker Server、本地真实 API/数据库、有效管理员会话、Google/Passkey、FCM、双设备 WebRTC、外部 AI/OCR/语音/图片/OSS/R2 服务未提供时，不能把代码和 Mock 回归表述为这些真实服务已经验收。

## 完成审计与本地容器阻塞复核（2026-10-16）

- 重新执行 API 差异审计：`node apps/android/tools/check-api-parity.mjs` 检查 PC 当前 `27/27` 模块，得到 `388` 个精确/跨模块匹配、`21` 个已声明别名、`11` 个动态或解析器候选、`0` 个确认缺失；页面路由审计继续为 `70/70`，后台入口为 `24/24`。这证明结构映射没有新增缺口，但不替代真实账号写操作验收。
- 本机已尝试启动现有 Docker Desktop、正常关闭后重启以及切换 Linux 引擎；`docker-desktop` WSL 发行版仍为 `Stopped`，`com.docker.service` 仍为 `Stopped`，Docker API 没有返回 Server 信息。未执行 `docker compose down`、`down -v`、卷删除、数据库重置或数据清理。日志证据位于 `%LOCALAPPDATA%\Docker\log\host\docker-desktop.exe.log` 和 `com.docker.backend.exe.log`，表现为 Docker 后端 IPC 超时。
- 因本地容器无法启动，依赖 MySQL/Redis 的真实注册、登录态、文章写入、社交写入、管理员操作和本地 API 设备测试仍不能从当前宿主完成；现有 Mock、生产公开只读、JVM、路由/API 静态审计结果保持有效，但不应把这些结果升级为真实服务闭环。恢复 Docker Desktop 后，应优先重跑 `NativeLocal*`、管理员设备测试和真实账号会话流程，再更新本矩阵中的 `部分完成` 项。

## 双设备公开导航烟测（2026-10-16）

- 正式地址 APK 在 Android 15 `emulator-5554` 和 Android 11 `emulator-5556` 上分别冷启动后，依次点击首页、发现、写作、消息、个人中心五个底部入口；每个入口均在原生窗口层级中出现对应标题/文案，当前包名保持 `xyz.hlovet.portal.prototype`，没有网页回退、输入超时、`FATAL EXCEPTION` 或 `ANR`。
- 本轮只读取公开内容和登录门槛，没有提交文章、评论、社交关系、通知或账号变更；该烟测补充真实设备导航证据，不替代需要登录会话、权限或外部服务的成功/失败路径。

## Android 15 剪贴板共享关闭授权复测（2026-10-16）

- 按用户授权停止 Android 15 `emulator-5554`，在不删除 AVD 数据的前提下临时使用 `-feature -Clipboard` 启动；Android 11 `emulator-5556` 保持运行，没有修改其设置。
- 定向运行 `NativeEditorSystemFileInputTest` 共 4 项，结果为 `4 tests OK`、0 失败：普通文字粘贴和跨应用文件拖放通过；两项图片剪贴板用例因系统剪贴板仍只报告 `text/plain`、没有 `image/png`，被 `Assume` 安全跳过。该结果说明测试前置条件不足，不把图片剪贴板标记为通过，也没有发现应用断言失败。
- 测试结束后卸载临时 androidTest 包，恢复 Android 15 原始启动参数 `-avd HlovetAndroid15 -no-snapshot-load`，重新安装正式地址 Debug APK 并冷启动 `MainActivity` 成功。正式包 SHA-256 为 `2C0A79D0129D4A76290227DC2D5D2775064F173D20C421E80B014953F1898FD4`。
- 本轮没有删除账号、文章、离线内容、测试数据或数据库卷，没有推送或生产部署；图片文件剪贴板仍需要能保留 `image/png` MIME 的实体设备或更细粒度的模拟器剪贴板控制继续验收。

## 本地 Docker 可逆修复尝试与当前边界（2026-10-16）

- Docker Desktop 的 `EnableInference`/`EnableDockerAI` 已为关闭状态，但后端仍在初始化 `C:\Users\mk\AppData\Local\Docker\run\dockerInference`；日志明确显示该路径是无法访问的损坏 reparse point，导致 Inference manager 初始化失败并停止 Docker Server。
- 已尝试优雅关闭 Docker、停止卡住的 Docker Desktop/Backend 进程和 `wsl --shutdown`；对该可选 socket 的可逆改名以及 `fsutil reparsepoint delete` 均被 Windows 拒绝，因此没有继续强制删除、恢复出厂、重置 WSL 或触碰任何 Docker volume/数据库数据。Docker Desktop 已尝试恢复启动，但仍因同一错误退出。
- 当前 Android 源码重新执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin` 和 `:prototype:assembleDebug`，Gradle `BUILD SUCCESSFUL`；API parity、PC 路由/后台入口和代码格式化审计仍通过。Docker 恢复前，依赖 MySQL/Redis 的真实注册、登录态写入、文章/社交写入、管理员写操作和本地真实 API 设备用例继续保持未验收。

## Android 后台入口断言收口（2026-10-16）

- 新增 JVM 审计断言，要求管理员首页声明的全部入口都与 `implementedNativeAdminPaths()` 完全一致，避免新增后台入口被误标为待移植后仍让测试通过。
- 当前 Android JVM 回归为 `272/272`，0 失败、0 错误、0 跳过；`compileDebugKotlin`、`assembleDebug` 和 `git diff --check` 均通过。该断言补强覆盖审计，不替代 Docker、有效账号、管理员权限和外部服务的真实联调。

## Android 登录入口与外部域名只读复核（2026-10-16）

- 生产 `GET /api/auth/providers` 返回 Google provider 已启用；生产 `POST /api/auth/passkeys/login/options` 返回 `options`、`challengeToken` 和 `expiresAt`，其中 `options` 直接包含 `rpId`、`challenge`、`timeout`、`userVerification`，与 Android Credential Manager 的 `GetPublicKeyCredentialOption` 输入结构一致，未发现客户端多包一层 `publicKey` 的解析问题。
- 正式地址 Debug APK 在 Android 15 `emulator-5554` 与 Android 11 `emulator-5556` 的登录入口均实际显示账号密码登录、彩色 Passkey 图标、彩色 Google 图标和注册入口；本次只读取界面，没有提交账号、OAuth 或 Passkey 凭据。
- 主域名 `https://5200918.xyz/.well-known/assetlinks.json` 返回 HTTP 200，且 443 端口可达；`www.5200918.xyz` 当前 DNS 无解析，因此备用域名的 HTTPS 与 App Links 尚未通过。该项需要补充 DNS/证书/反向代理配置后再验收，未修改线上配置。

## 当前 Android 覆盖审计快照（2026-10-16）

- 当前工作树重新通过 API 覆盖审计：PC 当前 `27/27` 个 API 模块均有 Android 映射，得到 `388` 个精确/跨模块匹配、`21` 个明确别名、`11` 个动态解析候选和 `0` 个确认缺失；页面路由为 `70/70`，后台入口为 `24/24`。
- 当前重新通过离线代码格式化契约：`10` 种语言和 `4` 个失败边界；Android `testDebugUnitTest`、`compileDebugKotlin`、`assembleDebug` 均成功；API 和 Web 生产构建成功，API/Web lint 为 `0` 个错误，Web 保留 `38` 个非阻断 warning。
- 最近一次双设备全量 Instrumentation 的 XML 唯一用例统计保持为：Android 11 `361` 项，`126` 通过、`235` 跳过；Android 15 `366` 项，`128` 通过、`238` 跳过；两台均为 `0` 失败、`0` 错误。跳过项主要依赖本地 Docker、有效账号/管理员会话、外部供应商、系统权限或图片剪贴板 MIME，不能计作真实功能通过。
- 当前仍未闭环的真实验收边界：Docker/MySQL/Redis 本地服务、有效账号敏感写操作、Google/Passkey 成功回调、FCM 后台到达、双设备 WebRTC、AI/OCR/语音/图片供应商、OSS/R2 远端恢复、`www` 域名 App Links，以及可保留 `image/png` 的系统剪贴板粘贴。
- 本次只更新验收文档，没有推送、部署、删除账号/业务数据、清理测试报告或修改模拟器持久配置；总目标保持进行中。

## 本轮隔离全量复核与定向复跑（2026-10-16）

- 使用 `http://127.0.0.1:39871` 同时在 Android 15 `emulator-5554` 和 Android 11 `emulator-5556` 运行全量 Instrumentation。Android 11 XML 记录 `79` 项、`3` 个失败；Android 15 XML 记录 `365` 项、`4` 个失败、`27` 个跳过，最终视频用例因 Compose 生命周期异常使进程崩溃，另有 1 项未落盘。失败集中在外部集成页面等待/Compose 生命周期、系统缓存异步等待、合集英文排序和视频返回，不能按该次并行结果宣称业务功能失败。
- 为排除双设备并行和测试顺序干扰，使用同一套预览 APK 逐方法复跑：`NativeCollectionsDeviceTest` 为 `10/10`，系统缓存失败的 3 个方法分别为 `1/1`，`NativeVideoFullscreenTest#pausedVideoStaysPausedAndSystemBackReturnsInline` 为 `1/1`，均通过。Android 11 外部集成类仍有 4 个可复现测试夹具问题，其中包括密码字段语义读取到掩码而非明文；这些结果不作为真实外部集成或生产写入验收。
- 复核结束后卸载两台设备的临时 `androidTest` 包，重新构建并安装正式地址 Debug APK；SHA-256 为 `2C0A79D0129D4A76290227DC2D5D2775064F173D20C421E80B014953F1898FD4`。两台均冷启动到 `MainActivity`，窗口层级包含 `Home`、`Discover`、`Write`、`Messages`、`Profile`，最近 500 条日志没有发现 `FATAL EXCEPTION`、ANR 或输入超时。
- 本轮没有修改业务源码、删除主应用数据、删除账号/文章/离线内容、触碰 Docker 卷或推送部署；真实 Docker/API、有效账号/管理员写操作和外部服务边界仍按上节保持未验收。

## 正式地址包最终收口复核（2026-10-16）

- 针对上一轮全量 Instrumentation 中唯一未能在完整并行结果中稳定落盘的 `NativeAdminIntegrationsDeviceTest#pendingDeliveryPollsAndUpdatesOpenDetails`，在 Android 15 `emulator-5554` 上使用同一正式地址构建单独复跑，结果为 `1/1 OK`。失败点并非投递轮询断言，而是并行运行时测试辅助方法读取 `integration-client-id` 的 Compose 时序超时；单设备复跑没有复现。
- 正式地址 Debug APK 重新完成 `:prototype:assembleDebug`，构建配置确认为 API `https://5200918.xyz/api`、站点 `https://5200918.xyz`，SHA-256 为 `2C0A79D0129D4A76290227DC2D5D2775064F173D20C421E80B014953F1898FD4`。APK 已覆盖安装到 Android 15 `emulator-5554` 和 Android 11 `emulator-5556`，临时 `androidTest` 包已卸载。
- 两台设备均执行正式包冷启动并进入 `MainActivity`；启动后的崩溃缓冲区和应用日志均未发现 `FATAL EXCEPTION`、ANR 或输入超时。正式 APK 副本同步为 `output/android/hlovet-native-preview.apk`，与构建产物 SHA-256 一致。
- 本轮没有修改业务源码、清理账号/文章/离线内容或历史测试报告，也没有重置 Docker、WSL、数据库卷或模拟器持久配置。Docker、本地真实数据库写操作、有效账号敏感流程、Google/Passkey、FCM、双设备通话、外部 AI/OSS/R2、`www` 域名 App Links 和图片剪贴板 MIME 仍按前文边界处理，不能由本轮冷启动结论替代验收。

## Android 全量验证收口与临时测试包清理（2026-10-16）

- 上一轮 Android 15 全量 Instrumentation 共启动 `366` 个用例；整包运行期间测试宿主进程中断，结果文件未完整落盘，不能把中断前 XML 中记录的失败项直接视为稳定业务缺陷。Android 11 的历史 XML 也存在同类 Compose 生命周期中断记录。
- 对整包结果中涉及合集英文排序、系统缓存异步等待、视频返回和正文布局的失败用例逐个隔离复跑，共 `6/6` 通过，其中 `NativeArticleBodyLayoutTest#markdownTaskRowsFitTheMeasuredViewport` 的单项结果为 `1/1 OK`。此前管理端投递详情用例 `NativeAdminIntegrationsDeviceTest#pendingDeliveryPollsAndUpdatesOpenDetails` 也已单独复跑为 `1/1 OK`。
- 已卸载 Android 15 `emulator-5554` 和 Android 11 `emulator-5556` 上的临时 `androidTest` 包；主应用 `xyz.hlovet.portal.prototype` 未卸载，账号、文章、离线内容和模拟器持久数据均未清除。两台设备重新冷启动正式地址 Debug APK 均进入 `MainActivity`，最近日志没有发现应用 `FATAL EXCEPTION`、ANR 或输入超时。
- 当前正式 APK 副本为 `output/android/hlovet-native-preview.apk`，SHA-256 仍为 `2C0A79D0129D4A76290227DC2D5D2775064F173D20C421E80B014953F1898FD4`。本轮没有修改业务源码、推送部署或清理既有测试证据；Docker、本地真实 API/数据库写操作、有效账号敏感流程、Google/Passkey、FCM、双设备通话、外部 AI/OCR/语音/图片、OSS/R2、`www` App Links 和图片剪贴板 MIME 仍未完成真实服务验收。

## 当前源码与公开接口复核（2026-10-16）

- 使用机器已有 JDK 17 和 Android SDK 重新执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:assembleDebug`，Gradle `BUILD SUCCESSFUL`；`git diff --check` 无错误。JDK 8 仅是宿主默认环境，不是项目源码或依赖错误。
- 当前路由审计保持 `70/70`，后台入口保持 `24/24`；API 审计保持 `27/27` 模块、`388` 个精确/跨模块匹配、`21` 个明确别名、`0` 个确认缺失。正文布局类单独运行 `3/3 OK`，包括任务列表测量用例。
- 生产公开 `GET /api/health/ready`、`/api/site-settings/public`、`/api/articles?limit=1` 和 `/.well-known/assetlinks.json` 均返回 HTTP 200。该检查只证明公开接口和主域名可达，不替代登录、写入、推送、通话或第三方服务验收。
- 构建期间安装的临时 `androidTest` 包已再次从 Android 15 模拟器移除，正式地址 APK 已恢复并冷启动到 `MainActivity`；未删除主应用数据或工作区已有测试证据。

## 当前实现状态补充（2026-10-16）

- 早期记录中“聊天/评论音视频仍交给系统打开”的结论已被后续实现覆盖。当前文章评论和聊天附件统一使用 `NativeInlineMediaAttachment`，音频和视频支持本地认证缓存、播放/暂停、进度拖动、全屏、错误重试，并保留下载、系统打开和另存为入口；该实现已经通过行内媒体与视频全屏专项回归。
- 当前尚未闭环的仍是外部条件，而不是原生页面缺失：本地 Docker/MySQL/Redis 写操作、有效账号敏感流程、Google/Passkey 成功回调、FCM 到达、双设备 WebRTC、外部 AI/OCR/语音/图片供应商、OSS/R2 远端恢复和 `www` 域名 App Links。此前的文件剪贴板场景已在本轮使用正确的模拟器共享设置完成专项验收，具体条件见下节。

## 系统图片粘贴闭环与菜单统一验收（2026-10-16）

- 按用户授权，在 Android 15 模拟器的 `Extended Controls → Settings → General → Enable clipboard sharing` 临时关闭电脑剪贴板共享，保留 Android 来宾剪贴板服务；完整运行 `NativeEditorSystemFileInputTest` 为 `4/4` 通过、0 跳过。用例检查 `image/png` MIME、PNG 实际字节与 64×32 尺寸、临时读取授权释放和正文未插入 `content://` 文本。日志为 `tmp-clipboard-ui-full-retest-20261016.txt`；初次运行中的测试宿主/UIAutomation 异常证据保留，单项和最终完整复跑均通过。Android 11 未执行该 API 33+ 专项，实体设备仍需独立验收。
- 测试结束后已在同一模拟器设置页恢复 `Enable clipboard sharing` 为开启，并确认设置状态；该开关实时生效，不需要再次重启。此前使用 `-feature -Clipboard` 得到的跳过记录仅作为历史诊断，不再代表本次结果。
- 原生端 12 个下拉菜单调用点统一采用弹窗背景令牌、14 dp 圆角和零色调叠加，覆盖文章举报筛选、备份、缓存、AI、门户、安全、站点设置、存储、公开建议、资料编辑和写作语言菜单；本次未改变选项内容或业务请求。
- 当前执行 `:prototype:testDebugUnitTest :prototype:assembleDebug :prototype:assembleDebugAndroidTest` 成功，JVM XML 统计 `272/272` 通过、0 失败/错误/跳过。共享 `NativeAiControlsTest` 在 Android 15 和 Android 11 各 `6/6` 通过、0 跳过，覆盖选择器/拉取按钮等高、英文窄屏、密钥查看/清除、价格网格和加载状态。日志为 `tmp-menu-controls-android15-20261016.txt` 与 `tmp-menu-controls-android11-20261016.txt`。
- 两台设备的真实菜单展开截图均已拉取并检查，位于 `tmp-ui-menu-validation-20261016/emulator-5554/model-menu-expanded.png` 和 `emulator-5556/model-menu-expanded.png`；菜单背景、长文字截断和候选项点击回传均正常。Android 11 使用应用私有测试输出目录额外复跑该单项 `1/1`，避免外部目录的 ADB 读取权限干扰截图取证。
- 最新正式地址 Debug APK 已同步为 `output/android/hlovet-native-preview.apk`，API 为 `https://5200918.xyz/api`，门户为 `https://5200918.xyz`；SHA-256 为 `39B01776EA61F9B77BB3599E146B7A0D8BF07A1816DF36C985BF7FF7AD4DAC26`。临时测试包仅从本轮两台设备卸载，主应用均覆盖安装，账号、离线内容和业务数据保留。
- 两台设备覆盖安装后均以 `LaunchState: COLD` 成功启动 `MainActivity`；最终首页截图和层级包含 HLOVET、首页导航与真实推荐内容，按应用进程筛查的最近日志未发现崩溃、ANR 或输入超时。证据为各设备目录下的 `launch-final.txt`、`home-final.png`、`window-final.xml` 和 `logcat-final.txt`。本轮最后检查 `git diff --check` 无错误。

本轮未推送、生产部署或清理既有工作区证据。组件和系统输入验收不替代真实账号、数据库、推送、通话和第三方服务验收，总移植目标继续保持未完成。

## Docker 恢复与真实账号双设备验收（2026-10-16）

- 已确认原故障不涉及数据库卷：Docker 停止时，将只包含运行时 socket 的 `%LOCALAPPDATA%/Docker/run` 和 `%LOCALAPPDATA%/docker-secrets-engine` 目录可逆改名保留。备份分别为 `run.before-native-parity-20261016-100128`、`docker-secrets-engine.before-native-parity-20261016-100305`；首次启动产生的中间运行时目录另保留为 `run.before-native-parity-20261016-100408`。同时清除两处旧 socket 的影响后，Docker Server 29.6.1 正常启动。没有删除文件、重置 WSL、重置 Docker 或重建数据库卷。
- 原项目 `lingxi_portal` 的 `hlovet-mysql`、`hlovet-redis`、`hlovet-api` 和 `hlovet-web` 自动恢复；MySQL/Redis healthy，`http://127.0.0.1:3001/health/ready` 的数据库/Redis 检查均为 true。原卷仍是 `lingxi_portal_mysql_data` 和 `lingxi_portal_redis_data`，本轮未更名或迁移。其它项目的自动启动容器未被停止或修改。
- 已核对容器内账号、安全、文章、集成编译文件与当前本地 `dist` 的 SHA-256 一致；原本地凭据加密密钥仍已配置，只检查布尔状态，不读取或输出明文密钥。注册开放、邮件服务、注册邮箱验证、注册/登录 Turnstile 和新设备邮件验证策略均沿用原值，本轮没有改策略。
- 使用本地 API/门户地址构建的 APK，在 Android 15 与 Android 11 分别运行 `NativeLocalAccountApiTest`、`NativeLocalPrivacyDeviceTest`，各 `4/4` 通过、0 失败/跳过。每台包含 35 个检查点：注册/密码登录/刷新/退出、资料/@username/语言持久化、错误密码反馈、验证令牌用途及一次性边界、邮箱/密码修改、六格 TOTP 自动提交、六位字母恢复码及解绑、成功提示和审计记录。日志为 `tmp-real-account-android15-20261016.txt` 与 `tmp-real-account-android11-20261016.txt`。
- 随后两台分别运行 `NativeLocalMainSessionTest`，各 `1/1` 通过、0 跳过，每台另有 6 个检查点，实际通过 MainActivity 填写登录表单、完成兴趣引导、读取个人页、验证 Keystore 密文不含账号/密码/令牌，以及 Activity 重建后的登录态。原当前来源会话缺失时才创建新会话，不覆盖已有文件；账号 63 `native_restore_04330e5b70b7`、64 `native_restore_2ea101706995` 已保留。日志为 `tmp-real-main-session-android15-20261016.txt` 与 `tmp-real-main-session-android11-20261016.txt`。
- 两台本轮创建的账号 55–64 和审计记录全部保留；JSON 检查点报告位于 `tmp-real-account-retest-20261016/android15` 与 `android11`，报告不含密码、访问令牌、TOTP Secret、恢复码或加密密钥。后续可按账号编号核对本地网页记录，不应将这些账号当作生产账号。
- 旧 `NativeLocalIntegrationsTest` 曾尝试 2 项，均在固定 34 号本地会话缺失时的前置准备失败，没有执行创建令牌或其它业务操作；失败日志 `tmp-real-integrations-android15-20261016.txt` 保留，不将其改写为业务通过，也不通过伪造会话恢复旧测试身份。本轮新登录账号不自动满足旧专项的七类文章/通知夹具条件。
- 公开发布链路复核：`https://5200918.xyz/.well-known/assetlinks.json` 返回 200，但声明的是旧 TWA 包 `xyz.hlovet.portal`，不匹配当前原生预览包；`https://www.5200918.xyz/.well-known/assetlinks.json` 请求发生 TLS 失败。正式原生包签名、Android Origin 和关联声明尚需收口，不能以调试包源码存在 Passkey 调用就宣称真实登录已通过。
- 本轮本地测试 APK 单独保留为 `output/android/local-api-testing/native-local-current.apk`，SHA-256 为 `E375B5EACBE2C2D4EBE56A90877B4CF7A48F777DECFD146A196E3E3C079A04A9`，不覆盖正式地址预览副本。后续本地双账号验收可沿用此包与来源隔离会话；正式地址预览副本仍见顶部摘要。

本轮没有推送、生产部署、删除业务数据或修改线上配置。Docker 阻塞已经解除，但本节验证范围不能扩展为全功能验收完成；下一步优先补齐双账号聊天、有效角色写操作以及正式发布/第三方成功链路。

## 独立集成夹具、真实私聊及键盘布局复核（2026-10-16）

- `NativeLocalIntegrationsTest` 不再依赖旧用户 34。每台使用本机真实普通账号，正常注册辅助账号并按当前站点分类、角色建立七类文章：公开、登录可见、自己的私密文章、允许角色可见、他人的私密文章、拒绝角色、草稿。前四类对读取者可见，后三类不可见，并与普通文章列表核对；通知按真实通知 ID 验证本人归属。
- Android 15、11 的集成专项各 `2/2` 通过，每台 12 个检查点。覆盖真实 MainActivity 创建/撤销令牌、scope、最近使用、明文不回显、撤销后 401。最终回归辅助账号为 89–91、94–96；文章分别 78–84、85–91；令牌 9–12 已全部撤销。业务数据和撤销记录保留，不保存令牌明文。
- `NativeLocalSocialTest` 在两台各 `1/1` 通过，每台 7 个检查点。普通辅助账号 83/84 与 85/86，会话分别 27、28；覆盖好友申请方向和通知、请求者不能自行接受、同意后共享会话、MainActivity 发送与真实辅助 Socket 接收、对方 Socket 回复与页面展示、服务端已读、搜索定位、非成员历史/上下文拒绝和搜索空页、拉黑后已有 Socket 也不能发送，以及解除拉黑后仍需重新同意。
- 测试发现键盘布局缺陷，已在 MainActivity 使用 `adjustResize` 并在聊天根布局使用 `.imePadding()`；Android 15、11 均实际展开键盘，核对标题、输入框、发送按钮非零且处于键盘遮挡区域之外。截图与 JSON 位于 `tmp-real-social-20261016/android15-ime`、`android11-ime`，日志为 `tmp-real-social-ime-android15-20261016.txt`、`tmp-real-social-ime-android11-20261016.txt`。
- 键盘修改后，Privacy 和 Integrations 在两台各实际执行 `4/4`、0 失败。Android 15 命令汇总显示 `OK (5 tests)`，但其中 MainSession 因已有本地来源会话而 assumption skip 1 项，因此只能记录实际执行 4 项、跳过 1 项；此前 MainSession 两台各 `1/1` 的独立通过证据仍保留。日志为 `tmp-real-ime-regression-android15-20261016.txt` 和 `tmp-real-ime-regression-android11-20261016.txt`。
- 上述私聊是原生端与独立辅助 Socket 的真实联调，不冒充双原生客户端或通话验收。群聊的历史搜索/置顶/提及定位、删除通知拦截和原生发布/第三方成功链路仍按剩余表逐项完成。

## 双原生端配对验收与长会话滚动修复（2026-10-16）

- 新增 `NativeLocalDualDeviceTest`，两台设备各使用自己的 Keystore 本地会话。最终 `20261016h` 配对在 Android 15、11 各 `1/1` 通过、0 跳过，报告均 `completed=true`、`sessionPreserved=true`；主端 5 个、对端 4 个检查点。原生好友接受已在 `20261016b` 重试验证，最终复跑复用同一好友关系，不删除后再制造申请。
- 两端真实 MainActivity 完成私聊、群聊的输入/发送/接收和服务端已读；群聊 @ 产生有效通知，通知按真实消息 ID 校验，不用文案猜测身份。发送使用实际按钮的无障碍动作，不调用辅助发送 API 冒充原生客户端。
- 75 条历史由普通群主经正常聊天网关准备，每条间隔一秒，遵守每 10 秒最多 12 条的既有策略。两条置顶均不在最新历史页内；两端重新打开会话后首次点击即可定位、切换到更早的置顶，整行高亮在两秒后清除；搜索结果点击也已验证实际消息行可见、高亮与恢复。截图已查看，背景覆盖整行而非仅消息气泡。
- 本专项发现真实长会话滚动缺陷：追加消息后才判断是否到底部，旧的可见索引被新的消息总数误判，导致本人已发送的新消息不在视野内。现改为追加前记录底部状态，普通初次打开明确显示最新记录，本人发送后跟随；搜索/置顶定位会清除待执行的底部跟随。阅读历史时收到新消息不抢位置和分页锚点仍需独立专项，不能由本次通过推导。
- 最终保留账号 63/64、私聊会话 29、群 20 `dual_20261016e`（群会话 32）、历史消息 174/193 两条置顶，以及最终 `dual_20261016h` 双端消息。对端提及通知 244 对应消息 267。测试数据未清除，也未写入生产。
- 日志：`tmp-real-dual-device-host-20261016h.txt`、`tmp-real-dual-device-peer-20261016h.txt`。JSON、私聊/群聊和置顶/搜索高亮前后截图：`tmp-real-dual-device-20261016/final-h/emulator-5554`、`emulator-5556`。前序 A–G 的失败日志保留：包含定位器误匹配、ADB 连接失败、历史夹具触发正常限流和真实滚动缺陷，未改写成通过；F/G 的搜索问题最终确认是定位器把同文案的检索输入框误当结果行，现明确排除可编辑节点。
- 本地 APK 为 `output/android/local-api-testing/native-local-current.apk`，SHA-256 `472D02E4395849C105E0405595B972F8FF77B54756A5DB87FC9849CBECBF47BC`；测试 APK 为同目录 `native-local-current-androidTest.apk`，SHA-256 `ECAAC08BF3BF9956663DD4BB8F842318B0E5A1208EE850F2FDC65FDFCA7D6E82`。正式地址 Debug 预览包 `output/android/hlovet-native-preview.apk` 已包含滚动和键盘修复，SHA-256 `004010AC9BE8E506B85B1C81F2CB35412922931025D25E07E494A09C14B6421F`，只是构建产物更新，不代表正式签名、生产部署或第三方链路验收。

手工复核可直接使用当前两台模拟器保留的本地登录态：

1. 从“消息”打开彼此好友的聊天，输入文字发送；另一台应收到，当前会话服务端未读数应归零。当前已有较长会话，不需要清空记录后再测。
2. 在“群聊”进入 `dual_20261016e`，发送新消息或 `@对方用户名` 加空格和正文，另一端应收到消息及提及通知。
3. 重新进入该群，点击顶部置顶摘要，应定位 `history-020`，整行背景约两秒后消失；再次点击应定位 `history-001`，随后摘要循环回较新置顶。
4. 点击聊天顶部搜索图标，输入 `history-001`，等待真实结果行出现后选择，搜索框收起并定位消息，整行高亮约两秒后清除。

截至本节，JVM `272/272`、70 个 PC 路由/24 个后台入口及 27/27 API 模块审计通过，但这些静态结果不等于全功能验收。删除后的通知点击拦截、提及候选实际权限、读历史锚点、普通管理员角色写操作、Google/Passkey 正式回调、FCM、双设备通话和外部服务仍按剩余表推进。本轮未提交、推送或生产部署，未改变线上配置。

## 提及权限、删除通知与历史锚点真实闭环（2026-10-16）

### 实现范围

- `NativeFriendsApi.searchUsers` 显式发送提及标记；聊天同时发送当前 `conversationId`，候选编号上限与服务端保持一致。服务端先检查会话成员权限，再按有效成员查询并排除屏蔽关系，不能先查询全站再截断。评论提及继续限制在可搜索账号，普通好友搜索仍要求至少两个字符。
- 搜索 DTO 不再因提及模式跳过全部校验：省略 `q` 默认空文本，允许空词和单字，但非文本、超过 32 字和非法会话编号直接拒绝；最小普通搜索长度由服务层统一处理。
- `NativeSocialApi.markNotificationRead` 返回并解析实时通知；站内点击不再继续使用旧对象，系统通知按 ID 获取，不受最近 50 条列表限制。聊天定位入口先读取真实上下文，评论先验证目标仍为 active，明确删除/不可见时提示并阻止跳转，网络和服务错误保留实际原因，不误报删除。
- 通知冷启动在 `sessionRestoreComplete` 后再判断登录状态，防止恢复之前的短暂无会话误打开登录页。普通消息入口保持当前页面，验证成功后再打开聊天；带评论定位的路径不能通过离线文章回退绕过实时检查。
- 加载更早消息使用首个可见消息的稳定 ID 和像素 offset，并在下一次测量通过 `requestScrollToItem` 恢复；不再依赖 40 ms 固定延迟。读取历史及定位时清除待执行的底部跟随，收到新消息不抢阅读位置。

### 真实结果和保留记录

- `NativeLocalMentionNavigationTest#realMentionsDeletedTargetsAndHistoryAnchor` 最终在 Android 15、Android 11 各 `1/1` 通过、0 跳过，每台 8 个检查点：空词/单字候选实际选择、群成员范围与非成员拒绝、最后一页历史锚点、历史阅读时收到消息、存活聊天通知定位及两秒整行高亮、删除聊天三个入口拦截、单方隐藏隔离、存活评论打开及删除评论三个入口拦截。
- 每台均捕获 7 次本应用真实删除 Toast，并断言未进入聊天。两端加载前、加载后、收到新消息后锚点均为 `Y=410`，偏移 `0` 像素；截图已实际查看，定位背景覆盖消息行。评论专项断言真实目标可见，不能由接口删除标志代替页面验收。
- Android 15 最终标记 `mention_0c0ccfc8be`，主账号 63、辅助账号 109 `mn_1a5c21d3dc71`，私聊会话 45。存活消息/通知 660/293，删除消息/通知 661/294，单方隐藏消息/通知 662/295，文章 96、评论 27、评论通知 296。
- Android 11 最终标记 `mention_a1431cea46`，主账号 64、辅助账号 108 `mn_4fdfd87d0a71`，私聊会话 44。存活消息/通知 620/287，删除消息/通知 621/288，单方隐藏消息/通知 622/289，文章 95、评论 26、评论通知 290。
- 两端均复用群 20，候选分别只包含另一台账号 64/63；新注册辅助账号不属于该群，枚举请求被拒绝。账号、文章、其它历史和报告保留；删除/隐藏目标仅按专项场景执行，不清理整个会话或数据库。
- 最终日志为 `tmp-mention-navigation-postrestart-android15-20261016.txt`、`tmp-mention-navigation-postrestart-android11-20261016.txt`；JSON 与截图在 `tmp-android-mention-navigation-results-20261016/postrestart/android15`、`android11`。两个报告均为 `completed=true`、`sessionPreserved=true`。测试结束后另在框架外强制停止并以删除通知启动，两端均 `LaunchState: COLD`，首页 HLOVET 存在、登录注册入口不存在；对应层级保留为 `cold-notification.xml`。

### 失败记录与环境边界

- 前四轮通知等待/惰性节点定位失败均保留在 `tmp-mention-navigation-*.txt` 和 `tmp-mention-first-*` 至 `tmp-mention-fourth-*`，没有改写为通过。冷启动删除 Toast 原使用阻塞式 `executeAndWaitForEvent`，没有推进 Compose 测试时钟，已改为真实系统事件监听加 Compose 有限等待，仍只接受本应用事件。
- `clock` 轮 Android 15 全套通过；Android 11 前 7 项通过后存活评论打开超时，失败截图为首页，不把它认定为删除拦截通过。新增独立评论诊断，先核对读取者可实时读文章/评论，再记录通知目标和实际 Toast。独立专项 `1/1`、3 次删除提示通过，账号 107、文章 94/评论 25 保留，证据在 `comment-diagnostic/android11`；最终整套重跑未复现该异常。诊断和重跑通过不宣称已证明最初那次异常的唯一原因。
- 首轮联合构建因 Windows 内存提交额度不足导致测试 JVM 无法启动，后续只结束本轮构建进程，改为单 worker、构建/单测分开执行后成功。电脑 12:48 外部重启使下一轮测试包构建中断，重启前保存的证据保留，未完成构建未计为通过；恢复后重新构建成功。
- 重启后 Docker 重现失效运行时 socket；在 Docker 停止时仅将 `%LOCALAPPDATA%/Docker/run` 与 `%LOCALAPPDATA%/docker-secrets-engine` 可逆改名为 `run.before-native-parity-20261016-130000`、`docker-secrets-engine.before-native-parity-20261016-130000`。可选推理/AI 助手仍关闭，没有修改业务卷、加密密钥或其它项目容器；Docker 随后正常恢复，API 数据库/Redis readiness 均为 true。本地 API 使用当前编译的社交 DTO 更新并重启，没有重建容器或生产部署。

### 包与静态回归

- Android 主包与测试包构建成功，JVM XML 为 `272/272`、0 失败/错误/跳过。API 社交服务与新增 DTO 边界共 `38/38` 通过，API 构建及范围 ESLint 通过。70 个 PC 路由、24 个后台入口、27/27 API 模块审计通过，`git diff --check` 无错误，仅原有 CRLF 提示。
- 本地业务包 `output/android/local-api-testing/native-local-current.apk`：SHA-256 `74DD8AC29E6417FF0FE3E25A63A0AADD8FC0DB47F51C2B42459B6D3191678DFB`；测试包同目录 `native-local-current-androidTest.apk`：`19B441B2C506E584E1DB426D03FBD2BB6D61B4E2314F4D8610E5E065CF48A139`。已安装到两台模拟器，主账号本地来源会话继续保留。正式地址预览副本未覆盖，新客户端的会话候选参数要求后端 DTO 一并上线。

### 手工核对

1. 保持 Docker、两台模拟器及 3000/3001 ADB reverse 正常；本地网页为 `http://127.0.0.1:3000`，不是生产站点。模拟器已保留主账号会话，无需清库或重新注册。
2. 在“消息”打开对应 `Mention test` 私聊，用最后一条消息的最终标记识别会话。输入 `@`，应只出现该私聊对端；打开群 `dual_20261016e` 输入 `@`，候选应是另一台账号，不能出现本轮私聊辅助账号。
3. 在最终私聊滚动到顶部，加载更早记录；现有消息在屏幕中的位置应不跳动。保持阅读历史，由对端发送新消息，列表不能抢滚动到底部。
4. 在消息页的互动通知中打开最终存活聊天提及：Android 15 通知 293、Android 11 通知 287，应定位并整行高亮约两秒。删除通知 294/288 应提示已删除且不打开聊天；仅本人隐藏通知 295/289 也应拦截，但发送者仍可读取对应消息。
5. 最终评论通知 296/290 对应已删除的测试评论，点击应提示并阻止文章跳转；文章 96/95 本身仍保留，可从普通文章入口阅读。存活评论打开过程见各设备 `native-mention-live-comment.png`，不把删除后的通知当成仍有存活目标。

本节关闭的是提及候选、删除通知和历史锚点的已声明范围，不代表全部 PC/Android 功能完成。评论/聊天/输入中的提及标签视觉一致性还需继续对照 PC，普通管理员实际角色写操作、正式签名/App Links、Google/Passkey 成功回调、FCM、双设备 WebRTC、外部 AI/媒体及 OSS/R2 仍未完成真实闭环。本轮未提交、推送、生产部署或清理既有数据。

## 共享提及输入与通知任务归属（2026-10-16）

### 本轮实现

- 聊天和评论使用同一个 `NativeMentionTextField`，直接绘制原文标签，不叠加第二层文字；字号、字重和 UTF-16 坐标映射保持不变。输入法组合文本不会提前触发候选或标签，手动用户名以空白确认；中间选择候选保留光标后面的正文。
- 空 `@` 显示候选并默认选择首项；方向键带动候选列表滚动，Enter/Tab 选择，Escape 关闭，Shift+Enter 换行。候选使用独立 Popup 和统一 `HlovetUi.menuSurface`，关闭即销毁窗口。
- 活动提及匹配使用绝对结尾 `\z`，避免普通 `$` 将末尾换行之前误当作当前输入位置。候选竖直方向避开输入区域，水平方向跟随光标；新增系统无障碍屏幕边界检查，不以弹层自身局部坐标替代实际位置。
- 通知校验和目标切换改为同一挂起流程：读取实时通知、检查目标可见性、准备会话标题、设置目标，最后才消费系统入口。取消异常继续向上传播，不显示为“已删除”或“协程离开页面”错误；会话预览不在切换后另发请求重建定位目标。

### 已保留的复测与失败证据

- 原输入专项在 Android 15 `9/9`、Android 11 联合真实评论 `10/10` 通过，但之后新增物理坐标检查发现菜单压住输入框上沿，因此不能把旧结果当成最终位置验收。组合输入专项使用 Compose 官方平台输入拦截器取得真实编辑连接；直接再次创建输入连接会与设备键盘竞争，旧夹具失败与最终结果分开保留。
- 通知任务顺序修正前，Android 11 三轮复测分别在评论冷启动、消息页返回后加载、聊天系统 Intent 定位处超时；框架外真实冷启动存活评论曾成功。修正后的三轮交替聊天/评论系统通知 `1/1`、6 个检查点通过；完整导航专项 `1/1`、8 个检查点通过，7 次真实删除 Toast，历史锚点加载前后及收到新消息后均 `Y=410`。
- 上述顺序导航专项证据为 `tmp-mention-sequential-system-notifications-android11-20261016.txt`、`tmp-mention-sequential-full-navigation-android11-20261016.txt` 与 `tmp-android-mention-input-results-20261016/sequential-navigation`。重复通知保留账号 117、会话 53、文章 103、评论 32、通知 329/330；完整导航保留账号 118、会话 54、文章 104、评论 33、通知 333–336，场景要求删除的评论/消息不恢复，其余数据不清理。
- Android 15 新增位置专项第一次在启动阶段 ANR，未执行测试；日志为 `tmp-mention-physical-position-android15-20261016.txt` 和同名前缀 `startup-logcat`。随后构建 JVM 因宿主机可用提交内存不足退出，证据为 `tmp-mention-physical-clearance-build-20261016.txt`、`apps/android/hs_err_pid12140.log`。没有将这些失败改写为通过，也没有清空模拟器或数据库。

### 最终位置与真实业务回归

- 实际截图进一步发现两处真实问题：缓存输入框坐标会在键盘改变窗口后使候选落入键盘区域；Android 15 的边到边阅读页没有扣除 IME 高度，使评论输入框被键盘盖住。现分别优先使用 Popup 实时父锚点、在阅读评论列表增加 `imePadding()`。这些不是单纯截图接口差异。
- 输入专项最终在 Android 11、15 各实际执行 `10/10` 通过，覆盖首项选择、方向键滚动、Enter/Tab/Escape/Shift+Enter、中文与组合输入、正文中间插入、逐字符光标坐标、真实屏幕位置及黑底上的背景像素。菜单位置使用官方 `localToScreen` 转换 Popup 自己的 ViewRoot 坐标，像素使用整屏截图；不以局部窗口语义节点可见代替屏幕验收。
- Android 11 的无障碍窗口曾导出旧菜单边界或空子树，但整屏截图已显示菜单在输入框上方；失败 XML/截图保留在 `article-ime/android11-first`、`system-geometry/android11-first`。旧 PixelCopy 的全白像素、候选节点读取超时、键盘包内小视图误识别等失败均保留。最终真实评论使用系统 IME 边距而非 Gboard 任意子节点核对遮挡，不通过隐藏键盘满足断言。
- 真实评论发布两端各 `1/1`、3 个检查点通过：真实权限候选首项高亮、光标中间选择保留后缀及标签、实际点击发布后核对成功提示、服务端正文和提及通知。Android 11 保留账号 126、文章 112、评论 39、通知 364；Android 15 保留账号 127、文章 113、评论 40、通知 368。菜单与输入框间距均为 16 物理像素，输入框底部和 IME 顶部分别为 1533/1517；最终截图均已查看。
- Android 15 输入与真实评论联合 `11/11`、43.530 秒通过，日志 `tmp-mention-screen-transform-final-android15-20261016.txt`。Android 11 联合运行的 10 项输入全部通过，但真实评论在前置注册策略读取超时；恢复连接后独立评论 `1/1`、11.586 秒通过，日志分别为 `tmp-mention-screen-transform-final-android11-20261016.txt`、`tmp-mention-screen-transform-composer-android11-20261016.txt`，不能把那轮联合失败写成联合全通过。此前成功提示滚动断言失败时已实际发布的评论记录也保留，没有为重测清空账号或文章。
- 最终完整导航专项两端各 `1/1`、8 个检查点、0 跳过通过，Android 15 为 107.051 秒，Android 11 为 97.106 秒；各捕获 7 次真实删除 Toast，加载历史前、后、收到新消息后锚点全部为 `Y=410`。Android 15 保留会话 64、消息 834/835/836、通知 371/372/373、文章 114、删除评论 41/通知 374；Android 11 保留会话 65、消息 874/875/876、通知 377/378/379、文章 115、删除评论 42/通知 380。删除和本人隐藏只按对应场景执行，存活消息及其它测试记录保留。
- 上述最终 JSON、截图在 `tmp-android-mention-input-results-20261016/final/android15`、`android11`；完整导航日志为 `tmp-mention-current-full-navigation-android15-20261016.txt`、`tmp-mention-current-full-navigation-android11-20261016.txt`。目录中从设备额外保留的旧失败截图不作为最终通过截图，最终输入/评论以 `composer-input`、`input`、`composer` 子目录和各自 JSON 为准。
- 最新本地源码主包构建成功；JVM XML 为 `283/283`、0 失败/错误/跳过，包含新增的实时锚点优先测试。构建日志 `tmp-mention-article-ime-build-20261016.txt`、`tmp-mention-system-geometry-build-20261016.txt`，最后只更新测试测量与注释，不改变业务逻辑。
- 最终三轮交替系统通知两端各 `1/1`、6 个检查点、0 跳过通过，Android 15 为 39.538 秒，Android 11 为 30.214 秒；每轮真实聊天定位并检查高亮清除，再销毁并重开评论目标。日志为 `tmp-mention-current-repeat-system-android15-20261016.txt`、`tmp-mention-current-repeat-system-android11-20261016.txt`，JSON/截图在最终目录的 `repeat-system`。Android 15 保留会话 66、文章 116、存活评论 43、通知 383/384；Android 11 保留会话 67、文章 117、存活评论 44、通知 387/388。
- 本地导出 `output/android/local-api-testing/native-local-current.apk` 已更新，SHA-256 为 `99600328484D07CA10126DDBA830CC655DC46552FDAAF193A7E8BE328C3AB7C2`；匹配测试包 `native-local-current-androidTest.apk` 为 `0C0F5F91858CAEEC248832A7ACB04AED796C3A1EF3A8AB9C25525E75C6116D06`。两台已安装相同版本；原导出副本保留在 `tmp-android-mention-input-results-20261016/previous-local-export-20261016-163124`，正式地址预览副本未覆盖。

### 当前手工复验入口

1. 保持本地 Docker、3000/3001 转发及两台模拟器原登录态；网页为 `http://127.0.0.1:3000`，本轮没有操作生产数据。
2. 搜索并打开文章 `mention_490c24be11 composer`（Android 11）或 `mention_b648104605 composer`（Android 15）。评论输入 `@` 应出现统一菜单，键盘展开后输入框和发布图标都可见；方向键可浏览所有候选，回车选择，手动用户名加空格确认标签。
3. 评论 39/40 保留完整 `prefix @用户名  suffix` 正文，可核对中间插入未丢失后缀。继续输入中文不应叠字或错位，发布后应看到成功提示和新评论。
4. 消息页找到最终 `Mention test` 私聊，以标记 `mention_3b4bdc8309`（Android 15）或 `mention_b549248871`（Android 11）识别。存活提及通知 371/377 应定位并整行高亮约两秒；删除 372/378、本人隐藏 373/379 应提示且阻止跳转。
5. 评论通知 374/380 的评论已按测试场景删除，点击应提示并阻止文章跳转；文章本身 114/115 仍可从普通入口打开。阅读聊天历史时加载更早消息或收到对方新消息，原可见消息位置应保持不动。

本节仍不是全量移植验收：普通管理员实际角色写操作、正式签名/App Links、Google/Passkey 成功回调、FCM、双设备 WebRTC、外部 AI/媒体及 OSS/R2 等保留在剩余清单。剪贴板共享沿用已恢复的原设置，本轮没有再次修改；未推送、生产部署或清理业务/证据数据。

## 用户管理真实角色与错误恢复闭环（2026-10-16）

### 实现与权限边界

- 用户管理按账号 ID、令牌和管理员权限隔离组合及协程；未登录、普通用户不发送管理请求，切换账号或降权不会继承旧列表、确认框和密码草稿。
- 写操作全页互斥，失败保留确认框并在当前弹窗显示原因；密码表单复用统一 `HlovetAlertDialog`，错误不会藏在后面的列表，失败保留输入，成功清空。成功后重新读取服务端分页及统计，幂等启停不盲目增减计数，重置昵称后搜索结果同步刷新。
- 每页 10/20/50 条使用统一菜单；`deletion_pending` 显示为“注销待处理”。缺失列表、无效用户 ID 和空成功响应不再静默当成成功。服务端管理层级规则未变更。

### 验证及保留数据

- `NativeAdminUsersDeviceTest` 在 Android 15/11 各 `12/12`、0 跳过，通过时间分别为 70.792/61.163 秒。覆盖权限层级、普通用户不发请求、401/403、密码校验及错误恢复、重复提交、服务端权威统计、分页、昵称搜索刷新和账号/权限变化。最终截图已查看。
- `NativeLocalUserManagementTest` 两端各 `1/1`、10 检查点、0 跳过，通过时间为 35.742/46.191 秒。普通管理员通过真实 MainActivity 密码表单登录；启用/停用、重置昵称、越权拒绝、自身/超级管理员保护均核对真实接口。超级管理员页面修改目标密码后用新密码登录成功；授予/撤销管理员、目标真实绑定 TOTP 后管理员解除、旧目标会话 401 均通过。
- 超级管理员为现有账号 7 的短期本地容器签名授权，报告 `superAdminInteractiveLoginTested=false`，不能将其记为超级管理员交互登录通过。临时授权传递文件已从容器、主机和两台设备移除，令牌已过期，报告不包含凭据。
- Android 15 保留管理员夹具 132 `native_manager_77c7760f`、目标 133 `native_managed_77c7760f`；Android 11 保留 134 `native_manager_fe724947`、135 `native_managed_fe724947`。管理员夹具最终按场景撤销管理员身份；目标账号及测试记录保留。两台已恢复读者 63 `native_restore_04330e5b70b7`、64 `native_restore_2ea101706995` 并实际打开个人页核对。
- 证据目录 `tmp-android-user-management-results-20261016`：`local/android15/report.json`、`local/android11/report.json` 分别记录 10 检查点，`isolated/android*` 保留错误弹窗等截图，`jvm` 保留 `283/283` XML。日志 `tmp-admin-users-isolated-android15-final-20261016.txt`、`tmp-admin-users-isolated-android11-final-20261016.txt` 和 `tmp-admin-users-real-android15-first-20261016.txt`、`tmp-admin-users-real-android11-first-20261016.txt` 可逐项核对。

### 失败记录、包和环境状态

- 早期滚动到不可滚动确认框、横向按钮定位循环、密码遮罩明文断言及 Android 11 忙碌标签等待错误均保留，不计为通过。最终改为滚动用户行、等待实际语义和断言遮罩长度/重试请求；没有通过减少产品校验来满足测试。
- 构建、模拟器及 Docker 进程曾一起停止，原因未确定，不归因于代码。模拟器与隔离构建恢复后重新完成测试。Docker 正常启动仍因 `Docker/run/dockerInference` socket 无法访问而退出；已核对可选推理关闭，不重置、不删卷，也不绕过此前系统策略拒绝的清理操作。
- `local/backend-final-snapshot-unavailable.txt` 只是 Docker 停止后的失败记录，不是有效快照。真实验收通过发生在此前 API/MySQL 正常运行时，当前不能新增真实数据库验收。
- 当前本地导出主包 SHA-256 `5D379C7797BBD130DDB973AE30E4459AB5BED6793088EBCD3D8E8F8F8DCF93D6`，匹配测试包 `47599248B24DC5195247B3DD733DF8D91B34953A2206E5D6C0B82827485C5100`，均在 `output/android/local-api-testing`。旧导出备份在本证据目录 `previous-local-export-20261016-1730`。Gradle 目录内另有隔离 39871 构建，不能与本地 3001 包混用；正式地址预览包未覆盖。

该专项只关闭用户管理的声明范围，其余后台真实角色/配置写入、HTTPS 新设备挑战、正式签名/App Links、Google/Passkey 成功回调、FCM、双端通话及外部供应商继续待验收。剪贴板共享保持此前恢复的原设置，未推送、生产部署或清理测试数据。

## 公告管理阶段归档与推送边界（2026-10-16）

- 公告页面按账号、令牌与权限隔离；写操作互斥，保存、发布、删除及归档失败保留当前弹窗并显示错误。草稿保存成功而发布失败时保留原草稿 ID，重试不会重复新建。
- 补齐归档编辑与重新发布、超级管理员删除非草稿公告、定时发布与自动下线校验；无效 ID、空成功响应和缺失必要字段不再当作成功。
- 最终源码构建及 JVM `287/287` 通过，包含新增的 4 项公告时间和状态测试。Android 15 公告首轮隔离设备测试 `14/14` 通过；证据位于本地 `tmp-android-announcement-results-20261016/initial/android15`。
- 最终源码的 Android 15 联合 30 项设备回归未完成：执行 `NativeAdminUsersDeviceTest.passwordErrorsStayInDialogAndDuplicateSubmissionIsBlocked` 时，Activity 销毁中的 Compose `SlotWriter.moveSlotGapTo` 抛出 `ArrayIndexOutOfBoundsException`，测试进程崩溃。完整日志为 `tmp-admin-announcements-android15-final-20261016.txt`；根因尚未确认，不记为通过。
- Android 11 本轮公告设备回归、真实公告数据库写操作及联合崩溃复核仍待执行。本次按用户要求归档并推送累计源码、测试和文档，不代表全量移植完成；不包含 APK、日志、临时授权、测试证据或生产部署，不清理测试数据。

## 原生双设备通话挂断清理与 TURN relay 验收（2026-10-22）

### 本轮修复

- 修复原生通话结束后被叫端界面残留的问题。结束事件现在只更新当前通话的结束状态，由当前 Compose 组合执行清理；先移除通话界面状态，再在后台释放 WebRTC 资源，并忽略已经排队的过期通话状态回调。
- `NativeWebRtcCall` 不再重复释放已由 Unified Plan 管理的 `MediaStream` 音轨，避免挂断或 Activity 销毁时触发 `MediaStreamTrack has been disposed`。
- 原生认证 API 请求增加 `Connection: close`，避免 Android 模拟器经 ADB reverse 复用半关闭连接导致认证响应出现 EOF。双设备通话测试在读取启动后刷新过的本机加密会话后再请求测试配置，避免两端同时轮换 refresh token。

### 真实结果和边界

- 使用本地 Docker API、两台真实 Android 模拟器和强制 `forceRelay=true` 完成语音通话验收。Host 和 Peer 均报告 `completed=true`、`turnConfigured=true`、`forceRelay=true`、`sessionPreserved=true`；Host 覆盖发起、WebRTC 活跃、静音切换和挂断，Peer 覆盖来电、接听、WebRTC 活跃、同步结束并关闭界面。
- 最终设备报告已从两台模拟器的应用私有目录取回，分别位于 `tmp-real-dual-call-20261022-final/emulator-5554-host.json` 和 `tmp-real-dual-call-20261022-final/emulator-5556-peer.json`。两份报告各包含 5 个通过检查点；早期 `tmp-real-dual-call-20261022a` 至 `20261022d` 失败日志继续保留，不能改写为通过。
- 本次只使用本地测试 API 和保留的测试账号，未测试生产通话、Google/Passkey、FCM、外部媒体服务或 OSS/R2；测试账号、通话记录、数据库卷和既有 `tmp-*` 证据均保留。
- 双设备真实通话覆盖服务端提供有效通话 ID 的正常结束流程；无效/缺失 ID 的会话兜底分支已纳入最终源码编译，但没有在真实服务中人为注入该异常事件。
- 当前公开主域名 `https://5200918.xyz/.well-known/assetlinks.json` 返回 HTTP 200，并同时声明旧 TWA 包 `xyz.hlovet.portal` 和正式原生包 `xyz.hlovet.portal.native` 及其指纹；本轮不重复修改线上 App Links/Passkey 关联配置。`www` 域名仍不纳入本轮验收。
- 追加复核时，Android 15 模拟器已安装正式原生包，系统报告其签名指纹与公开声明一致，`5200918.xyz` 域名状态为 `verified`；Android 11 设备也已安装该包，但其 Package Manager 不提供 `get-app-links` 查询命令，因此只记录安装状态，不虚报该系统上的验证结果。

### 构建与环境收尾

- 使用 JDK 17 执行 `:prototype:testDebugUnitTest :prototype:assembleDebug :prototype:assembleDebugAndroidTest --rerun-tasks`，Gradle `BUILD SUCCESSFUL`；JVM 测试 `301/301` 通过，Debug APK 与 AndroidTest APK 重新编译成功。本轮没有运行 Android 仪器测试，不将编译结果表述为全功能移植完成。
- 通话验收后的临时 `3002` ADB reverse 已移除；临时容器 `hlovet-api-turn-20261022c` 和 `hlovet-local-turn-20261022b` 已停止并删除，未使用 `-v`，因此不影响业务数据库、Redis、模拟器数据或匿名卷。正式 `3000/3001` reverse 与 `hlovet-api`、`hlovet-web`、MySQL、Redis 保持运行。

## 离线媒体回归与测试网络边界复核（2026-10-22）

- 修正 AndroidTest 夹具：测试 APK 显式声明 `INTERNET`，只在 debug 目标包合并 localhost 明文许可；媒体测试服务固定绑定 IPv4 回环，并在用例期间临时使用直连 `ProxySelector`。正式 release 源集不包含这段测试网络配置。
- Android 15 `emulator-5554` 使用本地 API 构建参数 `http://127.0.0.1:3001` 重新安装目标 Debug/AndroidTest APK 后，离线正文、图片/附件缓存、WebView 媒体切换、跨账号与跨服务器来源隔离、共享 32 MB 媒体预算、来源迁移、旧缓存保护和加密会话共 `37/37` 通过。
- 首轮 5 项媒体失败的真实原因是 BlueStacks 的 Java 网络代理将测试回环 HTTP 请求转成设备侧 `502`，MockWebServer 请求数为 `0`；不是生产媒体缓存逻辑失败。补充测试夹具后同一批用例全通过，未修改生产下载实现。
- JDK 17 下 `:prototype:assembleDebugAndroidTest`、`:prototype:processReleaseManifest` 构建检查通过；release 合并清单未包含 debug-only 的 `usesCleartextTraffic`。测试 APK、账号会话、业务数据和既有 `tmp-*` 证据均保留，未清理或重置。

## Android 真实本地回归与测试前置条件收口（2026-10-22）

- 本轮确认本地 Docker 的 API、MySQL 和 Redis 均健康，`http://127.0.0.1:3001/health/ready` 返回 `200`；使用 JDK 17、Android 15 标准模拟器和当前本地构建参数完成真实设备回归。
- `NativeLocalSocialTest` 为 `1/1`、0 跳过、0 失败，覆盖好友申请与通知已读、MainActivity 私聊发送、Socket 收消息、服务端持久化、搜索定位和非成员/屏蔽边界。
- `NativeLocalIntegrationsTest` 为 `2/2`、0 跳过、0 失败，覆盖七类文章可见性、只读 scope、令牌最近使用时间、缺少 scope 拒绝和撤销后的 `401`；`NativeLocalPrivacyDeviceTest` 为 `2/2`、0 跳过、0 失败，覆盖邮箱/密码修改、错误密码反馈、TOTP 六格自动提交、成功提示和解绑。
- `NativeLocalArticleAppearanceTest` 在 Android 15 为 `1/1`、0 失败，覆盖账号外观保存、编辑器/预览/阅读同步和 Activity 重建；没有本地会话的 Android 11 实例按前置条件安全跳过，不把缺少测试账号当作产品失败。
- 修正该外观专项的旧测试夹具：不再绑定过期的固定用户编号，改为只接受本地 `native_restore_*` 会话或同一应用私有目录中的本地专项保留报告，并兼容 `apiOrigin`/`apiBaseUrl` 两种报告字段；不会放宽到生产来源或任意账号。
- 本轮 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug` 成功，JVM `301/301`；路由 `70/70`、后台入口 `24/24`、API `27/27` 审计和 `git diff --check` 均通过。测试创建的本地账号、文章、消息和审计记录按约定保留，未触碰生产数据、未清理历史 `tmp-*` 证据。

## Android 本地回归代理隔离与可复现夹具补充（2026-10-27）

- 发现当前 Android 模拟器启用了电脑 HTTP 代理 `10.0.2.2:7897`；部分本地真实测试没有绕过该代理，导致设备读取到的公开安全策略与宿主 `127.0.0.1:3001` 不一致。补齐 `NativeLoopbackNetworkRule` 到本地 API 设备专项：只让 `127.0.0.1`、`localhost` 和 IPv6 回环直连，其它地址仍交回设备原代理，测试结束恢复原 `ProxySelector`，不修改系统代理或生产代码。
- 修正 `NativeLocalMentionNavigationTest` 的群聊夹具：传入 `mentionGroupId` 时继续严格复用并校验历史群；未传入时通过真实创建群、邀请并接受成员、注册独立群外账号生成夹具，避免依赖隐藏的设备文件，也不再把有效群成员误当成非成员断言。辅助账号和群、消息、通知数据按现有规则保留。
- 使用本地 Docker API、MySQL、Redis 和 Android 15 `emulator-5554` 重新验证：隐私设备 `2/2`、主会话 `1/1`、社交 `1/1`、账号凭据 API `1/1`、账号 TOTP API `1/1`、集成令牌 `2/2`、文章外观 `1/1`、主页面隐私 `1/1`；提及专项四个用例分别通过，包含群成员候选、历史锚点、通知定位、高亮清除、删除拦截和评论跳转，群历史用例单独重跑 `1/1`。
- 当前源码重新通过 Android JVM 单测 `328/328`、Kotlin 编译、Debug 测试包构建；覆盖审计仍为 API `27/27`、PC 路由 `70/70`、后台入口 `24/24`，离线格式化契约为 `10` 种语言加 `4` 个失败边界，`git diff --check` 无错误（仅保留 Git 的 CRLF 提示）。本轮未推送、未部署、未清理测试数据或历史证据。

## Android 覆盖回归与 OAuth 回调闭环复核（2026-10-28）

- 当前源码重新执行 `:prototype:testDebugUnitTest :prototype:compileDebugKotlin :prototype:assembleDebug :prototype:assembleDebugAndroidTest`，Gradle `BUILD SUCCESSFUL`；JVM XML 统计为 `331/331`，失败、错误和跳过均为 `0`。编译期间只有 Android/Compose API 弃用及可读性提示，没有编译错误。
- 覆盖审计重新执行通过：PC 页面路由 `70/70`、后台入口 `24/24`、PC API 模块 `27/27`；API 结果为 `388` 个精确/跨模块匹配、`21` 个明确别名、`11` 个动态/解析器候选、`0` 个确认缺失。
- Android 15 `HlovetAndroid15` AVD 已启动并安装默认生产地址 Debug 包。冷启动返回 `MainActivity`，UI 层级包含 `HLOVET`，清空 Logcat 后未发现 `FATAL EXCEPTION`、ANR、输入超时或 WebView 错误。
- 使用仅指向设备回环 Mock 服务 `http://127.0.0.1:39871` 的隔离构建，真实运行 `NativeOAuthCallbackDeviceTest` 为 `2/2`、`0` 跳过、`0` 失败：取消授权回到登录页并显示提供方错误；成功回调显示处理中状态，跳过账号密码表单并直接进入首页。隔离包测试结束后已重新构建并安装默认生产地址包，不能把 Mock 地址留作当前安装包。
- 本轮没有修改业务源码、生产配置或数据库，没有删除账号、文章、离线内容和历史证据；没有推送、部署或清理工作区。Google 真实授权、Passkey 已注册凭据、FCM 到达、AI/媒体供应商、OSS/R2 和其它外部条件仍按原矩阵单独验收，不能用本地 Mock 结果替代。

## 生产地址 Debug 包恢复与冷启动复核（2026-10-28）

- 移除本地测试构建参数后重新执行 `:prototype:assembleDebug :prototype:assembleDebugAndroidTest`，Gradle `BUILD SUCCESSFUL`；生成的 Debug 包实际包含 `https://5200918.xyz/api` 和 `https://5200918.xyz`，未把 `127.0.0.1:3000/3001` 带入当前安装包。
- 在 Android 15 `emulator-5554` 安装当前生产地址 Debug 包，清空 Logcat 后冷启动 `xyz.hlovet.portal.prototype`；`MainActivity` 正常恢复，UI 层级包含 `HLOVET`、文章列表和底部导航，未发现 `FATAL EXCEPTION`、ANR、输入超时或 WebView 错误。
- 冷启动结束后已移除全部 ADB reverse 规则，避免后续生产地址复验被本地端口转发影响。本轮没有修改业务数据、账号、数据库卷或生产配置。
- 本记录只证明生产地址包能冷启动并显示首页，不替代 Google/Passkey 成功回调、FCM 到达、生产 WebRTC、AI/媒体供应商和 OSS/R2 的真实服务验收。

## 推送提交后的 JVM 回归复核（2026-10-28）

- 在提交 `4c11cb8` 推送后重新执行 `:prototype:testDebugUnitTest --no-daemon`，Gradle `BUILD SUCCESSFUL`；63 份 XML 共 `331/331`，失败、错误和跳过均为 `0`。
- 本次只复核已推送源码的 JVM 行为，不把 JVM 通过扩大解释为 Google/Passkey、FCM、生产 WebRTC、外部 AI/媒体或 OSS/R2 已完成真实验收。

## 本地真实账号回归与生产包恢复（2026-10-28）

- 在本地 API、MySQL 和 Redis 健康的前提下，使用 `127.0.0.1:3001/3000` 构建并安装 Android 15 测试包，首轮核心场景执行结果为 `9/12` 通过、`0` 失败、`3` 主动跳过；跳过项均为账号凭据/隐私测试要求的本地加密前置标记未传入，不计为通过。
- 重新传入仅用于本地测试的 `localCredentialEncryptionConfigured=true` 参数后，账号凭据、隐私和主页面隐私专项 `5/5` 通过，`0` 失败、`0` 跳过；社交、主会话、集成权限和提及/通知定位专项沿用同一轮已通过的 `9` 个用例，不重复累计。
- 测试产生的本地账号、文章、消息和审计记录按既定规则保留，未触碰生产数据；测试结束后重新构建并安装默认生产地址 Debug 包，确认 BuildConfig 恢复为 `https://5200918.xyz/api` / `https://5200918.xyz`，冷启动首页正常，Logcat 未发现崩溃、ANR 或 WebView 错误，ADB reverse 已清空。
- 本轮仍未把本地真实 API 结果扩展为 Google/Passkey 成功回调、FCM 到达、生产 WebRTC、外部 AI/媒体供应商或 OSS/R2 的真实服务验收。

## 正式发布契约与签名材料复核（2026-10-28）

- 使用 `P22_WEB_BASE_URL=https://5200918.xyz` 执行 `scripts/p22-release-check.mjs`，公开 API 健康、就绪、站点地图、RSS、中英文首页、Manifest、Service Worker 和 `assetlinks` 共 `10/10` 通过；`assetlinks` 当前合法声明旧 TWA `xyz.hlovet.portal` 与正式原生包 `xyz.hlovet.portal.native`。
- 当前工作区与本机 Android 构建目录没有正式 Release keystore，只有 Debug keystore；`prototype-release-unsigned.apk` 因此不能作为正式分发包，也不能用 Debug 证书替代线上 `xyz.hlovet.portal.native` 的公开指纹。正式 Passkey/App Links 的代码和服务器声明已具备，但最终闭环仍需要保管在本机或发布环境中的对应私钥完成签名。
- 未生成或轮换线上证书，未改动公开 `assetlinks`、DNS、Passkey 配置和业务数据；该边界保留，避免在没有旧私钥备份时造成已安装正式包无法升级。

## Android Compose 销毁稳定性修复与复验（2026-10-28）

- 本地真实主会话回归曾在 Activity 销毁/重建时触发 Compose `SlotWriter.moveSlotGapTo`，堆栈显示生命周期观察器在组合树释放过程中同步写入 `appInForeground`。现已在 Activity finishing 或 configuration change 的 `ON_STOP` 路径跳过该状态写入；正常退后台仍保持前台状态更新。
- 修复后 `NativeLocalMainSessionTest` 在 Android 15 `1/1` 通过，未再出现 Compose 销毁崩溃；随后 JVM `331/331`、PC 路由 `70/70`、后台入口 `24/24`、API 模块 `27/27` 和 `git diff --check` 均通过。
- 生产地址 Debug 包重新安装后确认 BuildConfig 为 `https://5200918.xyz/api` / `https://5200918.xyz`，冷启动首页正常，Logcat 未发现崩溃、ANR 或 SSL 错误，ADB reverse 已清空。
- 同轮合集与富文本真实测试因测试包重装后没有保留读者会话，在业务入口前置检查处停止；它们不计为通过或失败，待下一轮用动态会话夹具单独执行。

## 举报媒体与系统另存为最终本地复验（2026-10-29）

- 修正 AndroidTest 的本地回环规则：测试期间清除 Java 层 HTTP/HTTPS 代理属性并加入回环地址白名单，测试结束精确恢复原代理属性；不修改系统代理，也不进入正式 release 源集。
- 修正 DocumentsUI 另存为验收的竞态判断：不再依赖 `test -f` 或短暂 Toast，而是等待系统目录中的目标文件名和服务端声明字节数均已落盘，再读取文件并核对服务端附件字节和 SHA-256。
- 修正动态举报夹具的权限边界：群主创建群，发送者发送五类附件，第三个普通成员负责举报并退群。这样“退群后未缓存附件返回 403”的场景不再错误地使用群主身份。
- 本地 Docker API、MySQL、Redis 健康，API 就绪检查返回 `200`。Android 11 `emulator-5562` 使用真实 MainActivity、本地 API、真实数据库和五类真实附件执行 `NativeLocalReportMediaTest`，结果 `1/1`、0 失败、0 跳过，六项检查全部通过：举报记录持久化、鉴权下载与匿名 `401`、图片缩略图及原图预览、音视频解码暂停、系统另存为字节一致、退群后举报保留且未缓存附件为 `403` 并显示错误。
- 最终非敏感证据保存在 `tmp-android-report-media-results-20261029/android11`，报告中的保存文件为 37 字节，SHA-256 与服务端附件一致；测试账号、群组、消息、举报和附件均按约定保留，没有清理业务数据。
- Android 15 `emulator-5556` 本轮重跑时受到模拟器系统级 ANR 影响，不能把该次启动失败计为产品失败或通过；此前同一真实流程的完整六项报告仍保留在 `tmp-android-report-media-results-20261015/local`，本轮 Android 11 结果用于确认当前代码和 DocumentsUI 轮询修复后的闭环。Google/Passkey、FCM、外部 AI/媒体供应商、OSS/R2 等外部条件仍不以本地结果替代。

## Android 15 社交与聊天专项收口（2026-10-30）

- 为聊天输入框补充稳定的 `native-chat-input` 语义标签。聊天和评论继续共用 `NativeMentionTextField`，只是测试与无障碍定位不再依赖可能未暴露的占位文字，不改变输入、提及候选或发送逻辑。
- 使用本地 Docker API、MySQL、Redis 和 Android 15 `emulator-5556` 的独立测试包完成 `NativeLocalMainSessionTest` `1/1`、`NativeLocalSocialTest` `1/1`，均为 0 失败、0 跳过。社交专项的 7 个检查点全部通过：好友申请方向与通知已读、真实 MainActivity 发送、Socket 对端收消息、服务端持久化和自动已读、聊天搜索定位、非成员历史/上下文/搜索隔离、拉黑后现有 Socket 拒绝及解除后重新同意。
- 首轮社交专项失败原因是测试依赖 `hasText("输入消息…")`，当前 Compose 语义树没有把共享输入框占位文字暴露给该匹配器；未将失败改写为通过，改用稳定标签后重新运行并通过。非敏感报告和三张现场截图保存在 `tmp-android-social-results-20261030`；测试账号、好友关系、会话、消息和通知按约定保留，报告标记 `testDataRemoved=false`、`productionTested=false`。
- 测试结束后已卸载独立本地包、清空 Android 15 的 `3000/3001` ADB reverse 并停止本地 Web；随后重新构建并安装默认生产地址 Debug 包，BuildConfig 确认为 `https://5200918.xyz/api` / `https://5200918.xyz`，冷启动无 FATAL、ANR、输入超时或 WebView 错误。本轮源码/文档修改已完成静态差异检查，仍不把本地结果扩大为 Google/Passkey 成功流程、FCM 到达、生产 WebRTC、外部 AI/媒体供应商或 OSS/R2 的真实验收。

## Android 15 内容主流程复验（2026-10-30）

- 使用包含最新聊天输入语义标签的独立本地测试包，在 Android 15 `emulator-5556` 通过 `NativeLocalContentSuiteTest` `3/3`，0 失败、0 跳过，耗时约 48.5 秒。主会话 6 个检查点、合集 9 个检查点、富文本 8 个检查点全部通过。
- 合集专项实际覆盖创建、箭头排序持久化、编辑、增删文章、私有/登录可见/公开权限、订阅/取消订阅/重复订阅、删除合集不删除文章和拒绝会话恢复；富文本专项覆盖 Android 输入任务列表、撤销/重做、代码语言与桥接插入、复杂 HTML 保存重开、代码/表格/任务预览和无修改预览不污染草稿状态。
- 非敏感证据保存在 `tmp-android-content-suite-results-20261030`，本轮账号、文章、合集和审计记录保留，未测试生产数据。测试结束后已卸载独立包、清空 ADB reverse、停止本地 Web，并重新安装默认生产地址 Debug 包；BuildConfig 为 `https://5200918.xyz/api` / `https://5200918.xyz`，冷启动没有 FATAL、ANR 或 WebView 错误。

## Android 11 内容主流程复验（2026-10-30）

- 使用同一最新源码和独立本地测试包，在 Android 11 `emulator-5562` 通过 `NativeLocalContentSuiteTest` `3/3`，0 失败、0 跳过，耗时约 54.6 秒；主会话、合集和富文本 HTML/任务/代码/预览链路均完成真实 MainActivity 与本地 API 验证。
- 本轮测试前发现设备残留的旧默认测试 APK 占用 DocumentsProvider authority，已只卸载旧测试 APK 后重新安装当前测试 APK；这属于设备测试环境冲突，不是产品失败。报告保存在 `tmp-android-content-suite-results-20261030/android11`，测试账号、文章和合集保留，未清除业务数据。
- 测试结束后已清空 Android 11 的 ADB reverse、卸载独立测试包并停止本地 Web；重新安装默认生产地址 Debug 包，BuildConfig 为 `https://5200918.xyz/api` / `https://5200918.xyz`，冷启动日志没有 FATAL、ANR、输入超时或 WebView 错误。

## Android 移动端信息架构初版与发现命名（2026-10-30）

### 本轮调整

- 底部高频导航统一为“发现 / 匿名 / 更多 / 消息 / 我的”，默认进入发现页，发现页默认加载文章列表；原有文章、专题、合集深链仍分别保留内部筛选值和返回行为。
- 文章流筛选值内部继续使用 `文章`，以兼容排序、可见性判断和 `/articles` 深链；用户可见的筛选名称改为“发现”，英文显示为 `Discover`，不会改变接口请求或数据范围。
- “更多”集中承载低频入口：专题、合集、站点公告、站内导航、工具中心、问题反馈、意见建议和资源中心；写作、我的文章、订阅、离线阅读、AI 助手及管理员入口按既有登录态和权限分组展示。
- 问题反馈、意见建议继续交给已有页面处理登录门槛；资源中心允许匿名浏览公开资源，积分和兑换等个人操作仍由页面复核会话。

### 验证结果

- `:prototype:compileDebugKotlin` 通过；`:prototype:testDebugUnitTest` 全量 `331/331` 通过；`:prototype:assembleDebug` 通过。文案测试同时确认显示值为 `Discover`，内部路由值仍为 `文章`。
- 当前生产地址 Debug APK 已安装到 Android 15 `emulator-5556` 和 Android 11 `emulator-5562`。两台设备均冷启动进入 `MainActivity`，未发现 `FATAL EXCEPTION`、ANR、输入超时或 WebView 错误。
- Android 15 真实 UI 冒烟确认默认发现页、发现筛选芯片、底部五个入口、更多页新增入口、匿名话题页及返回发现均可见并可操作；新增 `NativeMoreNavigationTest` 设备回归为 `1/1`，覆盖八个入口的显示/滚动和专题、合集、公告、导航、工具、反馈、建议、资源中心的分发回调。测试没有登录、发布、修改账户或写入生产业务数据。

## 匿名话题 Android 真实闭环复验（2026-10-30）

- 使用本地 Docker API、MySQL、Redis 和真实 `MainActivity`，在 Android 11 `emulator-5562` 与 Android 15 `emulator-5556` 各执行 `NativeLocalAnonymousTopicTest` `1/1`，失败、错误和跳过均为 `0`。
- 每台设备的 9 项检查全部通过：创建两个匿名话题并保存创建者身份、公开搜索/排序/分页、页面搜索并打开指定话题、发送正文并服务端回读、点赞并核对计数、multipart 附件元数据、收藏并持久化访客状态、创建者关闭/重开、清除本地身份后用密码恢复创建者身份。
- 本轮创建的话题、消息和附件数据保留，报告标记 `testDataRemoved=false`、`productionTested=false`；当前结果文件位于 `apps/android/prototype/build/outputs/connected_android_test_additional_output/debugAndroidTest/connected/`，XML 结果位于 `apps/android/prototype/build/outputs/androidTest-results/connected/debug/`。测试期间的 ADB reverse 已移除。
- 本轮同步确认底部导航对外显示为“发现 / 匿名 / 更多 / 消息 / 我的”，文章流筛选对外显示为“发现”（英文 `Discover`），内部 `文章` 模式值和旧路由保持不变。Google/Passkey、FCM、生产 WebRTC、外部 AI/媒体供应商以及 OSS/R2 仍需各自的外部条件验收。

## 离线内容与媒体缓存双设备复验（2026-10-30）

- 使用当前源码在 Android 11 `emulator-5562` 和 Android 15 `emulator-5556` 各执行 `NativeOfflinePersistenceTest` `9/9`，失败、错误和跳过均为 `0`。
- 实际覆盖文章、专题和合集保存后无网络读取，媒体缓存读取与 WebView 拦截，账号隔离，20 条并发保存，旧版中断原子写恢复，媒体缓存容量淘汰，以及超限下载不留下残缺文件且不向外部媒体发送站内令牌。
- 该专项使用设备内 MockWebServer 和隔离文件目录，不访问生产 API、不修改业务数据库；测试结束后夹具目录已清理。该结果证明当前本地离线存储/媒体缓存逻辑闭环，不替代实体网络切换、生产媒体源和 OSS/R2 远端恢复验收。

## 当前源码 JVM 与覆盖审计复核（2026-10-30）

- 在 JDK 17 下重新执行 `:prototype:testDebugUnitTest --no-daemon`，63 份 XML 共 `331/331`，失败、错误和跳过均为 `0`。
- 同轮静态审计为 PC 用户路由 `70/70`、后台入口 `24/24`、PC API 模块 `27/27`，API 结果为 `388` 个精确/跨模块匹配、`21` 个有意别名、`11` 个动态/解析器候选、`0` 个确认缺失。
- 这些结果确认当前源码没有新增的结构映射缺口，但不把外部供应商、生产推送、系统凭据和实体网络条件擅自标为已通过；对应边界继续保留在“当前剩余外部验收门槛”。

## Google OAuth 回调隔离双设备复验（2026-10-30）

- 使用本地 API `http://127.0.0.1:39871` 和隔离回调夹具，在 Android 11 `emulator-5562` 与 Android 15 `emulator-5556` 各执行 `NativeOAuthCallbackDeviceTest` `2/2`，合计 `4/4`，失败、错误和跳过均为 `0`。
- 测试覆盖授权成功回调直接进入首页且不短暂显示登录表单，以及授权拒绝回调返回登录页并展示供应商错误。成功回调期间使用独立 `oauthProcessing` 状态承接跳转，不把中间认证页面作为首页过渡画面。
- 该轮是回调状态机与页面路由的隔离验证，不等于真实 Google 授权、真实账号绑定或生产 OAuth 凭据验收；真实 Google、Passkey、FCM 到达、生产 WebRTC、外部 AI/媒体供应商和 OSS/R2 仍需各自的外部条件。

## Android 15 后台配置专项当前源码复验（2026-11-02）

- 在 Android 15 `emulator-5554` 使用当前源码和设备内隔离 MockWebServer，分别执行 `NativeAdminOperationsTest` `17/17`、`NativeAdminBackupTest` `15/15`、`NativeAdminSecurityDeviceTest` `24/24`、`NativeAdminSettingsDeviceTest` `17/17`，合计 `73/73`，失败、错误和跳过均为 `0`。
- 运营与质量专项覆盖告警确认/解决、失败重试、压测参数与运行详情、恢复演练阻塞、审计策略、权限撤销和浏览器验收状态；备份专项覆盖数据库/媒体策略、分页筛选、批量删除、恢复预检/重试、媒体任务轮询和权限丢失；安全与站点设置专项覆盖普通管理员只读边界、超级管理员配置保存、敏感字段清理、失败恢复、角色/分类/标签/背景配置和账号切换隔离。
- 该轮验证的是当前原生页面、请求边界、权限状态和失败恢复，不写入线上数据库，也不把隔离夹具结果扩大为生产管理员交互、OSS/R2 真实读写或外部服务验收；Google/Passkey 成功凭据、FCM 到达、生产 WebRTC、外部 AI/媒体供应商和 OSS/R2 仍按外部条件单独保留。

## Passkey 无凭据双设备回退复验（2026-11-02）

- 在 Android 11 与 Android 15 上分别执行无已注册 Passkey 的登录回退用例，各为 `1/1`，失败、错误和跳过均为 `0`；Android 15 当前恢复实例为 `emulator-5554`，Android 11 单独复验使用既有 `emulator-5562`。
- 两台设备在系统没有可用凭据时都能回到账号密码登录路径，不会卡在 Passkey 弹窗或崩溃。此前两台设备并行启动时 Android 11 曾在进入登录页前超时，单独重跑后通过，该次启动资源竞争不计为产品失败。
- 本轮只证明“无凭据时的回退”边界，尚未用已注册 Passkey 完成真实成功登录；真实 Google 授权、Passkey 成功凭据、FCM 到达、生产 WebRTC、外部 AI/媒体供应商和 OSS/R2 仍需独立验收。

## Android 15 本地真实会话复验（2026-11-02）

- 在本地 Docker API `http://127.0.0.1:3001`、门户 `http://127.0.0.1:3000` 和 Android 15 `emulator-5554` 上，使用当前源码执行 `NativeLocalMainSessionTest`，结果为 `1/1`，失败、错误和跳过均为 `0`，测试耗时约 12 秒。
- 测试通过真实 `MainActivity` 完成动态注册、密码登录、首次兴趣引导跳过、个人页用户名回显、加密会话文件位置与内容检查，以及 `ActivityScenario.recreate()` 后的登录态恢复。测试账号和会话按既有约定保留，没有清理业务数据。
- 测试后已移除 Android 15 的 `3000/3001` ADB reverse，重新构建并安装默认生产地址 Debug APK；BuildConfig 确认为 `https://5200918.xyz/api` 与 `https://5200918.xyz`，冷启动前台为 `MainActivity`。本轮不扩大为 Google/Passkey 成功凭据、FCM、生产 WebRTC、外部 AI/媒体供应商或 OSS/R2 验收。

## Android 15 双账号社交与聊天复验（2026-11-02）

- 在同一套本地 Docker API/门户和 Android 15 `emulator-5554` 上，使用当前源码执行 `NativeLocalSocialTest`，结果为 `1/1`，失败、错误和跳过均为 `0`，测试耗时约 11.8 秒。
- 真实 MainActivity 与本地数据库/Socket.IO 完成好友申请方向、通知已读、共享会话、双向消息收发、服务器持久化、聊天搜索定位、非成员历史/上下文/搜索隔离，以及拉黑后即时拒绝和解除拉黑后重新建立关系。
- 测试账号、好友关系、会话、消息和通知按既有约定保留；测试后已移除 `3000/3001` ADB reverse，重新构建并安装默认生产地址 Debug APK，BuildConfig 为 `https://5200918.xyz/api` 与 `https://5200918.xyz`，冷启动前台为 `MainActivity`。本轮不扩大为双设备生产通话、FCM 到达或外部服务验收。

## Android 15 AI 助手隔离回归（2026-11-02）

- 使用设备内 MockWebServer 和当前源码在 Android 15 `emulator-5554` 执行 `NativeAiAssistantDeviceTest`，两项用例均通过，结果为 `2/2`，失败、错误和跳过均为 `0`。
- 真实 Compose 页面覆盖站内问答发送与回答展示、受控工具列表，以及“描述文章 → 生成草稿预览 → 点击确认后写入”的确认边界；接口请求全部由隔离夹具响应，不调用外部 AI 模型，不写入真实文章或账号数据。
- 测试后已停止设备内 MockWebServer，重新构建并安装默认生产地址 Debug APK；BuildConfig 确认为 `https://5200918.xyz/api` 与 `https://5200918.xyz`，冷启动前台为 `MainActivity`。真实供应商问答、OCR、语音转文字和图片生成仍需对应模型或外部服务配置后验收。

## Android 15 内容生产链路复验（2026-11-02）

- 在本地 Docker API/门户和 Android 15 `emulator-5554` 上执行 `NativeLocalContentSuiteTest`：合集与富文本用例共 `2/2` 执行通过，失败、错误均为 `0`；其中会话创建用例因设备已有本地来源会话按设计跳过 `1` 项，不计为失败。
- 合集用例实际覆盖创建、文章收录排序、编辑增删、私密/登录可见/公开权限、订阅/取消订阅、重复订阅、删除合集不删除文章及失效会话恢复；富文本用例覆盖任务列表拆分、撤销/重做、代码块与复杂 HTML 保存后重开、预览和正文回显。
- 测试数据和账号按既有约定保留；测试后移除 `3000/3001` ADB reverse，重新构建并安装默认生产地址 Debug APK，BuildConfig 为 `https://5200918.xyz/api` 与 `https://5200918.xyz`，冷启动前台为 `MainActivity`。真实账号发布、附件上传及生产文章写入仍需单独验收。

## Android 15 文章定时发布真实生命周期复验（2026-11-02）

- 在本地 Docker API/门户和 Android 15 `emulator-5554` 上执行 `NativeLocalArticleScheduleTest`，结果为 `1/1`，失败、错误和跳过均为 `0`，耗时约 262 秒。
- 通过真实编辑器核对日期选择器取消、仅下线时间校验、合法发布时间/下线时间保存、Activity 重开回显、清除计划，以及服务端自然任务触发发布和下线；测试没有修改系统时间、数据库时间或手动调用生命周期接口。
- 私有测试文章和审计证据按既有约定保留；测试后移除 `3000/3001` ADB reverse，重新构建并安装默认生产地址 Debug APK，BuildConfig 为 `https://5200918.xyz/api` 与 `https://5200918.xyz`，冷启动前台为 `MainActivity`。本轮不扩大为生产文章或外部服务验收。

## Android 15 文章附件本地真实 API 复验（2026-11-02）

- 在本地 Docker API/门户和 Android 15 `emulator-5554` 上执行 `NativeLocalArticleAttachmentTest`，结果为 `1/1`，失败、错误和跳过均为 `0`。
- 使用保留的本地测试账号上传图片、文本和 WAV 音频，核对服务端附件类型、文章保存后重新读取、带登录令牌下载原始字节，以及未登录下载返回 `404`；同时在 Android `MediaStore.Downloads` 中准备了图片和文本文件供系统选择器链路继续使用。
- 测试文章、附件、系统下载目录文件和报告按既有约定保留；测试后移除 `3000/3001` ADB reverse，重新构建并安装默认生产地址 Debug APK，BuildConfig 为 `https://5200918.xyz/api` 与 `https://5200918.xyz`，冷启动前台为 `MainActivity`。OSS/R2 远端存储和生产账号上传仍需外部条件验收。

## Android 15 本地隐私与安全凭据复验（2026-11-02）

- 本地 API 使用现有的专用测试密钥覆盖配置重建，仅作用于 Docker 项目 `lingxi_portal` 的 `hlovet-api`；根 `.env`、生产服务器、数据库/Redis 卷和线上配置均未修改。`/health/ready` 返回 `200`，数据库和 Redis 检查均为 `ok`。
- 在 Android 15 `emulator-5554` 使用显式本地 API/门户地址构建并安装测试 APK，`NativeLocalPrivacyDeviceTest` 完整运行 `2/2`，`NativeLocalMainPrivacyTest` 运行 `1/1`，失败、错误和跳过均为 `0`。真实 Compose 页面覆盖密码验证错误提示、密码验证后修改邮箱/密码并保持当前会话、TOTP 绑定、六位验证码、恢复码和解除双因素认证。
- TOTP 流程最初因 API 缺少 `BACKUP_ENCRYPTION_KEY` 而无法继续；加载本地专用密钥后单测和整类复跑均通过，确认问题是测试环境密钥缺失，不是验证弹窗关闭逻辑。该密钥文件保存在已忽略的 `output/android/local-api-testing/credential.env`，后续本地 Compose 重建必须继续复用，不能轮换，否则已有本地加密测试数据可能无法读取。
- 测试结束后已移除 Android 15 的 `3000/3001` ADB reverse，并恢复安装默认生产地址 Debug APK；正式 BuildConfig 为 `https://5200918.xyz/api` 与 `https://5200918.xyz`。本轮没有清理测试账号、审计记录、TOTP 测试数据或历史证据。

## Android 多语言与发现入口收口（2026-11-03）

- 发现页底部导航和文章流筛选继续对外显示“发现”（英文 `Discover`），内部仍保留 `文章` 模式值，以兼容既有排序、可见性判断和 `/articles` 深链；“文章管理”等业务页面名称不做语义替换。
- 修正 Android 安装包管理接口的上传失败、请求失败和响应格式错误兜底，英文界面不再直接显示中文错误；举报队列的“评论举报/文章举报”来源名称也统一复用当前语言文案。
- `:prototype:compileDebugKotlin`、`:prototype:testDebugUnitTest`、`:prototype:assembleDebug` 全部通过；JVM 单元测试为 `333/333`，失败、错误和跳过均为 `0`。路由对齐为 `70/70`，后台入口对齐为 `24/24`，API 对齐审计为 `27/27` 模块、`0` 个确认缺失；`git diff --check` 通过。

## Android 英文兜底与发现文案复核（2026-11-03）

- 补齐认证、AI、文章、社区、发现、专题、资源、举报、搜索、社交、模板、个人资料、离线和预览接口的默认错误与空数据文案；英文界面使用英文兜底，中文界面继续使用中文，不改 API 路径、状态值、发现内部 `文章` 模式值或文章业务名称。
- 发现页底部导航和文章流筛选继续显示“发现 / Discover”；文章详情、文章管理、统计和举报等上下文仍保留“文章 / Article(s)”，避免把内容类型误改成导航名称。
- 本轮重新执行 `:prototype:compileDebugKotlin`、`:prototype:testDebugUnitTest`、`:prototype:assembleDebug`，构建成功，JVM 单元测试保持 `333/333`；路由对齐 `70/70`、后台入口 `24/24`、API 对齐审计 `27/27`，`git diff --check` 通过。

## Android 发现标题双设备冷启动复验（2026-11-03）

- 发现页列表标题原先在英文界面仍显示 `Articles`，与底部导航和筛选芯片的 `Discover` 不一致；现已统一发现流展示标题为“发现 / Discover”。内部 `文章` 模式值、搜索结果中的文章类型、文章详情与文章管理名称保持不变。
- 重新构建并安装 Debug APK 到 Android 15 `emulator-5554` 和 Android 11 `emulator-5562`，两台设备冷启动后前台均为 `MainActivity`；UI 自动化树均出现发现页标题、发现筛选和底部 `Discover`，不再出现发现流标题 `Articles`，没有清除应用数据。
- 本轮静态和构建验证为：JVM `333/333`（63 个 XML，失败/错误/跳过均为 `0`）、PC 路由 `70/70`、后台入口 `24/24`、API 对齐 `27/27` 且确认缺失 `0`；`git diff --check` 通过。

## Android 文章跨日期定时计划双设备复验（2026-11-03）

- 在本地 Docker API/门户和真实编辑器中，新增跨日期专项 `realSchedulePersistsAcrossLocalDate`；Android 15 `emulator-5554` 与 Android 11 `emulator-5562` 各为 `1/1`，失败、错误和跳过均为 `0`，耗时分别约 28 秒和 32 秒。
- 测试实际选择设备本地“明天”的发布时间和下线时间，直接核对服务端 UTC 入库值、计划列表的本地时间显示、Activity 完全重开后的日期/分钟回显，并清除两个时间后核对服务端计划和列表均已取消；未修改系统时间、数据库时钟或手动触发生命周期。
- 本地 refresh token 失效时，专项通过正常注册接口创建独立普通读者夹具；不使用管理员权限、不绕过认证、不删除既有文章和账号。跨日期测试文章与报告按既有约定保留，证据文件为 `tmp-native-local-article-schedule-cross-date-android15-20261103-final.txt` 和 `tmp-native-local-article-schedule-cross-date-android11-20261103-final.txt`。

## Android 系统文件输入测试 authority 隔离复验（2026-11-03）

- 测试 APK 的 FileProvider authority 改为使用 `${applicationId}.editor-files`，测试 Activity 和 URI 构造同步依据当前测试包名生成，避免多套 AndroidTest 包在同一设备上使用固定 authority 时发生冲突；合并 Manifest 已核对为 `xyz.hlovet.portal.localtest.test.editor-files`。
- 使用 Android 15 `emulator-5556` 以本地测试包构建并安装成功；普通文字系统粘贴用例 `1/1` 通过，确认正文中的尖括号会按编辑器规则转义且不会误触发文件上传。图片剪贴板用例因宿主共享剪贴板将图片 MIME 替换为 `text/plain`，按测试设计标记为环境不可验证；系统菜单/跨窗口拖放用例因外部窗口抢占焦点未形成有效结果，不能扩大表述为通过。
- 验证结束后已卸载本地测试包，重新构建并安装默认生产地址 Debug APK 到在线模拟器；`xyz.hlovet.portal.prototype/.MainActivity` 可冷启动，未清理业务数据或既有 `tmp-*` 证据。

## Android 系统文件输入四项闭环复验（2026-11-03）

- 在暂时关闭 Android 15 `emulator-5556` 的宿主剪贴板共享后，使用当前 authority 隔离修复重新执行四个定向用例，结果为 `4/4`，失败、错误和跳过均为 `0`：图片剪贴板按真实字节上传、系统长按粘贴菜单、普通文字粘贴、跨窗口拖放临时只读授权与释放。
- 图片用例核对 PNG MIME、服务端接收字节、64×32 图像尺寸和旧 URI grant 回收；拖放用例核对跨 UID 读取权限、禁止写权限、消费完成后的释放以及文件内容。测试没有派发伪造 DOM paste/drop 事件，也没有写入真实文章或账号数据。
- 测试完成后已恢复模拟器原来的宿主剪贴板共享开关，关闭扩展控制窗口，卸载本地测试包，重新构建并安装默认生产地址 Debug APK；两台在线模拟器的生产包均保持 `xyz.hlovet.portal.prototype`，未清理业务数据或历史 `tmp-*` 证据。

## Android 最新推送版本覆盖回归（2026-11-03）

- 在提交 `d3520fa` 后重新执行 `:prototype:testDebugUnitTest --no-daemon`，63 个 XML 共 `333/333`，失败、错误和跳过均为 `0`，Gradle 构建成功。
- 当前源码覆盖审计再次通过：PC 用户路由 `70/70`、后台入口 `24/24`，PC API 模块 `27/27`；API 结果为 `388` 个精确/跨模块匹配、`21` 个有意别名、`11` 个动态/解析器候选、`0` 个确认缺失。
- `git diff --check` 通过。该回归确认最新推送没有引入 JVM 或静态覆盖回退；Google/Passkey 成功凭据、FCM 到达、生产 WebRTC、外部 AI/媒体供应商和 OSS/R2 仍按外部条件表单独验收。

## Android 统一卡片背景配置复核（2026-11-03）

- 修复 MainActivity 历史 `Card` 适配层：未指定背景或显式使用站点默认 `surface` 的卡片现在统一读取 `HlovetUi.glassFallback`，因此首页、发现流及复用旧卡片的页面会跟随账号卡片透明度；专题强调色、提示色等明确背景仍保持原有层级。
- 新增 `resolveNativeCardContainerColor` 纯函数测试，覆盖默认背景、站点 surface 和明确强调色三种分支；`NativeI18nTest` 与 `NativeRouteNormalizationTest` 定向测试通过，完整 `:prototype:testDebugUnitTest` 通过，JVM 结果仍为 `333/333`。
- `:prototype:assembleDebug`、PC 路由 `70/70`、后台入口 `24/24`、API 对齐 `27/27` 均通过，`git diff --check` 通过；本次未改 API、路由、文章内部模式值或业务数据。

## Android 筛选芯片样式统一复核（2026-11-03）

- 新增 `HlovetUi.filterChipColors()` 共享选中色板，并将群聊管理、反馈管理、积分调整、群聊创建和专题编辑中仍使用 Material 默认边框/选中色的筛选芯片改为无边框统一样式；筛选值、状态更新和接口请求逻辑保持不变。
- 当前 Material 3 依赖只提供筛选芯片的选中颜色参数，因此普通/禁用态继续由统一主题提供，避免为了样式升级依赖版本或改变其它组件行为。
- `:prototype:testDebugUnitTest`、`:prototype:assembleDebug`、PC 路由 `70/70`、后台入口 `24/24`、API 对齐 `27/27` 均通过，`git diff --check` 通过；本轮没有写入业务数据。

## Android 剩余筛选芯片收口复核（2026-11-03）

- 举报评论、举报文章、聊天举报、AI 对话历史、AI 草稿标签、AI 图片尺寸、群聊页签、人员页签和个人外观选择中的筛选芯片已补齐无边框处理；通用控件改用 `HlovetUi.filterChipColors()`，群聊/人员/外观的既有强调色继续保留。
- 发现页继续以“发现 / Discover”作为用户可见入口，内部 `文章` 模式值、文章排序、`/articles` 深链和文章管理页面名称保持不变；本轮没有修改筛选、排序、权限或请求参数。
- `:prototype:testDebugUnitTest` 全量 `333/333`、`:prototype:assembleDebug`、PC 路由 `70/70`、后台入口 `24/24`、API 对齐 `27/27` 均通过；Debug 包已增量安装到 Android 15 `emulator-5556` 和 Android 11 `emulator-5562` 并冷启动到 `MainActivity`，未清除应用数据。

## Android 双设备公开导航复验（2026-11-03）

- 使用同一生产地址 Debug 包在 Android 15 `emulator-5556` 和 Android 11 `emulator-5562` 逐项点击底部“发现 / 匿名 / 更多 / 消息 / 我的”，两台设备均完成页面切换并保持 `MainActivity` 前台；未登录入口按设计显示登录门槛，没有执行业务写操作。
- Android 15 English 页面显示 `Discover / Anonymous / More / Messages / Profile`；“更多”页可见 `Announcements / Tools / Navigation`。Android 11 中文页面显示“发现 / 匿名 / 更多 / 消息 / 我的”；“更多”页可见“公告 / 工具 / 导航”和登录提示。发现页筛选对外显示 `Discover`，没有回退为 `Articles`。
- 本轮未清除应用数据、未改账号或业务记录；该结果关闭的是公开导航和多语言入口的设备回归，不替代登录后写操作、Google/Passkey、FCM、双设备生产通话、外部 AI/媒体供应商或 OSS/R2 验收。

## Android 发现与匿名信息流布局收口（2026-11-05）

- 发现页和匿名话题页统一为信息流布局：首行只保留搜索框与筛选入口，下面由文章/话题列表独立占满剩余高度并滚动；发现页默认展示文章，匿名页保留搜索、排序和权限筛选，筛选状态用入口标记提示，不再让筛选控件挤占列表区域。
- 两个信息流均保留接近列表底部自动请求下一页的分页逻辑；发现文章行补充稳定语义标签，便于真实 UI 回归验证滚动后是否加载第二页。原有路由、筛选参数、文章权限和匿名话题业务逻辑未改变。
- 已提交 `NativeLocalSubscriptionFeedTest.discoverFeedKeepsSearchFilterRowAndLoadsNextPage`，覆盖公开文章分页、发现页搜索/筛选行、独立列表和触底懒加载；测试数据按专项约定保留，不清理服务端记录。
- 最新 Debug APK 已增量安装到 Android 15 `emulator-5560` 和 Android 11 `emulator-5562`，两台设备冷启动后均显示发现页搜索、筛选和可滚动列表；切换匿名页后均显示匿名搜索、筛选和发起入口。未清除应用数据，设备现场 XML 保留在 `apps/android/tmp-current-*`。
- `:prototype:compileDebugAndroidTestKotlin`、`:prototype:testDebugUnitTest`、`:prototype:assembleDebug` 通过；PC 路由 `70/70`、后台入口 `24/24`、API 对齐审计 `27/27`（388 个精确/跨模块匹配、21 个有意别名、0 个确认缺失）和 `git diff --check` 通过。真实 AndroidTest 本轮未执行：Docker Linux 引擎管道不可用，`127.0.0.1:3001/health/ready` 连接被拒绝，因此不能把本地 API 分页和模拟器交互写成已通过。

## Android 发现与匿名信息流设备回归（2026-11-06）

- 使用 `previewApiBaseUrl=http://127.0.0.1:39871` 的设备内 MockWebServer 变体，在 Android 11 `emulator-5562` 和 Android 15 `emulator-5560` 实际执行 `NativeDiscoverAnonymousLayoutDeviceTest`；两台设备各 `2/2` 通过，失败、错误和跳过均为 `0`。
- 回归覆盖发现页和匿名页的首行搜索框、右侧筛选入口、独立列表滚动，以及滚动接近底部后自动追加第二页；测试使用设备内固定夹具，不访问生产 API、不写入业务数据。
- `:prototype:testDebugUnitTest`、`:prototype:assembleDebug`、专用 `:prototype:connectedDebugAndroidTest` 和 `git diff --check` 均通过。普通生产地址变体的同名设备测试按保护规则跳过，不能把它误报为本地夹具测试结果。

## Android 个人阅读集合信息流回归（2026-11-06）

- 个人中心的稍后读、历史、收藏和赞过统一为页签加逐条文章信息流；文章行独立回收，阅读历史保留单条删除与清空操作，稍后读支持直接移除；列表接近底部时自动请求下一页，不再依赖手动加载按钮。
- 使用设备内 MockWebServer 执行 `NativeAccountReadingDeviceTest`，Android 11 与 Android 15 各 `1/1` 通过，失败、错误和跳过均为 `0`；回归覆盖阅读集合页签切换、逐条文章展示、历史接口切换和触底自动追加第二页。
- 测试使用固定夹具，不访问生产 API、不写入真实文章或账号数据；`:prototype:testDebugUnitTest`、`:prototype:assembleDebug` 与 `git diff --check` 通过。本轮未扩大为生产账号阅读集合或外部服务验收。

## Android 离线详情快速打开回归（2026-11-06）

- 修复从离线列表打开文章、专题或合集时仍先请求在线详情的问题：离线入口现在显式传递 `offlineOnly`，文章详情直接使用已保存正文，专题/合集详情直接使用已保存文章清单；媒体继续通过账号与服务器来源隔离的本地缓存读取，不触发在线刷新。
- 新增 `NativeOfflineDetailDeviceTest`，在 Android 11 与 Android 15 的设备内 MockWebServer 构建中各 `2/2` 通过，失败、错误和跳过均为 `0`；文章和专题详情均确认离线提示、原生标题/收录文章标题可见，夹具请求数为 `0`。
- 本轮不扩展为物理断网、生产账号或外部媒体服务验收；线上文章权限、评论和互动在离线模式下继续按设计禁用。设备内夹具只在 `127.0.0.1:39871` 运行。

## Android 全站搜索设备回环复验（2026-11-09）

- 新增 `NativeSearchDeviceTest`，使用设备内 `127.0.0.1:39871` MockWebServer 在 Android 11 `emulator-5554` 和 Android 15 `emulator-5556` 各执行 `2/2`，失败、错误和跳过均为 `0`。
- 回归覆盖公开全站搜索文章结果点击分发、列表底部翻页后回到第二页文章、用户/专题范围切换，以及文章分类和最新排序参数均传入真实 `NativeSearchApi` 请求；夹具不访问生产 API、不写入业务数据。
- 搜索列表增加稳定语义标签，懒列表翻页后按总数与页大小兜底推导页数，兼容旧响应缺少 `totalPages` 的情况。`:prototype:testDebugUnitTest`、`:prototype:compileDebugKotlin`、`:prototype:compileDebugAndroidTestKotlin` 和 `git diff --check` 均通过。

## Android 匿名信息流请求代际保护（2026-11-10）

- 匿名话题列表现在为每次搜索、排序、可见性筛选和分页请求登记代际；新条件开始时立即清除旧结果，旧条件的异步回包不会覆盖当前列表，也不会错误关闭新请求的加载状态。触底分页仍保持同一代际内的串行追加和稳定编号去重。
- 新增 `NativeRequestGeneration` 及 `NativeRequestGenerationTest`，覆盖新请求使旧回包失效、当前请求保持有效两个边界；未改变匿名话题接口参数、权限判断、详情刷新或业务数据。
- 本轮验证：`:prototype:testDebugUnitTest`、`:prototype:compileDebugAndroidTestKotlin`、`:prototype:assembleDebug` 和 `git diff --check` 均通过。未执行真实 API/生产账号写操作；设备信息流夹具回归仍以 2026-11-06 记录为准。

## Android 全站搜索请求代际保护（2026-11-10）

- 全站搜索复用请求代际保护：关键词、范围、排序、分类或页码变化后，只有当前条件的回包可以更新结果、错误状态和搜索记录；旧请求结束时不会误关闭新请求的加载状态。
- 该修复与发现/匿名信息流共用 `NativeRequestGeneration`，不改变搜索范围、排序参数、分页协议或结果跳转行为。
- 本轮追加修改后重新执行 `:prototype:testDebugUnitTest`、`:prototype:compileDebugAndroidTestKotlin`、`:prototype:assembleDebug`、PC 路由/API 审计和 `git diff --check`；`NativeSearchDeviceTest` 在 4 台在线模拟器上共 `8/8` 通过，0 失败、0 跳过，覆盖文章点击分发、第二页、范围、分类和排序参数。夹具只运行设备内 MockWebServer，不执行真实生产搜索写操作；测试结束后已恢复默认生产地址 Debug APK 并增量安装到在线模拟器。

## Android 门户内容请求代际保护（2026-11-10）

- 站内导航和工具中心刷新、模式切换及账号切换现在使用请求代际保护；只有当前模式和会话的门户内容、工具偏好和错误状态可以更新页面，旧回包不会覆盖新内容或提前结束加载状态。
- 该行为复用 `NativeRequestGeneration`，不改变门户分类、工具收藏、首页快捷方式和真实接口参数。
- 本轮验证以完整 JVM 单测、AndroidTest 编译、Debug 构建、PC 路由/API 审计和 `git diff --check` 为准；未执行门户生产写操作。

## Android 发现与匿名信息流竞态及分页错误处理（2026-11-10）

- 发现页在上一组请求尚未完成时允许立即切换筛选；请求编号继续隔离旧回包，旧条件不会阻塞新条件，也不会在新结果渲染后覆盖文章列表。
- 发现页和匿名话题页的触底分页失败后停止自动循环重试，保留当前内容并显示明确的“重试”操作；首屏失败和追加失败使用独立列表错误状态，不再与详情或编辑弹窗错误混用。
- 新增设备回归场景 `discoverFilterReplacesSlowPreviousRequest`，使用延迟的推荐请求和先完成的最新请求验证筛选乱序保护；既有搜索分页、筛选重置和匿名分页场景继续保留。
- `:prototype:compileDebugAndroidTestKotlin`、`:prototype:testDebugUnitTest`、`:prototype:assembleDebug` 通过；设备内 MockWebServer 回归在 Android 11（`emulator-5554`）和 Android 16（`emulator-5566`）各 `4/4` 通过，未访问生产 API、未写入业务数据。`git diff --check` 通过。

## Android 发现与匿名信息流单设备直接回归（2026-11-12）

- 使用隔离测试包 `xyz.hlovet.portal.paritytest` 和测试包 `xyz.hlovet.portal.paritytest.test`，在 Android 设备 `emulator-5554` 上直接执行 `NativeDiscoverAnonymousLayoutDeviceTest`，结果为 `4/4` 通过，失败、错误和跳过均为 `0`。
- 回归覆盖发现页搜索与分页、发现页筛选切换、慢请求与新请求竞态隔离，以及匿名话题搜索、筛选和分页；MockWebServer 运行在设备内 `127.0.0.1:39871`，没有访问生产环境，也没有写入业务数据。
- 强制重跑 `:prototype:testDebugUnitTest --rerun-tasks --no-daemon --console=plain` 构建成功；测试 XML 汇总为 `365/365`，失败、错误和跳过均为 `0`。PC 用户路由、后台入口和 API 对齐审计的既有结果保持有效，`git diff --check` 通过。

## Android 离线详情、首页推荐与个人阅读集合单设备回归（2026-11-12）

- 使用隔离测试包 `xyz.hlovet.portal.paritytest` 和测试包 `xyz.hlovet.portal.paritytest.test`，在 Android 设备 `emulator-5554` 上执行 `NativeOfflineDetailDeviceTest`、`NativeHomeRecommendationLayoutDeviceTest` 与 `NativeAccountReadingDeviceTest`，共 `4/4` 通过，失败、错误和跳过均为 `0`。
- 回归覆盖离线文章和专题直接打开且不发起网络请求：首页推荐列表接近底部自动追加下一页并保留首条文章；个人中心稍后读/历史页签切换、逐条文章展示和触底分页。夹具均在设备内 `127.0.0.1:39871` 提供，不访问生产 API、不写入业务数据。
- 本轮为设备内 MockWebServer 隔离验收，不能替代物理断网、生产账号、真实媒体缓存或线上接口验收；既有 `365/365` JVM 单测、路由/API 静态审计和 `git diff --check` 结果保持有效。

## Android 集成管理与公告阅读单设备回归（2026-11-12）

- 使用同一隔离测试包在 `emulator-5554` 执行 `NativeIntegrationsDeviceTest` 和 `NativeAnnouncementsReadDeviceTest`，共 `18/18` 通过，失败、错误和跳过均为 `0`。
- 集成管理覆盖令牌/通道读取故障隔离与恢复、令牌创建和撤销重试、日期校验、通道验证码重试及账号切换时丢弃迟到结果；公告阅读覆盖延迟列表与详情竞态、已读状态保持、深链不可用、临时失败显式重试、英文错误和账号切换隔离。
- 所有请求由设备内 `127.0.0.1:39871` MockWebServer 处理，未联系外部通道或生产 API，也未改动线上账号、凭据或公告数据。

## Android 搜索与推荐反馈单设备回归（2026-11-12）

- 使用隔离测试包 `xyz.hlovet.portal.paritytest` 和 `xyz.hlovet.portal.paritytest.test`，在 `emulator-5554` 上直接执行 `NativeSearchDeviceTest` 与 `NativeRecommendationFeedbackDeviceTest`，共 `4/4` 通过，失败、错误和跳过均为 `0`。
- 搜索回归覆盖公开文章结果点击分发、第二页分页、用户/专题范围切换，以及文章分类和最新排序参数传递；推荐反馈回归覆盖单条恢复后从列表移除、成功提示、专题筛选和当前类型批量清理。
- 所有请求由设备内 `127.0.0.1:39871` MockWebServer 处理，未访问生产 API、Google 或外部服务，也没有写入真实账号、文章、推荐反馈或数据库数据。本轮只记录验证文档，没有修改应用代码。

## Android 站点外观与文章编辑回归（2026-11-12）

- 使用隔离测试包和设备内 `127.0.0.1:39871` MockWebServer，定向执行 `NativeSiteAppearanceDeviceTest`、`NativeThemeContentColorDeviceTest` 与 `NativeArticleAppearanceDeviceTest`；本轮 XML 结果覆盖 4 台在线模拟器，每台 `8/8`，合计 `32/32` 通过，失败、错误和跳过均为 `0`。
- 回归覆盖站点外观色板切换、无背景时根页面文字/图标颜色、共享弹窗显式账号色、玻璃卡片默认背景与显式覆盖、阅读器切换后保持滚动位置、文章编辑器初始样式、正文与作者标题预览颜色，以及编辑器选择区、撤销/重做状态在外观变化后的保持。
- 本轮测试仅使用设备内 MockWebServer，不访问生产 API、Google、Passkey、FCM、WebRTC、AI/媒体供应商或 OSS/R2，也没有写入真实账号、文章或数据库数据。Gradle 设备任务成功，现有 `365/365` JVM 单测和既有路由/API 静态审计结果保持有效。

## Android 合集、推荐反馈与更多入口回归收口（2026-11-12）

- 首次在四台在线模拟器并行执行 `NativeCollectionsDeviceTest`、`NativeRecommendationFeedbackDeviceTest` 和 `NativeMoreNavigationTest` 时，Android 11 `HlovetChatRegression11` 仅有两个用例失败：`browseSearchRejectsLatePreviousPage` 等待超时、`publicMoreEntriesDispatchToExpectedTargets` 未及时显示；另外三台设备各 `13/13` 通过。
- 为排除设备并行和前一次测试状态干扰，随后在同一台 `emulator-5562` 上通过 `adb shell am instrument` 顺序执行完整三类用例，结果为 `13/13` 通过，失败、错误和跳过均为 `0`；两个原失败用例单独复跑也分别通过。因此本轮没有发现稳定可复现的源码行为缺陷，不修改应用代码。
- 测试包使用隔离 API 配置和设备内 MockWebServer，未访问生产服务器、未写入真实账号或业务数据；`.dockerignore` 中已有的证据排除规则和 `tmp-*` 现场文件均保持不变。

## Android 文章详情评论分页统一（2026-11-15）

- 文章详情评论接口的 Android 默认分页大小统一为 `10`；设备回归夹具同步使用 10 条首屏评论、`nextCursor=10` 和 `totalThreads=11`，分页定位目标改为首屏末条评论 `article-comment-810`，避免实现与测试仍依赖旧的 20 条分页约定。
- 在 Android 设备 `emulator-5570` 上执行 `NativeOnlineArticleDetailDeviceTest`，通过设备内 `127.0.0.1:39871` MockWebServer 提供隔离响应，最终结果为 `10/10` 通过，失败、错误和跳过均为 `0`。回归覆盖文章详情加载、评论首屏、自动分页、分页失败提示、保留原游标重试及第二页追加。
- 本轮证据只证明原生 Android 客户端与隔离评论分页协议一致，不代表生产 API、真实账号、评论写入或外部服务验收；未执行生产写操作，也未清理既有测试数据。

## Android 专题与合集详情入口及离线边界回归（2026-11-16）

- 专题和合集详情页统一补充可回归的返回入口与站外 RSS 入口语义标识；合集详情的网络失败现在有对应设备夹具覆盖，离线合集与离线专题都明确禁用订阅并保证不发起请求。
- 新增合集详情的在线加载、文章点击回传、订阅失败不遮挡正文、网络失败回退已保存快照、离线订阅禁用及返回/RSS 入口测试；详情专项在 Android 15 模拟器 `emulator-5570` 上使用设备内 `127.0.0.1:39871` MockWebServer 执行 `9/9`，失败、错误和跳过均为 `0`。
- 本轮只验证原生 Android 详情页与隔离夹具的交互边界，不代表生产 API、真实账号订阅、外部 RSS 应用、物理断网或 OSS/R2 验收；没有写入生产业务数据，也没有清理既有测试证据。

## Android 专题与合集真实服务器只读验收（2026-11-16）

- 通过 HTTPS 连接生产服务器执行公开只读检查：`/api/health/ready` 返回 `200`；现有专题“是大飒飒”、合集 `6` 和合集 `4` 的公开详情均返回 `200`，返回的文章数和订阅者统计与页面展示一致；不存在的专题和合集均返回 `404`。本轮没有登录、订阅、发布、删除或其它业务写入。
- 使用真实生产深链接在 Android 15 `emulator-5570` 打开合集 `6`，页面实际显示合集名称、文章/订阅统计、描述、订阅入口、站外 RSS、离线保存入口和 7 条文章列表；返回后重新启动原生应用，发现页搜索/筛选和信息流仍可正常显示。
- 该结果证明生产公开 GET 和一个真实合集详情的读取链路可用，不代表登录后权限、订阅写入、文章互动、物理断网媒体缓存、外部 RSS 应用、OSS/R2、Google/Passkey、FCM、WebRTC 或外部 AI/媒体供应商验收。

## Android 原生文章详情真实服务器回归（2026-11-16）

- 在可用内存 `11.84 GiB` 高于 `8 GiB` 安全线时，使用原生包 `xyz.hlovet.portal.prototype` 在在线设备 `emulator-5554` 连接生产地址 `https://5200918.xyz/api`，打开真实文章 `test260909` 并完成文章详情只读回归。
- 详情页实际读取并显示文章标题“我懒，我不写”、作者“super管理员”、`@admin`、阅读时长、文章统计、正文内容、`Save offline`、`Subscribe`、分类标签、发布时间和更新时间；向下滚动后仍保持在详情页，返回操作回到发现页，发现页搜索入口和 `test260909` 列表内容仍可见。
- 设备日志未发现本次应用相关的 `FATAL EXCEPTION`、`UnknownHost`、SSL 或 IOException 错误。本轮只执行公开只读读取、页面滚动和返回导航，没有登录、评论、订阅、点赞、收藏或其它生产业务写入。
- 文章详情的评论写入、订阅/互动写入、真实媒体缓存与物理断网、OSS/R2、Google、Passkey、FCM、WebRTC、外部 AI/媒体供应商仍未验收；缺少必要外部条件的功能按 PC 端已实现状态保留，不以本轮结果宣称外部服务可用。

## 后续安卓验收边界（2026-11-17）

- 所有依赖后端接口、权限判断、业务数据或持久化结果的测试，必须连接真实服务器执行；设备内 MockWebServer、静态检查、编译和 JVM 单测只能作为客户端实现或协议回归证据，不能替代服务器验收。
- OSS/R2、OCR、语音转文字、图片生成、Google、Passkey、FCM、WebRTC 以及外部 AI/媒体供应商等功能，在缺少对应账号、密钥、设备或网络条件时，只完成与 PC 端一致的功能实现并明确跳过真实供应商验收，不因缺少条件修改业务实现或虚报通过。
- 安卓界面继续按已确定的发现/匿名信息流方向收口：搜索与筛选固定在首行，内容区域连续滚动并懒加载，返回后恢复位置；同时采用主流资讯类移动应用的单手操作、清晰触控目标、稳定底部导航和统一组件样式，保留与 PC 端一致的业务语义。
- 测试前先检查本机可用内存；低于 `8 GiB` 时不运行 Gradle、JVM 或 Instrumentation，避免测试过程触发系统内存回收导致应用退出。恢复到安全线以上后，再按真实服务器、在线设备和外部条件分别执行对应回归。

## 真实服务器公开只读回归脚本（2026-11-17）

- 新增 `apps/android/tools/check-real-server-readonly.mjs`，默认检查 `https://5200918.xyz`，也可以通过 `--base-url` 指定其它站点或 API 根地址；脚本只发送不带认证信息的 `GET` 请求，不执行登录、评论、订阅、点赞、收藏、发布、删除、备份恢复或其它业务写入。
- 脚本先检查 API 存活和就绪状态，再检查站点地图、站点 RSS、中文/英文 Manifest、Service Worker、Android App Links；随后从真实文章、专题和合集列表动态取得 slug/id，继续检查文章详情、文章评论、专题详情、合集详情和合集 RSS，避免依赖过期的固定数据。
- 2026-11-17 本轮实际执行结果：16 项通过、0 项跳过、0 项失败。公开文章列表读取 20 条，公开专题列表读取 1 条，公开合集列表读取 4 条；动态选出的文章详情、评论、专题详情、合集详情和合集 RSS 均返回 HTTP 200。
- 执行命令：`node apps/android/tools/check-real-server-readonly.mjs --base-url https://5200918.xyz`。`--json` 可输出机器可读报告；该脚本的通过结果只代表真实服务器公开 GET 链路正常，不代表登录态权限、业务写入或 OSS/R2、OCR、语音、图片生成、Google、Passkey、FCM、WebRTC、外部 AI/媒体供应商已验收。

## 继续验收记录（2026-11-17）

- 按真实服务器规则重新执行 `node apps/android/tools/check-real-server-readonly.mjs --base-url https://5200918.xyz --json`，公开健康、就绪、分发资源、文章、评论、专题、合集及合集 RSS 共 `16/16` 通过；本轮没有发送登录、评论、订阅、点赞、收藏、发布、删除、备份恢复或其它业务写请求。
- 重新执行 PC/Android 路由和接口对齐审计：PC 用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`，仍为 `0` 个确认缺口。
- 测试前内存门禁读数为 `5.85 GiB`，低于约定的 `8 GiB` 安全线；在线设备 `emulator-5554` 已发现，但本轮没有启动 Gradle、JVM 或 Instrumentation。当前模拟器进程工作集约 `13.07 GiB`，因此不把未执行的设备回归写成通过。
- 本轮结论只更新真实公开 GET 证据；登录态业务闭环、业务写入、最新 APK 安装回归以及缺少外部条件的 OSS/R2、OCR、语音、图片、Google、Passkey、FCM、WebRTC 和外部 AI/媒体供应商验收仍保持未关闭状态。

## Android 更多页离线入口修复与真实服务复核（2026-11-17）

- 更多页将“离线阅读”归入公开入口分组，匿名用户也可以看到并点击进入离线阅读；登录提示仅保留写作、订阅和 AI，避免把不需要登录的离线阅读误标为登录功能。
- `NativeMoreNavigationTest` 增加匿名离线入口存在性、点击分发和 `AccountTarget.Offline` 断言；登录提示改用存在性断言，避免大型玻璃卡片内的文本节点因 Compose 可见区域判断过严造成假失败。Android 15 `HlovetAndroid15` 上定向执行 `NativeMoreNavigationTest#publicMoreEntriesDispatchToExpectedTargets`，结果 `1/1` 通过、0 失败。
- 本轮真实服务器公开只读脚本重新执行，健康、就绪、站点地图、RSS、中英文 Manifest、Service Worker、App Links、文章/评论、专题、合集及合集 RSS 共 `16/16` 通过；没有写入生产数据。
- 前两次增量构建因可用内存跌破 `8 GiB` 安全线而中止。本轮先停止模拟器释放内存，在 JDK 17、显式 SDK 路径、单 worker、无常驻 Gradle daemon 条件下重新构建 `assembleDebug` 与 `assembleAndroidTest`，`BUILD SUCCESSFUL`；构建中最低可用内存约 `14.60 GiB`。随后重启同一模拟器，使用 `adb install -r` 安装主包和测试包并运行定向 instrumentation，未清除应用数据；恢复后内存约 `14.96 GiB`。
- `:prototype:testDebugUnitTest --no-daemon --max-workers=1 --console=plain` 通过，`BUILD SUCCESSFUL`。该结果只代表 JVM 单元测试通过，不替代 Android 设备或服务器联调；服务器侧本轮仅验证公开只读 GET 接口。
- OSS/R2、OCR、语音转文字、图片生成、Google、Passkey、FCM、WebRTC 及外部 AI/媒体供应商仍按“功能已实现、缺少必要条件时跳过供应商闭环测试”处理；本轮不把客户端编译、隔离夹具或公开 GET 结果扩大为外部服务验收。

## Android 发现与匿名信息流真实服务器设备回归（2026-11-17）

- 测试前重新检查本机可用物理内存为 `9.86 GiB`，高于约定的 `8 GiB` 安全线；使用在线设备 `emulator-5554` 和生产地址 `https://5200918.xyz/api` 执行本轮回归。
- 发现页使用真实文章数据完成搜索 `gfjsfdhsdf`、结果点击、文章详情打开、正文滚动、返回后搜索条件和结果恢复；详情实际显示标题、作者、统计、正文、标签、发布时间和订阅入口。
- 匿名页使用真实匿名话题数据完成列表加载、搜索 `1` 的空结果提示、清空搜索后列表恢复、筛选切换为 `Most liked` 后刷新，以及重启应用后重新进入匿名页继续加载。
- 未登录点击创建匿名话题时进入登录门槛，符合当前权限规则；本轮没有执行登录、评论、回复、订阅、点赞、收藏、发布、删除或其它业务写入。
- 本轮结果证明发现/匿名公开读取、搜索、筛选、详情导航和返回恢复在真实服务器上可用；不能扩大为登录态、业务写入、物理断网媒体缓存或外部供应商闭环已通过。OSS/R2、OCR、语音转文字、图片生成、Google、Passkey、FCM、WebRTC 和外部 AI/媒体供应商仍按缺少条件跳过真实供应商验收。

## 继续验收复核（2026-11-17）

- 重新连接真实服务器执行 `node apps/android/tools/check-real-server-readonly.mjs --base-url https://5200918.xyz --json`，公开健康、就绪、站点分发资源、文章、评论、专题、合集及合集 RSS 共 `16/16` 通过；文章列表读取 `20/20`，专题列表读取 `1/20`，合集列表读取 `4/20`，动态选出的详情接口均返回 HTTP `200`。本轮只发送公开 `GET`，没有登录、评论、订阅、点赞、收藏、发布、删除、备份恢复或其它业务写入。
- 重新执行 PC/Android 对齐审计：用户路由 `70/70`、后台入口 `24/24`、API 模块 `27/27`，确认缺失候选仍为 `0`；`git diff --check` 通过。
- 测试前内存门禁读数为 `7.11 GiB`，低于约定的 `8 GiB` 安全线，因此没有启动 Gradle、JVM 或 Instrumentation。`emulator-5554` 仍在线，但当前前台应用不是原生包，不能把设备在线或已安装 APK 误记为本轮设备回归通过。
- 本轮没有修改业务源码、服务器配置、账号、数据库或历史 `tmp-*` 验收材料；登录态业务闭环、写操作、最新 APK 安装回归，以及 OSS/R2、OCR、语音、图片、Google、Passkey、FCM、WebRTC 和外部 AI/媒体供应商验收继续保持未关闭状态，待内存达到安全线后再按既定范围执行。

## 真实服务器公开只读检查超时（2026-11-18）

- 在本机可用物理内存约 `5.86 GiB`、低于 `8 GiB` 安全线的情况下，仅执行不启动 Gradle 或模拟器的真实服务器公开 `GET` 检查；请求超时参数为 `2000ms`。
- `https://5200918.xyz` 的 API 健康/就绪、站点地图、RSS、中英文 Manifest、Service Worker、Android App Links，以及公开文章、专题和合集列表均未在超时时间内返回 HTTP 响应；动态详情检查因此按脚本规则跳过。本次结果为 `0` 项通过、`11` 项请求失败、`5` 项因无动态条目跳过，不能据此判断客户端代码失败，也不能确认服务器已永久不可用。
- 本轮只发送不带认证信息的 `GET` 请求，没有登录、评论、订阅、点赞、收藏、发布、删除、备份恢复或其它业务写入。待网络/服务器可达后，应重新使用默认超时执行同一脚本，再把结果与 2026-11-17 的 `16/16` 通过记录对照。

## Android 生产操作回归（2026-12-05）

- 普通 QA 账号登录后，首次兴趣引导遇到同编号的专题和创作者时曾闪退。同一列表改用带类型的键，保留两类选择的独立提交语义。使用原生产账号覆盖安装后成功打开引导并跳过，新增设备用例覆盖同编号的两项均可选择和提交。
- 发现页在请求未完成时离开，原逻辑将协程取消异常保存在宿主状态中，返回后会显示内部错误。现在返回时重新加载被中断的首屏，分页取消后按原页码继续。游客从“更多”打开离线阅读也已纳入宿主的公开路由，与保存公开内容时的权限一致。
- 生产私有测试文章 `126` 完成计划保存、回显和清除。用例随后在刷新会话时超时，数据库确认服务端于 `10:40:10 UTC` 自然发布、`10:41:10 UTC` 自然下线，各晚于计划 10 秒。最终状态为 `unpublished`，两个计划字段均为空。私有草稿 `127` 的跨日期选择、UTC 保存、重开回显和清除共三项全部通过，最后仍为无计划的草稿。
- PC 路由 `70/70`、管理入口 `24/24`、API 模块 `27/27` 静态映射通过。生产 API 就绪，MySQL 与 Redis 均正常。Google 授权入口实际返回 `302`，重定向到 `accounts.google.com`，带有状态和 PKCE 参数。
- 两台模拟器已启动。第二台的后台 QA 账号触发新设备邮箱验证，现有 QA 地址使用 `.invalid`，缺少可接收验证码的邮箱。生产社交写入、管理员写入及角色权限、双端 WebRTC 和已配置的 AI 问答仍需相应可登录账号。Google 成功登录及绑定需要可用的 Google 测试账号，Passkey 注册及登录需要可认证的测试账号和系统凭据提供方。
- 生产未配置 Firebase 服务账号，OSS 与 R2 均未启用且没有存储桶凭据。OCR、语音转文字和图片生成均未启用，数据库也没有对应的模型和供应商凭据。这些功能保留已有实现，供应商联动尚未执行。
- 本轮按最新要求取消本机内存门槛。JVM 单测 `385/385` 通过，Android 15 聚焦 `connectedDebugAndroidTest` `17/17` 通过，生产搜索返回专项 `1/1` 通过，生产公开接口 `16/16` 通过。聚焦设备回归使用隔离夹具包。较早一次设备任务选中了生产 QA 测试包 `run20261205a`，Gradle 清理卸载了该包并丢失本地会话，线上测试记录仍在。
- 签名 Release 构建和 Release lint 完成。`xyz.hlovet.portal.native` `0.1.0` 已在 Android 11 和 Android 15 上覆盖安装并启动。签名证书与 `5200918.xyz` 的 App Links 声明一致，Android 15 系统域名校验返回 `verified`。APK SHA-256 为 `B904B309C4C546CA75DD1A2AAB277ED7FCDC704528005B885A34E708D7322D10`。
- Android 11 以游客身份搜索生产文章 `P12-3` 并保存到设备。开启飞行模式后系统默认网络为 `none`，从“更多 → 离线阅读”成功打开缓存正文，实际渲染了公开正文中的内嵌图片。生产详情包含一个积分解锁段，受保护内容未纳入游客离线验收。关闭飞行模式后默认网络恢复，从发现页重新打开同一文章，在线作者订阅入口恢复显示。
- 签名包发布为 GitHub 预发行版 `android-native-v0.1.0`，从公开链接完整下载并核对 SHA-256，结果与本地签名包一致。站点安装页已有静态下载配置，可在安装包 API 没有激活记录时展示该原生测试包。旧 TWA 的直链继续可用，后台新增及激活原生安装包仍须由具备有效会话的超管执行。
