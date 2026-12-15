<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { CrmBusinessApi } from '#/api/crm/business';
import type { CrmContractApi } from '#/api/crm/contract';
import type { ErpProductApi } from '#/api/erp/product/product';

import { computed, ref } from 'vue';

import { erpPriceInputFormatter } from '@vben/utils';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getBusiness } from '#/api/crm/business';
import { getContract } from '#/api/crm/contract';
import { BizTypeEnum } from '#/api/crm/permission';
import { $t } from '#/locales';

import { useContractDetailListColumns, useDetailListColumns } from '../data';

const props = defineProps<{
  bizId: number;
  bizType: BizTypeEnum;
  /** 商机详情页已加载好的商机数据（含 products），传入时直接展示不再重复请求 */
  business?: CrmBusinessApi.Business;
  /** 合同详情页已加载好的合同数据（含 products），传入时直接展示不再重复请求 */
  contract?: CrmContractApi.Contract;
}>();

/** 外部传入的详情数据（优先用它，其次按 bizId 拉取） */
const sourceData = computed(() =>
  props.bizType === BizTypeEnum.CRM_BUSINESS ? props.business : props.contract,
);

const discountPercent = ref(0);
const totalProductPrice = ref(0);

const [Grid] = useVbenVxeGrid({
  gridOptions: {
    columns:
      props.bizType === BizTypeEnum.CRM_BUSINESS
        ? useDetailListColumns(true)
        : // 合同产品已改用 ERP 产品，字段与 CRM 产品不同
          useContractDetailListColumns(),
    height: 600,
    pagerConfig: {
      enabled: false,
    },
    proxyConfig: {
      ajax: {
        query: async (_params) => {
          const data =
            sourceData.value ??
            (props.bizType === BizTypeEnum.CRM_BUSINESS
              ? await getBusiness(props.bizId)
              : await getContract(props.bizId));
          discountPercent.value = data.discountPercent ?? 0;
          totalProductPrice.value = data.totalProductPrice ?? 0;
          const list = data.products ?? [];
          // VxeTable 代理期望 { list, total } 结构（见 adapter 的 response 配置）
          return { list, total: list.length };
        },
      },
    },
    toolbarConfig: {
      refresh: { code: 'query' },
      search: true,
    },
    keepSource: true,
    rowConfig: {
      keyField: 'id',
    },
  } as VxeTableGridOptions<ErpProductApi.Product>,
});
</script>

<template>
  <div>
    <Grid />
    <div class="flex flex-col items-end justify-end">
      <span class="ml-4 font-bold text-red-500">
        {{
          `${$t('crm.product.productTable.totalProductPrice')}：${erpPriceInputFormatter(totalProductPrice)}${$t('common.yuan')}`
        }}
      </span>
      <span class="font-bold text-red-500">
        {{
          `${$t('crm.product.productTable.discountPercent')}：${erpPriceInputFormatter(discountPercent)}%`
        }}
      </span>
      <span class="font-bold text-red-500">
        {{
          `${$t('crm.product.productTable.actualAmount')}：${erpPriceInputFormatter(totalProductPrice * (1 - discountPercent / 100))}${$t('common.yuan')}`
        }}
      </span>
    </div>
  </div>
</template>
