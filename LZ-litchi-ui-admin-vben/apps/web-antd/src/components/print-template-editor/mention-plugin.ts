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
      // data-info 携带字段类型 / 格式化器 / 字典类型，渲染时无需再依赖字段配置
      const info = encodeURIComponent(
        JSON.stringify({
          id: value,
          type: item?.type,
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
