# TailControl 变更记录

## 2.4.0-miuix-redesign.1 - 2026-12-01

- 使用 Miuix 重构首页、Drop、Netcheck、Settings 和设备详情页的页面层级。
- 根导航统一处理系统栏，页面 Scaffold 关闭重复 inset，修复顶部大面积空白。
- 统一 `20dp` 横向边距、约 `54dp` 页头内容区、约 `40dp` 主按钮和 `12dp`～`14dp` 卡片内边距。
- Settings 复选项、开关、选择项和保存区域改为紧凑布局，长文案增加权重、换行和省略处理。
- 详情页增加紧凑设备摘要、信息行、SSH 代码块和 Ping 指标布局。
- Drop、Netcheck 和 Ping 输出区域按内容状态收缩，减少空状态占用。
- 保留网络切换快速 rebind、Tailscale 控制、账户、TailDrop、日志和现有 ViewModel 逻辑。
- 版本从 `2.3.0` 升级为 `2.4.0`，Android `versionCode` 从 `13` 升级为 `14`。
- `compileDebugKotlin`、`lintDebug`、`assembleRelease`、版本核对、APK v2 签名校验和 SHA-256 校验通过。
- 当前环境未开启 Agent device access，本轮没有完成真实设备安装、截图和网络切换实测。
- 源码提交：`a5dab20c1775a33d3ae187246042a01c1299b17a`。

## 2.3.0-ui-density.1 - 2026-11-27

- 四个主页面统一使用约 `48dp` 内容高度的紧凑页面头部，移除大标题式顶部空白。
- 首页状态卡和设备卡补充内部 padding，并为长设备名、IP、系统类型和最后在线时间增加省略规则。
- 主要操作按钮统一为 `42dp` 高度和紧凑内边距。
- Drop 页面重新组织文件守护、路径选择、冲突处理、Ping 和输出区域。
- Settings 页面修复复选框长文案溢出，选择项改为紧凑设置行。

## 历史版本

详细历史版本和旧版安装包保留在本地历史交付目录。
