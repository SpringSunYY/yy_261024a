<script lang="ts" setup>
import type { PrintTemplateEditorProps } from './typing';

import { computed, onBeforeUnmount, shallowRef } from 'vue';

import { usePreferences } from '@vben/preferences';

import Editor from '@tinymce/tinymce-vue';
import { Alert } from 'ant-design-vue';

import { plugins as defaultPlugins } from '#/components/tinymce/tinymce';
import { useUpload } from '#/components/upload/use-upload';
import { $t } from '#/locales';
import { MODULE_TYPE_ENUM } from '#/utils';

import { setupImageFreeDrag } from './image-drag';
import { setupMentionPlugin } from './mention-plugin';

defineOptions({ name: 'PrintTemplateEditor' });

const props = withDefaults(defineProps<PrintTemplateEditorProps>(), {
  modelValue: '',
  fieldConfig: () => [],
  height: 500,
  tinymceScriptSrc: `${import.meta.env.VITE_BASE}tinymce/tinymce.min.js`,
  moduleType: MODULE_TYPE_ENUM.INFRA,
  toolbar:
    'undo redo | blocks fontfamily fontsize | bold italic underline strikethrough | alignleft aligncenter alignright | link image media table | bullist numlist outdent indent | forecolor backcolor removeformat | charmap emoticons | code fullscreen preview',
  contentStyle:
    'body { font-family:Helvetica,Arial,sans-serif; font-size:16px }',
  imageAdvtab: true,
  imageCaption: true,
  objectResizing: true,
  pasteDataImages: true,
  automaticUploads: true,
  imageUploadtab: true,
});

const emits = defineEmits<{
  'update:modelValue': [value: string];
}>();

const editorRef = shallowRef<any>();

/** 当前内容：v-model 双向绑定 */
const valueHtml = computed({
  get: () => props.modelValue,
  set: (value: string) => emits('update:modelValue', value),
});

/**
 * 语言：跟随系统当前语言设置
 * TinyMCE 语言码见 https://www.tiny.cloud/docs/tinymce/latest/localize-ui/
 * 注意：TinyMCE 8 的中文注册码是 `zh-CN`（`zh_CN` 已废弃）；英文为 `en`
 */
const { locale } = usePreferences();
const TINYMCE_LANG_MAP: Record<string, string> = {
  'en-US': 'en',
  'zh-CN': 'zh-CN',
};
const langName = computed(
  () => TINYMCE_LANG_MAP[locale.value] ?? locale.value,
);

/** @ 自动补全可选字段（示例值是数组的字段识别为明细区域，可插入表格） */
const mentionList = computed(() =>
  (props.fieldConfig || [])
    .filter((item) => item.id)
    .map((item) => ({
      id: item.id as string,
      name: item.name || (item.id as string),
      formatter: item.formatter,
      dictType: item.dictType,
      isRegion: isArraySample(item.sampleValue),
    })),
);

/** 示例值是否是数组（明细区域） */
function isArraySample(sampleValue?: string): boolean {
  if (!sampleValue) return false;
  const text = sampleValue.trim();
  return text.startsWith('[') && text.endsWith(']');
}

const tinyInit = computed(() => ({
  height: props.height,
  width: 'auto',
  menubar: false,
  // 复用项目统一的 TinyMCE 插件集（含 image / table / media / fullscreen 等）
  plugins: `${defaultPlugins} quickbars`,
  toolbar: props.toolbar,
  language: langName.value,
  branding: false,
  statusbar: true,
  content_style: `${props.contentStyle} body { position: relative; }`,
  image_advtab: props.imageAdvtab,
  image_caption: props.imageCaption,
  // 图片可拖动、可缩放
  object_resizing: props.objectResizing,
  // 粘贴/拖放图片时直接上传，而不是写入 base64
  paste_data_images: props.pasteDataImages,
  automatic_uploads: props.automaticUploads,
  // 图片（条形码等）走项目统一的图片上传接口，上传后回填 URL
  images_upload_handler: (blobInfo: { blob: () => Blob }) => {
    return new Promise((resolve, reject) => {
      const file = blobInfo.blob() as File;
      const { httpRequest } = useUpload(undefined, props.moduleType);
      httpRequest(file)
        .then((url) => resolve(url))
        .catch((error) => {
          console.error('tinymce 上传图片失败:', error);
          reject(error.message);
        });
    });
  },
  image_uploadtab: props.imageUploadtab,
  setup(editor: any) {
    editorRef.value = editor;
    setupMentionPlugin(editor, () => mentionList.value);
    setupImageFreeDrag(editor);
  },
}));

onBeforeUnmount(() => {
  editorRef.value?.destroy?.();
});
</script>

<template>
  <div class="flex flex-col gap-3">
    <Alert
      :message="$t('ui.printTemplateEditor.editorTip')"
      type="info"
      show-icon
    />
    <Editor
      v-model="valueHtml"
      :init="tinyInit"
      :tinymce-script-src="tinymceScriptSrc"
      license-key="gpl"
    />
  </div>
</template>
