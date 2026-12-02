<div align="center">

<img src="./.github/assets/hero-banner.png" alt="LinuxDo 增强版 1.3.5" width="100%" />

<br />

<h1>LINUX DO 增强版</h1>

<p>
  面向 <a href="https://linux.do/">LINUX DO</a> 社区的原生 Android 客户端<br />
  基于 <a href="https://github.com/xuemk/linuxdo-android">xuemk/linuxdo-android</a> 独立维护 · 免费 · 非商业 · 无广告
</p>

<p>
  <a href="https://github.com/Mingrui-Ai/linuxdo-android/releases/tag/enhanced-v1.3.5">
    <img src="https://img.shields.io/badge/Release-v1.3.5-FFB300?style=for-the-badge&logo=android&logoColor=white" alt="Release v1.3.5" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(ARM64)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Jetpack-Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <a href="./LICENSE">
    <img src="https://img.shields.io/badge/License-Non--Commercial-64748B?style=for-the-badge" alt="License" />
  </a>
</p>

<p>
  <a href="https://github.com/Mingrui-Ai/linuxdo-android/releases/tag/enhanced-v1.3.5"><strong>⬇️ 下载增强版 1.3.5 APK</strong></a>
  &nbsp;·&nbsp;
  <a href="#-动态亮点演示">动态演示</a>
  &nbsp;·&nbsp;
  <a href="#-界面一览">界面一览</a>
  &nbsp;·&nbsp;
  <a href="#-v135-重点更新">v1.3.5 更新</a>
  &nbsp;·&nbsp;
  <a href="#-下载与构建">构建指南</a>
</p>

</div>

---

## ✨ 动态亮点演示

<div align="center">
<table>
  <tr>
    <td align="center" width="33%">
      <strong>📝 统一话题与正文编辑</strong><br />
      <sub>标题 / 分类 / 标签 / 原文同页编辑与预览</sub><br /><br />
      <img src="./.github/assets/demo-topic-edit.gif" width="245" alt="统一话题与正文编辑器及实时预览演示" />
    </td>
    <td align="center" width="33%">
      <strong>📨 消息置顶 · 短聊顶排 &amp; 双侧头像</strong><br />
      <sub>新通知顶齐 · 快捷栏去重 · 聊天气泡 MD</sub><br /><br />
      <img src="./.github/assets/demo-messages-dm.gif" width="245" alt="消息板块、短会话顶排与直接消息演示" />
    </td>
    <td align="center" width="33%">
      <strong>💬 实时回复 · 跳动三点动画</strong><br />
      <sub>对齐网页 Presence，头像 + 1.8s 三点波浪</sub><br /><br />
      <img src="./.github/assets/demo-reply-presence.gif" width="245" alt="帖子实时回复状态与跳动三点动画演示" />
    </td>
  </tr>
</table>
</div>

---

## 📱 界面一览

### 📝 统一话题编辑 · 标题、分类、标签与正文一页同改
<img src="./.github/assets/showcase-topic-edit.png" alt="统一话题编辑、首页同款分类下拉与离线实时预览" width="100%" />

### 💬 消息板块打磨 · 新通知顶齐 · 短会话顶排与双侧头像
<img src="./.github/assets/showcase-messages-dm.png" alt="消息板块、直接消息去重快捷栏与短会话顶排双侧头像" width="100%" />

### ✍️ 全场景 Markdown 编辑 · 云端对齐工具栏 · 新版发帖页
<img src="./.github/assets/showcase-markdown-creator.png" alt="全场景 Markdown 编辑器、离线预览与新版发帖页" width="100%" />

### 📖 清爽读帖 · 回复数与楼中楼排序 · 紧凑简评与表情回应
<img src="./.github/assets/showcase-topic-reading.png" alt="清爽读帖、回复排序模式、紧凑简评与表情回应" width="100%" />

### 🏠 首页多维筛选 · 最新动态排序 · 低等级权限提示
<img src="./.github/assets/showcase-home-filter.png" alt="首页多维筛选、最新动态排序与低等级权限提示" width="100%" />

### 🌙 浅色 & AMOLED 纯黑深色自适应
<img src="./.github/assets/showcase-dark-mode.png" alt="浅色与纯黑深色模式对比" width="100%" />

---

## 🚀 核心特性

| 模块 | 亮点 |
| --- | --- |
| **📝 全场景编辑与发帖** | 新话题、话题主帖编辑、回帖与直接消息共用同一套 Markdown 编辑体系：统一的话题编辑页对齐原站逻辑，可同页修改 **标题、分类、Lv 等级、标签与 1 楼 Markdown 原文** 并实时预览；自己可编辑的回帖右下角直接显示铅笔按钮，默认全屏展开编辑；支持自动后台备份草稿（联网补同步、无弹窗打扰），回复与简评支持**收键盘置底保留现场**与**提交失败保持键盘/原文/附件**。 |
| **📋 跨段落与跨气泡连续选取** | 帖子整层正文与直接消息（含群聊）均支持跨段落、标题、列表、引用与代码块连续选取和全选复制，保留原始换行；图片、时间与互动控件不混入选区；正文长按选取菜单原生接入「引用回复」。 |
| **💬 重构消息与直接消息** | 与首页同源两层顶栏，底栏切换首页 ↔ 消息零位移秒切；有新通知进入消息页自动顶齐不被顶出；直接消息采用 46dp IM 双行排版、顶部快捷栏（可开关）且自动去重「新对话」入口；短会话从顶栏下方排列、支持轻拖回弹，我方气泡右侧展示头像；发送后自动置底，气泡完整渲染 Markdown。 |
| **📖 沉浸读帖与实时互动** | 回复栏同步展示 **「正在回复…」真实头像 + 1.8s 跳动三点波浪**；支持「默认楼中楼 / 全部展开」与 4 种排序（时间正序/倒序、按点赞数、按回复数）；表情回应点击取消/长按切换、汇总单一总数；支持「阅读后自动跟随」开关与时长设置，已看话题实时消除首页未读蓝点。 |
| **🏠 首页筛选与流畅浏览** | `类别 / 等级 / 标签` 三维组合筛选，支持 **「最新动态」** 排序；等级菜单直观区分可见/未解锁/需登录并直达「等级与积分」；支持左滑关注/免打扰、新帖头像胶囊与独立列表排序记忆。 |
| **🛡️ 统一中文提示与网络底座** | 全站接口与网络异常统一转为清晰易读中文，剥离原始 JSON / HTML 与 HTTP 状态码透传；内置 DoH / ECH 与「内置网络 / 跟随系统」切换；图片与业务请求队列隔离；全新「曜石黑底 · 跃升 L+」品牌图标与原生个人主页。 |

---

## 🎉 v1.3.5 重点更新

### 📝 统一话题编辑与写作手感升级
- ✨ **统一话题与主帖正文编辑**：对齐原站逻辑，顶栏铅笔与 1 楼编辑统一进入整页话题编辑器，复用首页同款 **分类 / Lv 等级 / 标签** 筛选胶囊与全功能 Markdown 编辑器（含离线预览、专注全屏、附件与投票）；按服务端权限自动区分「仅改元信息」与「同改正文」，按需顺序保存不丢稿。
- ✏️ **自己回帖直达编辑**：自己可编辑的回帖在右下角操作区直接展示铅笔按钮，点击即以全屏展开态进入 Markdown 编辑器，更多菜单不重复冗余。
- 💾 **草稿自动后台备份 & 正文全高**：发帖页正文铺满可用空间、收起键盘不误退出；返回即刻保存并由 WorkManager 联网后台补同步草稿，告别「草稿尚未同步」打断弹窗；专注正文时顶栏显示话题标题。
- ⌨️ **回复 & 简评收键盘置底 + 失败不丢现场**：回复与简评统一区分「收起键盘」与「系统返回」——收起键盘自动折叠为紧凑底栏、移除遮罩方便边翻帖边写，点输入框秒恢复；提交校验失败时保持输入框与键盘展开、保留原文与附件且仅显示清晰原因。

### 📋 帖子与直接消息跨区连续选取
- 📑 **帖子正文跨段落连续选取**：整层楼正文共用连续选区，可跨段落、标题、引用、列表、表格与代码块自由拖动选择及全选复制并保留换行，菜单原生支持「引用回复」，不混入图片或按钮文字。
- 🫧 **直接消息跨气泡连续选取**：直接消息与群聊支持跨自己和对方的多个气泡连续选字与全选复制；加载历史或图片高度变化时精准锚定阅读位置，选字期间收到新消息不自动跳底。

### 💬 直接消息与通知体验打磨
- 📌 **新通知顶齐不被顶走**：修复收到新通知后从首页切入消息页时顶部最新通知被顶出可视区、需要手动下拉的问题，通知列表与聊天列表均加入顶部锚点与智能归顶。
- 🎯 **短会话顶排、双侧头像与发送置底**：消息不足一屏时从顶栏下方自然排列并支持上下轻拖回弹；我方聊天气泡右侧显示真实头像（支持点击查资料）；发送成功或首进会话自动定位底部，且隐藏快捷栏时才显示右侧备用「新对话」按钮，避免入口重复。

### 🛡️ 全站错误提示治理
- 🧹 **统一清晰中文提示**：收敛全站 20+ 处接口与网络错误展示，自动提取服务端具体说明并翻译常见英文提示，彻底移除原始 JSON、HTML 与 `HTTP 4xx/5xx` 状态码透传，同时完整保留登录判定、安全验证与限流处理流程。

---

## ⬇️ 下载与构建

### 下载安装

前往 [Releases](https://github.com/Mingrui-Ai/linuxdo-android/releases/tag/enhanced-v1.3.5) 下载 **`linuxdo-enhanced-1.3.5-arm64-v8a.apk`**（Android 8.0+ / `arm64-v8a`）。

- 包名 `org.linuxdo.android.enhanced`，独立签名，可与原版共存；从增强版 `1.0 / 1.1 / 1.1.1 / 1.2.0 / 1.2.5 / 1.3.0` 升级可直接覆盖保留数据，并支持应用内自动检查更新。
- 公开 Release 仅发布正式版 APK，附带 `version.json`、`SHA256SUMS`、`LICENSE`、`THIRD_PARTY_NOTICES` 与公开签名证书 `release-certificate.pem`。

<details>
<summary><strong>🛠️ 本地编译与签名构建指南（点击展开）</strong></summary>

- 环境要求：JDK 21、Android SDK 36，本地 `local.properties` 配置 `sdk.dir`（不提交）。

```powershell
git clone --branch master --single-branch https://github.com/Mingrui-Ai/linuxdo-android.git
cd linuxdo-android

# 编译 Debug 包（app/build/outputs/apk/debug/app-debug.apk）
.\gradlew.bat :app:assembleDebug

# 编译并覆盖安装到已连接设备（-Performance 开启性能构建 + ART 预编译）
.\run-debug.ps1 -DeviceSerial "设备序列号" -Performance
```

正式版签名构建：在根目录配置本地 `keystore.properties`（`storeFile` / `storePassword` / `keyAlias` / `keyPassword`，不提交），运行 `./gradlew :app:assembleRelease`。

</details>

---

### 2026-11-30 · 我的话题与送审原稿

发起新话题后，直接发布仍会打开话题；需要审核时显示提交确认，可从确认卡或侧栏的「我的话题」进入个人资料的「话题」分类。待审核新话题仅在本人列表顶部显示，已发布话题沿用原列表。只有站点明确返回的队列才标为当前待审核；读取失败会保留上次记录，离开队列不推断为通过或拒绝。

「重新编辑」将送审内容复制到独立的新话题草稿，不会修改、撤回或自动重发原帖。手机提交的原稿按账号加密保存在本机，保留正文、换行、分区、标签、附件及投票，已修改的副本可以继续编辑。网页送审的话题采用站点实际返回的字段。网络中断且提交结果未确认时保留草稿，可先查「我的话题」。

### 2026-11-29 · 站内列表链接

帖子、聊天和应用内打开入口中的分区、子分区与标签链接会进入原生列表，分类与标签目录也直接打开对应页面；支持相对地址及中文标签，返回时保留来源页面。帖子与个人主页继续使用原生页面，小程序、授权与设置网页沿用原入口。

### 输入框收键盘与换行

编辑器保存草稿时保留末尾回车、空行与 Markdown 行尾空格，附件和投票前后的换行也保持原样。回复收起键盘后按正文实际高度显示，上限与精简编辑态一致；聊天底栏保留多行预览，最多显示六行。简评收键盘后同样保留原高度上限。

回复或简评打开后未输入内容，点击输入法自身的收起按钮会一并关闭输入框；输入过回车也算有内容，继续保留。已有正文、附件、发送失败现场不会因此关闭，上传、后台或打开选择器引起的键盘隐藏不触发关闭。

### 消息分类切换

通知四类、直接消息筛选、频道筛选和三个消息板块之间切换时，目标列表明确回到第一项并展开顶栏；重复点击当前分类同样回顶。新数据替换时不再继续追踪旧首条的位置，直接消息的快捷联系人栏也会完整显示。

输入框的「添加附件」可以从手机文件中选择 MP4 等视频。点「转为 GIF 并上传」即可将视频在本机转成无声动图并上传到站内。超过 4 MB 会自动降低尺寸和帧率，转换过程中可以取消。需要保留声音时，点击「选择上传应用」，在视频平台上传并复制链接，回到原稿点击「插入链接」。链接在正文中独占一行，支持嵌入的来源可在帖子里播放。普通文件沿用站点附件上传。

在消息页点开「获赠徽章」，可直接查看该枚勋章的官方简介、详细获得条件及个人获赠记录。

点击合并的回复通知会打开组内最早还没看过的回复。逐楼检查站点已读和本机浏览记录，全部看过时仍可打开通知原楼层。

从通知点进帖子再返回时，如果离开前第一条通知还在屏幕上，返回后会完整显示首条；如果已经翻到历史通知，则恢复离开时的通知和行内位置。返回不再强制重拉已加载的通知首页；主动切分类、点当前分类或下拉刷新仍按原方式操作。

### 2026-11-29 · 登录后的请求与限流

在独立 Android 15 模拟器上，首页已经可用时，浏览历史 `/read.json` 仍收到过 HTTP 429，子站授权 `/oauth2/authorize` 也收到过 HTTP 403。两条响应都带有 `cf-mitigated: challenge`。旧版每 30 秒尝试同步浏览历史；登录后即使不打开账户页面，也会安排等级、积分及社区分的网络预取。

此分支将远端浏览历史同步移到打开历史、下拉刷新和翻页时。本地浏览记录继续随阅读保存。账户页面按需读取并复用缓存；首页不再为等级、积分和社区分启动预取，话题页的已读校准只查询仍未确认的可见楼层。服务器实际给出的限流和访问限制仍需遵守。

在同一台模拟器上，给原版 APK 的请求层注入 `429` 和 `Retry-After: 1`，一次普通写入和一次附件上传分别发出了两次请求。此分支在交还发送位置前就登记限流，写入和上传均由用户决定何时重新提交。账户资料读取也区分了本地排队和已经收到的服务端 429，只有短暂的本地排队会自动再试一次。

首页新话题与普通前台通知的默认检查间隔均为 1 分钟。切回列表后首次新话题检查也遵守所选间隔；用户已保存的新话题频率、关闭选项和实时通知频率继续生效。手动刷新仍可立即发起，并遵守现有站点冷却。

同一登录账号在首页静置 3 分钟，旧版诊断记录到 7 次首页列表、9 次通知和 6 次浏览历史读取。单独取消历史定时同步后，等长窗口分别为 7、8、0 次。最终版分别为 3、3、0 次，三个接口合计从 22 次降至 6 次。这三段样本中实际发出的上述请求全部返回 200。手动打开浏览历史后，最终版请求一次并返回 200。另一次观测遇到 `SSLHandshakeException / ech_config_missing`，连接在取得 HTTP 响应前中断，未计入这组对照。

在最终安装的 APK 上，8 个本地传输用例全部通过，涵盖写入、上传、带挑战标记的 429、90 秒冷却下的并发请求、回应额度、正常成功及账户读取。网络使用替身，测试未向论坛提交写操作。上述数字只覆盖指定接口和观测时段。

后台通知还有一条独立的重试路径：旧版在普通 403、没有等待时间的 503 或连接失败后，会在 1.5 秒后再拉取一次。现在每次唤醒只允许一次通知拉取，拉取前检查未读额度；仅在成功处理通知后才检查是否需要补拉聊天。收到 429 或 503 时，后台通知会读取服务端的等待时间；普通首页读取遇到带等待时间的 503 也会立即结束本次请求，并暂停主站自动读取。原生连接在收到 HTTP 响应前失败时，界面会区分 TLS 握手、DNS 和超时；`ech_config_missing` 表示未取得 ECH 配置，本身不能证明网站返回了限流。

在同一台模拟器上注入 `503 / Retry-After: 180`：连续唤醒两次，通知请求由 4 次降至 1 次；单次首页加载由 3 次降至 1 次。后台通知也分别识别了 429 正文的 180 秒和 `RateLimit-Reset` 头的 90 秒。随后连接真实站点，01:56:10 冷启动首页仍收到一次带 `cf-mitigated: challenge` 的 429；保持等待，01:57:45 手动重试一次返回 200，页面重新显示帖子。客户端可以减少重复请求，站点仍可独立限流。

<details>
<summary>在专用 Android 模拟器复测通知与网络错误（12 项）</summary>

在仓库根目录运行下面的 PowerShell 命令。测试设备应当联网；测试进程使用本地 OkHttp 拦截器提供响应，各组独立启动，不需要登录或访问论坛。`-r` 保留已有测试版的数据。

```powershell
$serial = '你的测试模拟器序列号'
.\gradlew.bat -I qa/network-poll/tests.init.gradle :app:assembleDebug :app:assembleDebugAndroidTest
adb -s $serial install -r app/build/outputs/apk/debug/app-debug.apk
adb -s $serial install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
.\qa\network-poll\check.ps1 -DeviceSerial $serial
```

</details>

### 2026-11-29 晚 · 复测与底层自动重试

重新开启同一台 MuMu 2（`LinuxDo-CF-Diagnostics`），核对仍是 `7e093b2` 对应安装包，原有 12 项通知/传输检查与 8 项写入/上传/账户读取检查全部通过。约两分钟首页观测中，首页与通知各 2 次成功，浏览历史定时请求为 0；另有阅读进度和元数据请求，不能把“首页+通知”当作全应用流量。

继续检查共享 HTTP 客户端后复现了两条此前测试没有覆盖的路径：

- `DohFailoverInterceptor` 在失败后新建独立 `Call`，越过上层调度计数；原请求已经取消、旧客户端已换代时仍可能再调用一次。现只上报仍有效的连接故障，交还原异常，不再另建请求；取消或旧客户端报错不惩罚当前通道。
- 跟随系统/平台 TLS 没有安装内置网络已有的单次写入保护，OkHttp 可以因 `503 / Retry-After: 0` 重发正文。本机 HTTPS 服务确认旧版每次 POST、PUT、DELETE 实际各收到两次（网络拦截器计数还包括一次失效连接尝试）；修复后各收到一次并返回 503。现在所有共享客户端均关闭连接失败自动重试，写入均标记为不可自动重放。正常响应和 HTTP 429 仍原样返回，显式下载继续使用其独立策略。

新增 10 项检查覆盖上述两条真实生产调用路径，旧包 3/10、新包 10/10 通过。错误响应用本机服务或拦截器产生，不向论坛发送测试写操作。

保留原有 20 项回归，修复后全部通过；最终 Debug APK 与独立测试包构建成功（2 分 19 秒），网络改动的 `lintVitalDebug` 通过。关闭连接失败自动重试的取舍是：偶发断线可能直接提示错误，需要用户稍后重试；不再用脱离原请求的隐藏调用掩盖故障。

MuMu 2 使用应用已有的「跟随系统」，未检测到系统 VPN 或 HTTP 代理。切换后连续 4 分 24 秒首页观测中，首页与通知各成功 4 次，另有 1 次元数据请求。最终包保留数据安装，首次安装时间仍为 `2026-11-29 00:52:03`；冷启动 3118ms，登录和列表滑动正常，随后 3 分 16 秒首页与通知各成功 3 次，另有 12 次启动/资料等请求，日志未出现 403、429 或传输失败，当前进程无崩溃日志。这是当前网络下的实测结果，诊断记录不等于全流量抓包，也不能保证其他时段或站点策略不再触发限制。

ECH 还存在独立问题：电脑对两个已配置 DNS 服务查询 HTTPS 记录，都得到带 ECH 参数的有效响应；模拟器调用实际 JNI 库的一次 TLS 握手成功，另一次 DNS 查询报 `doh_connection_or_certificate_failed`。这不能证明服务器没有 ECH 配置，也没有证明所有握手故障已经修好。上游当前 `liblinuxdo_doh.so` 的 Git blob 与本分支相同（`dbb218a27a62ea871c5cd7ea1939f31b1e85a3ce`），仓库没有对应 Rust 源码。此次修复没有替换原生库或降低证书校验。

`cf-mitigated: challenge` 只能确认返回挑战页，不能推导出具体防护规则或承诺冷却后自愈；以 [Cloudflare 官方响应说明](https://developers.cloudflare.com/cloudflare-challenges/challenge-types/challenge-pages/detect-response/) 为准。请求退让能减少客户端造成的负载，仍需遵守站点限制及正常验证流程。

<details>
<summary>复测底层重试（本机 HTTPS 服务 + 专用 Android 模拟器）</summary>

需要 Python `cryptography`，测试证书只信任于该测试客户端，生成文件放在忽略的 `.gradle/local-qa/network-transport/`。先生成证书、编译测试包，在一个终端启动本机服务：

```powershell
python qa/network-transport/local_tls.py cert
.\gradlew.bat -I qa/network-transport/tests.init.gradle :app:assembleDebug :app:assembleDebugAndroidTest
python qa/network-transport/local_tls.py serve
```

在另一终端安装并测试（将序列号替换为专用模拟器）：

```powershell
$serial = '你的测试模拟器序列号'
adb -s $serial reverse tcp:18763 tcp:18763
adb -s $serial install -r app/build/outputs/apk/debug/app-debug.apk
adb -s $serial install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
.\qa\network-transport\check.ps1 -DeviceSerial $serial
adb -s $serial reverse --remove tcp:18763
```

服务端应只打印一次 POST、PUT、DELETE；结束后在服务端终端按 Ctrl+C。

</details>

## 📜 授权与致谢

原作者 **xuemk** 已于 2026 年 11 月 23 日[明确授权非商业修改、公开维护与免费分发衍生 APK](https://github.com/xuemk/linuxdo-android/issues/15#issuecomment-7101351472)。本项目遵循 [LinuxDo Android Non-Commercial License](./LICENSE)（非商业、无广告、保留原作者署名与独立包名/签名/图标），第三方依赖遵循各自许可证。

感谢 [xuemk](https://github.com/xuemk) 的开源基础与 [LINUX DO](https://linux.do/) 社区支持（[原项目帖](https://linux.do/t/topic/2998703)）。欢迎向 `master` 分支提交 [PR / Issue](https://github.com/Mingrui-Ai/linuxdo-android/pulls)。
