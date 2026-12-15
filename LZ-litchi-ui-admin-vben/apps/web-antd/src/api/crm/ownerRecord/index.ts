import type { PageParam, PageResult } from '@vben/request';
import type { Dayjs } from 'dayjs';

import { requestClient } from '#/api/request';

export namespace OwnerRecordApi {
  /** CRM 负责人流转记录信息 */
  export interface OwnerRecord {
    id: number; // 编号
    bizType: number; // 业务类型
    bizId: number; // 业务编号
    bizName?: string; // 业务名称（回显）
    actionType?: number; // 动作类型
    assignType?: number; // 分配类型
    oldOwnerUserId: number; // 老负责人
    oldOwnerUserName?: string; // 老负责人姓名（回显）
    currentOwnerUserId?: number; // 当前负责人
    currentOwnerUserName?: string; // 当前负责人姓名（回显）
    remark: string; // 备注
  }
}

/** 查询CRM 负责人流转记录分页 */
export function getOwnerRecordPage(params: PageParam) {
  return requestClient.get<PageResult<OwnerRecordApi.OwnerRecord>>('/crm/owner-record/page', { params });
}

/** 查询CRM 负责人流转记录详情 */
export function getOwnerRecord(id: number) {
  return requestClient.get<OwnerRecordApi.OwnerRecord>(`/crm/owner-record/get?id=${id}`);
}

/** 新增CRM 负责人流转记录 */
export function createOwnerRecord(data: OwnerRecordApi.OwnerRecord) {
  return requestClient.post('/crm/owner-record/create', data);
}

/** 修改CRM 负责人流转记录 */
export function updateOwnerRecord(data: OwnerRecordApi.OwnerRecord) {
  return requestClient.put('/crm/owner-record/update', data);
}

/** 删除CRM 负责人流转记录 */
export function deleteOwnerRecord(id: number) {
  return requestClient.delete(`/crm/owner-record/delete?id=${id}`);
}

/** 批量删除CRM 负责人流转记录 */
export function deleteOwnerRecordList(ids: number[]) {
  return requestClient.delete(`/crm/owner-record/delete-list?ids=${ids.join(',')}`)
}

/** 导出CRM 负责人流转记录 */
export function exportOwnerRecord(params: OwnerRecordApi.OwnerRecord) {
  return requestClient.download('/crm/owner-record/export-excel',
          {
            params,
            timeout:300_00
          });
}