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
6. 如果已经安装命令行 Gradle，也可以执行：

```powershell
gradle assembleDebug
```

本项目也可以使用已下载到本地的便携 Gradle 构建：

```powershell
.\.tools\gradle-8.13\bin\gradle.bat assembleDebug
```

Debug APK 输出位置：

```text
app\build\outputs\apk\debug\app-debug.apk
```

## 已实现功能

- 句子正文、标签、标签类别、来源、来源类别、备注、收藏、创建时间
- 首页本地列表
- 新增、编辑、删除
- 收藏/取消收藏
- 搜索正文、标签、来源、备注
- 搜索范围下拉筛选
- 仅看收藏筛选
- 独立发布页
- 标签多选、来源单选
- 标签与来源支持内置类别和现场自定义类别

## 完善历程

- 2026-05-07：完成 Android 原生工程初始化，建立 Room 本地存储、Compose 首页列表、新增/编辑/删除、收藏与基础搜索能力。
- 2026-05-08：进入发布页及搜索栏优化分支。将新建弹窗升级为独立发布页；新增文字卡片编辑区、字数统计、图片占位、标签多选、来源单选、标签类别、来源类别、搜索范围下拉与列表卡片信息层级优化。详细清单见 `发布页及搜索栏优化.md`。
- 2026-05-08：进入底部导航栏及首页我的分支。实现底部导航、默认首页、收藏句子横向展示、句子标签统计、句子来源统计、我的页面、草稿箱入口占位及复杂功能预留边界。详细清单见 `底部导航栏及首页我的.md`。
- 2026-05-08：明确数据备份功能后续完善范围。计划将“数据备份”从“我的”页面快捷入口移入“我的 > 设置 > 数据备份”，支持按月份选择、月份下句子预览、收藏/来源/标签二级筛选、顶部悬浮统计、zip 本地保存，以及“备份路径设置”。详细清单见 `备份功能.md`。
- 2026-05-08：实现数据备份功能。新增设置页、数据备份页和备份路径设置页；支持月份全选/单选、月份展开预览、收藏/来源/标签组合筛选、顶部实时统计、底部确认备份、JSON 数据打包为 zip、本地路径持久化与备份成功/失败提示。

## 环境备注

当前 Codex 环境中 `git`、`gradle`、`adb` 可能未在 PATH 中发现。安装 Git 和 Android Studio 后，建议把以下路径加入 PATH，实际路径以本机安装位置为准：

```text
C:\Program Files\Git\cmd
%LOCALAPPDATA%\Android\Sdk\platform-tools
```

安装后可先运行环境检查：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\check-android-env.ps1
```
