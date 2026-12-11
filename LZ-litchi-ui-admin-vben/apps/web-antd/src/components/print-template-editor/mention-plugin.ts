import type { Editor } from 'tinymce';

import type { MentionItem } from './typing';

/**
 * 注册 @ 自动补全：选中字段后插入 mention 占位元素
 * 占位协议：<span data-w-e-type="mention" data-info="{id}">@名称</span>
 */
export function setupMentionPlugin(
  editor: Editor,
  getMentionList: () => MentionItem[],
) {
  editor.ui.registry.addAutocompleter('printMention', {
    trigger: '@',
    minChars: 0,
    columns: 1,
    fetch: (
      pattern: string,
      _maxResults: number,
      _fetchOptions: Record<string, any>,
    ) => {
      const list = getMentionList();
      const keyword = (pattern || '').toLowerCase().trim();
      const data = list
        .filter((i) => i.name.toLowerCase().includes(keyword))
        .map((i) => ({
          value: i.id,
          text: i.name,
        }));
      return Promise.resolve(data);
    },
    onAction: (
      autoCompleteApi: any,
      rng: Range,
      value: string,
      _meta: Record<string, any>,
    ) => {
      const item = getMentionList().find((i) => i.id === value);
      const name = item ? item.name : value;
      if (item?.isRegion) {
        // 数组区域：插入明细表格占位，列和行由渲染时按返回数据自动推断
        // 占位块带可见文字且不可编辑，避免 TinyMCE 把后续内容吞进空的 div 里
        const info = encodeURIComponent(
          JSON.stringify({ region: value, repeatHeader: true }),
        );
        editor.selection.setRng(rng);
        editor.insertContent(
          `<div data-w-e-type="table" data-info="${info}" contenteditable="false" data-mce-contenteditable="false" style="border:1px dashed #bbb;border-radius:4px;padding:6px 10px;margin:6px 0;color:#888;">【明细表格：${name}】</div>`,
        );
        autoCompleteApi.hide();
        return;
      }
      // data-info 携带格式化器与字典类型，渲染时无需再依赖字段配置
      const info = encodeURIComponent(
        JSON.stringify({
          id: value,
          formatter: item?.formatter,
          dictType: item?.dictType,
        }),
      );
      editor.selection.setRng(rng);
      editor.insertContent(
        `<span data-w-e-type="mention" data-info="${info}">@${name}</span>`,
      );
      autoCompleteApi.hide();
    },
  });
}
