import type { TableColumnsType } from 'ant-design-vue';

import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { DescriptionItemSchema } from '#/components/description';

import { h } from 'vue';

import { erpPriceInputFormatter, formatDateTime } from '@vben/utils';

import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

/** 详情头部的配置 */
export function useDetailSchema(): DescriptionItemSchema[] {
  return [
    {
      field: 'customerName',
      label: $t('crm.contract.field.customerName'),
    },
    {
      field: 'totalPrice',
      label: $t('crm.contract.field.totalPrice'),
      content: (data) => erpPriceInputFormatter(data?.totalPrice) as string,
    },
    {
      field: 'orderDate',
      label: $t('crm.contract.field.orderDate'),
      content: (data) => formatDateTime(data?.orderDate) as string,
    },
    {
      field: 'ownerUserName',
      label: $t('crm.contract.field.ownerUserName'),
    },
  ];
}

/** 合同详情基本信息的配置 */
export function useDetailBaseSchema(): DescriptionItemSchema[] {
  return [
    {
      field: 'no',
      label: $t('crm.contract.field.no'),
    },
    {
      field: 'name',
      label: $t('crm.contract.field.name'),
    },
    {
      field: 'customerName',
      label: $t('crm.contract.field.customerName'),
    },
    {
      field: 'businessName',
      label: $t('crm.contract.field.businessName'),
    },
    {
      field: 'totalProductPrice',
      label: $t('crm.contract.field.totalProductPrice'),
      content: (data) =>
        erpPriceInputFormatter(data?.totalProductPrice) as string,
    },
    {
      field: 'totalPrice',
      label: $t('crm.contract.field.totalPrice'),
      content: (data) => erpPriceInputFormatter(data?.totalPrice) as string,
    },
    {
      field: 'totalReceivablePrice',
      label: $t('crm.contract.field.totalReceivablePrice'),
      content: (data) =>
        erpPriceInputFormatter(data?.totalReceivablePrice) as string,
    },
    {
      field: 'totalUnReceivablePrice',
      label: $t('crm.contract.field.totalUnReceivablePrice'),
      content: (data) =>
        erpPriceInputFormatter(data?.totalUnReceivablePrice) as string,
    },
    {
      field: 'orderDate',
      label: $t('crm.contract.field.orderDate'),
      content: (data) => formatDateTime(data?.orderDate) as string,
    },
    {
      field: 'startTime',
      label: $t('crm.contract.field.startTime'),
      content: (data) => formatDateTime(data?.startTime) as string,
    },
    {
      field: 'endTime',
      label: $t('crm.contract.field.endTime'),
      content: (data) => formatDateTime(data?.endTime) as string,
    },
    {
      field: 'signContactName',
      label: $t('crm.contract.field.signContactName'),
    },
    {
      field: 'signUserName',
      label: $t('crm.contract.field.signUserName'),
    },
    {
      field: 'erpSaleOrderNo',
      label: $t('erp.saleOrder.field.no'),
    },
    {
      field: 'auditStatus',
      label: $t('crm.contract.field.auditStatus'),
      span: 4,
      content: (data) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: data?.auditStatus,
        }),
    },
    {
      field: 'remark',
      label: $t('crm.contract.field.remark'),
      span: 4,
    },
  ];
}

export function useDetailListColumns(): VxeTableGridOptions['columns'] {
  return [
    {
      title: $t('crm.contract.field.no'),
      field: 'no',
      minWidth: 150,
      fixed: 'left',
    },
    {
      title: $t('crm.contract.field.name'),
      field: 'name',
      minWidth: 150,
      fixed: 'left',
      slots: { default: 'name' },
    },
    {
      title: $t('crm.contract.field.totalPrice'),
      field: 'totalPrice',
      minWidth: 150,
      formatter: 'formatToYuan',
    },
    {
      title: $t('crm.contract.field.startTime'),
      field: 'startTime',
      minWidth: 150,
      formatter: 'formatDateTime',
    },
    {
      title: $t('crm.contract.field.endTime'),
      field: 'endTime',
      minWidth: 150,
      formatter: 'formatDateTime',
    },
    {
      title: $t('crm.contract.field.totalReceivablePrice'),
      field: 'totalReceivablePrice',
      minWidth: 150,
      formatter: 'formatToYuan',
    },
    {
      title: $t('crm.contract.field.totalUnReceivablePrice'),
      field: 'totalUnReceivablePrice',
      minWidth: 150,
      formatter: 'formatToYuan',
    },
    {
      title: $t('crm.contract.field.ownerUserName'),
      field: 'ownerUserName',
      minWidth: 150,
    },
    {
      title: $t('crm.contract.field.ownerUserDeptName'),
      field: 'ownerUserDeptName',
      minWidth: 150,
    },
    {
      title: $t('crm.contract.field.createTime'),
      field: 'createTime',
      minWidth: 150,
      formatter: 'formatDateTime',
    },
    {
      title: $t('crm.contract.field.creatorName'),
      field: 'creatorName',
      minWidth: 150,
    },
    {
      title: $t('crm.contract.field.remark'),
      field: 'remark',
      minWidth: 150,
    },
    {
      title: $t('crm.contract.field.auditStatus'),
      field: 'auditStatus',
      fixed: 'right',
      minWidth: 100,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
  ];
}

/** 产品明细表格的列 */
export function useDetailProductColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.saleOrder.field.seq'),
      key: 'seq',
      width: 60,
      align: 'center',
      // 序号由前端按行索引生成，后台不返回该字段
      customRender: ({ index }: { index: number }) => index + 1,
    },
    {
      title: $t('erp.saleOrder.field.productIdName'),
      dataIndex: 'productName',
      key: 'productName',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.barCode'),
      dataIndex: 'productBarCode',
      key: 'productBarCode',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.unitName'),
      dataIndex: 'productUnitName',
      key: 'productUnitName',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.count'),
      dataIndex: 'count',
      key: 'count',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.outCount'),
      dataIndex: 'outCount',
      key: 'outCount',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.returnCount'),
      dataIndex: 'returnCount',
      key: 'returnCount',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.productPrice'),
      dataIndex: 'productPrice',
      key: 'productPrice',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.taxPercent'),
      dataIndex: 'taxPercent',
      key: 'taxPercent',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.taxPrice'),
      dataIndex: 'taxPrice',
      key: 'taxPrice',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.productAmount'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.remark'),
      dataIndex: 'remark',
      key: 'remark',
      align: 'center',
    },
  ];
}
