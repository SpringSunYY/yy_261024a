<script lang="ts" setup>
import type { CrmContactApi } from '#/api/crm/contact';

import { computed, ref } from 'vue';

import { useVbenForm, useVbenModal } from '@vben/common-ui';

import { message } from 'ant-design-vue';

import { createContact, getContact, updateContact } from '#/api/crm/contact';
import { $t } from '#/locales';

import { useFormSchema } from '../data';

const emit = defineEmits(['success']);
const formData = ref<CrmContactApi.Contact>();
const getTitle = computed(() => {
  return formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('crm.contact.contact')])
    : $t('ui.actionTitle.create', [$t('crm.contact.contact')]);
});
/** 是否正在初始化表单（加载详情），此时不触发级联清空 */
const isInitializing = ref(false);
const [Form, formApi] = useVbenForm({
  commonConfig: {
    componentProps: {
      class: 'w-full',
    },
  },
  // 一共2列
  wrapperClass: 'grid-cols-2',
  layout: 'horizontal',
  schema: useFormSchema(),
  showDefaultActions: false,
  // @ts-ignore 必须要values
  handleValuesChange: (values, changedFields) => {
    // 加载详情/初始化表单时，不触发级联清空
    if (isInitializing.value) {
      return;
    }
    // 目的：更换负责人后，清空下级数据，避免负责人与客户/商机/联系人不匹配
    if (changedFields.includes('ownerUserId')) {
      clearField('customerId');
      clearField('parentId');
    }
    // 目的：更换客户后，清空下级数据
    if (changedFields.includes('customerId')) {
      clearField('parentId');
    }
  },
});

/**
 * 清空表单字段
 *
 * @param fieldName 字段名
 */
function clearField(fieldName: keyof CrmContactApi.Contact) {
  formApi.setFieldValue(fieldName, undefined);
  if (formData.value) {
    Reflect.set(formData.value, fieldName, undefined);
  }
}

const [Modal, modalApi] = useVbenModal({
  async onConfirm() {
    const { valid } = await formApi.validate();
    if (!valid) {
      return;
    }
    modalApi.lock();
    // 提交表单
    const data = (await formApi.getValues()) as CrmContactApi.Contact;
    try {
      await (formData.value?.id ? updateContact(data) : createContact(data));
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
      formData.value = undefined;
      isInitializing.value = false;
      return;
    }
    // 初始化期间拦截级联清空：setValues 会同步触发 handleValuesChange，
    // 必须在任何 setValues 之前置位，否则后设置的 ownerUserId 会把先设的 customerId 清掉
    isInitializing.value = true;
    try {
      // 加载数据
      const data = modalApi.getData<CrmContactApi.Contact>();
      if (!data) {
        return;
      }
      // 先设置负责人，再设置客户（客户选项依赖负责人）
      if (data.ownerUserId) {
        await formApi.setValues({
          ownerUserId: data.ownerUserId,
        });
      }
      if (data.customerId) {
        await formApi.setValues({
          customerId: data.customerId,
        });
      }
      if (data.businessId) {
        await formApi.setValues(
          {
            businessId: data.businessId,
          },
          false,
        );
      }
      if (!data.id) {
        return;
      }
      modalApi.lock();
      try {
        formData.value = await getContact(data.id as number);
        // 设置到 values
        await formApi.setValues(formData.value);
      } finally {
        modalApi.unlock();
      }
    } finally {
      isInitializing.value = false;
    }
  },
});
</script>

<template>
  <Modal :title="getTitle" class="w-[40%]">
    <Form class="mx-4" />
  </Modal>
</template>
