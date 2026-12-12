/** 渲染时可插入的字段（来自字段加载配置） */
export interface PrintRenderField {
  /** 字段标识，支持点路径，如 order.customerName；表格区域为数组路径，如 outList */
  id?: string;
  /** 字段显示名 */
  name?: string;
  /** 格式化器 */
  formatter?: string;
  /** 字典类型（格式化器为字典时使用） */
  dictType?: string;
  /**
   * 示例值（预览用）：
   * - 普通字段：单个值
   * - 数组字段（明细区域）：整段数组的 JSON 字符串，表格按它渲染多行
   */
  sampleValue?: string;
  /** 字段类型（字典 infra_print_template_field_type）：field 表单字段 / tableColumn 表格列 / image 图片 */
  type?: string;
}
