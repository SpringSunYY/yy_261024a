import { defineAsyncComponent } from 'vue';

export const OwnerRecordDetailsList = defineAsyncComponent(
  () => import('./modules/detail-list.vue'),
);
