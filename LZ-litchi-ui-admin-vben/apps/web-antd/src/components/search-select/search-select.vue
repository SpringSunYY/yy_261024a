<script lang="ts" setup>
/**
 * 真搜索下拉选择器
 *
 * 与 ApiSelect 的区别：
 * - ApiSelect：一次性拉取全部选项，前端本地过滤
 * - SearchSelect：输入关键词后由后端真搜索（分页），并支持联动筛选参数
 *
 * 支持：
 * - 关键词搜索（后端分页），关键词字段名由调用方通过 keywordField 指定
 * - 联动筛选（filterFields 指定的表单字段 + params 传入的默认条件）
 * - 自定义选项渲染（通过 optionRender）
 */
import type { PropType } from 'vue';

import type { Recordable } from '@vben/types';

import type { SearchSelectEmits, SearchSelectProps } from './typing';

import { computed, defineComponent, ref, watch } from 'vue';

import { ApiComponent, useFormValues } from '@vben/common-ui';

import { Select } from 'ant-design-vue';

defineOptions({ name: 'SearchSelect', inheritAttrs: false });

const props = withDefaults(defineProps<SearchSelectProps>(), {
  api: undefined,
  resultField: 'list',
  labelField: 'name',
  valueField: 'id',
  keywordField: 'keyword',
  params: () => ({}),
  placeholder: '',
  disabled: false,
  allowClear: true,
  beforeFetch: undefined,
  afterFetch: undefined,
  pageSize: 50,
  filterFields: () => [],
  optionRender: undefined,
});

const emit = defineEmits<SearchSelectEmits>();

/**
 * 选项渲染包装组件
 *
 * ant-design-vue 4.x 的 Select 没有 optionRender 属性，
 * 只能通过 option 插槽渲染，因此这里把渲染函数包装成组件。
 */
const OptionRenderer = defineComponent({
  name: 'SearchSelectOptionRenderer',
  inheritAttrs: false,
  props: {
    render: {
      type: Function as PropType<(option: any) => any>,
      required: true,
    },
  },
  setup(rendererProps, { attrs }) {
    return () => rendererProps.render(attrs);
  },
});

const apiRef = ref<any>();
const keyword = ref('');

// 表单值，用于联动筛选（在 form 外部使用时为空对象）
const formValues = useFormValues();

/**
 * 联动筛选参数
 *
 * 来源：props.params（调用方传入的默认条件）+ props.filterFields 对应的表单字段值
 */
const filterParams = computed(() => {
  const params: Recordable<any> = { ...props.params };
  const values = formValues?.value ?? {};
  for (const field of props.filterFields) {
    const value = values[field];
    // 值为空时不作为筛选条件
    if (value !== undefined && value !== null && value !== '') {
      params[field] = value;
    }
  }
  return params;
});

/** 请求参数：包含搜索关键词与联动筛选参数 */
const requestParams = computed(() => ({
  pageNo: 1,
  pageSize: props.pageSize,
  [props.keywordField]: keyword.value,
  ...filterParams.value,
}));

/** 联动筛选参数变化时，重新查询 */
watch(
  filterParams,
  (value) => {
    apiRef.value?.updateParam?.({
      ...value,
      [props.keywordField]: keyword.value,
    });
  },
  { deep: true },
);

/** 处理搜索 */
function handleSearch(value: string) {
  keyword.value = value;
  emit('search', value);
  apiRef.value?.updateParam?.({
    ...filterParams.value,
    [props.keywordField]: value,
  });
}

/** 处理选中值变化：清空时重置关键词，重新拉取全部数据 */
function handleChange(value: any) {
  // 清空时重置关键词，避免下次搜索仍带着上一次的关键词
  if (value === undefined || value === null || value === '') {
    keyword.value = '';
    apiRef.value?.updateParam?.({
      ...filterParams.value,
      [props.keywordField]: '',
    });
  }
  emit('change', value);
}

defineExpose({
  /** 更新接口参数 */
  updateParam: (newParams: Recordable<any>) =>
    apiRef.value?.updateParam?.(newParams),
  /** 获取当前选中的值 */
  getValue: () => apiRef.value?.getValue?.(),
});
</script>

<template>
  <ApiComponent
    ref="apiRef"
    v-bind="$attrs"
    :api="props.api"
    :after-fetch="props.afterFetch"
    :allow-clear="props.allowClear"
    :before-fetch="props.beforeFetch"
    :component="Select"
    :disabled="props.disabled"
    :filter-option="false"
    :label-field="props.labelField"
    loading-slot="suffixIcon"
    model-prop-name="value"
    :option-render="props.optionRender"
    :params="requestParams"
    :placeholder="props.placeholder"
    :result-field="props.resultField"
    show-search
    :value-field="props.valueField"
    visible-event="onDropdownVisibleChange"
    @change="handleChange"
    @options-change="(options) => emit('optionsChange', options)"
    @search="handleSearch"
  >
    <template #option="optionProps">
      <OptionRenderer
        v-if="props.optionRender"
        :render="props.optionRender"
        v-bind="optionProps"
      />
      <template v-else>{{ optionProps.label }}</template>
    </template>
  </ApiComponent>
</template>
