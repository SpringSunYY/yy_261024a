<script lang="ts" setup>
import type { ErpFinancePaymentApi } from '#/api/erp/finance/payment';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { message } from 'ant-design-vue';

import { useVbenForm } from '#/adapter/form';
import { getAccountSimpleList } from '#/api/erp/finance/account';
import {
  createFinancePayment,
  getFinancePayment,
  updateFinancePayment,
} from '#/api/erp/finance/payment';
import { CommonAuditStatusEnum } from '#/utils/constants/common';

import { useFormSchema } from '../data';
import ItemForm from './item-form.vue';

const emit = defineEmits(['success']);
const formData = ref<
  ErpFinancePaymentApi.FinancePayment & {
    fileUrl?: string;
  }
>({
  id: undefined,
  no: '',
  supplierId: undefined,
  accountId: undefined,
  financeUserId: undefined,
  paymentTime: undefined,
  remark: '',
  fileUrl: undefined,
  totalPrice: 0,
  discountPrice: 0,
  paymentPrice: 0,
  payables: [],
  status: CommonAuditStatusEnum.DRAFT,
});

const formType = ref(''); // 表单类型：'create' | 'edit' | 'detail'
const itemFormRef = ref<InstanceType<typeof ItemForm>>();

const getTitle = computed(() => {
  if (formType.value === 'create') {
    return $t('ui.actionTitle.create', [$t('erp.payment.payment')]);
  } else if (formType.value === 'edit') {
    return $t('ui.actionTitle.edit', [$t('erp.payment.payment')]);
  } else {
    return $t('ui.actionTitle.detail', [$t('erp.payment.payment')]);
  }
});

const [Form, formApi] = useVbenForm({
  commonConfig: {
    componentProps: {
      class: 'w-full',
    },
    labelWidth: 120,
  },
  wrapperClass: 'grid-cols-3',
  layout: 'vertical',
  schema: useFormSchema(formType.value),
  showDefaultActions: false,
  handleValuesChange: (values, changedFields) => {
    if (formData.value) {
      if (changedFields.includes('supplierId')) {
        // 注意：打开弹窗时通过 setValues 回填数据，同样会触发本回调，
        //       此时供应商没有真正发生变化，不能清空已绑定的应付单
        const supplierChanged = values.supplierId !== formData.value.supplierId;
        if (supplierChanged) {
          formData.value.supplierId = values.supplierId;
          // 供应商变了，已选中的应付单（属于原供应商）必须清空
          formData.value.payables = [];
        }
      }
      // 目的：同步到 item-form 组件，触发整体的价格计算
      if (
        changedFields.includes('totalPrice') ||
        changedFields.includes('discountPrice')
      ) {
        formData.value.totalPrice = values.totalPrice ?? 0;
        formData.value.discountPrice = values.discountPrice ?? 0;
        formData.value.paymentPrice =
          formData.value.totalPrice - formData.value.discountPrice;
        formApi.setValues({
          paymentPrice: formData.value.paymentPrice,
        });
      }
    }
  },
});

/** 更新应付单 */
function handleUpdatePayables(
  payables: ErpFinancePaymentApi.FinancePaymentPayable[],
) {
  formData.value.payables = payables;
}

/** 更新总金额 */
function handleUpdateTotalPrice(totalPrice: number) {
  formData.value.totalPrice = totalPrice;
  formApi.setValues({
    totalPrice: formData.value.totalPrice,
  });
}

/** 更新付款金额 */
function handleUpdatePaymentPrice(paymentPrice: number) {
  formData.value.paymentPrice = paymentPrice;
  formApi.setValues({
    paymentPrice: formData.value.paymentPrice,
  });
}

/** 创建或更新付款单 */
const [Modal, modalApi] = useVbenModal({
  async onConfirm() {
    const { valid } = await formApi.validate();
    if (!valid) {
      return;
    }
    const itemFormInstance = Array.isArray(itemFormRef.value)
      ? itemFormRef.value[0]
      : itemFormRef.value;
    try {
      itemFormInstance.validate();
    } catch (error: any) {
      message.error(
        error.message || $t('erp.payment.message.childFormValidateFailed'),
      );
      return;
    }

    modalApi.lock();
    // 提交表单
    const data =
      (await formApi.getValues()) as ErpFinancePaymentApi.FinancePayment;
    // 应付单明细以 formData 为准（明细表格组件维护的数据）
    data.payables = formData.value.payables ?? [];
    try {
      await (formType.value === 'create'
        ? createFinancePayment(data)
        : updateFinancePayment(data));
      // 关闭并提示
      await modalApi.close();
      emit('success');
      message.success($t('ui.actionMessage.operationSuccess'));
    } finally {
      modalApi.unlock();
    }
  },
  async onOpenChange(isOpen: boolean) {
    if (!isOpen) {
      formData.value = {} as ErpFinancePaymentApi.FinancePayment;
      return;
    }
    // 加载数据
    const data = modalApi.getData<{ id?: number; type: string }>();
    formType.value = data.type;
    formApi.setDisabled(formType.value === 'detail');
    formApi.updateSchema(useFormSchema(formType.value));
    if (!data || !data.id) {
      // 新增时，默认选中账户
      const accountList = await getAccountSimpleList();
      const defaultAccount = accountList.find((item) => item.defaultStatus);
      if (defaultAccount) {
        await formApi.setValues({ accountId: defaultAccount.id });
      }
      return;
    }
    modalApi.lock();
    try {
      const detail = await getFinancePayment(data.id);
      // 应付单明细由 item-form 组件维护，不能塞进表单值（payables 是 Input 组件）
      const { payables, ...rest } = detail;
      formData.value = { ...detail, payables: payables ?? [] };
      // 设置到 values
      await formApi.setValues(rest, false);
    } finally {
      modalApi.unlock();
    }
  },
});
</script>

<template>
  <Modal
    :title="getTitle"
    class="w-3/4"
    :show-confirm-button="formType !== 'detail'"
  >
    <Form class="mx-3">
      <template #payables>
        <ItemForm
          ref="itemFormRef"
          :payables="formData?.payables ?? []"
          :supplier-id="formData?.supplierId"
          :payment-id="formData?.id"
          :disabled="formType === 'detail'"
          :discount-price="formData?.discountPrice ?? 0"
          @update:payables="handleUpdatePayables"
          @update:total-price="handleUpdateTotalPrice"
          @update:payment-price="handleUpdatePaymentPrice"
          class="w-full"
        />
      </template>
    </Form>
  </Modal>
</template>
