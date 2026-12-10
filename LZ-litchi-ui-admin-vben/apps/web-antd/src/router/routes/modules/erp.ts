import type { RouteRecordRaw } from 'vue-router';

const routes: RouteRecordRaw[] = [
  {
    path: '/erp',
    name: 'ErpCenter',
    meta: {
      title: 'ERP 管理',
      hideInMenu: true,
    },
    children: [
      {
        path: 'sale/order/detail-info/:id',
        name: 'ErpSaleOrderDetailInfo',
        meta: {
          title: '销售订单详情',
          activeMenu: '/erp/sale/order',
          keepAlive: true,
          hideInMenu: true,
        },
        component: () =>
          import('#/views/erp/sale/order/modules/detail-info.vue'),
      },
      {
        path: 'purchase/order/detail-info/:id',
        name: 'ErpPurchaseOrderDetailInfo',
        meta: {
          title: '采购订单详情',
          activeMenu: '/erp/purchase/order',
          keepAlive: true,
          hideInMenu: true,
        },
        component: () =>
          import('#/views/erp/purchase/order/modules/detail-info.vue'),
      },
    ],
  },
];

export default routes;
