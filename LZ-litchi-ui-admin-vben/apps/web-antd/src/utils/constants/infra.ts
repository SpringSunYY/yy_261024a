// ========== INFRA 模块 ==========
/**
 * 代码生成模板类型
 */
export const InfraCodegenTemplateTypeEnum = {
  CRUD: 1, // 基础 CRUD
  TREE: 2, // 树形 CRUD
  SUB: 15, // 主子表 CRUD
};

/**
 * 任务状态的枚举
 */
export const InfraJobStatusEnum = {
  INIT: 0, // 初始化中
  NORMAL: 1, // 运行中
  STOP: 2, // 暂停运行
};

/**
 * API 异常数据的处理状态
 */
export const InfraApiErrorLogProcessStatusEnum = {
  INIT: 0, // 未处理
  DONE: 1, // 已处理
  IGNORE: 2, // 已忽略
};

/**
 * 打印业务类型，有关代码，不可修改
 */
export const InfraPrintTemplateBizType = {
  /** ERP采购订单 */
  BIZ_TYPE_1: 1,
} as const;

/**
 * 打印模板格式化，有关代码，不可修改
 *
 * 命名规则：值 = 实际调用的格式化方法名（便于见名知意），字典类固定为 dict。
 */
export const InfraPrintTemplateFiledFormatter = {
  /** 文本（原样输出） */
  FILED_FORMATTER_TEXT: 'text',

  /** 金额（formateToYuan） */
  FILED_FORMATTER_FORMATE_TO_YUAN: 'formateToYuan',

  /** 百分比（formatePercent） */
  FILED_FORMATTER_FORMATE_PERCENT: 'formatePercent',

  /** 日期（formatDate） */
  FILED_FORMATTER_FORMAT_DATE: 'formatDate',

  /** 时间（formatDateTime） */
  FILED_FORMATTER_FORMAT_DATE_TIME: 'formatDateTime',

  /** 字典（getDictLabel，配合字典类型使用） */
  FILED_FORMATTER_DICT: 'dict',

  /** 当前用户 */
  FILED_FORMATTER_CURRENT_USER: 'currentUser',

  /** 当前时间 */
  FILED_FORMATTER_CURRENT_TIME: 'currentTime',

  /** 当前日期 */
  FILED_FORMATTER_CURRENT_DATE: 'currentDate',
} as const;

/**
 * 打印模板字段类型
 */
export const InfraPrintTemplateFieldType = {
  /** 表单 */
  FIELD_TYPE_FIELD: 'field',

  /** 表格列 */
  FIELD_TYPE_TABLE_COLUMN: 'tableColumn',

  /** 图片 */
  FIELD_TYPE_IMAGE: 'image',
} as const;
