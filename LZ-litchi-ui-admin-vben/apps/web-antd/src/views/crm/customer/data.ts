import type { Recordable } from '@vben/types';

import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';

import { h } from 'vue';

import { getCustomerSimplePage } from '#/api/crm/customer';
import { getAreaTree } from '#/api/infra/area';
import { getSimpleUserPage } from '#/api/system/user';
import { $t } from '#/locales';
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
    {
      fieldName: 'name',
      label: $t('crm.customer.field.name'),
      component: 'Input',
      rules: 'required',
    },
    // 客户来源为级联选择，字段由 form.vue 动态追加，不在这里声明
    {
      fieldName: 'mobile',
      label: $t('crm.customer.field.mobile'),
      component: 'Input',
      // 手机号格式校验（是否唯一由 form.vue 通过插槽异步校验）
      rules: 'mobile',
    },
    {
      fieldName: 'ownerUserId',
      label: $t('crm.customer.field.ownerUserId'),
      component: 'SearchSelect',
      componentProps: {
        api: (params: any) => getSimpleUserPage(params),
        resultField: 'list',
        labelField: 'nickname',
        valueField: 'id',
        keywordField: 'nickname',
        allowClear: true,
        placeholder: $t('ui.placeholder.select', [
          $t('crm.customer.field.ownerUserId'),
        ]),
      },
      dependencies: {
        triggerFields: ['id'],
        disabled: ({ id }) => id !== null && id !== undefined,
      },
      help: $t('crm.customer.help.ownerUserId'),
    },
    {
      fieldName: 'telephone',
      label: $t('crm.customer.field.telephone'),
      component: 'Input',
    },
    {
      fieldName: 'email',
      label: $t('crm.customer.field.email'),
      component: 'Input',
    },
    {
      fieldName: 'wechat',
      label: $t('crm.customer.field.wechat'),
      component: 'Input',
    },
    {
      fieldName: 'qq',
      label: $t('crm.customer.field.qq'),
      component: 'Input',
    },
    {
      fieldName: 'industryId',
      label: $t('crm.customer.field.industryId'),
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(DICT_TYPE.CRM_CUSTOMER_INDUSTRY),
      },
    },
    {
      fieldName: 'level',
      label: $t('crm.customer.field.level'),
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(DICT_TYPE.CRM_CUSTOMER_LEVEL),
      },
    },
    {
      fieldName: 'areaCode',
      label: $t('crm.customer.field.areaCode'),
      component: 'ApiTreeSelect',
      componentProps: {
        api: () => getAreaTree(),
        fieldNames: { label: 'name', value: 'code', children: 'children' },
      },
    },
    {
      fieldName: 'detailAddress',
      label: $t('crm.customer.field.detailAddress'),
      component: 'Input',
    },
    {
      fieldName: 'contactNextTime',
      label: $t('crm.customer.field.contactNextTime'),
      component: 'DatePicker',
      componentProps: {
        showTime: true,
        format: 'YYYY-MM-DD HH:mm:ss',
        valueFormat: 'x',
      },
    },
    /** 初次成交时间 */
    {
      fieldName: 'firstTransactionTime',
      label: $t('crm.customer.field.firstTransactionTime'),
      component: 'DatePicker',
      componentProps: {
        showTime: true,
        format: 'YYYY-MM-DD HH:mm:ss',
        valueFormat: 'x',
      },
    },
    {
      fieldName: 'remark',
      label: $t('crm.customer.field.remark'),
      component: 'Textarea',
    },
  ];
}

/** 列表的搜索表单 */
export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      fieldName: 'name',
      label: $t('crm.customer.field.name'),
      component: 'Input',
    },
    {
      fieldName: 'mobile',
      label: $t('crm.customer.field.mobile'),
      component: 'Input',
    },
    {
      fieldName: 'telephone',
      label: $t('crm.customer.field.telephone'),
      component: 'Input',
    },
    {
      fieldName: 'createTime',
      label: $t('crm.customer.field.createTime'),
      component: 'RangePicker',
      componentProps: {
        ...getRangePickerDefaultProps(),
        allowClear: true,
      },
    },
  ];
}

/**
 * 客户查重弹窗的搜索表单
 *
 * <p>只保留「客户名称」与「手机号码」两个条件，二者至少填写一个（校验在 duplicate-modal.vue 中处理）。
 */
export function useDuplicateGridFormSchema(): VbenFormSchema[] {
  return [
    {
      fieldName: 'name',
      label: $t('crm.customer.field.name'),
      component: 'Input',
    },
    {
      fieldName: 'mobile',
      label: $t('crm.customer.field.mobile'),
      component: 'Input',
    },
  ];
}

/** 列表的字段 */
export function useGridColumns(): VxeTableGridOptions['columns'] {
  return [
    {
      field: 'name',
      title: $t('crm.customer.field.name'),
      fixed: 'left',
      slots: {
        default: 'name',
      },
    },
    {
      field: 'sourceName',
      title: $t('crm.customer.field.source'),
    },
    {
      field: 'mobile',
      title: $t('crm.customer.field.mobile'),
    },
    {
      field: 'telephone',
      title: $t('crm.customer.field.telephone'),
    },
    {
      field: 'email',
      title: $t('crm.customer.field.email'),
    },
    {
      field: 'detailAddress',
      title: $t('crm.customer.field.detailAddress'),
    },
    {
      field: 'industryId',
      title: $t('crm.customer.field.industryId'),
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.CRM_CUSTOMER_INDUSTRY },
      },
    },
    {
      field: 'level',
      title: $t('crm.customer.field.level'),
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.CRM_CUSTOMER_LEVEL },
      },
    },
    {
      field: 'ownerUserName',
      title: $t('crm.customer.field.ownerUserName'),
    },
    {
      field: 'ownerUserDeptName',
      title: $t('crm.customer.field.ownerUserDeptName'),
    },
    {
      field: 'contactNextTime',
      title: $t('crm.customer.field.contactNextTime'),
      formatter: 'formatDateTime',
    },
    {
      field: 'contactLastTime',
      title: $t('crm.customer.field.contactLastTime'),
      formatter: 'formatDateTime',
    },
    /** 初次成交时间 */
    {
      field: 'firstTransactionTime',
      title: $t('crm.customer.field.firstTransactionTime'),
      minWidth: 120,
      formatter: 'formatDateTime',
    },
    {
      field: 'updateTime',
      title: $t('crm.customer.field.updateTime'),
      formatter: 'formatDateTime',
    },
    {
      field: 'createTime',
      title: $t('crm.customer.field.createTime'),
      formatter: 'formatDateTime',
    },
    {
      title: $t('common.operation'),
      width: 180,
      fixed: 'right',
      slots: { default: 'actions' },
    },
  ];
}

/**
 * 客户选项渲染：客户名称居左，手机号居右
 *
 * 用于客户选择器（SearchSelect）的下拉选项展示。
 */
export function customerOptionRender(option: Recordable<any>) {
  const label = option?.label ?? '';
  const mobile = option?.mobile ?? '';
  return h(
    'div',
    { class: 'flex w-full oderItems-center justify-between gap-4' },
    [
      h('span', { class: 'truncate' }, label),
      mobile
        ? h('span', { class: 'text-muted-foreground shrink-0 text-xs' }, mobile)
        : null,
    ],
  );
}

/**
 * 客户选择器的组件属性
 *
 * @param filterFields 联动的表单字段名，如按负责人筛选
 */
export function useCustomerSelectProps(filterFields: string[] = []) {
  return {
    api: (query: any) => getCustomerSimplePage(query),
    resultField: 'list',
    labelField: 'name',
    valueField: 'id',
    keywordField: 'name',
    filterFields,
    optionRender: customerOptionRender,
    placeholder: $t('ui.placeholder.select', [$t('crm.customer.field.name')]),
  };
}
