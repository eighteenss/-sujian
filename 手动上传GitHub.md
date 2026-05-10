# 手动上传 GitHub 设置

当前项目已经初始化为 Git 仓库，并配置好远程仓库：

```text
origin  https://github.com/eighteenss/-sujian.git
```

当前开发分支：

```text
codex/build-sujian-android
```

## 使用 GitHub Desktop 上传

1. 打开 GitHub Desktop。
2. 选择 `File > Add local repository...`。
3. 选择本地项目目录：`E:\codex\素笺`。
4. 确认当前分支为 `codex/build-sujian-android`。
5. 如果看到 `Push origin`，点击它即可上传。
6. 如果看到 `Publish branch`，点击后确认远程仓库为 `eighteenss/-sujian`。

## 使用命令行上传

在 PowerShell 中执行：

```powershell
cd E:\codex\素笺
git status
git push -u origin codex/build-sujian-android
```

如果 GitHub 要求登录，按弹出的浏览器或 Git Credential Manager 提示完成授权。

## 合并到主分支

当前提交上传后会在 `codex/build-sujian-android` 分支。若要让它进入主分支，可以在 GitHub 网页中创建 Pull Request，将该分支合并到 `main`。
