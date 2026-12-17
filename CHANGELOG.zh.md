## [1.2.5]-未发布
### 新增
- 增加BaseCondition.limit()方法，仅在手工分页场景减少样板代码量。
### 修复
- columns(String, Cond, Class) 入口误调重载导致 WHERE 条件静默丢失，改调正确重载。
### 优化
- assemble() 由正则替换改为 indexOf 拼装（性能+健壮性，无行为变化）。
### 文档
- README 第15条：BaseDao → BaseSql 措辞修正
### 案例
- demo01 的 log.log 内容装错，需替换为案例01运行日志。

---

## [1.2.4] 2026-12-03
### 新增
- 增加插槽版api，报表查询更简洁
- 增加条件多参数专用方法 adds(String sql, Object... values)，再次简化条件拼接。
### 优化
- 排序子句(orders)、扩展条件(extendCondition)增加@JsonIgnore禁止HTTP赋值。
- 排序子句(orders)、扩展条件(extendCondition)，内部调用安全检测防止写操作。
- BaseCondition.模糊查询增加site范围验证。

---

## [1.2.3] 2026-10-30
### 新增
- 增加多数据源案例Demo09。
- 增加SpringBoot 4.x整套案例。
### 优化
- 重构save()、update()实现，确保审计行为准确。
- 重构**代码生成器**依赖SpringJdbcUltra库，形成自举效果。

---

## [1.2.2] 2026-09-25
### 新增
- 增加SqlSecurityChecker用于SQL安全检测。
- 增加日志全局控制配置项。
- 增加删除标记字段名称可配置功能。
### 优化
- 优化填充SQL参数并打印效率。
- 优化替换法分页count生成算法。

---

## [1.2.1] 2026-04-28
### 新增
- 增加全系数据库分页方言支持。
- 增加UserIdProvider接口用于审计字段。

---

## [1.2.0] 2026-04-22
### 首个公开发行版本
- 重构BaseDao，链式生成单表SQL
- 增加mergeParams(BaseCondition...)方法，将多个条件类的参数合并为单一参数数组，支撑多条件类复杂查询。
- 配套SpringJdbcUltra源码
- 配套8个生产案例
- 配套代码生成器源码(前后端)
- 配套管理系统底座(前后端)
- 发布到Maven中央仓库

---

## [1.1.0] 2018
### 内部版本
- 增加BaseDAO单表对象化层
- 四象限API增加logSql重载，由调用方控制单次查询是否打印SQL日志。


---

## [1.0.0] 2010
### 内部版本
- BaseDao + BaseCondition + SpringJdbc
- 形成columns()、list()、field()、row()四象限API
- 四象限API可变参数与条件类重载
- 配合白盒代码生成器生成单表CRUD代码
