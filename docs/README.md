# Git 版本控制使用指南

## 基本配置

- 用户名: WZH
- 邮箱: wzh@example.com

## 常用命令

### 提交更改

```bash
# 查看当前状态
git status

# 添加所有更改
git add .

# 提交更改（附带说明）
git commit -m "描述你的更改"

# 或者一步完成
git add . && git commit -m "描述你的更改"
```

### 查看历史

```bash
# 查看提交历史
git log

# 简洁模式
git log --oneline

# 图形化显示
git log --oneline --graph
```

### 版本回退

```bash
# 查看某个文件的历史
git log -- <文件路径>

# 回退到指定版本
git checkout <commit-id>

# 回退并丢弃所有更改（谨慎使用）
git reset --hard <commit-id>

# 撤销最后一次提交（保留更改）
git reset --soft HEAD~1
```

### 分支管理

```bash
# 创建新分支
git branch <分支名>

# 切换分支
git checkout <分支名>

# 创建并切换到新分支
git checkout -b <分支名>

# 合并分支
git checkout master
git merge <分支名>

# 删除分支
git branch -d <分支名>
```

## OpenCode 对话历史管理

重要的对话可以保存在 `docs/conversations/` 目录下：

```
docs/
├── conversations/
│   ├── 2026-03-09-git-setup.md
│   └── ...
└── README.md
```

建议为每个重要对话创建一个 Markdown 文件，记录：
- 对话日期和主题
- 关键问题和解决方案
- 重要的代码片段

## 工作流程建议

### 每日开始工作

```bash
# 查看当前状态
git status

# 查看最近的提交
git log --oneline -5
```

### 完成功能后

```bash
# 查看更改
git status

# 提交更改
git add .
git commit -m "功能：添加了日历视图切换功能"
```

### 创建重要版本

```bash
# 创建标签
git tag -a v1.0.0 -m "版本 1.0.0 - 初始版本"
```

## 紧急情况

### 撤销未提交的更改

```bash
# 撤销某个文件的更改
git checkout -- <文件路径>

# 撤销所有更改
git checkout -- .
```

### 查看差异

```bash
# 查看工作区与暂存区的差异
git diff

# 查看暂存区与最新提交的差异
git diff --staged
```

## 注意事项

- 提交前务必检查 `git status`
- 提交信息要清晰明了
- 定期推送到远程仓库（如果配置了的话）
- 重要版本打标签
