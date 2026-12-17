package com.simple.common.base;

import static com.simple.common.base.key.Const.BLANK;
import static com.simple.common.base.key.Const.EMPTY;
import static com.simple.common.base.key.Const.INT_0;
import static com.simple.common.base.key.Const.INT_1;
import static com.simple.common.base.key.Const.INT_10;
import static java.lang.Boolean.TRUE;
import static org.springframework.util.Assert.isTrue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.simple.common.base.utils.Sql;
import com.simple.common.base.utils.SqlSecurityChecker;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * @author 高振中
 * @summary 【拼加条件】基类
 * @date 2026-10-30 08:32:52
 **/
@Setter
@Getter
public abstract class BaseCondition {
	@Schema(description = "导出字段")
	private List<String> fields = new ArrayList<>();// 参数值
	@Schema(hidden = true)
	private List<Object> param = new ArrayList<>();// 参数值
	@Schema(hidden = true)
	private StringBuilder condition = new StringBuilder();// 条件语句
	@Schema(hidden = true) @Accessors(chain = true) @JsonIgnore
	private String orders = EMPTY;// 排序子句
	@JsonIgnore
	private String extendCondition = EMPTY;// 扩展条件(权限子句...)
	@Schema(description = "页大小")
	private Integer size = INT_10;// 页大小(每页记录个数)
	@Schema(description = "当前页")
	private Integer page = INT_1;// 当前页

	public void setOrders(String orders) {
		SqlSecurityChecker.check(orders);
		this.orders = orders;
	}

	/**
	 * @param sql   SQL片段
	 * @param value 字段值变量
	 * @方法说明 拼加运算符(=, >, <, < >, ! =)和参数(用于联表)
	 */
	protected final void add(final String sql, final Object value) {
		if (StringUtils.hasText(sql) && !ObjectUtils.isEmpty(value)) {
			condition.append(BLANK).append(sql);
			param.add(value);
		}
	}

	/**
	 * @param sql    字段名表达式
	 * @param values 字段值数组
	 * @方法说明 拼加IN/NOT IN子句(主表/关联表)
	 */
	protected final void add(final String sql, final Object[] values) {
		if (StringUtils.hasText(sql) && !ObjectUtils.isEmpty(values)) {
			condition.append(BLANK).append(sql).append(Sql.in(values));
			param.addAll(Arrays.asList(values));
		}
	}

	/**
	 * @param sql   字段名表达式
	 * @param value 字段值变量
	 * @param site  %出现的位置
	 * @方法说明 拼加LIKE条件:site=1->%张三,site=2->张三%,site=3->%张三%(用于主表,非主表)
	 */
	protected final void add(final String sql, final String value, final int site) {
		if (StringUtils.hasText(sql) && StringUtils.hasText(value)) {
			isTrue(site < 4 && site > 0, String.format("[%s]片断LIKE位置非法: site=[%d]，只允许 1/2/3", sql, site));
			condition.append(BLANK).append(sql);
			String escaped = value.replace("%", "\\%").replace("_", "\\_");
			switch (site) {
			case 1 -> param.add("%" + escaped);
			case 2 -> param.add(escaped + "%");
			case 3 -> param.add("%" + escaped + "%");
			}
		}
	}

	/**
	 * @方法说明 条件参数List转数组
	 */
	public final Object[] array() {
		return param.toArray();
	}

	/**
	 * @方法说明 把第一个AND换成WHERE
	 */
	public final String where() {
		return and().replaceFirst("(?i)(AND)", "WHERE");
	}

	/**
	 * @方法说明 取条件字符串
	 */
	public final String and() {
		condition.setLength(INT_0);/* 清除查询条件 */
		param.clear();/* 清除参数列表 */
		addCondition();
		this.addUnsafe(extendCondition);
		return condition.toString();
	}

	/**
	 * @方法说明 拼加条件(在具体的条件类中实现)
	 */
	protected abstract void addCondition();

	/**
	 * @方法说明 取排序子句
	 */
	protected final String orders() {
		return StringUtils.hasText(orders) ? " ORDER BY " + orders : EMPTY;
	}

	/**
	 * @param field 字段名表达式
	 * @param value 字段值变量
	 * @方法说明 拼加运算符(=, >, <, < >, ! =)和参数(主表)
	 */
	protected final void and(final String field, final Object value) {
		add("AND t." + field + " ?", value);
	}

	/**
	 * @param field 字段名表达式
	 * @param value 字段值变量
	 * @param site  %出现的位置 site=1->%张三,site=2->张三%,site=3->%张三%
	 * @方法说明 拼加LIKE条件(主表)
	 */
	protected final void and(final String field, final String value, final int site) {
		add("AND t." + field + " ?", value, site);
	}

	/**
	 * @param sql   String
	 * @param logic boolean
	 * @方法说明 根据参数判断是否拼接条件
	 */
	protected final void add(final String sql, Boolean logic) {
		if (TRUE.equals(logic) && StringUtils.hasText(sql)) {
			SqlSecurityChecker.check(sql);
			condition.append(BLANK).append(sql);
		}
	}

	/**
	 * @param sql String
	 * @方法说明 根据参数判断是否拼接条件
	 */
	protected final void add(final String sql) {
		add(sql, TRUE);
	}

	/**
	 * @param field 字段名表达式
	 * @param ids   字段值数组
	 * @方法说明 拼加IN子句(主表)
	 */
	protected final void in(final String field, final Object[] ids) {
		add("AND t." + field + " IN ", ids);
	}

	/**
	 * @param field 字段名表达式
	 * @param ids   字段值数组
	 * @方法说明 拼加NOT IN子句(主表)
	 */
	protected final void notIn(final String field, final Object[] ids) {
		add("AND t." + field + " NOT IN ", ids);
	}

	/**
	 * @方法说明 合并条件参数
	 */
	public static Object[] mergeParams(BaseCondition... conds) {
		return Arrays.stream(conds).flatMap(cond -> cond.getParam().stream()).toArray();
	}

	/**
	 * @方法说明 动态外部SQL片段，执行安全检测
	 */
	protected final void addUnsafe(final String sql) {
		addUnsafe(sql, TRUE);
	}

	protected final void addUnsafe(final String sql, boolean logic) {
		if (TRUE.equals(logic) && StringUtils.hasText(sql)) {
			SqlSecurityChecker.check(sql);
			condition.append(BLANK).append(sql);
		}
	}

	/**
	 * @方法说明 用于BETWEEN 或固定个数的OR
	 */
	protected final void adds(String sql, Object... values) {
		if (!ObjectUtils.isEmpty(values) && StringUtils.hasText(sql)) {
			long marks = sql.chars().filter(c -> c == '?').count();
			isTrue(marks == values.length, String.format("[%s]中占位符与参数个数不匹配:[%d]个 ?, 传入[%d]个参数", sql, marks, values.length));
			condition.append(" ").append(sql);
			param.addAll(Arrays.asList(values));
		}
	}
	
    /**
     * @方法说明 MySql分页子句(手工分页专用)
     */
    public String limit() {
        return " LIMIT " + (page - INT_1) * size + "," + size;
    }
}
