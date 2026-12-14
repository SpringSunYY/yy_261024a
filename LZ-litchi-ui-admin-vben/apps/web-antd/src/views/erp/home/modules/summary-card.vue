<script lang="ts" setup>
import type { AnalysisOverviewItem } from '@vben/common-ui';

import type { ErpPurchaseStatisticsApi } from '#/api/erp/statistics/purchase';
import type { ErpSaleStatisticsApi } from '#/api/erp/statistics/sale';

import { computed, onMounted, ref } from 'vue';

import { AnalysisOverview } from '@vben/common-ui';
import {
  SvgBellIcon,
  SvgCakeIcon,
  SvgCardIcon,
  SvgDownloadIcon,
} from '@vben/icons';

import { getPurchaseSummary } from '#/api/erp/statistics/purchase';
import { getSaleSummary } from '#/api/erp/statistics/sale';
import { $t } from '#/locales';

/** 销售概况统计（组件内拉取，不再由父组件传参） */
const saleSummary = ref<ErpSaleStatisticsApi.SaleSummaryRespVO>();
/** 采购概况统计（组件内拉取，不再由父组件传参） */
const purchaseSummary = ref<ErpPurchaseStatisticsApi.PurchaseSummaryRespVO>();

/** 初始化：并行拉取销售 / 采购全局统计，任一失败不影响另一项展示 */
async function initData() {
  const [saleResult, purchaseResult] = await Promise.allSettled([
    getSaleSummary(),
    getPurchaseSummary(),
  ]);
  if (saleResult.status === 'fulfilled') {
    saleSummary.value = saleResult.value;
  }
  if (purchaseResult.status === 'fulfilled') {
    purchaseSummary.value = purchaseResult.value;
  }
}

/** 概览数据：写死的四项（今日 / 昨日 / 本月 / 本年），销售为主值、采购为对比值 */
const overviewItems = computed<AnalysisOverviewItem[]>(() => [
  {
    icon: SvgCardIcon,
    title: $t('erp.home.field.saleToday'),
    totalTitle: $t('erp.home.field.purchaseToday'),
    totalValue: purchaseSummary.value?.todayPrice || 0,
    value: saleSummary.value?.todayPrice || 0,
  },
  {
    icon: SvgCakeIcon,
    title: $t('erp.home.field.saleYesterday'),
    totalTitle: $t('erp.home.field.purchaseYesterday'),
    totalValue: purchaseSummary.value?.yesterdayPrice || 0,
    value: saleSummary.value?.yesterdayPrice || 0,
  },
  {
    icon: SvgDownloadIcon,
    title: $t('erp.home.field.saleThisMonth'),
    totalTitle: $t('erp.home.field.purchaseThisMonth'),
    totalValue: purchaseSummary.value?.monthPrice || 0,
    value: saleSummary.value?.monthPrice || 0,
  },
  {
    icon: SvgBellIcon,
    title: $t('erp.home.field.saleThisYear'),
    totalTitle: $t('erp.home.field.purchaseThisYear'),
    totalValue: purchaseSummary.value?.yearPrice || 0,
    value: saleSummary.value?.yearPrice || 0,
  },
]);

onMounted(() => {
  initData();
});
</script>

<template>
  <AnalysisOverview :items="overviewItems" />
</template>
