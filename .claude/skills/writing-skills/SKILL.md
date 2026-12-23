---
name: writing-skills
description: 编写或修改 `.claude/skills/` 下的技能说明文件。当需要新增一个可复用的操作流程、把一套做法沉淀成技能，或修订现有 `SKILL.md` 时使用。
---

# 编写技能说明

## 文件位置与命名

- 技能放 `.claude/skills/<name>/SKILL.md`，目录名与 frontmatter 的 `name` 一致，kebab-case（`figma-design`、`writing-rules`）。
- 一个技能一个目录；技能附带的参考文件与 `SKILL.md` 同目录存放。

## 必须带 frontmatter

技能文件必须以 YAML frontmatter 开头，`name` 与 `description` 为必填项：

```md
---
name: figma-design
description: 通过 Figma MCP 读取设计稿，并按项目既有设计体系实现或校验 Compose Multiplatform 界面。当需要拉取 Figma 设计数据、对照设计稿检查或实现界面时使用。
---
```

- `name` 与目录名一致。
- `description` 写「做什么 + 什么时候用」：先一句话说明能力，再列触发场景，用「当……时使用」收尾。
- 缺 frontmatter 或缺 `name`、`description` 的技能不会被加载。

## 正文结构

1. 首行 `# <中文标题>`。
2. `## 基准原则`：写清边界与优先级，项目已有定义与代码现状高于外部输入。
3. 按执行顺序分节（读取来源 → 判断决策 → 实现 → 校验），每节给具体做法。
4. 命令、路径、参数、字段名用反引号原样写出，不写「大致」「通常」。
5. 写清禁止项与常见误判。

## 语言与粒度

- 中文书面语，一句一个事实，不写语气词、口号与营销措辞。
- 步骤可执行：按节顺序就能做完，不依赖未写出的上下文。
- 与项目规则不重复：约束写进 `CLAUDE.md` 或 `.claude/rules/`，技能只写流程与判断方法。

## 收尾

- `CLAUDE.md` 目录表补一行 `` `.claude/skills/<name>/` `` 及说明。
- 用到该技能的位置补一句「……按 `.claude/skills/<name>/SKILL.md` 执行」。
