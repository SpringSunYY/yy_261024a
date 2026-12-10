package com.lz.module.erp.controller.admin.finance;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.apilog.core.annotation.ApiAccessLog;
import com.lz.framework.common.pojo.CommonResult;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.collection.MapUtils;
import com.lz.framework.common.util.number.NumberUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.excel.core.util.ExcelUtils;
import com.lz.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentPageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentRespVO;
import com.lz.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpAccountDO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePaymentDO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpSupplierDO;
import com.lz.module.erp.service.finance.ErpAccountService;
import com.lz.module.erp.service.finance.ErpFinanceDepositUtil;
import com.lz.module.erp.service.finance.ErpFinancePaymentService;
import com.lz.module.erp.service.purchase.ErpSupplierService;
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
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.lz.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static com.lz.framework.common.pojo.CommonResult.success;
import static com.lz.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static com.lz.framework.common.util.collection.CollectionUtils.*;

@Tag(name = "管理后台 - ERP 付款单")
@RestController
@RequestMapping("/erp/finance-payment")
@Validated
public class ErpFinancePaymentController {

    @Resource
    private ErpFinancePaymentService financePaymentService;
    @Resource
    private ErpSupplierService supplierService;
    @Resource
    private ErpAccountService accountService;

    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建付款单")
    @PreAuthorize("@ss.hasPermission('erp:finance-payment:create')")
    public CommonResult<Long> createFinancePayment(@Valid @RequestBody ErpFinancePaymentSaveReqVO createReqVO) {
        return success(financePaymentService.createFinancePayment(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新付款单")
    @PreAuthorize("@ss.hasPermission('erp:finance-payment:update')")
    public CommonResult<Boolean> updateFinancePayment(@Valid @RequestBody ErpFinancePaymentSaveReqVO updateReqVO) {
        financePaymentService.updateFinancePayment(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新付款单的状态")
    @PreAuthorize("@ss.hasPermission('erp:finance-payment:update-status')")
    public CommonResult<Boolean> updateFinancePaymentStatus(@RequestParam("id") Long id,
                                                           @RequestParam("status") Integer status) {
        financePaymentService.updateFinancePaymentStatus(id, status);
        return success(true);
    }

    @PutMapping("/submit")
    @Operation(summary = "提交审批")
    @PreAuthorize("@ss.hasPermission('erp:finance-payment:update-status')")
    public CommonResult<Boolean> submitFinancePaymentAudit(@RequestParam("id") Long id) {
        financePaymentService.submitFinancePaymentAudit(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/cancel-audit")
    @Operation(summary = "反审批",
            description = "审批状态回退到未提交，并回滚审批通过时的业务副作用")
    @PreAuthorize("@ss.hasPermission('erp:finance-payment:update-status')")
    public CommonResult<Boolean> cancelFinancePaymentAudit(@RequestParam("id") Long id) {
        financePaymentService.cancelFinancePaymentAudit(id);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除付款单")
    @Parameter(name = "ids", description = "编号数组", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-payment:delete')")
    public CommonResult<Boolean> deleteFinancePayment(@RequestParam("ids") List<Long> ids) {
        financePaymentService.deleteFinancePayment(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得付款单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:finance-payment:query')")
    public CommonResult<ErpFinancePaymentRespVO> getFinancePayment(@RequestParam("id") Long id) {
        ErpFinancePaymentDO payment = financePaymentService.getFinancePayment(id);
        if (payment == null) {
            return success(null);
        }
        List<ErpFinancePayableDO> payableList = financePaymentService.getFinancePayableListByPaymentId(id);
        // 供应商信息
        Map<Long, ErpSupplierDO> supplierMap = supplierService.getSupplierMap(
                Collections.singleton(payment.getSupplierId()));
        // 结算账户信息
        Map<Long, ErpAccountDO> accountMap = accountService.getAccountMap(
                Collections.singleton(payment.getAccountId()));
        // 财务人员信息
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                Collections.singleton(payment.getFinanceUserId()));
        return success(BeanUtils.toBean(payment, ErpFinancePaymentRespVO.class, financePaymentVO -> {
            MapUtils.findAndThen(supplierMap, payment.getSupplierId(), supplier -> financePaymentVO.setSupplierName(supplier.getName()));
            MapUtils.findAndThen(accountMap, payment.getAccountId(), account -> financePaymentVO.setAccountName(account.getName()));
            MapUtils.findAndThen(userMap, payment.getFinanceUserId(), user -> financePaymentVO.setFinanceUserName(user.getNickname()));
            financePaymentVO.setPayables(buildPayableVOs(payableList, payment.getNo()));
        }));
    }

    @GetMapping("/page")
    @Operation(summary = "获得付款单分页")
    @PreAuthorize("@ss.hasPermission('erp:finance-payment:query')")
    public CommonResult<PageResult<ErpFinancePaymentRespVO>> getFinancePaymentPage(@Valid ErpFinancePaymentPageReqVO pageReqVO) {
        PageResult<ErpFinancePaymentDO> pageResult = financePaymentService.getFinancePaymentPage(pageReqVO);
        return success(buildFinancePaymentVOPageResult(pageResult));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出付款单 Excel")
    @PreAuthorize("@ss.hasPermission('erp:finance-payment:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFinancePaymentExcel(@Valid ErpFinancePaymentPageReqVO pageReqVO,
                                         HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpFinancePaymentRespVO> list = buildFinancePaymentVOPageResult(financePaymentService.getFinancePaymentPage(pageReqVO)).getList();
        // 导出 Excel
        ExcelUtils.write(response, "付款单.xls", "数据", ErpFinancePaymentRespVO.class, list);
    }

    /**
     * 构造付款单绑定的应付单列表
     *
     * <p>说明：
     * <ul>
     *     <li>{@code bizTotalPrice} = 应付单的应付金额（账单口径）；</li>
     *     <li>{@code actualPrice} = 实际应付金额（已扣除订单定金抵扣部分）；</li>
     *     <li>{@code totalPrice} = 本次付款金额，等于实际应付金额，不可修改。</li>
     * </ul>
     */
    private List<ErpFinancePaymentRespVO.Payable> buildPayableVOs(List<ErpFinancePayableDO> payables, String paymentNo) {
        if (CollUtil.isEmpty(payables)) {
            return List.of();
        }
        return convertList(payables, payable -> {
            ErpFinancePaymentRespVO.Payable vo = new ErpFinancePaymentRespVO.Payable();
            vo.setId(payable.getId());
            vo.setNo(payable.getNo());
            vo.setBizType(payable.getBizType());
            vo.setBizNo(payable.getBizNo());
            vo.setBizTotalPrice(payable.getPaymentPrice());
            vo.setActualPrice(payable.getActualPrice());
            // 本次付款金额 = 实际应付金额（用户在明细行不可修改）
            vo.setTotalPrice(payable.getActualPrice());
            // actualPriceRemark：系统自动生成的说明（定金抵扣说明）
            vo.setVerificationRemark(payable.getActualPriceRemark());
            // remark：应付单自己备注（用户填写的）
            vo.setRemark(payable.getRemark());
            vo.setType(payable.getType());
            vo.setPaymentPrice(payable.getPaymentPrice());
            vo.setPaymentNo(paymentNo);
            vo.setIsBind(payable.getIsBind());
            vo.setIsVerification(payable.getIsVerification());
            vo.setStatus(payable.getStatus());
            return vo;
        });
    }

    private PageResult<ErpFinancePaymentRespVO> buildFinancePaymentVOPageResult(PageResult<ErpFinancePaymentDO> pageResult) {
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }
        // 1.1 应付单
        List<ErpFinancePayableDO> payableList = financePaymentService.getFinancePayableListByPaymentIds(
                convertSet(pageResult.getList(), ErpFinancePaymentDO::getId));
        Map<Long, List<ErpFinancePayableDO>> financePayableMap = convertMultiMap(payableList, ErpFinancePayableDO::getPaymentId);
        // 1.2 供应商信息
        Map<Long, ErpSupplierDO> supplierMap = supplierService.getSupplierMap(
                convertSet(pageResult.getList(), ErpFinancePaymentDO::getSupplierId));
        // 1.3 结算账户信息
        Map<Long, ErpAccountDO> accountMap = accountService.getAccountMap(
                convertSet(pageResult.getList(), ErpFinancePaymentDO::getAccountId));
        // 1.4 管理员信息
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(convertListByFlatMap(pageResult.getList(),
                contact -> Stream.of(NumberUtils.parseLong(contact.getCreator()), contact.getFinanceUserId())));
        // 2. 开始拼接
        return BeanUtils.toBean(pageResult, ErpFinancePaymentRespVO.class, payment -> {
            payment.setPayables(buildPayableVOs(financePayableMap.get(payment.getId()), payment.getNo()));
            MapUtils.findAndThen(supplierMap, payment.getSupplierId(), supplier -> payment.setSupplierName(supplier.getName()));
            MapUtils.findAndThen(accountMap, payment.getAccountId(), account -> payment.setAccountName(account.getName()));
            MapUtils.findAndThen(userMap, Long.parseLong(payment.getCreator()), user -> payment.setCreatorName(user.getNickname()));
            MapUtils.findAndThen(userMap, payment.getFinanceUserId(), user -> payment.setFinanceUserName(user.getNickname()));
        });
    }

}
