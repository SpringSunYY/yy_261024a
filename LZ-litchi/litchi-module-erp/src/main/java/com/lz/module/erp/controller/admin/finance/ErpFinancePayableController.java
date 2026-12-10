package com.lz.module.erp.controller.admin.finance;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.common.pojo.CommonResult;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableBindBizReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableExcelVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableListReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableDetailInfoRespVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableRespVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpSupplierDO;
import com.lz.module.erp.service.finance.ErpFinancePaymentService;
import com.lz.module.erp.service.finance.ErpFinancePayableService;
import com.lz.module.erp.service.purchase.ErpSupplierService;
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
import java.util.List;
import java.util.Map;

import static com.lz.framework.common.pojo.CommonResult.success;
import static com.lz.framework.common.util.collection.CollectionUtils.convertSet;
import static com.lz.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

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
    @Resource
    private ErpFinancePaymentService financePaymentService;
    @Resource
    private ErpSupplierService supplierService;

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
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:delete')")
    public CommonResult<Boolean> deleteFinancePayableList(@RequestParam("ids") List<Long> ids) {
        financePayableService.deleteFinancePayableListByIds(ids);
        return success(true);
    }

    /**
     * 获取应付单详情
     */
    @GetMapping("/detail-info")
    @Operation(summary = "获得应付单详情聚合信息",
            description = "包含应付单本身，以及其业务单据所属的采购订单信息（无论订单是否审批通过）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:query')")
    public CommonResult<ErpFinancePayableDetailInfoRespVO> getFinancePayableDetailInfo(@RequestParam("id") Long id) {
        return success(financePayableService.getFinancePayableDetailInfo(id));
    }

    @GetMapping("/get")
    @Operation(summary = "获得应付单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:query')")
    public CommonResult<ErpFinancePayableRespVO> getFinancePayable(@RequestParam("id") Long id) {
        ErpFinancePayableDO financePayable = financePayableService.getFinancePayable(id);
        if (financePayable == null) {
            return success(null);
        }
        // 填充供应商名称
        List<ErpFinancePayableRespVO> list = buildPayableVOList(List.of(financePayable));
        return success(list.isEmpty() ? null : list.get(0));
    }

    /**
     * 获取应付单分页
     */
    @GetMapping("/page")
    @Operation(summary = "获得应付单分页")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:query')")
    public CommonResult<PageResult<ErpFinancePayableRespVO>> getFinancePayablePage(@Valid ErpFinancePayablePageReqVO pageReqVO) {
        PageResult<ErpFinancePayableDO> pageResult = financePayableService.getFinancePayablePage(pageReqVO);
        return success(buildPayableVOPageResult(pageResult));
    }

    /**
     * 导出应付单 Excel
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出应付单 Excel")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:export')")
    public void exportFinancePayableExcel(@Valid ErpFinancePayablePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpFinancePayableRespVO> list = buildPayableVOPageResult(financePayableService.getFinancePayablePage(pageReqVO)).getList();
        // 导出 Excel
        com.lz.framework.excel.core.util.ExcelUtils.write(response, "应付单.xls", "数据", ErpFinancePayableExcelVO.class,
                        BeanUtils.toBean(list, ErpFinancePayableExcelVO.class));
    }

    // ==================== 审批 ====================

    /**
     * 提交应付单审批
     */
    @PostMapping("/submit-audit")
    @Operation(summary = "提交应付单审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:update-status')")
    public CommonResult<Boolean> submitFinancePayableAudit(@RequestParam("id") Long id) {
        financePayableService.submitFinancePayableAudit(id, getLoginUserId());
        return success(true);
    }

    /**
     * 反审批
     */
    @PutMapping("/cancel-audit")
    @Operation(summary = "取消应付单审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:update-status')")
    public CommonResult<Boolean> cancelFinancePayableAudit(@RequestParam("id") Long id) {
        financePayableService.cancelFinancePayableAudit(id);
        return success(true);
    }

    // ==================== 绑定 ====================

    /**
     * 绑定业务单据到应付单
     */
    @PutMapping("/bind-biz")
    @Operation(summary = "绑定业务单据到应付单")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:update')")
    public CommonResult<Boolean> bindBiz(@Valid @RequestBody ErpFinancePayableBindBizReqVO reqVO) {
        financePayableService.bindBiz(reqVO.getId(), reqVO.getBizType(), reqVO.getBizId(), reqVO.getSupplierId());
        return success(true);
    }

    /**
     * 解绑业务单据
     */
    @PutMapping("/unbind-biz")
    @Operation(summary = "解绑业务单据")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:update')")
    public CommonResult<Boolean> unbindBiz(@RequestParam("id") Long id) {
        financePayableService.unbindBiz(id);
        return success(true);
    }

    /**
     * 获得「未绑定业务」应付单列表
     *
     * <p>供应商编号、单号均可为空，为空表示不限。
     */
    @GetMapping("/unbind-list")
    @Operation(summary = "获得未绑定业务的应付单列表")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:query')")
    public CommonResult<List<ErpFinancePayableRespVO>> getUnBindList(@Valid ErpFinancePayableListReqVO reqVO) {
        List<ErpFinancePayableDO> list = financePayableService.getUnBindPayableList(
                reqVO.getSupplierId(), reqVO.getNo(), reqVO.getExcludeIds());
        return success(buildPayableVOList(list));
    }

    /**
     * 获得「可核销」应付单列表
     *
     * <p>供应商编号、单号均可为空，为空表示不限。
     */
    @GetMapping("/verification-list")
    @Operation(summary = "获得可核销的应付单列表")
    @PreAuthorize("@ss.hasPermission('erp:finance-payable:query')")
    public CommonResult<List<ErpFinancePayableRespVO>> getVerificationList(@Valid ErpFinancePayableListReqVO reqVO) {
        List<ErpFinancePayableDO> list = financePayableService.getVerificationPayableList(
                reqVO.getSupplierId(), reqVO.getNo(), reqVO.getPaymentId());
        return success(buildPayableVOList(list));
    }

    // ==================== 私有方法 ====================

    /**
     * 构造应付单列表，并填充供应商名称、付款单号
     */
    private List<ErpFinancePayableRespVO> buildPayableVOList(List<ErpFinancePayableDO> list) {
        if (CollUtil.isEmpty(list)) {
            return List.of();
        }
        Map<Long, ErpSupplierDO> supplierMap = supplierService.getSupplierMap(
                convertSet(list, ErpFinancePayableDO::getSupplierId));
        Map<Long, String> paymentNoMap = financePaymentService.getFinancePaymentNoMap(
                convertSet(list, ErpFinancePayableDO::getPaymentId));
        return BeanUtils.toBean(list, ErpFinancePayableRespVO.class, payable -> {
            payable.setSupplierName(supplierMap.get(payable.getSupplierId()) != null
                    ? supplierMap.get(payable.getSupplierId()).getName() : null);
            payable.setPaymentNo(paymentNoMap.get(payable.getPaymentId()));
        });
    }

    private PageResult<ErpFinancePayableRespVO> buildPayableVOPageResult(PageResult<ErpFinancePayableDO> pageResult) {
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }
        // 供应商信息
        Map<Long, ErpSupplierDO> supplierMap = supplierService.getSupplierMap(
                convertSet(pageResult.getList(), ErpFinancePayableDO::getSupplierId));
        // 付款单号
        Map<Long, String> paymentNoMap = financePaymentService.getFinancePaymentNoMap(
                convertSet(pageResult.getList(), ErpFinancePayableDO::getPaymentId));
        // 开始拼接
        return BeanUtils.toBean(pageResult, ErpFinancePayableRespVO.class, payable -> {
            payable.setSupplierName(supplierMap.get(payable.getSupplierId()) != null
                    ? supplierMap.get(payable.getSupplierId()).getName() : null);
            payable.setPaymentNo(paymentNoMap.get(payable.getPaymentId()));
        });
    }

}
