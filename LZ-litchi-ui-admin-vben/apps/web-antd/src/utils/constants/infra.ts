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
 */
export const InfraPrintTemplateFiledFormatter = {
  /** 文本  默认*/
  FILED_FORMATTER_TEXT: 'text',

  /** 数字 */
  FILED_FORMATTER_NUMBER: 'number',

  /** 金额 */
  FILED_FORMATTER_MONEY: 'money',

  /** 百分比 */
  FILED_FORMATTER_PERCENT: 'percent',

  /** 日期 */
  FILED_FORMATTER_DATE: 'date',

  /** 时间 */
  FILED_FORMATTER_DATETIME: 'datetime',

  /** 字典（配合字典类型使用） */
  FILED_FORMATTER_DICT: 'dict',

  /** 当前用户 */
  FILED_FORMATTER_CURRENT_USER: 'currentUser',

  /** 当前时间 */
  FILED_FORMATTER_CURRENT_TIME: 'currentTime',

  /** 当前日期 */
  FILED_FORMATTER_CURRENT_DATE: 'currentDate',
} as const;
