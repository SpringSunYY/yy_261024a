<script lang="ts" setup>
import type { FinancePayableApi } from '#/api/erp/finance/payable';

import { computed, ref } from 'vue';

import { useVbenModelDrawer } from '@vben/common-ui';

import { Input, message } from 'ant-design-vue';

import { useVbenForm } from '#/adapter/form';
import {
  createFinancePayable,
  getFinancePayable,
  updateFinancePayable,
} from '#/api/erp/finance/payable';
import { $t } from '#/locales';

import {
  extractBizDocInfo,
  fetchBizDocDetail,
  normalizeBizType,
} from '../../components/biz-doc';
import BizDocSelect from '../../components/biz-doc-select.vue';
import { useFormSchema } from '../data';

const emit = defineEmits(['success']);
const formData = ref<FinancePayableApi.FinancePayable>();
const getTitle = computed(() => {
  return formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('erp.financePayable.financePayable')])
    : $t('ui.actionTitle.create', [$t('erp.financePayable.financePayable')]);
});

/**
 * 当前的业务类型（用于决定查询哪个单据接口）
 *
 * 表单的 I18nSelect 回传的值可能是字符串，这里统一归一化为数字。
 */
const currentBizType = ref<number>();

/**
 * 当前的供应商编号（付款侧）
 *
 * 选择业务单据前必须先选定供应商，
 * 否则会列出所有供应商的单据，容易选错。
 */
const currentSupplierId = ref<number>();

/** 是否为「快捷新增」模式（业务单据与金额均已带出，不可修改） */
const quickCreate = ref<boolean>(false);
const maxPaymentPrice = ref<number>(1_000_000_000);
const [Form, formApi] = useVbenForm({
  commonConfig: {
    componentProps: {
      class: 'w-full',
    },
    formItemClass: 'col-span-2',
    labelWidth: 100,
  },
  layout: 'horizontal',
  schema: useFormSchema(),
  showDefaultActions: false,
  // 业务类型 / 供应商变化时同步，供弹窗选择组件使用
  handleValuesChange: (values, fieldsChanged) => {
    if (fieldsChanged.includes('bizType')) {
      currentBizType.value = normalizeBizType(values.bizType);
    }
    if (fieldsChanged.includes('supplierId')) {
      currentSupplierId.value = values.supplierId;
    }
  },
});

/** 业务单据选中后，带出金额、供应商等信息 */
async function handleBizDocChange(row: any) {
  // 回查后端详情，保证金额是最新的（列表/弹窗里的数据可能已过期）
  const bizType = normalizeBizType(currentBizType.value);
  const detail =
    bizType && row?.id
      ? await fetchBizDocDetail('payment', bizType, row.id)
      : undefined;
  const info = extractBizDocInfo('payment', bizType, detail ?? row);
  await formApi.setValues({
    bizId: info.bizId,
    bizNo: info.bizNo,
    ...(info.supplierId ? { supplierId: info.supplierId } : {}),
    // 应付金额 = 业务单据的未付 / 未退金额（快捷新增时不可修改）
    paymentPrice: info.paymentPrice ?? 0,
  });
  // 金额上限同步为未付 / 未退金额
  maxPaymentPrice.value = info.paymentPrice ?? 0;
  formApi.updateSchema(useFormSchema(quickCreate.value, maxPaymentPrice.value));
}

const [ModalDrawer, modalDrawerApi] = useVbenModelDrawer({
  async onConfirm() {
    const { valid } = await formApi.validate();
    if (!valid) {
      return;
    }
    modalDrawerApi.lock();
    // 提交表单
    const data =
      (await formApi.getValues()) as FinancePayableApi.FinancePayable;
    try {
      await (formData.value?.id
        ? updateFinancePayable(data)
        : createFinancePayable(data));
      // 关闭并提示
      await modalDrawerApi.close();
      emit('success');
      message.success($t('ui.actionMessage.operationSuccess'));
    } finally {
      modalDrawerApi.unlock();
    }
  },
  async onOpenChange(isOpen: boolean) {
    if (!isOpen) {
      formData.value = undefined;
      quickCreate.value = false;
      return;
    }
    // 加载数据
    let data = modalDrawerApi.getData<FinancePayableApi.FinancePayable>();
    if (!data) {
      return;
    }
    if (data.id) {
      modalDrawerApi.lock();
      try {
        data = await getFinancePayable(data.id);
      } finally {
        modalDrawerApi.unlock();
      }
      // 编辑场景：不是快捷新增，所有字段恢复可编辑
      quickCreate.value = false;
      formApi.updateSchema(useFormSchema(false));
    } else {
      // 新增：单号由后端自动生成，来源与初始状态由后端维护
      data = { ...data, no: undefined } as FinancePayableApi.FinancePayable;
      // 快捷新增：业务单据已带出，金额不可修改，只有类型与本次付款可填
      quickCreate.value = data.bizId !== undefined && data.bizId !== null;
      if (quickCreate.value) {
        // 快捷新增模式下，业务单据已确定，业务类型固定
        // 关键：列表页传来的数据可能已过期（例如金额被别处改过），
        // 必须按业务编号回查后端详情，保证写入的是最新金额，避免脏数据
        const detail = await fetchBizDocDetail(
          'payment',
          data.bizType,
          data.bizId as number,
        );
        if (detail) {
          const info = extractBizDocInfo('payment', data.bizType, detail);
          data = {
            ...data,
            bizNo: info.bizNo ?? data.bizNo,
            ...(info.supplierId ? { supplierId: info.supplierId } : {}),
            // 应付金额 = 业务单据的金额
            paymentPrice: info.paymentPrice,
          } as FinancePayableApi.FinancePayable;
        }
        maxPaymentPrice.value = data.paymentPrice || (0 as number);
        // 业务单号只读展示，不再弹出选择窗口
        formApi.setFieldValue('bizNo', data.bizNo);
        // 无论是否快捷新增，都按当前模式刷新表单项的只读状态
        formApi.updateSchema(
          useFormSchema(quickCreate.value, maxPaymentPrice.value),
        );
      }
    }
    // 设置到 values
    formData.value = data;
    await formApi.setValues(formData.value);
    const values = await formApi.getValues();
    currentBizType.value = normalizeBizType(values.bizType);
    currentSupplierId.value = values.supplierId;
  },
});
</script>

<template>
  <ModalDrawer :title="getTitle">
    <Form class="mx-4">
      <template #bizNo="slotProps">
        <BizDocSelect
          v-if="!quickCreate"
          class="w-full"
          side="payment"
          :biz-type="currentBizType"
          :supplier-id="currentSupplierId"
          :value="slotProps.value"
          :disabled="slotProps.disabled"
          @change="handleBizDocChange"
        />
        <Input
          v-else
          :value="slotProps.value"
          disabled
          :placeholder="$t('erp.financePayable.message.selectBizDoc')"
        />
      </template>
    </Form>
  </ModalDrawer>
</template>
