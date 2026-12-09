<script lang="ts" setup>
import type { FinanceReceivableApi } from '#/api/erp/finance/receivable';

import { computed, ref } from 'vue';

import { useVbenModelDrawer } from '@vben/common-ui';

import { Input, message } from 'ant-design-vue';

import { useVbenForm } from '#/adapter/form';
import {
  createFinanceReceivable,
  getFinanceReceivable,
  updateFinanceReceivable,
} from '#/api/erp/finance/receivable';
import { $t } from '#/locales';

import {
  extractBizDocInfo,
  fetchBizDocDetail,
  normalizeBizType,
} from '../../components/biz-doc';
import BizDocSelect from '../../components/biz-doc-select.vue';
import { useFormSchema } from '../data';

const emit = defineEmits(['success']);
const formData = ref<FinanceReceivableApi.FinanceReceivable>();
const getTitle = computed(() => {
  return formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('erp.financeReceivable.financeReceivable')])
    : $t('ui.actionTitle.create', [
        $t('erp.financeReceivable.financeReceivable'),
      ]);
});

/**
 * 当前的业务类型（用于决定查询哪个单据接口）
 *
 * 表单的 I18nSelect 回传的值可能是字符串，这里统一归一化为数字。
 */
const currentBizType = ref<number>();

/**
 * 当前的客户编号（收款侧）
 *
 * 选择业务单据前必须先选定客户，
 * 否则会列出所有客户的单据，容易选错。
 */
const currentCustomerId = ref<number>();

/** 是否为「快捷新增」模式（业务单据与金额均已带出，不可修改） */
const quickCreate = ref<boolean>(false);

/** 本次收款的金额上限（未收 / 未退金额） */
const maxReceiptPrice = ref<number>(1_000_000_000);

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
  // 业务类型 / 客户变化时同步，供弹窗选择组件使用
  handleValuesChange: (values, fieldsChanged) => {
    if (fieldsChanged.includes('bizType')) {
      currentBizType.value = normalizeBizType(values.bizType);
    }
    if (fieldsChanged.includes('customerId')) {
      currentCustomerId.value = values.customerId;
    }
  },
});

/** 业务单据选中后，带出金额、客户等信息 */
async function handleBizDocChange(row: any) {
  // 回查后端详情，保证金额是最新的（列表/弹窗里的数据可能已过期）
  const bizType = normalizeBizType(currentBizType.value);
  const detail =
    bizType && row?.id
      ? await fetchBizDocDetail('receipt', bizType, row.id)
      : undefined;
  const info = extractBizDocInfo('receipt', bizType, detail ?? row);
  await formApi.setValues({
    bizId: info.bizId,
    bizNo: info.bizNo,
    ...(info.customerId ? { customerId: info.customerId } : {}),
    // 应收金额 = 业务单据的未收 / 未退金额（快捷新增时不可修改）
    receiptPrice: info.receiptPrice ?? 0,
  });
  // 金额上限同步为未收 / 未退金额
  maxReceiptPrice.value = info.receiptPrice ?? 0;
  formApi.updateSchema(useFormSchema(quickCreate.value, maxReceiptPrice.value));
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
      (await formApi.getValues()) as FinanceReceivableApi.FinanceReceivable;
    try {
      await (formData.value?.id
        ? updateFinanceReceivable(data)
        : createFinanceReceivable(data));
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
    let data = modalDrawerApi.getData<FinanceReceivableApi.FinanceReceivable>();
    if (!data) {
      return;
    }
    if (data.id) {
      modalDrawerApi.lock();
      try {
        data = await getFinanceReceivable(data.id);
      } finally {
        modalDrawerApi.unlock();
      }
      // 编辑场景：不是快捷新增，所有字段恢复可编辑
      quickCreate.value = false;
      formApi.updateSchema(useFormSchema(false));
    } else {
      // 新增：单号由后端自动生成，来源与初始状态由后端维护
      data = {
        ...data,
        no: undefined,
      } as FinanceReceivableApi.FinanceReceivable;
      // 快捷新增：业务单据已带出，金额不可修改，只有类型与本次收款可填
      quickCreate.value = data.bizId !== undefined && data.bizId !== null;
      if (quickCreate.value) {
        // 快捷新增模式下，业务单据已确定，业务类型固定
        // 关键：列表页传来的数据可能已过期（例如金额被别处改过），
        // 必须按业务编号回查后端详情，保证写入的是最新金额，避免脏数据
        const detail = await fetchBizDocDetail(
          'receipt',
          data.bizType,
          data.bizId as number,
        );
        if (detail) {
          const info = extractBizDocInfo('receipt', data.bizType, detail);
          data = {
            ...data,
            bizNo: info.bizNo ?? data.bizNo,
            ...(info.customerId ? { customerId: info.customerId } : {}),
            // 应收金额 = 业务单据的未收 / 未退金额
            receiptPrice: info.receiptPrice,
          } as FinanceReceivableApi.FinanceReceivable;
          // 金额上限 = 未收 / 未退金额
          maxReceiptPrice.value = info.receiptPrice ?? 0;
        }
        // 业务单号只读展示，不再弹出选择窗口
        formApi.setFieldValue('bizNo', data.bizNo);
      }
      // 无论是否快捷新增，都按当前模式刷新表单项的只读状态与金额上限
      formApi.updateSchema(useFormSchema(quickCreate.value, maxReceiptPrice.value));
    }
    // 设置到 values
    formData.value = data;
    await formApi.setValues(formData.value);
    const values = await formApi.getValues();
    currentBizType.value = normalizeBizType(values.bizType);
    currentCustomerId.value = values.customerId;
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
          side="receipt"
          :biz-type="currentBizType"
          :customer-id="currentCustomerId"
          :value="slotProps.value"
          :disabled="slotProps.disabled"
          @change="handleBizDocChange"
        />
        <Input
          v-else
          :value="slotProps.value"
          disabled
          :placeholder="$t('erp.financeReceivable.message.selectBizDoc')"
        />
      </template>
    </Form>
  </ModalDrawer>
</template>
