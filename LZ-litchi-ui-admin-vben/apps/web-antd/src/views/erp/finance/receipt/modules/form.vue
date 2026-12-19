<script lang="ts" setup>
import type { ErpFinanceReceiptApi } from '#/api/erp/finance/receipt';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { message } from 'ant-design-vue';

import { useVbenForm } from '#/adapter/form';
import { getAccountSimpleList } from '#/api/erp/finance/account';
import {
  createFinanceReceipt,
  getFinanceReceipt,
  updateFinanceReceipt,
} from '#/api/erp/finance/receipt';
import { CommonAuditStatusEnum } from '#/utils/constants/common';

import { useFormSchema } from '../data';
import ItemForm from './item-form.vue';

const emit = defineEmits(['success']);
const formData = ref<
  ErpFinanceReceiptApi.FinanceReceipt & {
    fileUrl?: string;
  }
>({
  id: undefined,
  no: '',
  customerId: undefined,
  accountId: undefined,
  financeUserId: 0,
  receiptTime: new Date(),
  remark: '',
  fileUrl: undefined,
  totalPrice: 0,
  discountPrice: 0,
  receiptPrice: 0,
  receivables: [],
  status: CommonAuditStatusEnum.DRAFT,
});

const formType = ref(''); // 表单类型：'create' | 'edit' | 'detail'
const itemFormRef = ref<InstanceType<typeof ItemForm>>();

const getTitle = computed(() => {
  if (formType.value === 'create') {
    return $t('ui.actionTitle.create', [$t('erp.receipt.receipt')]);
  } else if (formType.value === 'edit') {
    return $t('ui.actionTitle.edit', [$t('erp.receipt.receipt')]);
  } else {
    return $t('ui.actionTitle.detail', [$t('erp.receipt.receipt')]);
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
      if (changedFields.includes('customerId')) {
        // 注意：打开弹窗时通过 setValues 回填数据，同样会触发本回调，
        //       此时客户没有真正发生变化，不能清空已绑定的应收单
        const customerChanged = values.customerId !== formData.value.customerId;
        if (customerChanged) {
          formData.value.customerId = values.customerId;
          // 客户变了，已选中的应收单（属于原客户）必须清空
          formData.value.receivables = [];
        }
      }
      // 目的：同步到 item-form 组件，触发整体的价格计算
      if (
        changedFields.includes('totalPrice') ||
        changedFields.includes('discountPrice')
      ) {
        formData.value.totalPrice = values.totalPrice ?? 0;
        formData.value.discountPrice = values.discountPrice ?? 0;
        formData.value.receiptPrice =
          formData.value.totalPrice - formData.value.discountPrice;
        formApi.setValues({
          receiptPrice: formData.value.receiptPrice,
        });
      }
    }
  },
});

/** 更新应收单 */
function handleUpdateReceivables(
  receivables: ErpFinanceReceiptApi.FinanceReceiptReceivable[],
) {
  formData.value.receivables = receivables;
}

/** 更新总金额 */
function handleUpdateTotalPrice(totalPrice: number) {
  formData.value.totalPrice = totalPrice;
  formApi.setValues({
    totalPrice: formData.value.totalPrice,
  });
}

/** 更新收款金额 */
function handleUpdateReceiptPrice(receiptPrice: number) {
  formData.value.receiptPrice = receiptPrice;
  formApi.setValues({
    receiptPrice: formData.value.receiptPrice,
  });
}

/** 创建或更新收款单 */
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
        error.message || $t('erp.receipt.message.childFormValidateFailed'),
      );
      return;
    }

    modalApi.lock();
    // 提交表单
    const data =
      (await formApi.getValues()) as ErpFinanceReceiptApi.FinanceReceipt;
    // 应收单明细以 formData 为准（明细表格组件维护的数据）
    data.receivables = formData.value.receivables ?? [];
    try {
      await (formType.value === 'create'
        ? createFinanceReceipt(data)
        : updateFinanceReceipt(data));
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
      formData.value = {
        id: undefined,
        no: '',
        customerId: undefined,
        accountId: undefined,
        financeUserId: undefined,
        receiptTime: new Date(),
        remark: '',
        totalPrice: 0,
        discountPrice: 0,
        receiptPrice: 0,
        status: CommonAuditStatusEnum.DRAFT,
        receivables: [],
        bizNo: '',
      };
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
      const detail = await getFinanceReceipt(data.id);
      // 应收单明细由 item-form 组件维护，不能塞进表单值（receivables 是 Input 组件）
      const { receivables, ...rest } = detail;
      formData.value = { ...detail, receivables: receivables ?? [] };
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
      <template #receivables>
        <ItemForm
          ref="itemFormRef"
          :receivables="formData?.receivables ?? []"
          :customer-id="formData?.customerId"
          :receipt-id="formData?.id"
          :disabled="formType === 'detail'"
          :discount-price="formData?.discountPrice ?? 0"
          @update:receivables="handleUpdateReceivables"
          @update:total-price="handleUpdateTotalPrice"
          @update:receipt-price="handleUpdateReceiptPrice"
          class="w-full"
        />
      </template>
    </Form>
  </Modal>
</template>
