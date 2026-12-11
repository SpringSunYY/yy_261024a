<script setup lang="ts">
import type { PrintTemplateApi } from '#/api/infra/printTemplate';

import { ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { PrintTemplateEditor } from '#/components/print-template-editor';
import { $t } from '#/locales';

const props = withDefaults(
  defineProps<{
    fieldConfig?: PrintTemplateApi.FieldConfig[];
    moduleType?: string;
  }>(),
  {
    fieldConfig: () => [],
    moduleType: undefined,
  },
);

const emits = defineEmits<{
  (e: 'confirm', value: string): void;
}>();

const valueHtml = ref('');

const [Modal, modalApi] = useVbenModal({
  async onOpenChange(isOpen: boolean) {
    if (!isOpen) {
      return;
    }
    modalApi.lock();
    try {
      const { content } = modalApi.getData<{ content: string }>();
      valueHtml.value = content ?? '';
    } finally {
      modalApi.unlock();
    }
  },
  onConfirm() {
    emits('confirm', valueHtml.value);
    modalApi.close();
  },
});
</script>

<template>
  <Modal class="w-3/4" :title="$t('infra.printTemplate.action.editContent')">
    <PrintTemplateEditor
      v-model="valueHtml"
      :field-config="props.fieldConfig"
      :module-type="props.moduleType"
    />
  </Modal>
</template>
