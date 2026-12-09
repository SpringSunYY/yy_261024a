import { nextTick } from 'vue';

/**
 * 等待 VxeGrid 挂载完成
 *
 * antd 的 Modal 内容是懒渲染的（Portal -> Teleport，且 Portal 内部对 visible 的
 * 监听是 flush: 'post'），弹窗打开时表格才会随内容一起挂载。若在 openModal 中
 * 同步调用 gridApi.query()，首次打开时表格尚未挂载，grid.commitProxy 不存在，
 * 查询会直接被 api.query() 内部的 try/catch 吞掉，
 * 表现为列表为空、必须手动再点一次「搜索」。
 *
 * 这里以 grid.commitProxy 是否可用作为「表格已挂载」的判据；
 * 不能用 formApi 判断，因为未配置搜索表单时表单组件不会渲染，formApi 始终为空。
 *
 * @param gridApi useVbenVxeGrid 返回的 gridApi
 * @param maxTicks 最大等待次数，防止表格始终未挂载时死循环
 * @returns 表格是否已挂载
 */
export async function waitGridMounted(
  gridApi: any,
  maxTicks = 60,
): Promise<boolean> {
  for (let i = 0; i < maxTicks; i++) {
    // api.mount() 之后才会拿到 VxeGrid 实例（含 commitProxy）
    if (typeof gridApi?.grid?.commitProxy === 'function') {
      // 再等一拍，确保 vxe 内部的列、表单都已就绪
      await nextTick();
      return true;
    }
    await nextTick();
  }
  return false;
}

/**
 * 重置搜索条件并自动查询一次
 *
 * 每次打开弹窗都按重置后的搜索条件重新查询一次，保证打开即有数据，
 * 不需要用户手动点击「搜索」。
 *
 * @param gridApi useVbenVxeGrid 返回的 gridApi
 */
export async function resetFormAndQuery(gridApi: any): Promise<void> {
  await waitGridMounted(gridApi);

  const formApi = gridApi?.formApi;
  // 未配置搜索表单时，表单组件不会渲染，formApi 也不会挂载，
  // 此时调用 resetForm 会一直挂起等待，必须跳过
  if (formApi?.isMounted) {
    await formApi.resetForm();
    // resetForm 不会同步「最近一次提交值」，
    // 需要手动更新，否则查询仍会带上上一次的搜索条件
    formApi.setLatestSubmissionValues(await formApi.getValues());
  }

  await gridApi.query();
}
