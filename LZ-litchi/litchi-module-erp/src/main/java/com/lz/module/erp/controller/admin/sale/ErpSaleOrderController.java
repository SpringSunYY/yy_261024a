package com.lz.module.erp.controller.admin.sale;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.apilog.core.annotation.ApiAccessLog;
import com.lz.framework.common.biz.crm.contract.CrmContractCommonApi;
import com.lz.framework.common.biz.crm.contract.dto.CrmContractCommonVO;
import com.lz.framework.common.biz.crm.contract.dto.CrmContractSaveCommonVO;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.biz.crm.customer.dto.CrmCustomerCommonVO;
import com.lz.framework.common.pojo.CommonResult;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.collection.MapUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.excel.core.util.ExcelUtils;
import com.lz.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderDetailInfoRespVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderPageReqVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderItemExcelVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderRespVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.module.erp.service.product.ErpProductService;
import com.lz.module.erp.service.sale.ErpSaleOrderItemsService;
import com.lz.module.erp.service.sale.ErpSaleOrderService;
import com.lz.module.erp.service.stock.ErpStockService;
import com.lz.module.system.api.user.AdminUserApi;
import com.lz.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.lz.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static com.lz.framework.common.pojo.CommonResult.success;
import static com.lz.framework.common.util.collection.CollectionUtils.convertMultiMap;
import static com.lz.framework.common.util.collection.CollectionUtils.convertSet;
import static com.lz.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - ERP 销售订单")
@RestController
@RequestMapping("/erp/sale-order")
@Validated
public class ErpSaleOrderController {

    @Resource
    private ErpSaleOrderService saleOrderService;
    @Resource
    private ErpSaleOrderItemsService saleOrderItemsService;
    @Resource
    private ErpStockService stockService;
    @Resource
    private ErpProductService productService;
    @Resource
    private CrmCustomerCommonApi crmCustomerApi;
    /**
     * CRM 合同 API：合同与销售订单一体化
     */
    @Resource
    private CrmContractCommonApi crmContractApi;

    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建销售订单")
    @PreAuthorize("@ss.hasPermission('erp:sale-order:create')")
    public CommonResult<Long> createSaleOrder(@Valid @RequestBody ErpSaleOrderSaveReqVO createReqVO) {
        return success(saleOrderService.createSaleOrder(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新销售订单")
    @PreAuthorize("@ss.hasPermission('erp:sale-order:update')")
    public CommonResult<Boolean> updateSaleOrder(@Valid @RequestBody ErpSaleOrderSaveReqVO updateReqVO) {
        saleOrderService.updateSaleOrder(updateReqVO);
        return success(true);
    }

    @PostMapping("/create-with-contract")
    @Operation(summary = "创建销售订单（同时创建 CRM 合同）",
            description = "合同与销售订单为一体化数据，创建销售订单的同时创建对应的 CRM 合同")
    @PreAuthorize("@ss.hasPermission('erp:sale-order:create')")
    public CommonResult<Long> createSaleOrderWithContract(@Valid @RequestBody CrmContractSaveCommonVO createReqVO) {
        return success(crmContractApi.createContract(createReqVO, getLoginUserId()));
    }

    @PutMapping("/update-with-contract")
    @Operation(summary = "更新销售订单（同时更新 CRM 合同）",
            description = "合同与销售订单为一体化数据，更新销售订单的同时更新对应的 CRM 合同")
    @PreAuthorize("@ss.hasPermission('erp:sale-order:update')")
    public CommonResult<Boolean> updateSaleOrderWithContract(@Valid @RequestBody CrmContractSaveCommonVO updateReqVO) {
        crmContractApi.updateContract(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除销售订单")
    @Parameter(name = "ids", description = "编号数组", required = true)
    @PreAuthorize("@ss.hasPermission('erp:sale-order:delete')")
    public CommonResult<Boolean> deleteSaleOrder(@RequestParam("ids") List<Long> ids) {
        saleOrderService.deleteSaleOrder(ids);
        return success(true);
    }

    @GetMapping("/detail-info")
    @Operation(summary = "获得销售订单详情聚合信息",
            description = "包含销售订单、订单项、关联的出库单/退货单（及其应收单）、订单本身关联的应收单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:sale-order:query')")
    public CommonResult<ErpSaleOrderDetailInfoRespVO> getSaleOrderDetailInfo(@RequestParam("id") Long id) {
        return success(saleOrderService.getSaleOrderDetailInfo(id));
    }

    @GetMapping("/get")
    @Operation(summary = "获得销售订单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:sale-order:query')")
    public CommonResult<ErpSaleOrderRespVO> getSaleOrder(@RequestParam("id") Long id) {
        ErpSaleOrderDO saleOrder = saleOrderService.getSaleOrder(id);
        if (saleOrder == null) {
            return success(null);
        }
        List<ErpSaleOrderItemsDO> saleOrderItemList = saleOrderItemsService.getSaleOrderItemsListByOrderId(id);
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(
                convertSet(saleOrderItemList, ErpSaleOrderItemsDO::getProductId));
        // 合同信息（合同与销售订单一体化）
        CrmContractCommonVO contract = crmContractApi.getContract(saleOrder.getCrmContractId());
        // 客户信息
        Map<Long, CrmCustomerCommonVO> customerMap = crmCustomerApi.getCustomerMap(
                Collections.singleton(saleOrder.getCustomerId()));
        return success(BeanUtils.toBean(saleOrder, ErpSaleOrderRespVO.class, saleOrderVO -> {
            fillContractInfo(saleOrderVO, contract);
            MapUtils.findAndThen(customerMap, saleOrder.getCustomerId(), customer -> saleOrderVO.setCustomerName(customer.getName()));
            saleOrderVO.setItems(BeanUtils.toBean(saleOrderItemList, ErpSaleOrderRespVO.Item.class, item -> {
                BigDecimal stockCount = stockService.getStockCount(item.getProductId(), null);
                item.setStockCount(stockCount != null ? stockCount : BigDecimal.ZERO);
                MapUtils.findAndThen(productMap, item.getProductId(), product -> item.setProductName(product.getName())
                        .setProductBarCode(product.getBarCode()).setProductUnitName(product.getUnitName()));
            }));
        }));
    }

    /**
     * 填充销售订单的合同信息
     *
     * <p>合同与销售订单一体化，销售订单的审批状态即为合同的审批状态。
     *
     * @param saleOrderVO 销售订单
     * @param contract    合同
     */
    private void fillContractInfo(ErpSaleOrderRespVO saleOrderVO, CrmContractCommonVO contract) {
        if (contract == null) {
            return;
        }
        saleOrderVO.setCrmContractNo(contract.getNo());
        saleOrderVO.setCrmContractName(contract.getName());
        saleOrderVO.setCrmContractProcessInstanceId(contract.getProcessInstanceId());
    }

    @GetMapping("/page")
    @Operation(summary = "获得销售订单分页")
    @PreAuthorize("@ss.hasPermission('erp:sale-order:query')")
    public CommonResult<PageResult<ErpSaleOrderRespVO>> getSaleOrderPage(@Valid ErpSaleOrderPageReqVO pageReqVO) {
        PageResult<ErpSaleOrderDO> pageResult = saleOrderService.getSaleOrderPage(pageReqVO);
        return success(buildSaleOrderVOPageResult(pageResult));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出销售订单 Excel")
    @PreAuthorize("@ss.hasPermission('erp:sale-order:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSaleOrderExcel(@Valid ErpSaleOrderPageReqVO pageReqVO,
                                     HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpSaleOrderRespVO> list = buildSaleOrderVOPageResult(saleOrderService.getSaleOrderPage(pageReqVO)).getList();
        // 导出 Excel
        ExcelUtils.write(response, "销售订单.xls", "数据", ErpSaleOrderRespVO.class, list);
    }

    @GetMapping("/export-items-excel")
    @Operation(summary = "导出销售订单明细 Excel")
    @PreAuthorize("@ss.hasPermission('erp:sale-order:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSaleOrderItemsExcel(@Valid ErpSaleOrderPageReqVO pageReqVO,
                                          HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpSaleOrderDO> orders = saleOrderService.getSaleOrderPage(pageReqVO).getList();
        List<ErpSaleOrderItemsDO> list = CollUtil.isEmpty(orders) ? Collections.emptyList()
                : saleOrderItemsService.getSaleOrderItemsListByOrderIds(
                        convertSet(orders, ErpSaleOrderDO::getId));
        // 明细已在 Service 层回填订单号、合同号、产品与单位信息，直接导出完整明细信息
        ExcelUtils.write(response, "销售订单明细.xls", "数据",
                ErpSaleOrderItemExcelVO.class,
                BeanUtils.toBean(list, ErpSaleOrderItemExcelVO.class));
    }

    private PageResult<ErpSaleOrderRespVO> buildSaleOrderVOPageResult(PageResult<ErpSaleOrderDO> pageResult) {
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }
        // 1.1 订单项
        List<ErpSaleOrderItemsDO> saleOrderItemList = saleOrderItemsService.getSaleOrderItemsListByOrderIds(
                convertSet(pageResult.getList(), ErpSaleOrderDO::getId));
        Map<Long, List<ErpSaleOrderItemsDO>> saleOrderItemMap = convertMultiMap(saleOrderItemList, ErpSaleOrderItemsDO::getOrderId);
        // 1.2 产品信息
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(
                convertSet(saleOrderItemList, ErpSaleOrderItemsDO::getProductId));
        // 1.3 客户信息
        Map<Long, CrmCustomerCommonVO> customerMap = crmCustomerApi.getCustomerMap(
                convertSet(pageResult.getList(), ErpSaleOrderDO::getCustomerId));
        // 1.4 管理员信息
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(pageResult.getList(), saleOrder -> Long.parseLong(saleOrder.getCreator())));
        // 1.5 合同信息（合同与销售订单一体化）
        Map<Long, CrmContractCommonVO> contractMap = crmContractApi.getContractMap(
                convertSet(pageResult.getList(), ErpSaleOrderDO::getCrmContractId));
        // 2. 开始拼接
        return BeanUtils.toBean(pageResult, ErpSaleOrderRespVO.class, saleOrder -> {
            saleOrder.setItems(BeanUtils.toBean(saleOrderItemMap.get(saleOrder.getId()), ErpSaleOrderRespVO.Item.class,
                    item -> MapUtils.findAndThen(productMap, item.getProductId(), product -> item.setProductName(product.getName())
                            .setProductBarCode(product.getBarCode()).setProductUnitName(product.getUnitName()))));
            saleOrder.setProductNames(CollUtil.join(saleOrder.getItems(), "，", ErpSaleOrderRespVO.Item::getProductName));
            MapUtils.findAndThen(customerMap, saleOrder.getCustomerId(), supplier -> saleOrder.setCustomerName(supplier.getName()));
            MapUtils.findAndThen(userMap, Long.parseLong(saleOrder.getCreator()), user -> saleOrder.setCreatorName(user.getNickname()));
            // 2.1 合同信息
            MapUtils.findAndThen(contractMap, saleOrder.getCrmContractId(), contract -> {
                saleOrder.setCrmContractNo(contract.getNo());
                saleOrder.setCrmContractName(contract.getName());
                saleOrder.setCrmContractProcessInstanceId(contract.getProcessInstanceId());
            });
        });
    }

}
