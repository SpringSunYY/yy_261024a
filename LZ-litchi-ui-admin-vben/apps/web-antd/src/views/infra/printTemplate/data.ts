import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { PrintTemplateApi } from '#/api/infra/printTemplate';

import { $t } from '@vben/locales';

import {
  DICT_TYPE,
  getDictOptions,
  getRangePickerDefaultProps,
  InfraPrintTemplateBizType,
  MODULE_TYPE_ENUM,
} from '#/utils';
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
    /** 模块 */
    {
      fieldName: 'systemModuleType',
      label: $t('infra.printTemplate.field.systemModuleType'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        disabled: true,
        options: getDictOptions(DICT_TYPE.SYSTEM_MODULE_TYPE, 'string'),
        placeholder: $t('ui.placeholder.select', [
          $t('infra.printTemplate.field.systemModuleType'),
        ]),
      },
      defaultValue: MODULE_TYPE_ENUM.ERP,
    },
    /** 模板名称 */
    {
      fieldName: 'name',
      label: $t('infra.printTemplate.field.name'),
      rules: 'required',
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.name'),
        ]),
      },
    },
    /** 模板编码 */
    {
      fieldName: 'code',
      label: $t('infra.printTemplate.field.code'),
      rules: 'required',
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.code'),
        ]),
      },
    },
    /** 业务类型 */
    {
      fieldName: 'bizType',
      label: $t('infra.printTemplate.field.bizType'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        disabled: true,
        options: getDictOptions(
          DICT_TYPE.INFRA_PRINT_TEMPLATE_BIZ_TYPE,
          'number',
        ),
        placeholder: $t('ui.placeholder.select', [
          $t('infra.printTemplate.field.bizType'),
        ]),
      },
      defaultValue: InfraPrintTemplateBizType.BIZ_TYPE_1,
    },
    /** 模板内容 */
    {
      fieldName: 'content',
      label: $t('infra.printTemplate.field.content'),
      rules: 'required',
      component: 'RichTextarea',
      componentProps: {
        moduleType: 'infra',
      },
    },
    /** 字段加载配置 */
    {
      fieldName: 'fieldConfig',
      label: $t('infra.printTemplate.field.fieldConfig'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.fieldConfig'),
        ]),
      },
    },
    /** 打印配置 */
    {
      fieldName: 'printConfig',
      label: $t('infra.printTemplate.field.printConfig'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.printConfig'),
        ]),
      },
    },
    /** 状态 */
    {
      fieldName: 'status',
      label: $t('infra.printTemplate.field.status'),
      rules: 'required',
      component: 'I18nRadioGroup',
      componentProps: {
        options: getDictOptions(DICT_TYPE.COMMON_STATUS, 'number'),
        buttonStyle: 'solid',
        optionType: 'button',
      },
    },
    /** 数据源接口 */
    {
      fieldName: 'sourceTarget',
      label: $t('infra.printTemplate.field.sourceTarget'),
      rules: 'required',
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.sourceTarget'),
        ]),
      },
    },
    /** 数据源配置 */
    {
      fieldName: 'sourceConfig',
      label: $t('infra.printTemplate.field.sourceConfig'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.sourceConfig'),
        ]),
      },
    },
    /** 当前版本 */
    {
      fieldName: 'currentVersion',
      label: $t('infra.printTemplate.field.currentVersion'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.currentVersion'),
        ]),
      },
    },
    /** 版本历史 */
    {
      fieldName: 'versionHistory',
      label: $t('infra.printTemplate.field.versionHistory'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.versionHistory'),
        ]),
      },
    },
    /** 是否默认 */
    {
      fieldName: 'isDefault',
      label: $t('infra.printTemplate.field.isDefault'),
      rules: 'required',
      component: 'I18nRadioGroup',
      componentProps: {
        options: getDictOptions(DICT_TYPE.COMMON_WHETHER, 'number'),
        buttonStyle: 'solid',
        optionType: 'button',
      },
    },
    /** 备注 */
    {
      fieldName: 'remark',
      label: $t('infra.printTemplate.field.remark'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.remark'),
        ]),
      },
    },
  ];
}

/** 列表的搜索表单 */
export function useGridFormSchema(): VbenFormSchema[] {
  return [
    /** 模块 */
    {
      fieldName: 'systemModuleType',
      label: $t('infra.printTemplate.field.systemModuleType'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(DICT_TYPE.SYSTEM_MODULE_TYPE, 'string'),
        placeholder: $t('ui.placeholder.select', [
          $t('infra.printTemplate.field.systemModuleType'),
        ]),
      },
    },
    /** 模板名称 */
    {
      fieldName: 'name',
      label: $t('infra.printTemplate.field.name'),
      component: 'Input',
      componentProps: {
        allowClear: true,
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.name'),
        ]),
      },
    },
    /** 模板编码 */
    {
      fieldName: 'code',
      label: $t('infra.printTemplate.field.code'),
      component: 'Input',
      componentProps: {
        allowClear: true,
        placeholder: $t('ui.placeholder.input', [
          $t('infra.printTemplate.field.code'),
        ]),
      },
    },
    /** 业务类型 */
    {
      fieldName: 'bizType',
      label: $t('infra.printTemplate.field.bizType'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(
          DICT_TYPE.INFRA_PRINT_TEMPLATE_BIZ_TYPE,
          'number',
        ),
        placeholder: $t('ui.placeholder.select', [
          $t('infra.printTemplate.field.bizType'),
        ]),
      },
    },
    /** 状态 */
    {
      fieldName: 'status',
      label: $t('infra.printTemplate.field.status'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(DICT_TYPE.COMMON_STATUS, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('infra.printTemplate.field.status'),
        ]),
      },
    },
    /** 是否默认 */
    {
      fieldName: 'isDefault',
      label: $t('infra.printTemplate.field.isDefault'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(DICT_TYPE.COMMON_WHETHER, 'boolean'),
        placeholder: $t('ui.placeholder.select', [
          $t('infra.printTemplate.field.isDefault'),
        ]),
      },
    },
    /** 创建时间 */
    {
      fieldName: 'createTime',
      label: $t('infra.printTemplate.field.createTime'),
      component: 'RangePicker',
      componentProps: {
        ...getRangePickerDefaultProps(),
        allowClear: true,
      },
    },
  ];
}

/** 列表的字段 */
export function useGridColumns(): VxeTableGridOptions<PrintTemplateApi.PrintTemplate>['columns'] {
  return [
    { type: 'checkbox', width: 40 },
    /** 模板编号 */
    {
      field: 'id',
      title: $t('infra.printTemplate.field.id'),
      minWidth: 120,
    },
    /** 模块 */
    {
      field: 'systemModuleType',
      title: $t('infra.printTemplate.field.systemModuleType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.SYSTEM_MODULE_TYPE },
      },
    },
    /** 模板名称 */
    {
      field: 'name',
      title: $t('infra.printTemplate.field.name'),
      minWidth: 120,
    },
    /** 模板编码 */
    {
      field: 'code',
      title: $t('infra.printTemplate.field.code'),
      minWidth: 120,
    },
    /** 业务类型 */
    {
      field: 'bizType',
      title: $t('infra.printTemplate.field.bizType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.INFRA_PRINT_TEMPLATE_BIZ_TYPE },
      },
    },
    /** 模板内容 */
    {
      field: 'content',
      title: $t('infra.printTemplate.field.content'),
      minWidth: 120,
      cellRender: {
        name: 'CellJson',
      },
    },
    /** 字段加载配置 */
    {
      field: 'fieldConfig',
      title: $t('infra.printTemplate.field.fieldConfig'),
      minWidth: 120,
      cellRender: {
        name: 'CellJson',
      },
    },
    /** 打印配置 */
    {
      field: 'printConfig',
      title: $t('infra.printTemplate.field.printConfig'),
      minWidth: 120,
      cellRender: {
        name: 'CellJson',
      },
    },
    /** 状态 */
    {
      field: 'status',
      title: $t('infra.printTemplate.field.status'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_STATUS },
      },
    },
    /** 数据源接口 */
    {
      field: 'sourceTarget',
      title: $t('infra.printTemplate.field.sourceTarget'),
      minWidth: 120,
    },
    /** 数据源配置 */
    {
      field: 'sourceConfig',
      title: $t('infra.printTemplate.field.sourceConfig'),
      minWidth: 120,
      cellRender: {
        name: 'CellJson',
      },
    },
    /** 当前版本 */
    {
      field: 'currentVersion',
      title: $t('infra.printTemplate.field.currentVersion'),
      minWidth: 120,
    },
    /** 版本历史 */
    {
      field: 'versionHistory',
      title: $t('infra.printTemplate.field.versionHistory'),
      minWidth: 120,
      cellRender: {
        name: 'CellJson',
      },
    },
    /** 是否默认 */
    {
      field: 'isDefault',
      title: $t('infra.printTemplate.field.isDefault'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_WHETHER },
      },
    },
    /** 备注 */
    {
      field: 'remark',
      title: $t('infra.printTemplate.field.remark'),
      minWidth: 120,
    },
    /** 创建时间 */
    {
      field: 'createTime',
      title: $t('infra.printTemplate.field.createTime'),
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
