import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';

import { erpPriceInputFormatter } from '@vben/utils';

import { z } from '#/adapter/form';
import { getBusinessSimplePage } from '#/api/crm/business';
import { getContactSimplePage } from '#/api/crm/contact';
import { getAccountSimplePage } from '#/api/erp/finance/account';
import { getSimpleUserPage } from '#/api/system/user';
import { $t } from '#/locales';
import { useCustomerSelectProps } from '#/views/crm/customer/data';

/**
 * 合同 + 销售订单 一体化表单的配置项
 *
 * 合同（CRM）与销售订单（ERP）为「同时创建、同时修改」的一体化数据，
 * 因此共用同一个表单。
 *
 * @param formType 表单类型：'create' | 'edit' | 'detail'
 */
export function useFormSchema(formType: string): VbenFormSchema[] {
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
      fieldName: 'erpSaleOrderId',
      component: 'Input',
      dependencies: {
        triggerFields: [''],
        show: () => false,
      },
    },
    // ========== 合同信息 ==========
    {
      fieldName: 'no',
      label: $t('crm.contract.field.no'),
      component: 'Input',
      componentProps: {
        placeholder: `${$t('crm.contract.field.no')} - ${$t(
          'ui.placeholder.autoGenerate',
        )}`,
        disabled: true,
      },
    },
    {
      fieldName: 'name',
      label: $t('crm.contract.field.name'),
      component: 'Input',
      rules: 'required',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('crm.contract.field.name'),
        ]),
      },
    },
    {
      fieldName: 'ownerUserId',
      label: $t('crm.contract.field.ownerUserId'),
      component: 'SearchSelect',
      componentProps: {
        api: (params: any) => getSimpleUserPage(params),
        resultField: 'list',
        labelField: 'nickname',
        valueField: 'id',
        keywordField: 'nickname',
        placeholder: $t('ui.placeholder.select', [
          $t('crm.contract.field.ownerUserId'),
        ]),
      },
      rules: 'required',
    },
    {
      fieldName: 'customerId',
      label: $t('crm.contract.field.customerId'),
      component: 'SearchSelect',
      rules: 'required',
      componentProps: {
        // 联动：选择负责人后，只搜索该负责人下的客户
        ...useCustomerSelectProps(['ownerUserId']),
        placeholder: $t('ui.placeholder.select', [
          $t('crm.contract.field.customerId'),
        ]),
      },
    },
    {
      fieldName: 'businessId',
      label: $t('crm.contract.field.businessId'),
      component: 'SearchSelect',
      componentProps: {
        api: (params: any) => getBusinessSimplePage(params),
        resultField: 'list',
        labelField: 'name',
        valueField: 'id',
        keywordField: 'name',
        // 联动：选择客户/负责人后，只搜索对应的关联商机
        filterFields: ['customerId', 'ownerUserId'],
        placeholder: $t('ui.placeholder.select', [
          $t('crm.contract.field.businessId'),
        ]),
      },
    },
    {
      fieldName: 'orderDate',
      label: $t('crm.contract.field.orderDate'),
      component: 'DatePicker',
      rules: 'required',
      componentProps: {
        showTime: true,
        format: 'YYYY-MM-DD HH:mm:ss',
        valueFormat: 'x',
        placeholder: $t('ui.placeholder.date', [
          $t('crm.contract.field.orderDate'),
        ]),
      },
    },
    {
      fieldName: 'startTime',
      label: $t('crm.contract.field.startTime'),
      component: 'DatePicker',
      componentProps: {
        showTime: false,
        format: 'YYYY-MM-DD',
        valueFormat: 'x',
        placeholder: $t('ui.placeholder.date', [
          $t('crm.contract.field.startTime'),
        ]),
      },
    },
    {
      fieldName: 'endTime',
      label: $t('crm.contract.field.endTime'),
      component: 'DatePicker',
      componentProps: {
        showTime: false,
        format: 'YYYY-MM-DD',
        valueFormat: 'x',
        placeholder: $t('ui.placeholder.date', [
          $t('crm.contract.field.endTime'),
        ]),
      },
    },
    {
      fieldName: 'signUserId',
      label: $t('crm.contract.field.signUserId'),
      component: 'SearchSelect',
      componentProps: {
        api: (params: any) => getSimpleUserPage(params),
        resultField: 'list',
        labelField: 'nickname',
        valueField: 'id',
        keywordField: 'nickname',
        placeholder: $t('ui.placeholder.select', [
          $t('crm.contract.field.signUserId'),
        ]),
      },
    },
    {
      fieldName: 'signContactId',
      label: $t('crm.contract.field.signContactId'),
      component: 'SearchSelect',
      componentProps: {
        api: (params: any) => getContactSimplePage(params),
        resultField: 'list',
        labelField: 'name',
        valueField: 'id',
        keywordField: 'name',
        // 联动：只搜索所选客户下的联系人
        filterFields: ['customerId'],
        placeholder: $t('ui.placeholder.select', [
          $t('crm.contract.field.signContactId'),
        ]),
      },
    },
    // ========== 销售订单信息 ==========
    {
      fieldName: 'saleUserId',
      label: $t('erp.saleOrder.field.saleUserIdName'),
      component: 'SearchSelect',
      componentProps: {
        api: (params: any) => getSimpleUserPage(params),
        resultField: 'list',
        labelField: 'nickname',
        valueField: 'id',
        keywordField: 'nickname',
        allowClear: true,
        placeholder: $t('ui.placeholder.select', [
          $t('erp.saleOrder.field.saleUserIdName'),
        ]),
      },
    },
    {
      fieldName: 'accountId',
      label: $t('erp.saleOrder.field.accountIdName'),
      component: 'SearchSelect',
      componentProps: {
        api: (params: any) => getAccountSimplePage(params),
        resultField: 'list',
        labelField: 'name',
        valueField: 'id',
        keywordField: 'name',
        allowClear: true,
        placeholder: $t('ui.placeholder.select', [
          $t('erp.saleOrder.field.accountIdName'),
        ]),
      },
    },
    {
      fieldName: 'depositPrice',
      label: $t('erp.saleOrder.field.depositPrice'),
      component: 'InputNumber',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrder.field.depositPrice'),
        ]),
        precision: 2,
        min: 0,
      },
      rules: z.number().min(0).optional(),
      // 说明订金的作用：审批通过后自动生成定金应收单
      help: $t('erp.saleOrder.message.depositPriceTip'),
    },
    // ========== 金额与产品 ==========
    {
      fieldName: 'products',
      label: $t('erp.saleOrder.field.items'),
      component: 'Input',
      formItemClass: 'col-span-3',
    },
    {
      fieldName: 'discountPercent',
      label: $t('crm.contract.field.discountPercent'),
      component: 'InputNumber',
      rules: z.number().min(0).max(100).default(0),
      componentProps: {
        min: 0,
        max: 100,
        precision: 2,
      },
    },
    {
      fieldName: 'discountPrice',
      label: $t('erp.saleOrder.field.discountPrice'),
      component: 'InputNumber',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrder.field.discountPrice'),
        ]),
        precision: 2,
        formatter: erpPriceInputFormatter,
        disabled: true,
      },
    },
    {
      fieldName: 'totalProductPrice',
      label: $t('crm.contract.field.totalProductPrice'),
      component: 'InputNumber',
      componentProps: {
        min: 0,
        precision: 2,
        formatter: erpPriceInputFormatter,
        disabled: true,
      },
    },
    {
      fieldName: 'totalPrice',
      label: $t('crm.contract.field.totalPrice'),
      component: 'InputNumber',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('crm.contract.field.totalPrice'),
        ]),
        precision: 2,
        formatter: erpPriceInputFormatter,
        disabled: true,
      },
    },
    {
      fieldName: 'fileUrl',
      label: $t('erp.saleOrder.field.fileUrl'),
      component: 'FileUpload',
      componentProps: {
        maxNumber: 1,
        maxSize: 10,
        accept: [
          'pdf',
          'doc',
          'docx',
          'xls',
          'xlsx',
          'txt',
          'jpg',
          'jpeg',
          'png',
        ],
        showDescription: formType !== 'detail',
        disabled: formType === 'detail',
      },
      formItemClass: 'col-span-3',
    },
    {
      fieldName: 'remark',
      label: $t('crm.contract.field.remark'),
      component: 'Textarea',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('crm.contract.field.remark'),
        ]),
        rows: 2,
      },
      formItemClass: 'col-span-3',
    },
  ];
}

/** 产品明细表格的列（合同与销售订单共用） */
export function useProductEditTableColumns(
  disabled: boolean,
): VxeTableGridOptions['columns'] {
  return [
    {
      type: 'seq',
      title: $t('erp.saleOrder.field.seq') || 'seq',
      minWidth: 50,
      fixed: 'left',
    },
    {
      field: 'productId',
      title: $t('erp.saleOrder.field.productIdName'),
      minWidth: 200,
      slots: { default: 'productId' },
    },
    {
      field: 'stockCount',
      title: $t('erp.saleOrder.field.stock'),
      minWidth: 80,
      formatter: 'formatAmount3',
    },
    {
      field: 'productBarCode',
      title: $t('erp.saleOrder.field.barCode'),
      minWidth: 120,
    },
    {
      field: 'productUnitName',
      title: $t('erp.saleOrder.field.unitName'),
      minWidth: 80,
    },
    {
      field: 'remark',
      title: $t('erp.saleOrder.field.remark'),
      minWidth: 150,
      slots: { default: 'remark' },
    },
    {
      field: 'count',
      title: $t('erp.saleOrder.field.count'),
      minWidth: 120,
      fixed: 'right',
      slots: { default: 'count' },
    },
    {
      field: 'productPrice',
      title: $t('erp.saleOrder.field.productPrice'),
      minWidth: 120,
      fixed: 'right',
      slots: { default: 'productPrice' },
    },
    {
      field: 'totalProductPrice',
      title: $t('erp.saleOrder.field.totalProductPrice'),
      minWidth: 120,
      fixed: 'right',
      formatter: 'formatToYuan',
    },
    {
      field: 'taxPercent',
      title: $t('erp.saleOrder.field.taxPercent'),
      minWidth: 105,
      fixed: 'right',
      slots: { default: 'taxPercent' },
    },
    {
      field: 'taxPrice',
      title: $t('erp.saleOrder.field.taxPrice'),
      minWidth: 120,
      fixed: 'right',
      formatter: 'formatToYuan',
    },
    {
      field: 'totalPrice',
      title: $t('erp.saleOrder.field.totalPrice'),
      minWidth: 120,
      fixed: 'right',
      formatter: 'formatToYuan',
    },
    {
      title: $t('common.operation'),
      width: 50,
      fixed: 'right',
      slots: { default: 'actions' },
      visible: !disabled,
    },
  ];
}
