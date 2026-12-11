<script lang="ts" setup>
import type { PrintRenderField } from './typing';

import { computed } from 'vue';

import { Button } from 'ant-design-vue';
// @ts-expect-error - 局部注册 vue3-print-nb 的 v-print 指令
import vPrintDirective from 'vue3-print-nb';

import { $t } from '#/locales';

import { renderPrintHtml } from './render';

defineOptions({ name: 'PrintTemplateView' });

const props = withDefaults(
  defineProps<{
    /** 模板内容（含 mention / table / image 占位符） */
    content: string;
    /** 真实打印数据（按字段 id / 表格 region 取值），传入后优先于示例值 */
    data?: Record<string, any>;
    /** 占位符取不到值时的文案 */
    emptyText?: string;
    /** 打印时附加的 CSS（如分页、表头重复样式） */
    extraCss?: string;
    /** 字段加载配置（预览时提供示例值） */
    fields?: PrintRenderField[];
    /** 打印弹窗标题（浏览器打印标题，传空则不显示） */
    popTitle?: string;
    /** 是否显示打印按钮 */
    printable?: boolean;
    /** 打印区域 id（同页多个实例需唯一） */
    printId?: string;
  }>(),
  {
    content: '',
    fields: () => [],
    data: undefined,
    emptyText: '',
    printable: true,
    printId: 'printTemplateView',
    popTitle: '&nbsp;',
    extraCss: '',
  },
);

// 模板中使用 v-print 指令
const vPrint = vPrintDirective;

/** 渲染后的 HTML */
const html = computed(() =>
  renderPrintHtml(props.content, props.fields, props.data, props.emptyText),
);

/** 打印配置：复用 BPM 打印的 vue3-print-nb */
const printObj = computed(() => ({
  id: props.printId,
  popTitle: props.popTitle,
  extraCss: props.extraCss,
  extraHead: '',
  zIndex: 20_003,
}));
</script>

<template>
  <div class="print-template-view">
    <div v-if="printable" class="mb-2 flex justify-end">
      <Button v-print="printObj" type="primary">
        {{ $t('ui.printTemplateRender.print') }}
      </Button>
    </div>
    <div :id="printId" class="print-area" v-html="html"></div>
  </div>
</template>

<style scoped>
.print-area {
  background: #fff;
  padding: 8px;
}

/*
 * 编辑器内容区的默认排版（TinyMCE content_style 自带标题加粗、字号层级），
 * 预览/打印区没有这层 CSS，标题会被 antd 重置成常规字重，导致「编辑器里加粗、预览没反应」。
 * 这里补齐与编辑器一致的标题/强调样式。
 */
.print-area :deep(h1) {
  margin: 0.67em 0;
  font-size: 2em;
  font-weight: bold;
}

.print-area :deep(h2) {
  margin: 0.75em 0;
  font-size: 1.5em;
  font-weight: bold;
}

.print-area :deep(h3) {
  margin: 0.83em 0;
  font-size: 1.17em;
  font-weight: bold;
}

.print-area :deep(h4) {
  margin: 1em 0;
  font-size: 1em;
  font-weight: bold;
}

.print-area :deep(h5) {
  margin: 1.33em 0;
  font-size: 0.83em;
  font-weight: bold;
}

.print-area :deep(h6) {
  margin: 1.67em 0;
  font-size: 0.67em;
  font-weight: bold;
}

.print-area :deep(b),
.print-area :deep(strong) {
  font-weight: bold;
}

.print-area :deep(i),
.print-area :deep(em) {
  font-style: italic;
}

.print-area :deep(u) {
  text-decoration: underline;
}

.print-area :deep(table) {
  border-collapse: collapse;
}

.print-area :deep(p) {
  margin: 1em 0;
}
</style>
