package com.lz.module.erp.controller.admin.finance;

import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableExcelVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableRespVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableSaveReqVO;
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

import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.module.erp.service.finance.ErpFinanceReceivableService;

/**
 * 应收单 Controller
 *
 * @author 荔枝软件
 */
@Tag(name = "管理后台 - 应收单")
@RestController
@RequestMapping("/erp/finance-receivable")
@Validated
public class ErpFinanceReceivableController {

    @Resource
    private ErpFinanceReceivableService financeReceivableService;

    /**
     * 创建应收单
     */
    @PostMapping("/create")
    @Operation(summary = "创建应收单")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:create')")
    public CommonResult<Long> createFinanceReceivable(@Valid @RequestBody ErpFinanceReceivableSaveReqVO createReqVO) {
        return success(financeReceivableService.createFinanceReceivable(createReqVO));
    }

    /**
     * 更新应收单
     */
    @PutMapping("/update")
    @Operation(summary = "更新应收单")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:update')")
    public CommonResult<Boolean> updateFinanceReceivable(@Valid @RequestBody ErpFinanceReceivableSaveReqVO updateReqVO) {
        financeReceivableService.updateFinanceReceivable(updateReqVO);
        return success(true);
    }

    /**
     * 删除应收单
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除应收单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:delete')")
    public CommonResult<Boolean> deleteFinanceReceivable(@RequestParam("id") Long id) {
        financeReceivableService.deleteFinanceReceivable(id);
        return success(true);
    }

    /**
     * 批量删除应收单
     */
    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除应收单")
                @PreAuthorize("@ss.hasPermission('erp:finance-receivable:delete')")
    public CommonResult<Boolean> deleteFinanceReceivableList(@RequestParam("ids") List<Long> ids) {
        financeReceivableService.deleteFinanceReceivableListByIds(ids);
        return success(true);
    }

    /**
     * 获取应收单详情
     */
    @GetMapping("/get")
    @Operation(summary = "获得应收单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:query')")
    public CommonResult<ErpFinanceReceivableRespVO> getFinanceReceivable(@RequestParam("id") Long id) {
        ErpFinanceReceivableDO financeReceivable = financeReceivableService.getFinanceReceivable(id);
        return success(BeanUtils.toBean(financeReceivable, ErpFinanceReceivableRespVO.class));
    }

    /**
     * 获取应收单分页
     */
    @GetMapping("/page")
    @Operation(summary = "获得应收单分页")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:query')")
    public CommonResult<PageResult<ErpFinanceReceivableRespVO>> getFinanceReceivablePage(@Valid ErpFinanceReceivablePageReqVO pageReqVO) {
        PageResult<ErpFinanceReceivableDO> pageResult = financeReceivableService.getFinanceReceivablePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpFinanceReceivableRespVO.class));
    }

    /**
     * 导出应收单 Excel
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出应收单 Excel")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFinanceReceivableExcel(@Valid ErpFinanceReceivablePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpFinanceReceivableDO> list = financeReceivableService.getFinanceReceivablePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "应收单.xls", "数据", ErpFinanceReceivableExcelVO.class,
                        BeanUtils.toBean(list, ErpFinanceReceivableExcelVO.class));
    }


}
