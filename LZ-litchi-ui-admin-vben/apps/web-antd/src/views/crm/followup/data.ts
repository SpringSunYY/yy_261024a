import type { Ref } from 'vue';

import type { VbenFormSchema } from '#/adapter/form';
import type { DescriptionItemSchema } from '#/components/description';

import { formatDateTime } from '@vben/utils';

import { getBusinessPageByCustomer } from '#/api/crm/business';
import { getContactPageByCustomer } from '#/api/crm/contact';
import { BizTypeEnum } from '#/api/crm/permission';
import { $t } from '#/locales';
import {
  CommonWhether,
  DICT_TYPE,
  getDictOptions,
  MODULE_TYPE_ENUM,
} from '#/utils';

/** 详情页的系统字段 */
export function useFollowUpDetailSchema(): DescriptionItemSchema[] {
  return [
    {
      field: 'ownerUserName',
      label: $t('crm.followup.field.ownerUserName'),
    },
    {
      field: 'contactLastContent',
      label: $t('crm.followup.field.contactLastContent'),
    },
    {
      field: 'contactLastTime',
      label: $t('crm.followup.field.contactLastTime'),
      content: (data) => formatDateTime(data?.contactLastTime) as string,
    },
    {
      field: 'creatorName',
      label: $t('crm.followup.field.creator'),
    },
    {
      field: 'createTime',
      label: $t('crm.followup.field.createTime'),
      content: (data) => formatDateTime(data?.createTime) as string,
    },
    {
      field: 'updateTime',
      label: $t('crm.followup.field.updateTime'),
      content: (data) => formatDateTime(data?.updateTime) as string,
    },
  ];
}

/** 跟进记录表单 schema */
export function useFormSchema(
  bizId: Ref<number | undefined>,
  bizType: Ref<number | undefined>,
): VbenFormSchema[] {
  const isClue = bizType.value === BizTypeEnum.CRM_CLUE;

  return [
    {
      component: 'Input',
      fieldName: 'bizId',
      dependencies: {
        triggerFields: [''],
        show: () => false,
      },
    },
    {
      component: 'Input',
      fieldName: 'bizType',
      dependencies: {
        triggerFields: [''],
        show: () => false,
      },
    },
    {
      fieldName: 'type',
      label: $t('crm.followup.field.type'),
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(DICT_TYPE.CRM_FOLLOW_UP_TYPE, 'number'),
      },
      rules: 'required',
    },
    /** 联系成功 */
    {
      fieldName: 'isSuccess',
      label: $t('crm.followUpRecord.field.isSuccess'),
      rules: 'required',
      component: 'I18nRadioGroup',
      componentProps: {
        options: getDictOptions(DICT_TYPE.COMMON_WHETHER, 'number'),
        buttonStyle: 'solid',
        optionType: 'button',
      },
      defaultValue: CommonWhether.WHETHER_1,
    },
    /**
     * 联系时间
     *
     * <p>本次实际联系客户的时间，不分业务类型，必选。
     * <p>用于统计「连续 N 次联系不上」的次数：
     * 「放入公海」使用总的连续失败次数，而「下一个用户」只统计当前负责人成为负责人之后的失败次数。
     */
    {
      fieldName: 'contactTime',
      label: $t('crm.followUpRecord.field.contactTime'),
      component: 'DatePicker',
      componentProps: {
        showTime: true,
        format: 'YYYY-MM-DD HH:mm:ss',
        valueFormat: 'x',
      },
      rules: 'required',
    },
    {
      fieldName: 'nextTime',
      label: $t('crm.followup.field.nextTime'),
      component: 'DatePicker',
      componentProps: {
        showTime: true,
        format: 'YYYY-MM-DD HH:mm:ss',
        valueFormat: 'x',
      },
      rules: 'required',
    },
    {
      fieldName: 'content',
      label: $t('crm.followup.field.content'),
      component: 'Textarea',
      rules: 'required',
    },
    {
      fieldName: 'picUrls',
      label: $t('crm.followup.field.picUrls'),
      component: 'ImageUpload',
      componentProps: {
        moduleType: MODULE_TYPE_ENUM.CRM,
      },
    },
    {
      fieldName: 'fileUrls',
      label: $t('crm.followup.field.fileUrls'),
      component: 'FileUpload',
    },
    // 线索还没有联系人和商机，转为客户后才有
    ...(isClue
      ? []
      : [
          {
            fieldName: 'contactIds',
            label: $t('crm.followup.field.contactIds'),
            component: 'ApiSelect',
            componentProps: {
              api: async () => {
                const res = await getContactPageByCustomer({
                  pageNo: 1,
                  pageSize: 100,
                  customerId: bizId.value as number,
                });
                return res.list;
              },
              mode: 'multiple',
              fieldNames: { label: 'name', value: 'id' },
            },
          },
          {
            fieldName: 'businessIds',
            label: $t('crm.followup.field.businessIds'),
            component: 'ApiSelect',
            componentProps: {
              api: async () => {
                const res = await getBusinessPageByCustomer({
                  pageNo: 1,
                  pageSize: 100,
                  customerId: bizId.value as number,
                });
                return res.list;
              },
              mode: 'multiple',
              fieldNames: { label: 'name', value: 'id' },
            },
          },
        ]),
  ];
}
