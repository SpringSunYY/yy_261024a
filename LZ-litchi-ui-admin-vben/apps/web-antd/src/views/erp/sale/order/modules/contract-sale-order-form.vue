<script lang="ts" setup>
/**
 * 合同（CRM） + 销售订单（ERP） 一体化表单弹窗
 *
 * 合同与销售订单为「同时创建、同时修改」的一体化数据，因此：
 * - CRM 合同页面、ERP 销售订单页面，都直接使用这个弹窗；
 * - 两者调用同一个接口，一次提交同时创建/修改合同与销售订单。
 *
 * 入口类型通过 `entry` 属性传入：'crm' = 从 CRM 合同页进入；'erp' = 从 ERP 销售订单页进入。
 */
import { computed, nextTick, ref } from 'vue';

import { useVbenForm, useVbenModelDrawer } from '@vben/common-ui';
import { erpPriceMultiply } from '@vben/utils';

import { message } from 'ant-design-vue';

import { getBusiness } from '#/api/crm/business';
import {
  createContract,
  getContract,
  updateContract,
} from '#/api/crm/contract';
import { getAccountSimpleList } from '#/api/erp/finance/account';
import { getSaleOrder } from '#/api/erp/sale/order';
import { getStockCountMap } from '#/api/erp/stock/stock';
import { $t } from '#/locales';

import { useFormSchema } from './data';
import ProductEditTable from './product-edit-table.vue';

const props = withDefaults(
  defineProps<{
    /** 入口类型：'crm' = CRM 合同页；'erp' = ERP 销售订单页 */
    entry?: 'crm' | 'erp';
  }>(),
  {
    entry: 'crm',
  },
);

const emit = defineEmits(['success']);

const formData = ref<any>();
const formType = ref(''); // 表单类型：'create' | 'edit' | 'detail'
const formId = ref<number>();
const productTableRef = ref<InstanceType<typeof ProductEditTable>>();
/** 是否正在初始化表单（加载详情），此时不触发级联清空 */
const isInitializing = ref(false);

const getTitle = computed(() => {
  if (formType.value === 'create') {
    return $t('ui.actionTitle.create', [$t('erp.saleOrder.saleOrder')]);
  } else if (formType.value === 'edit') {
    return $t('ui.actionTitle.edit', [$t('erp.saleOrder.saleOrder')]);
  } else {
    return $t('ui.actionTitle.detail', [$t('erp.saleOrder.saleOrder')]);
  }
});

const [Form, formApi] = useVbenForm({
  commonConfig: {
    componentProps: {
      class: 'w-full',
    },
    labelWidth: 120,
  },
  // 一共 3 列
  wrapperClass: 'grid-cols-3',
  layout: 'vertical',
  schema: useFormSchema(formType.value),
  showDefaultActions: false,
  handleValuesChange: (values, changedFields) => {
    // 加载详情/初始化表单时，不触发级联清空
    if (isInitializing.value) {
      return;
    }
    // 目的：同步折扣到产品表格，触发整体的价格计算
    if (changedFields.includes('discountPercent')) {
      if (!formData.value) {
        formData.value = {};
      }
      formData.value.discountPercent = values.discountPercent;
      // 通知产品表格重算整单金额
      // 注意：这里必须把折扣率直接传进去，因为 props 的更新是异步的，
      // 子组件内部读到的 props.discountPercent 还是旧值
      productTableRef.value?.calcOrderAmount(values.discountPercent);
    }
    // 目的：更换负责人后，清空下级数据，避免负责人与客户/商机/联系人不匹配
    if (changedFields.includes('ownerUserId')) {
      clearField('customerId');
      clearField('businessId');
      clearField('signContactId');
      clearProducts();
    }
    // 目的：更换客户后，清空下级数据
    if (changedFields.includes('customerId')) {
      clearField('businessId');
      clearField('signContactId');
    }
    // 目的：选择商机后，回填商机的产品信息
    if (changedFields.includes('businessId')) {
      // 更换商机后，重置产品清单
      clearProducts();
      handleBusinessChange(values.businessId);
    }
  },
});

/**
 * 清空表单字段
 *
 * @param fieldName 字段名
 */
function clearField(fieldName: string) {
  formApi.setFieldValue(fieldName, undefined);
  if (formData.value) {
    formData.value[fieldName] = undefined;
  }
}

/**
 * 重置产品清单
 *
 * 清空表单中的产品字段，并通知产品表格清空数据。
 */
function clearProducts() {
  formApi.setFieldValue('products', undefined);
  formData.value && (formData.value.products = []);
  productTableRef.value?.setItems([], formData.value?.discountPercent);
}

/**
 * 选择商机后，回填商机的产品信息
 *
 * 商机产品已统一使用 ERP 产品，此处转换为销售订单项的结构回填到产品表格。
 */
async function handleBusinessChange(businessId: number | undefined) {
  if (!businessId) {
    return;
  }
  const business = await getBusiness(businessId);
  if (!business?.products?.length) {
    return;
  }
  // 批量查询产品库存
  const productIds = business.products.map((product: any) => product.productId);
  const stockCountMap = await getStockCountMap(productIds);
  // 商机产品 -> 销售订单项
  const items = business.products.map((product: any, index: number) => ({
    seq: Date.now() + index,
    id: undefined,
    productId: product.productId,
    productName: product.productName,
    productBarCode: product.productNo,
    productUnitId: product.productUnit,
    productUnitName: product.productUnitName,
    // 单价回填为商机关联产品的商机价格（businessPrice），而不是 ERP 产品原价
    productPrice: product.businessPrice ?? product.productPrice,
    count: product.count,
    // 库存数量
    stockCount: stockCountMap[product.productId] ?? 0,
    taxPercent: 0,
    remark: undefined,
  }));
  if (!formData.value) {
    formData.value = {};
  }
  formData.value.products = items;
  productTableRef.value?.setItems(items, formData.value.discountPercent);
}

/** 更新产品列表 */
function handleUpdateProducts(products: any) {
  // 注意：新增场景下 formData 可能还没初始化，这里保证始终有对象
  if (!formData.value) {
    formData.value = {};
  }
  formData.value.products = products;
  // 产品金额合计（不含税）
  const totalProductPrice =
    products?.reduce(
      (prev: number, curr: any) => prev + (curr.totalProductPrice || 0),
      0,
    ) ?? 0;
  // 税额合计
  const totalTaxPrice =
    products?.reduce(
      (prev: number, curr: any) => prev + (curr.taxPrice || 0),
      0,
    ) ?? 0;
  // 整单折扣的基数：产品金额 + 税额（含税合计）
  const totalPriceBeforeDiscount = totalProductPrice + totalTaxPrice;
  const discountPercent = formData.value.discountPercent;
  const discountPrice =
    discountPercent === null || discountPercent === undefined
      ? 0
      : (erpPriceMultiply(totalPriceBeforeDiscount, discountPercent / 100) ??
        0);
  const totalPrice = totalPriceBeforeDiscount - discountPrice;
  formData.value.totalProductPrice = totalProductPrice;
  formData.value.totalPrice = totalPrice;
  formData.value.discountPrice = discountPrice;
  formApi.setValues({
    totalProductPrice,
    totalPrice,
    discountPrice,
  });
}

/** 更新优惠金额 */
function handleUpdateDiscountPrice(discountPrice: number) {
  formData.value && (formData.value.discountPrice = discountPrice);
  formApi.setValues({ discountPrice });
}

/** 更新总金额 */
function handleUpdateTotalPrice(totalPrice: number) {
  formData.value && (formData.value.totalPrice = totalPrice);
  formApi.setValues({ totalPrice });
}

const [ModalDrawer, modalDrawerApi] = useVbenModelDrawer({
  async onConfirm() {
    const { valid } = await formApi.validate();
    if (!valid) {
      return;
    }
    // 校验产品明细
    const productTableInstance = Array.isArray(productTableRef.value)
      ? productTableRef.value[0]
      : productTableRef.value;
    try {
      productTableInstance?.validate();
    } catch (error: any) {
      message.error(
        error.message || $t('erp.saleOrder.message.childFormValidateFailed'),
      );
      return;
    }

    modalDrawerApi.lock();
    // 提交表单
    const data = (await formApi.getValues()) as any;
    data.products = formData.value?.products;
    // 文件数组转换为字符串
    if (data.fileUrl && Array.isArray(data.fileUrl)) {
      data.fileUrl = data.fileUrl.length > 0 ? data.fileUrl[0] : '';
    }
    try {
      // 合同与销售订单调用同一个接口，一次提交同时创建/修改双方
      // 说明：合同接口内部会同步维护对应的 ERP 销售订单及其订单项
      await (formData.value?.id ? updateContract(data) : createContract(data));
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
      return;
    }
    // 加载数据
    const data = modalDrawerApi.getData<{
      id?: number;
      type: string;
      customerId?: number;
      ownerUserId?: number;
      businessId?: number;
    }>();
    formType.value = data?.type || (data?.id ? 'edit' : 'create');
    formId.value = data?.id;
    formApi.setDisabled(formType.value === 'detail');
    formApi.updateSchema(useFormSchema(formType.value));
    if (!data || !data.id) {
      // 新增：先在初始化拦截下预填负责人/客户/商机（顺序与联系人一致，避免级联清空）
      isInitializing.value = true;
      try {
        if (data?.ownerUserId) {
          await formApi.setValues({ ownerUserId: data.ownerUserId });
        }
        if (data?.customerId) {
          await formApi.setValues({ customerId: data.customerId });
        }
        if (data?.businessId) {
          await formApi.setValues({ businessId: data.businessId });
        }
      } finally {
        isInitializing.value = false;
      }
      // 新增时，默认选中账户
      const accountList = await getAccountSimpleList();
      const defaultAccount = accountList.find((item) => item.defaultStatus);
      if (defaultAccount?.id !== undefined) {
        await formApi.setValues({ accountId: defaultAccount.id });
      }
      return;
    }
    modalDrawerApi.lock();
    isInitializing.value = true;
    try {
      // 合同与销售订单为一体化数据：
      // - CRM 入口：直接加载合同
      // - ERP 入口：先加载销售订单，再根据 crmContractId 加载合同，最后合并两者
      let detail: any;
      if (props.entry === 'crm') {
        detail = await getContract(data.id);
      } else {
        const saleOrder = await getSaleOrder(data.id);
        // 加载关联的合同，合同信息（名称、编号、商机、签约人等）只有合同才有
        const contract = saleOrder?.crmContractId
          ? await getContract(saleOrder.crmContractId)
          : undefined;
        detail = { ...saleOrder, ...contract };
        // 合并时合同优先（合同是主体），但订单项用订单的
        detail.products = saleOrder?.items ?? contract?.products ?? [];
      }
      // 统一数据结构：合同用 products，ERP 销售订单用 items，这里统一为 products
      formData.value = {
        ...detail,
        products: detail.products ?? detail.items ?? [],
      };
      // 设置到 values
      await formApi.setValues(formData.value);
      // 等待表单值同步完成，避免加载过程触发级联清空
      await nextTick();
      await nextTick();
    } finally {
      isInitializing.value = false;
      modalDrawerApi.unlock();
    }
  },
});
</script>

<template>
  <ModalDrawer
    :title="getTitle"
    class="w-3/4"
    :show-confirm-button="formType !== 'detail'"
  >
    <Form class="mx-3">
      <template #products>
        <ProductEditTable
          ref="productTableRef"
          :items="formData?.products ?? []"
          :disabled="formType === 'detail'"
          :discount-percent="formData?.discountPercent ?? 0"
          @update:items="handleUpdateProducts"
          @update:discount-price="handleUpdateDiscountPrice"
          @update:total-price="handleUpdateTotalPrice"
        />
      </template>
    </Form>
  </ModalDrawer>
</template>
