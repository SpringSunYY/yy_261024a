package com.lz.module.erp.controller.admin.sale;

import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsExcelVO;
import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsPageReqVO;
import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsRespVO;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.pojo.CommonResult;
import com.lz.framework.common.util.object.BeanUtils;
import static com.lz.framework.common.pojo.CommonResult.success;

import com.lz.framework.excel.core.util.ExcelUtils;

import com.lz.framework.apilog.core.annotation.ApiAccessLog;
import static com.lz.framework.apilog.core.enums.OperateTypeEnum.*;

import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.module.erp.service.sale.ErpSaleOrderItemsService;

/**
 * 发货通知单 Controller
 *
 * @author 荔枝软件
 */
@Tag(name = "管理后台 - 发货通知单")
@RestController
@RequestMapping("/erp/sale-order-items")
@Validated
public class ErpSaleOrderItemsController {

    @Resource
    private ErpSaleOrderItemsService saleOrderItemsService;


    /**
     * 获取发货通知单详情
     */
    @GetMapping("/get")
    @Operation(summary = "获得发货通知单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:sale-order-items:query')")
    public CommonResult<ErpSaleOrderItemsRespVO> getSaleOrderItems(@RequestParam("id") Long id) {
        ErpSaleOrderItemsDO saleOrderItems = saleOrderItemsService.getSaleOrderItems(id);
        return success(BeanUtils.toBean(saleOrderItems, ErpSaleOrderItemsRespVO.class));
    }

    /**
     * 获取发货通知单分页
     */
    @GetMapping("/page")
    @Operation(summary = "获得发货通知单分页")
    @PreAuthorize("@ss.hasPermission('erp:sale-order-items:query')")
    public CommonResult<PageResult<ErpSaleOrderItemsRespVO>> getSaleOrderItemsPage(@Valid ErpSaleOrderItemsPageReqVO pageReqVO) {
        pageReqVO.setStatus(CommonAuditStatusEnum.APPROVE.getStatus());//设置为审核通过
        PageResult<ErpSaleOrderItemsDO> pageResult = saleOrderItemsService.getSaleOrderItemsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpSaleOrderItemsRespVO.class));
    }

    /**
     * 导出发货通知单 Excel
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出发货通知单 Excel")
    @PreAuthorize("@ss.hasPermission('erp:sale-order-items:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSaleOrderItemsExcel(@Valid ErpSaleOrderItemsPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        pageReqVO.setStatus(CommonAuditStatusEnum.APPROVE.getStatus());//设置为审核通过
        List<ErpSaleOrderItemsDO> list = saleOrderItemsService.getSaleOrderItemsPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "发货通知单.xls", "数据", ErpSaleOrderItemsExcelVO.class,
                        BeanUtils.toBean(list, ErpSaleOrderItemsExcelVO.class));
    }

}
