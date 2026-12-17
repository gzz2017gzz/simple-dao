# Spring JDBC Ultra API Cheat Sheet

## BaseCondition

| Category | Method | Purpose | Example |
| --- | --- | --- | --- |
| **Common (main/related tables)** | `add(String sql)` | Fixed SQL fragment，declare inside `addCondition()` | Case03 |
|  | `add(String sql, boolean condition)` | Conditional logic switch，declare inside `addCondition()` | Case03 |
|  | `add(String sql, Object value)` | Single‑parameter condition, append when value is not null | Case01 |
|  | `adds(String sql, Object ... value)` | Multi‑parameter condition for BETWEEN or fixed‑count OR | — |
|  | `add(String sql, Object[] values)` | IN condition，auto‑expand array | Case02 |
|  | `add(String sql, String value, int site)` | Fuzzy query（site=1 left‑wildcard / 2 right‑wildcard /3 both‑sides wildcard） | Case01 |
| **Main table syntactic sugar** | `and(String field, Object value)` | Main‑table equality condition，auto prepend `AND t.` | Case01 |
|  | `and(String field, String value, int site)` | Main‑table fuzzy query | Case01 |
|  | `in(String field, Object[] ids)` | Main‑table IN condition | Case01 |
|  | `notIn(String field, Object[] ids)` | Main‑table NOT IN condition | Case01 |
| **Condition finalizer** | `where()` | Output complete WHERE clause (includes WHERE keyword) | Case05 |
|  | `and()` | Output fragment starting with AND (no WHERE keyword) | Case06 |
|  | `array()` | Get parameter object array，for manual SQL assembly | Case02 |
|  | `mergeParams(BaseCondition...)` | Static utility，merge parameter arrays from multiple condition instances | Case06 |

> 
> **General Notes**

- Fuzzy query `site`：1 = `%value`，2 = `value%`，3 = `%value%`。
- For joined‑table conditions，use `add("AND u.xxx = ?", value)` directly；**do NOT use `and()` syntactic sugar**。
- `mergeParams()` passes condition instances in the same order as `?` placeholders appear in SQL。

## BaseDao

| Category | Method | Purpose | Log Overload | Example |
| --- | --- | --- | --- | --- |
| Insert | `save(T)` | Single‑row insert，auto‑fill audit columns | ✅ Yes (`save(boolean, T)`) | Case01 DAO |
| Insert | `saveBatch(List<T>)` | Batch insert | ✅ Yes (`saveBatch(boolean, List<T>)`) | Case01 DAO |
| Insert | `replace(T)` | Single‑row replace | ✅ Yes (`replace(boolean, T)`) | Use directly |
| Insert | `replaceBatch(List<T>)` | Batch replace | ✅ Yes (`replaceBatch(boolean, List<T>)`) | Use directly |
| Update | `update(T)` | Update by primary key，ignore null fields | ✅ Yes (`update(boolean, T)`) | Case01 DAO |
| Update | `updateNull(T)` | Update by primary key，include null fields | ✅ Yes (`updateNull(boolean, T)`) | Use directly |
| Update | `update(T, cond)` | Conditional update，ignore null fields | ✅ Yes (`update(boolean, T, C)`) | Use directly |
| Update | `updateNull(T, cond)` | Conditional update，include null fields | ✅ Yes (`updateNull(boolean, T, C)`) | Use directly |
| Delete | `delete(Object... ids)` | Delete by primary key，auto logical‑delete if supported | ✅ Yes (`delete(boolean, Object...)`) | Case01 DAO |
| Delete | `delete(C cond)` | Delete by condition | ✅ Yes (`delete(boolean, C)`) | Use directly |
| Single‑row query | `findById(id)` | Fetch record by primary key | ✅ Yes (`findById(boolean, id)`) | Case01 DAO |
| Single‑row query | `findById(id, lock)` | Fetch record by primary key with row‑level lock | ✅ Yes (`findById(boolean, id, lock)`) | Use directly |
| Single‑row query | `findOne(C cond)` | Fetch single record；throw exception if more than one match | ✅ Yes (`findOne(boolean, C)`) | Case01 DAO |
| List query | `list(C cond)` | Query list by condition | ✅ Yes (`list(boolean, C)`) | Case05 DAO |
| List query | `page(C cond)` | Auto pagination by condition | ✅ Yes (`page(boolean, C)`) | Case01 DAO |
| Helper | `count(C cond)` | Count rows by condition | ✅ Yes (`count(boolean, C)`) | Case01 DAO |
| Helper | `exists(C cond)` | Check whether matching record exists | ✅ Yes (`exists(boolean, C)`) | Use directly |

> 
> **General Notes**

- Audit columns(`createTime, createBy, updateTime, updateBy`) auto‑filled，no manual assignment needed。
- Logical‑delete column defaults to `dr`；configurable via `simple‑dao.logic‑delete.field`。
- `update(T, cond)` skips null fields；`updateNull(T, cond)` overwrites with null。
- `delete()` family perform logical‑delete automatically if table contains `dr` column。

## BaseSql

| Category | Method | Purpose | Log Overload | Parameter Form | Example |
| --- | --- | --- | --- | --- | --- |
| Query | `list(sql, cond, clazz)` | Multi‑row multi‑column (4 overloads) | ✅ Yes | Cond / Object array | Case05 Most‑used general list |
| Query | `row(sql, cond, clazz)` | Single‑row multi‑column (4 overloads) | ✅ Yes | Cond / Object array | Rarely used |
| Query | `columns(sql, cond, clazz)` | Multi‑row single‑column (4 overloads) | ✅ Yes | Cond / Object array | Rarely used |
| Query | `field(sql, cond, clazz)` | Single‑row single‑column (4 overloads) | ✅ Yes | Cond / Object array | Commonly used |
| Query（Slot `##`） | `list(sql, clazz, cond...)` | List query with `##` condition slot | ✅ Yes | Variable‑length Cond | Case06 Report‑oriented |
| Query（Slot `##`） | `columns0(sql, clazz, cond...)` | Single‑column query with `##` condition slot | ✅ Yes | Variable‑length Cond | Complex single‑column fetch |
| Query（Slot `##`） | `count0(sql, clazz, cond...)` | Count query with `##` condition slot | ✅ Yes | Variable‑length Cond | Manual pagination scenarios |
| Pagination | `page(sql, cond, clazz)` | Auto pagination（COUNT‑rewrite strategy） | ✅ Yes | Cond only | Case02 General pagination |
| Pagination | `page0(sql, cond, clazz)` | Fallback pagination（sub‑query strategy） | ✅ Yes | Cond only | Special cases e.g. SQL with UNION |
| Write Operation | `update(sql, Object... params)` | Execute UPDATE / DELETE；enforce WHERE‑clause check | ✅ Yes | Object array only | Commonly used |
| Batch | `batchOperate(list, sql)` | Batch execution with named parameters | ✅ Yes | List + named‑param SQL | Rarely used |

> 
> **General Notes**

- `update()` / delete‑related SQL **must contain WHERE keyword**, otherwise interception will trigger。
- Every API has `boolean logSql` overload to toggle pretty printed filled‑parameter SQL log。
- `page()` / `page0()` read `page` / `size` from condition instance and generate LIMIT clause automatically。
- Named‑parameter SQL syntax uses `:fieldName`，bind value via POJO。

> 
> **Additional Important Remarks for Slot `##`**

1. Slot mode (`list(sql, clazz, cond...)`) will **NOT auto‑append `cond.orders()` sort fragment**；`ORDER BY` must be written manually inside SQL text block。
2. Number of `##` markers inside SQL must strictly match count of passed‑in `cond` arguments；framework will throw check exception for mismatch。
3. Slot mechanism is **only available for query APIs**；`update()` / delete write‑operations do **NOT support `##` slot substitution**。
4. `and() / in() / notIn()` syntactic sugar hard‑codes table alias `t`；ensure your SQL main‑table alias matches when using these helpers。

---
 