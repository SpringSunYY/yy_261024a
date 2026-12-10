package com.lz.module.erp.controller.admin.finance;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.apilog.core.annotation.ApiAccessLog;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.biz.crm.customer.dto.CrmCustomerCommonVO;
import com.lz.framework.common.pojo.CommonResult;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.collection.MapUtils;
import com.lz.framework.common.util.number.NumberUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.excel.core.util.ExcelUtils;
import com.lz.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptPageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptRespVO;
import com.lz.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpAccountDO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceiptDO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.module.erp.service.finance.ErpAccountService;
import com.lz.module.erp.service.finance.ErpFinanceDepositUtil;
import com.lz.module.erp.service.finance.ErpFinanceReceiptService;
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

@Tag(name = "管理后台 - ERP 收款单")
@RestController
@RequestMapping("/erp/finance-receipt")
@Validated
public class ErpFinanceReceiptController {

    @Resource
    private ErpFinanceReceiptService financeReceiptService;
    @Resource
    private CrmCustomerCommonApi crmCustomerApi;
    @Resource
    private ErpAccountService accountService;

    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建收款单")
    @PreAuthorize("@ss.hasPermission('erp:finance-receipt:create')")
    public CommonResult<Long> createFinanceReceipt(@Valid @RequestBody ErpFinanceReceiptSaveReqVO createReqVO) {
        return success(financeReceiptService.createFinanceReceipt(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新收款单")
    @PreAuthorize("@ss.hasPermission('erp:finance-receipt:update')")
    public CommonResult<Boolean> updateFinanceReceipt(@Valid @RequestBody ErpFinanceReceiptSaveReqVO updateReqVO) {
        financeReceiptService.updateFinanceReceipt(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新收款单的状态")
    @PreAuthorize("@ss.hasPermission('erp:finance-receipt:update-status')")
    public CommonResult<Boolean> updateFinanceReceiptStatus(@RequestParam("id") Long id,
                                                           @RequestParam("status") Integer status) {
        financeReceiptService.updateFinanceReceiptStatus(id, status);
        return success(true);
    }

    @PutMapping("/submit")
    @Operation(summary = "提交审批")
    @PreAuthorize("@ss.hasPermission('erp:finance-receipt:update-status')")
    public CommonResult<Boolean> submitFinanceReceiptAudit(@RequestParam("id") Long id) {
        financeReceiptService.submitFinanceReceiptAudit(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/cancel-audit")
    @Operation(summary = "反审批",
            description = "审批状态回退到未提交，并回滚审批通过时的业务副作用")
    @PreAuthorize("@ss.hasPermission('erp:finance-receipt:update-status')")
    public CommonResult<Boolean> cancelFinanceReceiptAudit(@RequestParam("id") Long id) {
        financeReceiptService.cancelFinanceReceiptAudit(id);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除收款单")
    @Parameter(name = "ids", description = "编号数组", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-receipt:delete')")
    public CommonResult<Boolean> deleteFinanceReceipt(@RequestParam("ids") List<Long> ids) {
        financeReceiptService.deleteFinanceReceipt(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得收款单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('erp:finance-receipt:query')")
    public CommonResult<ErpFinanceReceiptRespVO> getFinanceReceipt(@RequestParam("id") Long id) {
        ErpFinanceReceiptDO receipt = financeReceiptService.getFinanceReceipt(id);
        if (receipt == null) {
            return success(null);
        }
        List<ErpFinanceReceivableDO> receivableList = financeReceiptService.getFinanceReceivableListByReceiptId(id);
        // 客户信息
        Map<Long, CrmCustomerCommonVO> customerMap = crmCustomerApi.getCustomerMap(
                Collections.singleton(receipt.getCustomerId()));
        // 结算账户信息
        Map<Long, ErpAccountDO> accountMap = accountService.getAccountMap(
                Collections.singleton(receipt.getAccountId()));
        // 财务人员信息
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                Collections.singleton(receipt.getFinanceUserId()));
        return success(BeanUtils.toBean(receipt, ErpFinanceReceiptRespVO.class, financeReceiptVO -> {
            MapUtils.findAndThen(customerMap, receipt.getCustomerId(), customer -> financeReceiptVO.setCustomerName(customer.getName()));
            MapUtils.findAndThen(accountMap, receipt.getAccountId(), account -> financeReceiptVO.setAccountName(account.getName()));
            MapUtils.findAndThen(userMap, receipt.getFinanceUserId(), user -> financeReceiptVO.setFinanceUserName(user.getNickname()));
            financeReceiptVO.setReceivables(buildReceivableVOs(receivableList, receipt.getNo()));
        }));
    }

    @GetMapping("/page")
    @Operation(summary = "获得收款单分页")
    @PreAuthorize("@ss.hasPermission('erp:finance-receipt:query')")
    public CommonResult<PageResult<ErpFinanceReceiptRespVO>> getFinanceReceiptPage(@Valid ErpFinanceReceiptPageReqVO pageReqVO) {
        PageResult<ErpFinanceReceiptDO> pageResult = financeReceiptService.getFinanceReceiptPage(pageReqVO);
        return success(buildFinanceReceiptVOPageResult(pageResult));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出收款单 Excel")
    @PreAuthorize("@ss.hasPermission('erp:finance-receipt:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFinanceReceiptExcel(@Valid ErpFinanceReceiptPageReqVO pageReqVO,
                                         HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ErpFinanceReceiptRespVO> list = buildFinanceReceiptVOPageResult(financeReceiptService.getFinanceReceiptPage(pageReqVO)).getList();
        // 导出 Excel
        ExcelUtils.write(response, "收款单.xls", "数据", ErpFinanceReceiptRespVO.class, list);
    }

    /**
     * 构造收款单绑定的应收单列表
     *
     * <p>说明：
     * <ul>
     *     <li>{@code bizTotalPrice} = 应收单的应收金额（账单口径）；</li>
     *     <li>{@code actualPrice} = 实际应收金额（已扣除订单定金抵扣部分）；</li>
     *     <li>{@code totalPrice} = 本次收款金额，等于实际应收金额，不可修改。</li>
     * </ul>
     */
    private List<ErpFinanceReceiptRespVO.Receivable> buildReceivableVOs(List<ErpFinanceReceivableDO> receivables, String receiptNo) {
        if (CollUtil.isEmpty(receivables)) {
            return List.of();
        }
        return convertList(receivables, receivable -> {
            ErpFinanceReceiptRespVO.Receivable vo = new ErpFinanceReceiptRespVO.Receivable();
            vo.setId(receivable.getId());
            vo.setNo(receivable.getNo());
            vo.setBizType(receivable.getBizType());
            vo.setBizNo(receivable.getBizNo());
            vo.setBizTotalPrice(receivable.getReceiptPrice());
            vo.setActualPrice(receivable.getActualPrice());
            // 本次收款金额 = 实际应收金额（用户在明细行不可修改）
            vo.setTotalPrice(receivable.getActualPrice());
            // actualPriceRemark：系统自动生成的说明（定金抵扣说明）
            vo.setVerificationRemark(receivable.getActualPriceRemark());
            // remark：应收单自己备注（用户填写的）
            vo.setRemark(receivable.getRemark());
            vo.setType(receivable.getType());
            vo.setReceiptPrice(receivable.getReceiptPrice());
            vo.setReceiptNo(receiptNo);
            vo.setIsBind(receivable.getIsBind());
            vo.setIsVerification(receivable.getIsVerification());
            vo.setStatus(receivable.getStatus());
            return vo;
        });
    }

    private PageResult<ErpFinanceReceiptRespVO> buildFinanceReceiptVOPageResult(PageResult<ErpFinanceReceiptDO> pageResult) {
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }
        // 1.1 应收单
        List<ErpFinanceReceivableDO> receivableList = financeReceiptService.getFinanceReceivableListByReceiptIds(
                convertSet(pageResult.getList(), ErpFinanceReceiptDO::getId));
        Map<Long, List<ErpFinanceReceivableDO>> financeReceivableMap = convertMultiMap(receivableList, ErpFinanceReceivableDO::getReceiptId);
        // 1.2 客户信息
        Map<Long, CrmCustomerCommonVO> customerMap = crmCustomerApi.getCustomerMap(
                convertSet(pageResult.getList(), ErpFinanceReceiptDO::getCustomerId));
        // 1.3 结算账户信息
        Map<Long, ErpAccountDO> accountMap = accountService.getAccountMap(
                convertSet(pageResult.getList(), ErpFinanceReceiptDO::getAccountId));
        // 1.4 管理员信息
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(convertListByFlatMap(pageResult.getList(),
                contact -> Stream.of(NumberUtils.parseLong(contact.getCreator()), contact.getFinanceUserId())));
        // 2. 开始拼接
        return BeanUtils.toBean(pageResult, ErpFinanceReceiptRespVO.class, receipt -> {
            receipt.setReceivables(buildReceivableVOs(financeReceivableMap.get(receipt.getId()), receipt.getNo()));
            MapUtils.findAndThen(customerMap, receipt.getCustomerId(), customer -> receipt.setCustomerName(customer.getName()));
            MapUtils.findAndThen(accountMap, receipt.getAccountId(), account -> receipt.setAccountName(account.getName()));
            MapUtils.findAndThen(userMap, Long.parseLong(receipt.getCreator()), user -> receipt.setCreatorName(user.getNickname()));
            MapUtils.findAndThen(userMap, receipt.getFinanceUserId(), user -> receipt.setFinanceUserName(user.getNickname()));
        });
    }

}
