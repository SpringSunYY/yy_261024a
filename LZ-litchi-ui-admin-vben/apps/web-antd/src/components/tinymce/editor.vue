<script lang="ts" setup>
import type { IPropTypes } from '@tinymce/tinymce-vue/lib/cjs/main/ts/components/EditorPropTypes';
import type { Editor as EditorType } from 'tinymce/tinymce';

import type { PropType } from 'vue';

import {
  computed,
  nextTick,
  onActivated,
  onBeforeUnmount,
  onDeactivated,
  onMounted,
  ref,
  unref,
  useAttrs,
  watch,
} from 'vue';

import { preferences, usePreferences } from '@vben/preferences';
import { buildShortUUID, isNumber } from '@vben/utils';

import Editor from '@tinymce/tinymce-vue';
import { FormItemRest } from 'ant-design-vue';

import { useUpload } from '#/components/upload/use-upload';
import { MODULE_TYPE_ENUM } from '#/utils';

import FileUpload from './file-upload.vue';
import { bindHandlers } from './helper';
import ImgUpload from './img-upload.vue';
import {
  plugins as defaultPlugins,
  toolbar as defaultToolbar,
} from './tinymce';

type InitOptions = IPropTypes['init'];
defineOptions({ name: 'Tinymce', inheritAttrs: false });

const props = defineProps({
  options: {
    type: Object as PropType<Partial<InitOptions>>,
    default: () => ({}),
  },
  toolbar: {
    type: String,
    default: defaultToolbar,
  },
  plugins: {
    type: String,
    default: defaultPlugins,
  },
  height: {
    type: [Number, String] as PropType<number | string>,
    required: false,
    default: 400,
  },
  width: {
    type: [Number, String] as PropType<number | string>,
    required: false,
    default: 'auto',
  },
  showImageUpload: {
    type: Boolean,
    default: true,
  },
  showFileUpload: {
    type: Boolean,
    default: true,
  },
  fileAccept: {
    type: Array as PropType<string[]>,
    default: () => [
      'doc',
      'docx',
      'xls',
      'xlsx',
      'ppt',
      'pptx',
      'pdf',
      'txt',
      'md',
      'csv',
      'zip',
      'rar',
    ],
  },
  fileMaxSize: {
    type: Number,
    default: 20,
  },
  imageAccept: {
    type: Array as PropType<string[]>,
    default: () => ['jpg', 'jpeg', 'png', 'gif', 'webp', 'bmp', 'svg'],
  },
  imageMaxSize: {
    type: Number,
    default: 10,
  },
  moduleType: {
    // 文件模块类型,默认：BPM，因为创建组件没有没有模块类型
    default: MODULE_TYPE_ENUM.BPM,
    type: String,
  },
});

const emit = defineEmits(['change']);

/** 外部使用 v-model 绑定值 */
const modelValue = defineModel('modelValue', { default: '', type: String });

/** TinyMCE 自托管：https://www.jianshu.com/p/59a9c3802443 */
const tinymceScriptSrc = `${import.meta.env.VITE_BASE}tinymce/tinymce.min.js`;

const attrs = useAttrs();
const editorRef = ref<EditorType>();
const fullscreen = ref(false); // 图片上传，是否放到全屏的位置
const tinymceId = ref<string>(buildShortUUID('tiny-vue'));
const elRef = ref<HTMLElement | null>(null);

const containerWidth = computed(() => {
  const width = props.width;
  if (isNumber(width)) {
    return `${width}px`;
  }
  return width;
});

/** 主题皮肤 */
const { isDark } = usePreferences();
const skinName = computed(() => {
  return isDark.value ? 'oxide-dark' : 'oxide';
});

const contentCss = computed(() => {
  return isDark.value ? 'dark' : 'default';
});

/** 国际化：需要在 langs 目录下，放好语言包 */
const { locale } = usePreferences();
const langName = computed(() => {
  if (locale.value === 'en-US') {
    return 'en';
  }
  // TinyMCE 8 的语言包注册码为 `zh-CN`（`zh_CN` 已废弃，仅为兼容保留）
  return 'zh-CN';
});

/** 监听 mode、locale 进行主题、语言切换 */
const init = ref(true);
watch(
  () => [preferences.theme.mode, preferences.app.locale],
  async () => {
    if (!editorRef.value) {
      return;
    }
    // 通过 init + v-if 来挂载/卸载组件
    destroy();
    init.value = false;
    await nextTick();
    init.value = true;
    // 等待加载完成
    await nextTick();
    setEditorMode();
  },
);

const initOptions = computed((): InitOptions => {
  const { height, options, plugins, toolbar } = props;
  return {
    height,
    toolbar,
    menubar: 'file edit view insert format tools table help',
    plugins,
    language: langName.value,
    branding: false, // 禁止显示，右下角的“使用 TinyMCE 构建”
    default_link_target: '_blank',
    link_title: false,
    object_resizing: true,
    auto_focus: undefined,
    skin: skinName.value,
    content_css: contentCss.value,
    content_style:
      'body { font-family:Helvetica,Arial,sans-serif; font-size:16px }',
    contextmenu: 'link image table',
    image_advtab: true, // 图片高级选项
    image_caption: true,
    importcss_append: true,
    noneditable_class: 'mceNonEditable',
    paste_data_images: true, // 允许粘贴图片，默认 base64 格式，images_upload_handler 启用时为上传
    quickbars_selection_toolbar:
      'bold italic | quicklink h2 h3 blockquote quickimage quicktable',
    toolbar_mode: 'sliding',
    ui_mode: 'split',
    ...options,
    images_upload_handler: (blobInfo: { blob: () => Blob }) => {
      return new Promise((resolve, reject) => {
        const file = blobInfo.blob() as File;
        const { httpRequest } = useUpload(undefined, props.moduleType);
        httpRequest(file)
          .then((url) => {
            resolve(url);
          })
          .catch((error) => {
            console.error('tinymce 上传图片失败:', error);
            reject(error.message);
          });
      });
    },
    setup: (editor: EditorType) => {
      editorRef.value = editor;
      editor.on('init', (e: unknown) => initSetup(e));
    },
  };
});

/** 监听 options.readonly 是否只读 */
const disabled = computed(() => props.options.readonly ?? false);
watch(
  () => props.options,
  (options) => {
    const getDisabled = options && Reflect.get(options, 'readonly');
    const editor = unref(editorRef);
    if (editor) {
      editor.mode.set(getDisabled ? 'readonly' : 'design');
    }
  },
);

onMounted(() => {
  if (!initOptions.value.inline) {
    tinymceId.value = buildShortUUID('tiny-vue');
  }
  nextTick(() => {
    setTimeout(() => {
      initEditor();
      setEditorMode();
    }, 30);
  });
});

onBeforeUnmount(() => {
  destroy();
});

onDeactivated(() => {
  destroy();
});

onActivated(() => {
  setEditorMode();
});

function setEditorMode() {
  const editor = unref(editorRef);
  if (editor) {
    const mode = props.options.readonly ? 'readonly' : 'design';
    editor.mode.set(mode);
  }
}

function destroy() {
  fullscreen.value = false;
  const editor = unref(editorRef);
  editor?.destroy();
}

function initEditor() {
  const el = unref(elRef);
  if (el) {
    el.style.visibility = '';
  }
}

function initSetup(e: any) {
  const editor = unref(editorRef);
  if (!editor) {
    return;
  }
  const value = modelValue.value || '';

  editor.setContent(value);
  bindModelHandlers(editor);
  bindHandlers(e, attrs, unref(editorRef));
}

function setValue(editor: Record<string, any>, val?: string, prevVal?: string) {
  if (
    editor &&
    typeof val === 'string' &&
    val !== prevVal &&
    val !== editor.getContent({ format: attrs.outputFormat })
  ) {
    editor.setContent(val);
  }
}

function bindModelHandlers(editor: any) {
  const modelEvents = attrs.modelEvents ?? null;
  const normalizedEvents = Array.isArray(modelEvents)
    ? modelEvents.join(' ')
    : modelEvents;

  watch(
    () => modelValue.value,
    (val, prevVal) => {
      setValue(editor, val, prevVal);
    },
  );

  editor.on(normalizedEvents || 'change keyup undo redo', () => {
    const content = editor.getContent({ format: attrs.outputFormat });
    emit('change', content);
  });

  editor.on('FullscreenStateChanged', (e: any) => {
    fullscreen.value = e.state;
  });
}

function getUploadingImgName(name: string) {
  return `[uploading:${name}]`;
}

function handleImageUploading(name: string) {
  const editor = unref(editorRef);
  if (!editor) {
    return;
  }
  editor.execCommand('mceInsertContent', false, getUploadingImgName(name));
  const content = editor?.getContent() ?? '';
  setValue(editor, content);
}

function handleDone(name: string, url: string) {
  const editor = unref(editorRef);
  if (!editor) {
    return;
  }
  const content = editor?.getContent() ?? '';
  const val =
    content?.replace(getUploadingImgName(name), `<img src="${url}"/>`) ?? '';
  setValue(editor, val);
}

function handleError(name: string) {
  const editor = unref(editorRef);
  if (!editor) {
    return;
  }
  const content = editor?.getContent() ?? '';
  const val = content?.replace(getUploadingImgName(name), '') ?? '';
  setValue(editor, val);
}

function handleFileDone(name: string, url: string) {
  const editor = unref(editorRef);
  if (!editor) {
    return;
  }
  // 插入文件链接
  const linkHtml = `<a href="${url}" target="_blank">${name}</a>&nbsp;`;
  editor.execCommand('mceInsertContent', false, linkHtml);
}

function handleFileError() {
  // 文件上传失败，不需要特殊处理
}
</script>

<template>
  <div :style="{ width: containerWidth }" class="app-tinymce">
    <div :class="[{ fullscreen }]" class="app-tinymce-upload-actions">
      <!--
        图片上传、文件上传只是编辑器的辅助操作按钮，并不是当前表单项的绑定控件。
        使用 FormItemRest 包裹，避免它们被 AFormItem 收集为字段项
        （否则会触发 "FormItem can only collect one field item" 警告）。
      -->
      <FormItemRest>
        <ImgUpload
          v-if="showImageUpload"
          v-show="editorRef"
          :accept="imageAccept"
          :max-size="imageMaxSize"
          :disabled="disabled"
          :fullscreen="fullscreen"
          :module-type="moduleType"
          @done="handleDone"
          @error="handleError"
          @uploading="handleImageUploading"
        />
        <FileUpload
          v-if="showFileUpload"
          v-show="editorRef"
          :accept="fileAccept"
          :max-size="fileMaxSize"
          :disabled="disabled"
          :fullscreen="fullscreen"
          :module-type="moduleType"
          @done="handleFileDone"
          @error="handleFileError"
        />
      </FormItemRest>
    </div>
    <Editor
      v-if="!initOptions.inline && init"
      v-model="modelValue"
      :init="initOptions"
      :style="{ zIndex: 5000, marginBottom: '8px' }"
      :tinymce-script-src="tinymceScriptSrc"
      license-key="gpl"
    />
    <slot v-else></slot>
  </div>
</template>
<style lang="scss">
/**
 * TinyMCE 的全部浮层（工具栏下拉 / 悬浮提示 / 右键菜单 / 对话框 + 遮罩）都挂在
 * `.tox-tinymce-aux` 这个容器里，容器本身是 body 的直接子节点。
 *
 * ⚠️ 两个必须处理的点（缺一个都会「菜单弹不出来 / 弹出来点不动」）：
 *
 * 1) z-index：vben modal / drawer 的 --popup-z-index = 2000，
 *    容器默认 1300 会被整个盖住，抬到 3000。
 *
 * 2) pointer-events：radix-vue 的 Dialog（vben modal 底层）在 modal 模式下会给
 *    body 设 `pointer-events: none`（scroll lock），只对自己 portal 里的内容恢复
 *    auto。TinyMCE 的 aux 容器挂在 body 下、不在 portal 内，于是继承到 none ——
 *    浮层看得见却完全点不动（下拉菜单、对话框按钮全部失效）。
 *    这里显式恢复 auto。容器是 width:100% / height:0 的 relative 空壳，
 *    不会拦住页面其它点击。
 *
 * ⚠️ 不要再单独给 .tox-dialog-wrap 或 .tox-menu 写 z-index，
 *    皮肤内部顺序是 dialog-wrap 1100 < menu 1150，改了就重现「对齐下拉被白遮罩压住」。
 */
.tox.tox-silver-sink.tox-tinymce-aux {
  z-index: 3000 !important;
  pointer-events: auto !important;
}
</style>
<style lang="scss" scoped>
.app-tinymce {
  position: relative;
  line-height: normal;

  .app-tinymce-upload-actions {
    position: absolute;
    top: 4px;
    right: 10px;
    z-index: 20;
    display: flex;
    flex-direction: column;
    gap: 8px;
    align-items: flex-end;

    &.fullscreen {
      position: fixed;
      z-index: 10000;
    }
  }

  :deep(.textarea) {
    z-index: -1;
    visibility: hidden;
  }
}

/* 隐藏右上角 tinymce upgrade 按钮 */
:deep(.tox-promotion) {
  display: none !important;
}
</style>
