package com.lz.module.erp.controller.admin.finance;

import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableExcelVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableRespVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableSaveReqVO;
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

import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.module.erp.service.finance.ErpFinancePayableService;

/**
 * 应付单 Controller
 *
 * @author 荔枝软件
 */
@Tag(name = "管理后台 - 应付单")
@RestController
@RequestMapping("/erp/finance-payable")
@Validated
public class ErpFinancePayableController {

    @Resource
    private ErpFinancePayableService financePayableService;

    /**
     * 创建应付单
     */
    @PostMapping("/create")
    @Operation(summary = "创建应付单")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:create')")
    public CommonResult<Long> createFinancePayable(@Valid @RequestBody ErpFinancePayableSaveReqVO createReqVO) {
        return success(financePayableService.createFinancePayable(createReqVO));
    }

    /**
     * 更新应付单
     */
    @PutMapping("/update")
    @Operation(summary = "更新应付单")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:update')")
    public CommonResult<Boolean> updateFinancePayable(@Valid @RequestBody ErpFinancePayableSaveReqVO updateReqVO) {
        financePayableService.updateFinancePayable(updateReqVO);
        return success(true);
    }

    /**
     * 删除应付单
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除应付单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:delete')")
    public CommonResult<Boolean> deleteFinancePayable(@RequestParam("id") Long id) {
        financePayableService.deleteFinancePayable(id);
        return success(true);
    }

    /**
     * 批量删除应付单
     */
    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除应付单")
                @PreAuthorize("@ss.hasPermission('erp:finance-payable:delete')")
    public CommonResult<Boolean> deleteFinancePayableList(@RequestParam("ids") List<Long> ids) {
        financePayableService.deleteFinancePayableListByIds(ids);
        return success(true);
    }

    /**
     * 获取应付单详情
     */
    @GetMapping("/get")
    @Operation(summary = "获得应付单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:query')")
    public CommonResult<ErpFinancePayableRespVO> getFinancePayable(@RequestParam("id") Long id) {
        ErpFinancePayableDO financePayable = financePayableService.getFinancePayable(id);
        return success(BeanUtils.toBean(financePayable, ErpFinancePayableRespVO.class));
    }

    /**
     * 获取应付单分页
     */
    @GetMapping("/page")
    @Operation(summary = "获得应付单分页")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:query')")
    public CommonResult<PageResult<ErpFinancePayableRespVO>> getFinancePayablePage(@Valid ErpFinancePayablePageReqVO pageReqVO) {
        PageResult<ErpFinancePayableDO> pageResult = financePayableService.getFinancePayablePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpFinancePayableRespVO.class));
    }

    /**
     * 导出应付单 Excel
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出应付单 Excel")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFinancePayableExcel(@Valid ErpFinancePayablePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpFinancePayableDO> list = financePayableService.getFinancePayablePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "应付单.xls", "数据", ErpFinancePayableExcelVO.class,
                        BeanUtils.toBean(list, ErpFinancePayableExcelVO.class));
    }


}
