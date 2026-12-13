// ========== COMMON 模块 ==========
// 全局通用状态枚举
export const CommonStatusEnum = {
  ENABLE: 0, // 开启
  DISABLE: 1, // 禁用
};

// 全局审批状态枚举（CRM 与 ERP 共用，对应后端 CommonAuditStatusEnum）
export const CommonAuditStatusEnum = {
  /** 未提交（草稿） */
  DRAFT: 0,
  /** 审批中 */
  PROCESS: 1,
  /** 审核通过 */
  APPROVE: 2,
  /** 审核不通过 */
  REJECT: 3,
  /** 已取消 */
  CANCEL: 4,
} as const;

// 全局是否枚举
export const CommonWhether = {
  /** 否 */
  WHETHER_0: 0,

  /** 是 */
  WHETHER_1: 1,
} as const;

// 全局用户类型枚举
export const UserTypeEnum = {
  MEMBER: 1, // 会员
  ADMIN: 2, // 管理员
};

export const MODULE_TYPE_ENUM = {
  SYSTEM: 'system', // 系统模块
  BIZ: 'biz', // 业务模块
  AI: 'ai', // AI 模块
  CRM: 'crm', // CRM 模块
  INFRA: 'infra', // 基础模块
  BPM: 'bpm', // 工作流模块
  ERP: 'erp', // 业务模块
};
