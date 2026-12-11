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
public enum InfraPrintTemplateFiledGroupEnum implements ArrayValuable<String> {

    /**
     * 流程
     */
    FILED_GROUP_PROCESS("process", "流程"),

    /**
     * 表单
     */
    FILED_GROUP_FORM("form", "表单"),

    /**
     * 数据
     */
    FILED_GROUP_DATA("data", "数据");

    public static final String[] ARRAYS =
            Arrays.stream(values()).map(InfraPrintTemplateFiledGroupEnum::getStatus).toArray(String[]::new);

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
