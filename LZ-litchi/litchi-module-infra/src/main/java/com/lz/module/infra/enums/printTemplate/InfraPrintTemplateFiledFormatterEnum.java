package com.lz.module.infra.enums.printTemplate;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 打印模板格式化，有关代码，不可修改
 */
@Getter
@AllArgsConstructor
public enum InfraPrintTemplateFiledFormatterEnum implements ArrayValuable<String> {

    /**
     * 文本
     */
    FILED_FORMATTER_TEXT("text", "文本"),

    /**
     * 数字
     */
    FILED_FORMATTER_NUMBER("number", "数字"),

    /**
     * 金额
     */
    FILED_FORMATTER_MONEY("money", "金额"),

    /**
     * 百分比
     */
    FILED_FORMATTER_PERCENT("percent", "百分比"),

    /**
     * 日期
     */
    FILED_FORMATTER_DATE("date", "日期"),

    /**
     * 时间
     */
    FILED_FORMATTER_DATETIME("datetime", "时间");

    public static final String[] ARRAYS =
            Arrays.stream(values()).map(InfraPrintTemplateFiledFormatterEnum::getStatus).toArray(String[]::new);

    /**
     * 状态值
     */
    private final String status;

    /**
     * 状态名
     */
    private final String name;

    @Override
    public String[] array() {
        return ARRAYS;
    }
}
