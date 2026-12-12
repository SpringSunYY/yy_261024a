import type { PageParam, PageResult } from '@vben/request';

import { requestClient } from '#/api/request';

export namespace PrintTemplateApi {
  /** 打印配置 */
  export interface PrintConfig {
    paper?: string; // 纸张
    orientation?: string; // 朝向
    marginTop?: number; // 上边距
    marginBottom?: number; // 下边距
    marginLeft?: number; // 左边距
    marginRight?: number; // 右边距
    offsetX?: number; // 套打横向偏移
    offsetY?: number; // 套打纵向偏移
    header?: string; // 页眉
    footer?: string; // 页脚
    showPageNumber?: boolean; // 是否显示页码
    pageNumberFormat?: string; // 页码格式
  }

  /** 字段加载配置项 */
  export interface FieldConfig {
    type?: string; // 字段类型：field 表单字段 / tableColumn 表格列 / image 图片
    id?: string; // 字段标识（点路径）；数组字段即明细区域路径，如 outList
    name?: string; // 字段名称
    formatter?: string; // 格式化器
    dictType?: string; // 字典类型（formatter 为字典时使用）
    sampleValue?: string; // 示例值：普通字段为单个值，数组字段存整段数组 JSON
  }

  /** 数据源配置 */
  export interface SourceConfig {
    params?: string; // query 参数
    pathParams?: string; // 路径插槽
    headers?: string; // 请求头
  }

  /** 版本快照 */
  export interface VersionHistory {
    version?: number; // 版本号
    content?: string; // 模板内容
    printConfig?: PrintConfig; // 打印配置
    fieldConfig?: FieldConfig[]; // 字段配置
    sourceTarget?: string; // 数据源接口
    sourceConfig?: SourceConfig; // 数据源配置
    remark?: string; // 备注
    creator?: string; // 操作人
    createTime?: string; // 时间
  }

  /** 打印模板信息 */
  export interface PrintTemplate {
    id: number; // 模板编号
    systemModuleType?: string; // 模块
    name?: string; // 模板名称
    code?: string; // 模板编码
    bizType?: number; // 业务类型
    content?: string; // 模板内容
    fieldConfig?: FieldConfig[]; // 字段加载配置
    printConfig?: PrintConfig; // 打印配置
    status?: number; // 状态
    sourceTarget?: string; // 数据源接口
    sourceConfig?: SourceConfig; // 数据源配置
    currentVersion?: number; // 当前版本
    versionHistory?: Record<number, VersionHistory>; // 版本历史
    isDefault?: number; // 是否默认
    remark?: string; // 备注
    createTime?: Date; // 创建时间
  }
}

/** 查询打印模板分页 */
export function getPrintTemplatePage(params: PageParam) {
  return requestClient.get<PageResult<PrintTemplateApi.PrintTemplate>>('/infra/print-template/page', { params });
}

/** 查询打印模板详情（version 为空时返回当前版本） */
export function getPrintTemplate(id: number, version?: number) {
  return requestClient.get<PrintTemplateApi.PrintTemplate>('/infra/print-template/get', {
    params: version === undefined ? { id } : { id, version },
  });
}

/** 新增打印模板 */
export function createPrintTemplate(data: PrintTemplateApi.PrintTemplate) {
  return requestClient.post('/infra/print-template/create', data);
}

/** 修改打印模板 */
export function updatePrintTemplate(data: PrintTemplateApi.PrintTemplate) {
  return requestClient.put('/infra/print-template/update', data);
}

/** 保存打印模板新版本（同时保存当前数据） */
export function savePrintTemplateVersion(data: PrintTemplateApi.PrintTemplate) {
  return requestClient.post<number>('/infra/print-template/save-version', data);
}

/** 删除打印模板 */
export function deletePrintTemplate(id: number) {
  return requestClient.delete(`/infra/print-template/delete?id=${id}`);
}

/** 批量删除打印模板 */
export function deletePrintTemplateList(ids: number[]) {
  return requestClient.delete(`/infra/print-template/delete-list?ids=${ids.join(',')}`);
}

/** 导出打印模板 */
export function exportPrintTemplate(params: PrintTemplateApi.PrintTemplate) {
  return requestClient.download('/infra/print-template/export-excel', {
    params,
    timeout: 300_000,
  });
}
