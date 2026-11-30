# TailControl 2.4.0-miuix-redesign.1

- 产品版本：`2.4.0`
- Android versionCode：`14`
- 构建时间：`2026-12-01T01:20:35+08:00`
- 源码提交：`a5dab20c1775a33d3ae187246042a01c1299b17a`
- 构建类型：Release，项目专用签名
- 适用平台：Android 10（API 29）及以上

## 本版更新

- 使用 Miuix 重新组织首页、Drop、Netcheck、Settings 和设备详情页。
- 根导航统一处理系统栏，修复页面顶部 inset 重复造成的大面积空白。
- 统一标题、卡片、按钮、设置行和信息行的内容密度，减少控件过大、文字溢出和边缘贴近。
- Drop、Netcheck 和 Ping 的输出、历史与结果区域按内容收缩。
- 保留网络切换快速 rebind、Tailscale 控制、账户、TailDrop 和现有数据逻辑。

## 与原版区别

- 原版的多个页面混用 Material 3 默认组件，控件最小高度和内边距不一致。本版将高频页面主体统一为 Miuix 风格和共享尺寸。
- 原版顶部标题、页面 Scaffold 和状态栏多次叠加，导致标题下方和页面上方留白过大。本版由根导航一次处理系统栏，页面标题只负责内容区域。
- 原版 Settings 和详情页连续堆叠大卡片，长文本容易超出控件。本版按信息组拆卡片，设置项使用紧凑行并对长文本做权重、换行和省略处理。
- 原版空输出区域固定高度偏大。本版按空内容和有内容状态分别控制高度。

## 构建与验证

- `:app:compileDebugKotlin`：通过
- `:app:lintDebug`：通过
- `:app:assembleRelease`：通过
- Universal APK 版本核对：`top.cenmin.tailcontrol`，`versionName=2.4.0`，`versionCode=14`
- Universal APK 签名：APK v2 验证通过，证书 SHA-256 为 `0818589b1ff5691da9bc32a2b18479f7b5fad6eae83609b8ea12cfec3f646d60`
- SHA-256：见同目录 `SHA256SUMS.txt`
- 实机安装、截图复查和网络切换实测：当前环境未开启 Agent device access，尚未完成

## 安装说明

优先选择 `universal` 包。已安装同项目签名的旧版 `2.3.0` 时可以直接覆盖升级。用户提供的原始 APK 使用其他签名时，需要先卸载原始签名版本，或使用原始私钥重新构建。
