<script lang="ts" setup>
import type { ErpPurchaseOrderApi } from '#/api/erp/purchase/order';
import type { ErpSaleOrderApi } from '#/api/erp/sale/order';

import { computed, ref } from 'vue';

import { useVbenModelDrawer } from '@vben/common-ui';

import { message } from 'ant-design-vue';

import { useVbenForm } from '#/adapter/form';
import { getAccountSimpleList } from '#/api/erp/finance/account';
import {
  createPurchaseOrder,
  getPurchaseOrder,
  updatePurchaseOrder,
} from '#/api/erp/purchase/order';
import { getSaleOrder } from '#/api/erp/sale/order';
import { $t } from '#/locales';

import { useFormSchema } from '../data';
import PurchaseOrderItemForm from './item-form.vue';
import SaleOrderSelect from './sale-order-select.vue';

const emit = defineEmits(['success']);
const formData = ref<ErpPurchaseOrderApi.PurchaseOrder>();
const formType = ref(''); // 表单类型：'create' | 'edit' | 'detail'
const itemFormRef = ref<InstanceType<typeof PurchaseOrderItemForm>>();

const getTitle = computed(() => {
  if (formType.value === 'create') {
    return $t('ui.actionTitle.create', [$t('erp.purchaseOrder.purchaseOrder')]);
  } else if (formType.value === 'edit') {
    return $t('ui.actionTitle.edit', [$t('erp.purchaseOrder.purchaseOrder')]);
  } else {
    return $t('ui.actionTitle.detail', [$t('erp.purchaseOrder.purchaseOrder')]);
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
    // 目的：同步到 item-form 组件，触发整体的价格计算
    if (formData.value && changedFields.includes('discountPercent')) {
      formData.value.discountPercent = values.discountPercent;
    }
  },
});

/** 更新采购订单项 */
function handleUpdateItems(items: ErpPurchaseOrderApi.PurchaseOrderItem[]) {
  if (!formData.value) {
    formData.value = {} as ErpPurchaseOrderApi.PurchaseOrder;
  }
  formData.value.items = items;
  formApi.setValues({
    items,
  });
}

/** 更新优惠金额 */
function handleUpdateDiscountPrice(discountPrice: number) {
  formApi.setValues({
    discountPrice,
  });
}

/** 更新总金额 */
function handleUpdateTotalPrice(totalPrice: number) {
  formApi.setValues({
    totalPrice,
  });
}

/** 选择销售订单 */
async function handleUpdateOrder(saleOrder: ErpSaleOrderApi.SaleOrder) {
  if (!saleOrder.id) {
    return;
  }
  // 分页列表不含库存，需要重新查询完整订单明细后交给 item-form 计算
  const order = await getSaleOrder(saleOrder.id);
  // 以表单当前实际值作为基底，避免覆盖用户已填写的订单时间、供应商等字段
  const currentValues = await formApi.getValues();
  const { items: _oldItems, ...formValues } = currentValues as Record<
    string,
    any
  >;
  // 采购单价、库存、数量和金额统一由 item-form 处理
  const items = await itemFormRef.value?.fillFromSaleOrder(order?.items ?? []);
  formData.value = {
    ...formValues,
    saleOrderId: order?.id,
    saleOrderNo: order?.no,
    items,
  };
  await formApi.setValues(formData.value, false);
}

/** 创建或更新采购订单 */
const [FormModalDrawer, formModalDrawerApi] = useVbenModelDrawer({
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
        error.message ||
          $t('erp.purchaseOrder.message.childFormValidateFailed'),
      );
      return;
    }

    formModalDrawerApi.lock();
    // 提交表单
    const data =
      (await formApi.getValues()) as ErpPurchaseOrderApi.PurchaseOrder;
    data.items = formData.value?.items?.map((item) => ({
      ...item,
      // 解决新增采购订单报错
      id: undefined,
    }));
    // 将文件数组转换为字符串
    if (data.fileUrl && Array.isArray(data.fileUrl)) {
      data.fileUrl = data.fileUrl.length > 0 ? data.fileUrl[0] : '';
    }
    try {
      await (formType.value === 'create'
        ? createPurchaseOrder(data)
        : updatePurchaseOrder(data));
      // 关闭并提示
      await formModalDrawerApi.close();
      emit('success');
      message.success($t('ui.actionMessage.operationSuccess'));
    } finally {
      formModalDrawerApi.unlock();
    }
  },
  async onOpenChange(isOpen: boolean) {
    if (!isOpen) {
      formData.value = undefined;
      return;
    }
    // 加载数据
    const data = formModalDrawerApi.getData<{ id?: number; type: string }>();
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
    formModalDrawerApi.lock();
    try {
      formData.value = await getPurchaseOrder(data.id);
      // 设置到 values
      await formApi.setValues(formData.value);
    } finally {
      formModalDrawerApi.unlock();
    }
  },
});
</script>

<template>
  <FormModalDrawer
    :title="getTitle"
    class="w-3/4"
    :show-confirm-button="formType !== 'detail'"
  >
    <Form class="mx-3">
      <template #items>
        <PurchaseOrderItemForm
          ref="itemFormRef"
          :items="formData?.items ?? []"
          :disabled="formType === 'detail'"
          :discount-percent="formData?.discountPercent ?? 0"
          @update:items="handleUpdateItems"
          @update:discount-price="handleUpdateDiscountPrice"
          @update:total-price="handleUpdateTotalPrice"
        />
      </template>
      <template #saleOrderNo>
        <SaleOrderSelect
          :sale-order-no="formData?.saleOrderNo"
          :disabled="formType === 'detail'"
          @update:order="handleUpdateOrder"
        />
      </template>
    </Form>
  </FormModalDrawer>
</template>
