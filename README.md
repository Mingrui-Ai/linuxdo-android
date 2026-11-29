<div align="center">

<img src="./.github/assets/hero-banner.png" alt="LinuxDo 增强版 1.3.0" width="100%" />

<br />

<h1>LINUX DO 增强版</h1>

<p>
  面向 <a href="https://linux.do/">LINUX DO</a> 社区的原生 Android 客户端<br />
  基于 <a href="https://github.com/xuemk/linuxdo-android">xuemk/linuxdo-android</a> 独立维护 · 免费 · 非商业 · 无广告
</p>

<p>
  <a href="https://github.com/Mingrui-Ai/linuxdo-android/releases/tag/enhanced-v1.3.0">
    <img src="https://img.shields.io/badge/Release-v1.3.0-FFB300?style=for-the-badge&logo=android&logoColor=white" alt="Release v1.3.0" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(ARM64)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Jetpack-Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <a href="./LICENSE">
    <img src="https://img.shields.io/badge/License-Non--Commercial-64748B?style=for-the-badge" alt="License" />
  </a>
</p>

<p>
  <a href="https://github.com/Mingrui-Ai/linuxdo-android/releases/tag/enhanced-v1.3.0"><strong>⬇️ 下载增强版 1.3.0 APK</strong></a>
  &nbsp;·&nbsp;
  <a href="#-动态亮点演示">动态演示</a>
  &nbsp;·&nbsp;
  <a href="#-界面一览">界面一览</a>
  &nbsp;·&nbsp;
  <a href="#-v130-重磅更新">v1.3.0 更新</a>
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
      <strong>💬 实时回复 · 跳动三点动画</strong><br />
      <sub>对齐网页 Presence，头像 + 1.8s 三点波浪</sub><br /><br />
      <img src="./.github/assets/demo-reply-presence.gif" width="245" alt="帖子实时回复状态与跳动三点动画演示" />
    </td>
    <td align="center" width="33%">
      <strong>✍️ 全场景 Markdown 编辑与预览</strong><br />
      <sub>常态精简 Aa · 全屏云端工具栏 · 离线预览</sub><br /><br />
      <img src="./.github/assets/demo-markdown-composer.gif" width="245" alt="Markdown 编辑器与实时预览演示" />
    </td>
    <td align="center" width="33%">
      <strong>📨 重构消息 & 直接消息 MD 对话</strong><br />
      <sub>与首页零位移切换 · IM 双行 · 气泡 MD</sub><br /><br />
      <img src="./.github/assets/demo-messages-dm.gif" width="245" alt="消息板块重构与直接消息演示" />
    </td>
  </tr>
</table>
</div>

---

## 📱 界面一览

### ✍️ 全场景 Markdown 编辑 · 云端对齐工具栏 · 新版发帖页
<img src="./.github/assets/showcase-markdown-creator.png" alt="全场景 Markdown 编辑器、离线预览与新版发帖页" width="100%" />

### 💬 全新消息板块 · 重构直接消息与 Markdown 气泡
<img src="./.github/assets/showcase-messages-dm.png" alt="全新消息板块与直接消息 Markdown 对话气泡" width="100%" />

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
| **✍️ 全场景 Markdown 编辑** | 回帖、发帖与直接消息共用全新 Markdown 编辑器：常态精简低矮不挡视野，点 `Aa` 展开常用格式条；展开全屏完整对齐 LINUX DO 云端（Discourse `composer-redesign`）底部工具栏，含引用下拉 `[details="总结"]` 折叠块、模糊剧透、表格、待办清单、投票与脚注；支持离线实时预览与键盘避让。回复字数不足或提交失败时保留输入框、手机键盘、正文和附件，仅显示失败原因，可继续修改重试；成功后自动关闭。 |
| **💬 重构消息与直接消息** | 与首页同源两层顶栏，底栏切换首页 ↔ 消息零位移秒切；通知 / 直接消息 / 频道三入口平级展示；直接消息采用 46dp IM 双行排版、顶部最近联系人快捷栏（设置中可开关，默认开启）与 `+ 新对话` 实时搜人；聊天气泡全面支持 Markdown（粗斜删、代码、引用、列表、表格、折叠块与表情）并强化浅深色高对比度。 |
| **📖 沉浸读帖与实时互动** | 回复栏新增与网页端一致的 **「正在回复…」真实头像 + 1.8s 跳动三点波浪**；支持「默认楼中楼 / 全部展开」与 4 种排序（时间正序/倒序、按点赞数、按回复数），楼中楼操作统一右对齐；自己的可编辑回帖在右下角直接显示铅笔按钮；表情回应点击取消/长按切换，汇总图标降序合并单总数；简评栏压矮合并输入框与发送胶囊；支持「阅读后自动跟随」开关与等待时长设置，已看话题实时消除首页未读蓝点。 |
| **🏠 首页筛选与流畅浏览** | `类别 / 等级 / 标签` 三维组合筛选，新增 **「最新动态」** 排序；等级菜单区分可见/未解锁/需登录，底部直达「等级与积分」；修复顶栏展开列表抖动与翻页恢复；支持左滑关注/免打扰、X 风格新帖头像胶囊（左高右低叠放）与独立列表排序记忆。 |
| **👤 个人主页与侧栏** | 侧栏固定展示等级、状态、点数、勋章、简介与关注粉丝；详细主页支持 26 项自定义显示开关、封面大图、原生资料编辑与网页版常规/免打扰/忽略同步；草稿、收藏、徽章、关注与历史页统一视觉语言。 |
| **🌐 网络与细节体验** | 内置 DoH / ECH 与「内置网络 / 跟随系统」切换；图片与业务请求队列隔离；常用小程序广场（授权失败自动恢复不遮挡）；全新「曜石黑底 · 跃升 L+」品牌图标与登录页。 |

---

## 🎉 v1.3.0 重磅更新

- 💬 **统一错误提示**：接口和网络异常显示易读中文，保留服务端的具体原因，过滤原始 JSON、HTML 与 HTTP 状态码；登录成功判定、安全验证及限流仍按原流程处理。

### ✍️ 全场景 Markdown 编辑器与新版发帖页
- 🚀 **回帖 Markdown 编辑器全面升级**：常态精简 + `Aa` 快捷格式条，全屏对齐云端工具栏分组顺序，内置离线实时预览，支持 `[details="总结"]` 折叠块、剧透、表格、待办、代码与投票。
- 📝 **新版发帖页**：复用首页同款类别/标签筛选栏与 Markdown 编辑器，支持草稿箱一键新建与置顶防遮挡；正文铺满可用空间并支持长文滚动，收起输入法保留编辑页面。返回直接保存并后台同步草稿，退出应用后联网补同步；展开正文时顶栏显示帖子标题。
- 📋 **正文连续选取**：长按正文可跨段落、标题、列表、引用和代码块连续选择，整层正文支持全选复制并保留换行；引用回复使用完整选区，图片和互动按钮不混入复制文本。
- ⚡ **输入法丝滑动画与紧凑简评**：回复与简评均支持侧滑返回关闭编辑器并保留未发送内容；只收起输入法则保留底部输入框，可继续滚动看帖，点输入框恢复输入。列表按置底输入栏高度预留空间；简评栏字数移至右上角并合并输入与发送按钮，移除输入框底部冗余草稿同步提示。

### 💬 消息板块与直接消息彻底重构
- ✨ **首页同源顶栏，零位移秒切**：通知 / 直接消息 / 频道平级导航，切换首页与消息时左上角头像、右上角搜索与两级栏高度纹丝不动。
- 💌 **标准 IM 双行会话 & 顶部快捷栏**：46dp 头像（群聊自动 2×2 拼贴）、全部/未读/群聊筛选胶囊；头像栏显示时只保留最左侧「新对话」，隐藏头像栏时显示备用入口。顶部最近联系人快捷栏可在「设置 → 通知与保活」中自由开关（默认开启）。
- 🎨 **直接消息支持 Markdown 输入与气泡渲染**：复用回帖同款编辑器，气泡完整渲染服务端 HTML 与本地 Markdown，浅/深色高对比度清晰易读，并修复并发发送去重与草稿清理。
- 📋 **直接消息跨气泡选取**：长按正文后可在自己与对方的多个气泡间连续选择，跨段落、引用和代码块复制并保留换行；全选包含当前已加载的消息正文，时间与控件不混入。加载历史保留阅读位置，选取期间新消息不自动跳到底部。
- ⬇️ **发送后自动置底**：首次进入聊天和主动发送成功后定位最新消息；直接消息底部图片或正文高度变化时继续贴底，浏览历史及选取文字时收到其他消息仍保留阅读位置。
- 💬 **短会话顶部排列与双侧头像**：消息不足一屏时从顶栏下方依次排列，空白保留在消息下方，支持上下轻拖并回弹；我方气泡右侧显示头像，连续消息沿用分组头像，点击可打开个人资料。

### 📖 读帖体验与实时互动升级
- 👀 **实时回复状态提示**：回复栏同步展示正在回复的佬友头像与 1.8 秒跳动三点波浪，与网页端 Presence 协议一致。
- 🌲 **回复显示模式与排序分离**：排序菜单独立切换「默认（保留楼中楼）/ 全部展开」，新增 **「按回复数」** 排序；“查看全部回复”与“收起回复”统一右对齐；移除回复栏上下异色细边。
- ❤️ **表情回应与自动跟随**：主帖/回复点赞按钮去红圈背景、直接展示当前回应表情并汇总单一总数；新增「阅读后自动跟随」设置（默认 3 秒，可关闭或自定义 1–3600 秒）；已看话题自动消除首页未读蓝点。

### 🏠 首页筛选、排序与稳定性修复
- 🔥 **新增「最新动态」排序**，并精简排序菜单宽度与单行说明；优化新帖悬浮按钮头像叠放顺序。
- 🛡️ **低等级权限提示与积分入口**：等级菜单直观区分可见/未解锁状态，底部可一键直达「等级与积分」页面。
- 🔧 **细节打磨**：修复首页上下栏展开时的列表抖动、翻页失败重载首屏，以及小程序授权失败后遮挡授权页的问题。

---

## ⬇️ 下载与构建

### 下载安装

前往 [Releases](https://github.com/Mingrui-Ai/linuxdo-android/releases/tag/enhanced-v1.3.0) 下载 **`linuxdo-enhanced-1.3.0-arm64-v8a.apk`**（Android 8.0+ / `arm64-v8a`）。

- 包名 `org.linuxdo.android.enhanced`，独立签名，可与原版共存；从增强版 `1.0 / 1.1 / 1.1.1 / 1.2.0 / 1.2.5` 升级可直接覆盖保留数据，并支持应用内自动检查更新。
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
