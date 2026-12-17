## [1.2.5] - Unreleased
### Added
- Added `BaseCondition.limit()` to reduce boilerplate in manual pagination scenarios.
### Fixed
- Fixed `columns(String, Cond, Class)` invoking the wrong overload, which silently dropped WHERE conditions; now calls the correct overload.
### Changed
- Rewrote `assemble()` from regex replacement to indexOf-based assembly (performance + robustness, no behavior change).
### Docs
- README item 15: wording correction, BaseDao → BaseSql.
### Examples
- demo01's log.log contained the wrong content; replace it with the run log of example 01.

---

## [1.2.4] 2026-12-03
### Added
- Added the slot-style API, making report queries more concise.
- Added the dedicated multi-parameter method `adds(String sql, Object... values)`, further simplifying condition assembly.
### Changed
- The orders clause and extended condition (`extendCondition`) are now annotated with `@JsonIgnore` to block HTTP parameter binding.
- The orders clause and extended condition now go through SQL security checks to prevent write operations.
- Fuzzy query in `BaseCondition` now validates the site range.

---

## [1.2.3] 2026-10-30
### Added
- Added multi-datasource example Demo09.
- Added a complete SpringBoot 4.x example set.
### Changed
- Refactored `save()` and `update()` implementations to ensure accurate audit behavior.
- Refactored the **code generator** to depend on the SpringJdbcUltra library, achieving a self-hosting (bootstrap) effect.

---

## [1.2.2] 2026-09-25
### Added
- Added `SqlSecurityChecker` for SQL security checks.
- Added global log-control configuration options.
- Added a configurable delete-flag field name.
### Changed
- Optimized SQL parameter filling and log printing performance.
- Optimized the replacement-based pagination count generation algorithm.

---

## [1.2.1] 2026-04-28
### Added
- Added pagination dialect support for all supported databases.
- Added the `UserIdProvider` interface for audit fields.

---

## [1.2.0] 2026-04-22
### First Public Release
- Refactored BaseDao with chained single-table SQL generation.
- Added `mergeParams(BaseCondition...)`, merging the parameters of multiple condition classes into a single parameter array, enabling complex multi-condition queries. (committed 2026-02-14)
- Bundled SpringJdbcUltra source code.
- Bundled 8 production examples.
- Bundled code generator source (frontend & backend).
- Bundled management-system foundation (frontend & backend).
- Published to Maven Central.

---

## [1.1.0] 2018
### Internal Release
- Added the single-table object-mapping layer for BaseDAO.
- The four-quadrant APIs gained `logSql` overloads, letting callers control whether SQL is logged on a per-query basis.

---

## [1.0.0] 2010
### Internal Release
- BaseDao + BaseCondition + SpringJdbc.
- Established the four-quadrant API: `columns()`, `list()`, `field()`, `row()`.
- Varargs and condition-class overloads for the four-quadrant API.
- Paired with the white-box code generator for single-table CRUD code.
