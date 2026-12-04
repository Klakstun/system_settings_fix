# system_settings_fix

一个基于 **Material 3（Material You）** 的安卓应用，用于一键拉起 ColorOS 中的全部 Android 原生设置项。

## 目标设备

| 项目 | 信息 |
|------|------|
| 设备 | OPPO Reno8 Pro+ 5G |
| 系统 | ColorOS 15.0 |
| 处理器 | 天玑 8100-Max 八核 |
| 内存 | 12GB + 12GB |
| 存储 | 256GB |

## 功能特性

- 约 70 个原生设置入口，按「网络与连接 / 显示与声音 / 应用与通知 / 权限与安全 / 账户与同步 / 电池与存储 / 语言与输入 / 无障碍 / 系统与关于 / 快捷面板 / ColorOS 专属」分组
- **Material 3 设计 + Material You 动态取色**：自动适配系统 / 壁纸主题色，并支持浅色 / 深色主题
- ColorOS 专属入口（ColorOS 设置、手机管家 / 安全中心、备份与恢复、文件管理等）
- 对设备不支持的项目点击时友好提示

## 构建

环境要求：JDK 17+、Android SDK（`compileSdk 35`）

```bash
./gradlew assembleRelease
```

产物位于 `app/build/outputs/apk/release/app-release.apk`。

## 安装

将 APK 传输到手机后点击安装（需允许「安装未知来源应用」），或使用：

```bash
adb install app-release.apk
```

## 技术栈

- Java 17
- Android Gradle Plugin 8.7.3
- Material Components 1.12.0（Material 3）
- AndroidX AppCompat / RecyclerView

## License

[MIT](LICENSE) + [GAL](LICENSE)（General AI-generated License 扩展条款）
