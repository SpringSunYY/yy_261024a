package com.lz.module.infra.controller.admin.printTemplate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 打印模板 - 字段加载配置项 VO
 *
 * <p>{@code field_config} 以本对象组成的 JSON 数组保存（扁平数组），
 * 用于编辑器 {@code @} 弹层可插入的字段。
 *
 * @author 荔枝软件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理后台 - 打印模板字段加载配置项")
public class PrintTemplateFieldConfigVO {

    @Schema(description = "字段标识（点路径）", example = "order.customerName")
    private String id;

    @Schema(description = "字段名称", example = "客户名称")
    private String name;

    @Schema(description = "分组：process 流程 / form 表单 / data 数据", example = "data")
    private String group;

    @Schema(description = "格式化器", example = "money")
    private String formatter;

    @Schema(description = "示例值，用于预览", example = "1000.00")
    private String sampleValue;

}
