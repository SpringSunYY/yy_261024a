/**
 * 打印模板渲染（纯函数）
 *
 * 按设计文档 §5 的占位符协议渲染模板 HTML：
 * - mention：`<span data-w-e-type="mention" data-info="{"id":"order.no"}">`
 * - table  ：`<div data-w-e-type="table" data-info="{"region":"outList"}">`
 * - image  ：`<div data-w-e-type="image" data-info="{"src":"/static/logo.png"}">`
 *
 * 表格的列不写死在配置里：
 * - 默认从返回数据的第一行（对象递归拍平，数组子节点跳过）自动推断；
 * - 需要时可在占位符 data-info.columns 里覆盖列名、顺序、格式化器、隐藏列；
 * - 单元格是数组时，原始值数组用「，」拼接，对象数组渲染成嵌套表格。
 *
 * 供预览（编辑器）与打印弹窗（print-dialog.vue）共用：
 * - 打印：传入接口返回的数据 data；
 * - 预览：不传 data，用字段配置里的 sampleValue（数组存整段 JSON）。
 */
import type { PrintRenderField } from './typing';

import { $t } from '#/locales';

import {
  buildValueMap,
  emptyPlaceholder,
  formatPrintValue,
  getByPath,
  isContextFormatter,
} from './formatter';

/** 表格列 */
interface TableColumn {
  align?: string;
  dictType?: string;
  field: string;
  formatter?: string;
  hidden?: boolean;
  title?: string;
}

/** 解析占位符的 data-info（URI 编码的 JSON） */
function parseInfo(dataInfo: string): Record<string, any> | null {
  try {
    return JSON.parse(decodeURIComponent(dataInfo));
  } catch {
    return null;
  }
}

/** 表格列的水平对齐 */
function tableAlign(column: TableColumn): string {
  return column?.align === 'center'
    ? 'center'
    : column?.align === 'right'
      ? 'right'
      : 'left';
}

/** 把数值型单元格转成数字（去掉千分位等非数字字符） */
function toNumber(value: unknown): number {
  const num = Number(String(value ?? '').replaceAll(/[^\d.-]/g, ''));
  return Number.isNaN(num) ? 0 : num;
}

/**
 * 拍平一行的字段路径（用于自动推断列）
 * 对象递归展开；数组是嵌套区域，不作为普通列。
 */
function flattenKeys(
  value: Record<string, any>,
  prefix = '',
  result: string[] = [],
): string[] {
  for (const [key, child] of Object.entries(value ?? {})) {
    const path = prefix ? `${prefix}.${key}` : key;
    if (Array.isArray(child)) continue;
    if (child !== null && typeof child === 'object') {
      flattenKeys(child, path, result);
    } else {
      result.push(path);
    }
  }
  return result;
}

/** 从行数据推断列（多行取并集，保持首次出现顺序） */
function inferColumns(rows: Record<string, any>[]): TableColumn[] {
  const fields: string[] = [];
  const seen = new Set<string>();
  // 只看前 50 行，避免大数组做无意义的全量扫描
  for (const row of rows.slice(0, 50)) {
    for (const field of flattenKeys(row)) {
      if (!seen.has(field)) {
        seen.add(field);
        fields.push(field);
      }
    }
  }
  return fields.map((field) => ({ field, title: field }));
}

/** 列的显示名：优先表头覆盖配置，其次字段配置里的 name，最后是路径末段 */
function columnTitle(
  column: TableColumn,
  region: string,
  fields: PrintRenderField[],
): string {
  if (column.title) return column.title;
  const field = fields.find((item) => item.id === `${region}.${column.field}`);
  if (field?.name) return field.name;
  return column.field.split('.').pop() ?? column.field;
}

/** 取单元格原始值（点路径；行不是对象时当作单值） */
function cellRawValue(row: any, field: string): any {
  if (row === null || row === undefined) return undefined;
  if (typeof row !== 'object') return field ? undefined : row;
  return getByPath(row, field);
}

/** 单元格取值：数组 / 嵌套对象交给格式化或嵌套表格 */
function cellValue(row: any, column: TableColumn): any {
  return cellRawValue(row, column.field);
}

/** 单元格 HTML：数组对象渲染嵌套表格，其余走格式化器 */
function renderCell(row: any, column: TableColumn): string {
  const value = cellValue(row, column);
  if (
    Array.isArray(value) &&
    value.length > 0 &&
    typeof value[0] === 'object' &&
    value[0] !== null
  ) {
    return renderRowsTable(value as Record<string, any>[]);
  }
  return formatPrintValue(value, column.formatter, column.dictType);
}

/** 渲染一组行（嵌套表格复用）：自动推断列 + 表头 + 数据行 */
function renderRowsTable(rows: Record<string, any>[]): string {
  const columns = inferColumns(rows);
  if (columns.length === 0) return '';
  const cellStyle = (column: TableColumn) =>
    `border:1px solid #333;padding:4px 6px;text-align:${tableAlign(column)}`;
  const head = columns
    .map(
      (column) =>
        `<th style="${cellStyle(column)};background:#f5f5f5;font-weight:600">${columnTitle(column, '', [])}</th>`,
    )
    .join('');
  const body = rows
    .map(
      (row) =>
        `<tr>${columns
          .map(
            (column) =>
              `<td style="${cellStyle(column)}">${renderCell(row, column)}</td>`,
          )
          .join('')}</tr>`,
    )
    .join('');
  return `<table style="width:100%;border-collapse:collapse;margin:4px 0;"><thead>${head}</thead><tbody>${body}</tbody></table>`;
}

/** 取区域的行数据：打印取真实数据，预览取示例值（数组 JSON） */
function regionRows(
  region: string,
  fields: PrintRenderField[],
  data?: Record<string, any>,
): Record<string, any>[] {
  const regionField = fields.find((field) => field.id === region);
  // 打印：接口返回
  if (data) {
    const value = getByPath(data, region);
    if (Array.isArray(value)) {
      return value.map((row) =>
        row === null || row === undefined || typeof row !== 'object'
          ? { value: row }
          : row,
      );
    }
    return [];
  }
  // 预览：区域字段的示例值（整段数组 JSON）
  if (regionField?.sampleValue) {
    try {
      const parsed = JSON.parse(regionField.sampleValue);
      const list = Array.isArray(parsed) ? parsed : [parsed];
      return list.map((row) =>
        row === null || row === undefined || typeof row !== 'object'
          ? { value: row }
          : row,
      );
    } catch {
      return [];
    }
  }
  return [];
}

/** 渲染表格区域占位符：表头 + 数据行 + 可选合计行 */
export function renderTable(
  dataInfo: string,
  fields: PrintRenderField[] = [],
  data?: Record<string, any>,
): string {
  const info = parseInfo(dataInfo);
  if (!info) return '';
  const region: string = info.region ?? '';
  if (!region) return '';

  const rows = regionRows(region, fields, data);
  // 列：占位符覆盖配置优先，否则从数据推断
  const overrideColumns: TableColumn[] = Array.isArray(info.columns)
    ? info.columns
    : [];
  const columns: TableColumn[] =
    overrideColumns.length > 0
      ? overrideColumns.filter((column) => !column.hidden)
      : inferColumns(rows);
  if (columns.length === 0) return '';

  const cellStyle = (column: TableColumn) =>
    `border:1px solid #333;padding:4px 6px;text-align:${tableAlign(column)}`;
  const head = columns
    .map(
      (column) =>
        `<th style="${cellStyle(column)};background:#f5f5f5;font-weight:600">${columnTitle(column, region, fields)}</th>`,
    )
    .join('');
  const body =
    rows.length > 0
      ? rows
          .map(
            (row) =>
              `<tr>${columns
                .map(
                  (column) =>
                    `<td style="${cellStyle(column)}">${renderCell(row, column)}</td>`,
                )
                .join('')}</tr>`,
          )
          .join('')
      : `<tr><td colspan="${columns.length}" style="border:1px solid #333;padding:4px 6px;text-align:center;">${$t('infra.printTemplate.message.noSampleValue')}</td></tr>`;

  let foot = '';
  if (info.showSummary && rows.length > 0) {
    const summaryFields: string[] =
      Array.isArray(info.summaryColumns) && info.summaryColumns.length > 0
        ? info.summaryColumns
        : columns
            .filter(
              (column) =>
                column.formatter === 'number' ||
                column.formatter === 'money',
            )
            .map((column) => column.field);
    const totals: Record<string, number> = {};
    for (const field of summaryFields) {
      totals[field] = rows.reduce(
        (sum, row) => sum + toNumber(cellRawValue(row, field)),
        0,
      );
    }
    foot = `<tfoot><tr>${columns
      .map((column, index) => {
        const value = summaryFields.includes(column.field)
          ? formatPrintValue(
              totals[column.field],
              column.formatter,
              column.dictType,
            )
          : '';
        const label = index === 0 ? $t('ui.printTemplateRender.summary') : value;
        return `<td style="${cellStyle(column)};font-weight:600">${label}</td>`;
      })
      .join('')}</tr></tfoot>`;
  }

  return `<table style="width:100%;border-collapse:collapse;margin:8px 0;"><thead>${head}</thead><tbody>${body}</tbody>${foot}</table>`;
}

/** 渲染图片占位符 */
export function renderImage(dataInfo: string): string {
  const info = parseInfo(dataInfo);
  if (!info?.src) return '';
  const width = info.width ? `width:${info.width}px;` : '';
  const height = info.height ? `height:${info.height}px;` : '';
  const fit = info.fit ? `object-fit:${info.fit};` : '';
  return `<img src="${info.src}" style="${width}${height}${fit}" />`;
}

/** 保留 mention 元素自身的 style / class（编辑器里对字段加粗、改字体时会合并到该 span 上） */
function preserveSpanAttrs(match: string, html: string): string {
  const openTag = match.slice(0, match.indexOf('>') + 1);
  const style = /style="([^"]*)"/.exec(openTag)?.[1];
  const className = /class="([^"]*)"/.exec(openTag)?.[1];
  if (!style && !className) return html;
  const attrs = [
    className ? `class="${className}"` : '',
    style ? `style="${style}"` : '',
  ]
    .filter(Boolean)
    .join(' ');
  return `<span ${attrs}>${html}</span>`;
}

/** 渲染模板 HTML：依次替换 mention / table / image 占位符 */
export function renderPrintHtml(
  content: string,
  fields: PrintRenderField[] = [],
  data?: Record<string, any>,
  emptyText = '',
): string {
  if (!content) return '';
  const valueMap = buildValueMap(fields, data);
  return content
    .replaceAll(
      /<span[^>]*data-w-e-type="mention"[^>]*data-info="([^"]*)"[^>]*>[\s\S]*?<\/span>/g,
      (match: string, dataInfo: string) => {
        const info = parseInfo(dataInfo);
        if (!info) return match;
        const field = valueMap.get(info.id);
        const formatter = info.formatter ?? field?.formatter;
        // 上下文格式化器（当前用户/当前时间）不依赖字段值
        if (isContextFormatter(formatter)) {
          return preserveSpanAttrs(
            match,
            formatPrintValue(undefined, formatter),
          );
        }
        if (!field) {
          return preserveSpanAttrs(match, emptyPlaceholder(info.id, emptyText));
        }
        const value = formatPrintValue(
          field.value,
          formatter,
          info.dictType ?? field.dictType,
        );
        return preserveSpanAttrs(
          match,
          value === '' ? emptyPlaceholder(info.id, emptyText) : value,
        );
      },
    )
    .replaceAll(
      /<div[^>]*data-w-e-type="table"[^>]*data-info="([^"]*)"[^>]*>[\s\S]*?<\/div>/g,
      (_match: string, dataInfo: string) => renderTable(dataInfo, fields, data),
    )
    .replaceAll(
      /<div[^>]*data-w-e-type="image"[^>]*data-info="([^"]*)"[^>]*>[\s\S]*?<\/div>/g,
      (_match: string, dataInfo: string) => renderImage(dataInfo),
    );
}
