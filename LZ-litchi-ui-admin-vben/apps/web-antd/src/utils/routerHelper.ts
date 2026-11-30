import { defineAsyncComponent } from 'vue';

const modules = import.meta.glob('../views/**/*.{vue,tsx}');
// TODO @xingyu：这个要不要融合到哪个 router util 里？ utils 里面没有引入 vue 使用不了 defineAsyncComponent

/**
 * 归一化自定义表单的查看路径
 *
 * <p>流程模型中配置的「表单查看路由」，可能是：
 * <ul>
 *     <li>带 /views 前缀：/views/bpm/oa/leave/detail.vue</li>
 *     <li>带前导斜杠：/bpm/oa/leave/detail.vue</li>
 *     <li>不带前导斜杠：bpm/oa/leave/detail.vue</li>
 *     <li>省略扩展名：bpm/oa/leave/detail</li>
 * </ul>
 * 这里统一转换为 glob key 中可匹配的形式，即 `xxx/xxx/detail.vue`。
 */
function normalizeComponentPath(componentPath: string): string {
  if (!componentPath) {
    return '';
  }
  let path = componentPath.trim();
  // 去掉查询串与 hash
  path = path.split('?')[0]!.split('#')[0]!;
  // 去掉 /views 前缀
  path = path.replace(/^\/?views\//, '').replace(/^\//, '');
  // 补上扩展名
  if (!/\.(vue|tsx|jsx|ts)$/i.test(path)) {
    path = `${path}.vue`;
  }
  return path;
}

/**
 * 注册一个异步组件
 * @param componentPath 例：/bpm/oa/leave/detail 或 bpm/oa/leave/detail.vue
 * @returns 匹配到的组件；未匹配到时返回 undefined
 */
export const registerComponent = (componentPath: string) => {
  const path = normalizeComponentPath(componentPath);
  if (!path) {
    return undefined;
  }
  // 优先精确匹配（路径完全一致），保证「erp/sale/order/modules/form.vue」这类同名文件不会匹配错误
  for (const item in modules) {
    const normalizedItem = item.replace(/^\.\.\//, '');
    if (normalizedItem === path) {
      return defineAsyncComponent(modules[item] as any);
    }
  }
  // 兜底：模糊匹配
  for (const item in modules) {
    const normalizedItem = item.replace(/^\.\.\//, '');
    if (normalizedItem.includes(path) || normalizedItem.includes(path.replace(/\.vue$/, ''))) {
      return defineAsyncComponent(modules[item] as any);
    }
  }
  console.warn(
    `[registerComponent] 未找到自定义表单组件：${componentPath}（已归一化为 ${path}）`,
  );
  return undefined;
};
