# 素笺 Android

素笺是一个离线 Android 文案记录应用。数据只保存在手机本地 Room/SQLite 数据库中，项目没有声明网络权限。

## 技术栈

- Kotlin
- Jetpack Compose
- Room
- MVVM
- Gradle Android Plugin

## 本地开发

1. 安装 Android Studio、Android SDK、Git。
2. 用 Android Studio 打开 `E:\codex\素笺`。
3. 等待 Gradle Sync 完成。
4. 连接 Android 手机，开启 USB 调试。
5. 运行 `app`，或在 Android Studio 中选择 `Build > Build APK(s)`。
6. 如果你已经安装了命令行 Gradle，也可以执行：

```powershell
gradle assembleDebug
```

本项目也可使用已下载到本地的便携 Gradle 构建：

```powershell
.\.tools\gradle-8.13\bin\gradle.bat assembleDebug
```

Debug APK 输出位置：

```text
app\build\outputs\apk\debug\app-debug.apk
```

## 已实现功能

- 句子正文、标签、来源、备注、收藏、创建时间
- 首页本地列表
- 新增、编辑、删除
- 收藏/取消收藏
- 搜索正文、标签、来源、备注
- 仅看收藏筛选

## 环境备注

当前 Codex 环境中 `git`、`gradle`、`adb` 未在 PATH 中发现。安装 Git 和 Android Studio 后，建议把以下路径加入 PATH，实际路径以本机安装位置为准：

```text
C:\Program Files\Git\cmd
%LOCALAPPDATA%\Android\Sdk\platform-tools
```

安装后可先运行环境检查：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\check-android-env.ps1
```
