package com.lz.module.erp.controller.admin.finance;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.biz.crm.customer.dto.CrmCustomerCommonVO;
import com.lz.framework.common.pojo.CommonResult;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableBindBizReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableExcelVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableListReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableDetailInfoRespVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableRespVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.module.erp.service.finance.ErpFinanceReceiptService;
import com.lz.module.erp.service.finance.ErpFinanceReceivableService;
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
    @Resource
    private ErpFinanceReceiptService financeReceiptService;
    @Resource
    private CrmCustomerCommonApi crmCustomerApi;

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
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:delete')")
    public CommonResult<Boolean> deleteFinanceReceivableList(@RequestParam("ids") List<Long> ids) {
        financeReceivableService.deleteFinanceReceivableListByIds(ids);
        return success(true);
    }

    /**
     * 获取应收单详情
     */
    @GetMapping("/detail-info")
    @Operation(summary = "获得应收单详情聚合信息",
            description = "包含应收单本身，以及其业务单据所属的销售订单信息（无论订单是否审批通过）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:query')")
    public CommonResult<ErpFinanceReceivableDetailInfoRespVO> getFinanceReceivableDetailInfo(@RequestParam("id") Long id) {
        return success(financeReceivableService.getFinanceReceivableDetailInfo(id));
    }

    @GetMapping("/get")
    @Operation(summary = "获得应收单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:query')")
    public CommonResult<ErpFinanceReceivableRespVO> getFinanceReceivable(@RequestParam("id") Long id) {
        ErpFinanceReceivableDO financeReceivable = financeReceivableService.getFinanceReceivable(id);
        if (financeReceivable == null) {
            return success(null);
        }
        // 填充客户名称
        List<ErpFinanceReceivableRespVO> list = buildReceivableVOList(List.of(financeReceivable));
        return success(list.isEmpty() ? null : list.get(0));
    }

    /**
     * 获取应收单分页
     */
    @GetMapping("/page")
    @Operation(summary = "获得应收单分页")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:query')")
    public CommonResult<PageResult<ErpFinanceReceivableRespVO>> getFinanceReceivablePage(@Valid ErpFinanceReceivablePageReqVO pageReqVO) {
        PageResult<ErpFinanceReceivableDO> pageResult = financeReceivableService.getFinanceReceivablePage(pageReqVO);
        return success(buildReceivableVOPageResult(pageResult));
    }

    /**
     * 导出应收单 Excel
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出应收单 Excel")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:export')")
    public void exportFinanceReceivableExcel(@Valid ErpFinanceReceivablePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpFinanceReceivableRespVO> list = buildReceivableVOPageResult(financeReceivableService.getFinanceReceivablePage(pageReqVO)).getList();
        // 导出 Excel
        com.lz.framework.excel.core.util.ExcelUtils.write(response, "应收单.xls", "数据", ErpFinanceReceivableExcelVO.class,
                        BeanUtils.toBean(list, ErpFinanceReceivableExcelVO.class));
    }

    // ==================== 审批 ====================

    /**
     * 提交应收单审批
     */
    @PostMapping("/submit-audit")
    @Operation(summary = "提交应收单审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:update-status')")
    public CommonResult<Boolean> submitFinanceReceivableAudit(@RequestParam("id") Long id) {
        financeReceivableService.submitFinanceReceivableAudit(id, getLoginUserId());
        return success(true);
    }

    /**
     * 反审批
     */
    @PutMapping("/cancel-audit")
    @Operation(summary = "取消应收单审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:update-status')")
    public CommonResult<Boolean> cancelFinanceReceivableAudit(@RequestParam("id") Long id) {
        financeReceivableService.cancelFinanceReceivableAudit(id);
        return success(true);
    }

    // ==================== 绑定 ====================

    /**
     * 绑定业务单据到应收单
     */
    @PutMapping("/bind-biz")
    @Operation(summary = "绑定业务单据到应收单")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:update')")
    public CommonResult<Boolean> bindBiz(@Valid @RequestBody ErpFinanceReceivableBindBizReqVO reqVO) {
        financeReceivableService.bindBiz(reqVO.getId(), reqVO.getBizType(), reqVO.getBizId(), reqVO.getCustomerId());
        return success(true);
    }

    /**
     * 解绑业务单据
     */
    @PutMapping("/unbind-biz")
    @Operation(summary = "解绑业务单据")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:update')")
    public CommonResult<Boolean> unbindBiz(@RequestParam("id") Long id) {
        financeReceivableService.unbindBiz(id);
        return success(true);
    }

    /**
     * 获得「未绑定业务」应收单列表
     *
     * <p>客户编号、单号均可为空，为空表示不限。
     */
    @GetMapping("/unbind-list")
    @Operation(summary = "获得未绑定业务的应收单列表")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:query')")
    public CommonResult<List<ErpFinanceReceivableRespVO>> getUnBindList(@Valid ErpFinanceReceivableListReqVO reqVO) {
        List<ErpFinanceReceivableDO> list = financeReceivableService.getUnBindReceivableList(
                reqVO.getCustomerId(), reqVO.getNo(), reqVO.getExcludeIds());
        return success(buildReceivableVOList(list));
    }

    /**
     * 获得「可核销」应收单列表
     *
     * <p>客户编号、单号均可为空，为空表示不限。
     */
    @GetMapping("/verification-list")
    @Operation(summary = "获得可核销的应收单列表")
    @PreAuthorize("@ss.hasPermission('erp:finance-receivable:query')")
    public CommonResult<List<ErpFinanceReceivableRespVO>> getVerificationList(@Valid ErpFinanceReceivableListReqVO reqVO) {
        List<ErpFinanceReceivableDO> list = financeReceivableService.getVerificationReceivableList(
                reqVO.getCustomerId(), reqVO.getNo(), reqVO.getReceiptId());
        return success(buildReceivableVOList(list));
    }

    // ==================== 私有方法 ====================

    /**
     * 构造应收单列表，并填充客户名称、收款单号
     */
    private List<ErpFinanceReceivableRespVO> buildReceivableVOList(List<ErpFinanceReceivableDO> list) {
        if (CollUtil.isEmpty(list)) {
            return List.of();
        }
        Map<Long, CrmCustomerCommonVO> customerMap = crmCustomerApi.getCustomerMap(
                convertSet(list, ErpFinanceReceivableDO::getCustomerId));
        Map<Long, String> receiptNoMap = financeReceiptService.getFinanceReceiptNoMap(
                convertSet(list, ErpFinanceReceivableDO::getReceiptId));
        return BeanUtils.toBean(list, ErpFinanceReceivableRespVO.class, receivable -> {
            receivable.setCustomerName(customerMap.get(receivable.getCustomerId()) != null
                    ? customerMap.get(receivable.getCustomerId()).getName() : null);
            receivable.setReceiptNo(receiptNoMap.get(receivable.getReceiptId()));
        });
    }

    private PageResult<ErpFinanceReceivableRespVO> buildReceivableVOPageResult(PageResult<ErpFinanceReceivableDO> pageResult) {
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }
        // 客户信息
        Map<Long, CrmCustomerCommonVO> customerMap = crmCustomerApi.getCustomerMap(
                convertSet(pageResult.getList(), ErpFinanceReceivableDO::getCustomerId));
        // 收款单号
        Map<Long, String> receiptNoMap = financeReceiptService.getFinanceReceiptNoMap(
                convertSet(pageResult.getList(), ErpFinanceReceivableDO::getReceiptId));
        // 开始拼接
        return BeanUtils.toBean(pageResult, ErpFinanceReceivableRespVO.class, receivable -> {
            receivable.setCustomerName(customerMap.get(receivable.getCustomerId()) != null
                    ? customerMap.get(receivable.getCustomerId()).getName() : null);
            receivable.setReceiptNo(receiptNoMap.get(receivable.getReceiptId()));
        });
    }

}
