import type { PageParam, PageResult } from '@vben/request';
import type { Dayjs } from 'dayjs';

import { requestClient } from '#/api/request';

export namespace PrintTemplateApi {
  /** 打印模板信息 */
  export interface PrintTemplate {
    id: number; // 模板编号
    systemModuleType?: string; // 模块
    name?: string; // 模板名称
    code?: string; // 模板编码
    bizType?: number; // 业务类型
    content?: string; // 模板内容
    printConfig: string; // 打印配置
    status?: number; // 状态
    sourceTarget?: string; // 数据源接口
    sourceConfig: string; // 数据源配置
    currentVersion?: number; // 当前版本
    versionHistory: string; // 版本历史
    isDefault?: boolean; // 是否默认
    remark: string; // 备注
  }
}

/** 查询打印模板分页 */
export function getPrintTemplatePage(params: PageParam) {
  return requestClient.get<PageResult<PrintTemplateApi.PrintTemplate>>('/infra/print-template/page', { params });
}

/** 查询打印模板详情 */
export function getPrintTemplate(id: number) {
  return requestClient.get<PrintTemplateApi.PrintTemplate>(`/infra/print-template/get?id=${id}`);
}

/** 新增打印模板 */
export function createPrintTemplate(data: PrintTemplateApi.PrintTemplate) {
  return requestClient.post('/infra/print-template/create', data);
}

/** 修改打印模板 */
export function updatePrintTemplate(data: PrintTemplateApi.PrintTemplate) {
  return requestClient.put('/infra/print-template/update', data);
}

/** 删除打印模板 */
export function deletePrintTemplate(id: number) {
  return requestClient.delete(`/infra/print-template/delete?id=${id}`);
}

/** 批量删除打印模板 */
export function deletePrintTemplateList(ids: number[]) {
  return requestClient.delete(`/infra/print-template/delete-list?ids=${ids.join(',')}`)
}

/** 导出打印模板 */
export function exportPrintTemplate(params: PrintTemplateApi.PrintTemplate) {
  return requestClient.download('/infra/print-template/export-excel',
          {
            params,
            timeout:300_00
          });
}