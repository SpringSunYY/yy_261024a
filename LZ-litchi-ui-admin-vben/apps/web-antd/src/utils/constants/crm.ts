// =====crm枚举=====

/** 默认商机状态（name/key 为显示用中文，渲染层会通过 $t 翻译） */
export const DEFAULT_STATUSES = [
  {
    endStatus: 1,
    key: '结束',
    name: '赢单',
    percent: 100,
  },
  {
    endStatus: 2,
    key: '结束',
    name: '输单',
    percent: 0,
  },
  {
    endStatus: 3,
    key: '结束',
    name: '无效',
    percent: 0,
  },
];

/** CRM自动分配规则 */
export const CrmAutoAssignRuleIsRoundRobin = {
  /** 循环分配 */
  IS_ROUND_ROBIN_1: 1,

  /** 随机分配 */
  IS_ROUND_ROBIN_2: 2,
} as const;

/** CRM自动分配规则 */
export const CrmAutoAssignRuleAllocationMethod = {
  /** 按数量分配 */
  ALLOCATION_METHOD_1: 1,

  /** 平均分配 */
  ALLOCATION_METHOD_2: 2,
} as const;

/** CRM自动分配规则 */
export const CrmAutoAssignRuleScopeType = {
  /** 全部 */
  SCOPE_TYPE_1: 1,

  /** 满足条件 */
  SCOPE_TYPE_2: 2,
} as const;

/** CRM自动分配规则 */
export const CrmAutoAssignRuleTriggerActions = {
  /** 新增 */
  TRIGGER_ACTIONS_1: 1,

  /** 转移 */
  TRIGGER_ACTIONS_2: 2,

  /** 导入 */
  TRIGGER_ACTIONS_3: 3,

  /** 公海分配 */
  TRIGGER_ACTIONS_4: 4,
} as const;

/**
 * ERP各业务负责人流转记录，有关代码，不可更改
 */
export const CrmOwnerRecordBizType = {
  /** 客户 */
  BIZ_TYPE_1: 1,

  /** 联系人 */
  BIZ_TYPE_2: 2,

  /** 合同 */
  BIZ_TYPE_3: 3,

  /** 商机 */
  BIZ_TYPE_4: 4,

  /** 线索 */
  BIZ_TYPE_5: 5,
} as const;

/**
 * ERP各业务负责人流转记录，有关代码，不可更改
 */
export const CrmOwnerRecordActionType = {
  /** 新增 */
  ACTION_TYPE_1: 1,

  /** 转移 */
  ACTION_TYPE_2: 2,

  /** 领取公海 */
  ACTION_TYPE_3: 3,

  /** 放入公海 */
  ACTION_TYPE_4: 4,
} as const;

/**
 * ERP各业务负责人流转记录，有关代码，不可更改
 */
export const CrmOwnerRecordAssignType = {
  /** 手动分配 */
  ASSIGN_TYPE_1: 1,

  /** 自动分配 */
  ASSIGN_TYPE_2: 2,
} as const;
