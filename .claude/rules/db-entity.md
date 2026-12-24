---
paths:
  - "core/src/commonMain/kotlin/com/lovelycatv/aster/db/entity/**"
---

# 数据实体规范

约束 Room 实体类的注解与属性排版，适用于 `core` 模块 `db` 包的 `entity` 子包。

## 注解与属性排版

- 每条注解独立成行；同一属性有多条注解时自上而下逐行排列。
- 注解与所属属性之间不得留空行，属性紧随最后一条注解之后。
- 禁止把注解与属性写在同一行。
- 属性条目连续排列，注释、注解与属性之间以及属性与属性之间均不得留空行。
- 单个属性的行序固定为属性注释、注解、属性声明，自上而下排列。

## 对照文件

- `core/src/commonMain/kotlin/com/lovelycatv/aster/db/entity/ItemEntity.kt`
