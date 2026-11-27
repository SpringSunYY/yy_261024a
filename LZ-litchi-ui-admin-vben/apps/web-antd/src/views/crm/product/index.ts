import { defineAsyncComponent } from 'vue';

export const ProductDetailsList = defineAsyncComponent(
  () => import('./modules/detail-list.vue'),
);

export const ProductEditTable = defineAsyncComponent(
  () => import('./modules/product-table.vue'),
);
