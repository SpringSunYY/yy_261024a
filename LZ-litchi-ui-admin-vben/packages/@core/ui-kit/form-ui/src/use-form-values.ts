import type { ComputedRef } from 'vue';

import { useFormValues as useVeeFormValues } from 'vee-validate';

/**
 * 获取当前表单的值
 *
 * 必须在 VbenForm 内部使用（如表单组件、字段组件）。
 */
export function useFormValues<
  TValues extends Record<string, any> = Record<string, any>,
>(): ComputedRef<TValues> {
  return useVeeFormValues<TValues>();
}
