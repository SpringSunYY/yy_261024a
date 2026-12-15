import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { OwnerRecordApi } from '#/api/crm/ownerRecord';

import { $t } from '@vben/locales';

import { DICT_TYPE, getDictOptions, getRangePickerDefaultProps } from '#/utils';
/** 新增/修改的表单 */
export function useFormSchema(): VbenFormSchema[] {
  return [
    {
      fieldName: 'id',
      component: 'Input',
      dependencies: {
        triggerFields: [''],
        show: () => false,
      },
    },
    /** 业务类型 */
    {
      fieldName: 'bizType',
      label: $t('crm.ownerRecord.field.bizType'),
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(DICT_TYPE.CRM_OWNER_RECORD_BIZ_TYPE, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('crm.ownerRecord.field.bizType'),
        ]),
      },
    },
    /** 业务编号 */
    {
      fieldName: 'bizId',
      label: $t('crm.ownerRecord.field.bizId'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('crm.ownerRecord.field.bizId'),
        ]),
      },
    },
    /** 动作类型 */
    {
      fieldName: 'actionType',
      label: $t('crm.ownerRecord.field.actionType'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(
          DICT_TYPE.CRM_OWNER_RECORD_ACTION_TYPE,
          'number',
        ),
        placeholder: $t('ui.placeholder.select', [
          $t('crm.ownerRecord.field.actionType'),
        ]),
      },
    },
    /** 分配类型 */
    {
      fieldName: 'assignType',
      label: $t('crm.ownerRecord.field.assignType'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(
          DICT_TYPE.CRM_OWNER_RECORD_ASSIGN_TYPE,
          'number',
        ),
        placeholder: $t('ui.placeholder.select', [
          $t('crm.ownerRecord.field.assignType'),
        ]),
      },
    },
    /** 老负责人 */
    {
      fieldName: 'oldOwnerUserId',
      label: $t('crm.ownerRecord.field.oldOwnerUserId'),
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('crm.ownerRecord.field.oldOwnerUserId'),
        ]),
      },
    },
    /** 当前负责人 */
    {
      fieldName: 'currentOwnerUserId',
      label: $t('crm.ownerRecord.field.currentOwnerUserId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('crm.ownerRecord.field.currentOwnerUserId'),
        ]),
      },
    },
    /** 备注 */
    {
      fieldName: 'remark',
      label: $t('crm.ownerRecord.field.remark'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('crm.ownerRecord.field.remark'),
        ]),
      },
    },
  ];
}

/** 列表的搜索表单 */
export function useGridFormSchema(): VbenFormSchema[] {
  return [
    /** 业务类型 */
    {
      fieldName: 'bizType',
      label: $t('crm.ownerRecord.field.bizType'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(DICT_TYPE.CRM_OWNER_RECORD_BIZ_TYPE, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('crm.ownerRecord.field.bizType'),
        ]),
      },
    },
    /** 动作类型 */
    {
      fieldName: 'actionType',
      label: $t('crm.ownerRecord.field.actionType'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(
          DICT_TYPE.CRM_OWNER_RECORD_ACTION_TYPE,
          'number',
        ),
        placeholder: $t('ui.placeholder.select', [
          $t('crm.ownerRecord.field.actionType'),
        ]),
      },
    },
    /** 分配类型 */
    {
      fieldName: 'assignType',
      label: $t('crm.ownerRecord.field.assignType'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(
          DICT_TYPE.CRM_OWNER_RECORD_ASSIGN_TYPE,
          'number',
        ),
        placeholder: $t('ui.placeholder.select', [
          $t('crm.ownerRecord.field.assignType'),
        ]),
      },
    },
    /** 创建时间 */
    {
      fieldName: 'createTime',
      label: $t('crm.ownerRecord.field.createTime'),
      component: 'RangePicker',
      componentProps: {
        ...getRangePickerDefaultProps(),
        allowClear: true,
      },
    },
  ];
}

/** 列表的字段 */
export function useGridColumns(): VxeTableGridOptions<OwnerRecordApi.OwnerRecord>['columns'] {
  return [
    // { type: 'checkbox', width: 40 },
    /** 编号 */
    {
      field: 'id',
      title: $t('crm.ownerRecord.field.id'),
      minWidth: 120,
    },
    /** 业务类型 */
    {
      field: 'bizType',
      title: $t('crm.ownerRecord.field.bizType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.CRM_OWNER_RECORD_BIZ_TYPE },
      },
    },
    /** 业务编号 */
    {
      field: 'bizId',
      title: $t('crm.ownerRecord.field.bizId'),
      minWidth: 120,
    },
    {
      field: 'bizName',
      title: $t('crm.ownerRecord.field.bizName'),
      minWidth: 120,
    },
    /** 动作类型 */
    {
      field: 'actionType',
      title: $t('crm.ownerRecord.field.actionType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.CRM_OWNER_RECORD_ACTION_TYPE },
      },
    },
    /** 分配类型 */
    {
      field: 'assignType',
      title: $t('crm.ownerRecord.field.assignType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.CRM_OWNER_RECORD_ASSIGN_TYPE },
      },
    },
    /** 老负责人 */
    {
      field: 'oldOwnerUserName',
      title: $t('crm.ownerRecord.field.oldOwnerUserId'),
      minWidth: 120,
      formatter: ({ row }) => row.oldOwnerUserName ?? row.oldOwnerUserId ?? '',
    },
    /** 当前负责人 */
    {
      field: 'currentOwnerUserName',
      title: $t('crm.ownerRecord.field.currentOwnerUserId'),
      minWidth: 120,
      formatter: ({ row }) =>
        row.currentOwnerUserName ?? row.currentOwnerUserId ?? '',
    },
    /** 备注 */
    {
      field: 'remark',
      title: $t('crm.ownerRecord.field.remark'),
      minWidth: 120,
    },
    /** 创建时间 */
    {
      field: 'createTime',
      title: $t('crm.ownerRecord.field.createTime'),
      minWidth: 120,
      sortable: true,
      formatter: 'formatDateTime',
    },
    {
      title: $t('common.operation'),
      width: 200,
      fixed: 'right',
      slots: { default: 'actions' },
    },
  ];
}

/** 详情页流转记录列表的字段 */
export function useDetailGridColumns(): VxeTableGridOptions<OwnerRecordApi.OwnerRecord>['columns'] {
  return [
    /** 动作类型 */
    {
      field: 'actionType',
      title: $t('crm.ownerRecord.field.actionType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.CRM_OWNER_RECORD_ACTION_TYPE },
      },
    },
    /** 分配类型 */
    {
      field: 'assignType',
      title: $t('crm.ownerRecord.field.assignType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.CRM_OWNER_RECORD_ASSIGN_TYPE },
      },
    },
    /** 老负责人 */
    {
      field: 'oldOwnerUserName',
      title: $t('crm.ownerRecord.field.oldOwnerUserId'),
      minWidth: 140,
      formatter: ({ row }) => row.oldOwnerUserName ?? row.oldOwnerUserId ?? '',
    },
    /** 当前负责人 */
    {
      field: 'currentOwnerUserName',
      title: $t('crm.ownerRecord.field.currentOwnerUserId'),
      minWidth: 140,
      formatter: ({ row }) =>
        row.currentOwnerUserName ?? row.currentOwnerUserId ?? '',
    },
    /** 备注 */
    {
      field: 'remark',
      title: $t('crm.ownerRecord.field.remark'),
      minWidth: 160,
    },
    /** 创建时间 */
    {
      field: 'createTime',
      title: $t('crm.ownerRecord.field.createTime'),
      minWidth: 180,
      formatter: 'formatDateTime',
    },
  ];
}
