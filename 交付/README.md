# TailControl 交付索引

- 最近交付版本：`TailControl/2.4.0-miuix-redesign.1/`
- 建议使用版本：`2.4.0-miuix-redesign.1`
- 当前状态：Release 构建、版本核对、APK 签名校验和 SHA-256 校验已完成，真实设备安装与截图复查待开启设备访问后进行。

## 版本入口

| 版本 | 平台 | 状态 | 说明 |
|---|---|---|---|
| `2.4.0-miuix-redesign.1` | Android arm64-v8a、armeabi-v7a、Universal | 测试版 | Miuix 完整 UI 重构、顶部 inset 修复、控件密度与文字布局调整 |
| `2.3.0-ui-density.1` | Android arm64-v8a、armeabi-v7a、Universal | 历史测试版 | 四个主页面的页头、控件尺寸和文字溢出修正版 |
| `2.2.1-ui-spacing.1` | Android arm64-v8a、armeabi-v7a、Universal | 历史测试版 | 紧凑顶部栏和页面间距修正版 |
| `2.2.0-miuix-signed.1` | Android arm64-v8a、armeabi-v7a、Universal | 历史测试版 | Miuix GUI 重构、网络切换快速 rebind、项目专用 Release 签名 |
| `2.1.1-network-rebind.1` | Android arm64-v8a、Universal | 历史测试版 | 仅包含网络切换快速 rebind，保留作为回退参考 |

## 安装提示

`2.4.0` 使用与 `2.3.0` 相同的项目签名证书，可以覆盖升级 `2.3.0`。该证书与用户提供的原始 APK 证书不同，不能直接覆盖原始签名版本。首次安装前需要卸载原始签名版本，或用原始私钥重新构建。
