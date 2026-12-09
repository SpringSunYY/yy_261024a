package com.lz.module.erp.service.finance;

import com.lz.framework.common.enums.CommonStatusEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.finance.vo.account.ErpAccountPageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.account.ErpAccountSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpAccountDO;
import com.lz.module.erp.dal.mysql.finance.ErpAccountMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.module.erp.enums.ErrorCodeConstants.*;

/**
 * ERP 结算账户 Service 实现类
 *
 * @author 荔枝源码
 */
@Service
@Validated
public class ErpAccountServiceImpl implements ErpAccountService {

    @Resource
    private ErpAccountMapper accountMapper;

    @Override
    public Long createAccount(ErpAccountSaveReqVO createReqVO) {
        // 插入
        ErpAccountDO account = BeanUtils.toBean(createReqVO, ErpAccountDO.class);
        //新增的时候默认付款金额、收款金额为0
        account.setPaymentBalance(BigDecimal.ZERO);
        account.setReceiptBalance(BigDecimal.ZERO);
        accountMapper.insert(account);
        // 返回
        return account.getId();
    }

    @Override
    public void updateAccount(ErpAccountSaveReqVO updateReqVO) {
        // 校验存在
        validateAccountExists(updateReqVO.getId());
        // 更新
        ErpAccountDO updateObj = BeanUtils.toBean(updateReqVO, ErpAccountDO.class);
        accountMapper.updateById(updateObj);
    }

    @Override
    public void updateAccountDefaultStatus(Long id, Boolean defaultStatus) {
        // 1. 校验存在
        validateAccountExists(id);

        // 2.1 如果开启，则需要关闭所有其它的默认
        if (defaultStatus) {
            ErpAccountDO account = accountMapper.selectByDefaultStatus();
            if (account != null) {
                accountMapper.updateById(new ErpAccountDO().setId(account.getId()).setDefaultStatus(false));
            }
        }
        // 2.2 更新对应的默认状态
        accountMapper.updateById(new ErpAccountDO().setId(id).setDefaultStatus(defaultStatus));
    }

    @Override
    public void deleteAccount(Long id) {
        // 校验存在
        validateAccountExists(id);
        // 删除
        accountMapper.deleteById(id);
    }

    private void validateAccountExists(Long id) {
        if (accountMapper.selectById(id) == null) {
            throw exception(ACCOUNT_NOT_EXISTS);
        }
    }

    @Override
    public ErpAccountDO getAccount(Long id) {
        return accountMapper.selectById(id);
    }

    @Override
    public ErpAccountDO validateAccount(Long id) {
        ErpAccountDO account = accountMapper.selectById(id);
        if (account == null) {
            throw exception(ACCOUNT_NOT_EXISTS);
        }
        if (CommonStatusEnum.isDisable(account.getStatus())) {
            throw exception(ACCOUNT_NOT_ENABLE, account.getName());
        }
        return account;
    }

    @Override
    public List<ErpAccountDO> getAccountListByStatus(Integer status) {
        return accountMapper.selectListByStatus(status);
    }

    @Override
    public void updatePaymentBalance(Long id, BigDecimal paymentPrice) {
        if (id == null || paymentPrice == null || paymentPrice.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        // 校验存在
        validateAccountExists(id);
        // 支付金额累加，账户余额扣减（退款时金额为负数，效果相反）
        accountMapper.update(null, new LambdaUpdateWrapper<ErpAccountDO>()
                .eq(ErpAccountDO::getId, id)
                .setSql("payment_balance = COALESCE(payment_balance, 0) + " + paymentPrice.toPlainString())
                .setSql("account_balance = COALESCE(account_balance, 0) - " + paymentPrice.toPlainString()));
    }

    @Override
    public void updateReceiptBalance(Long id, BigDecimal receiptPrice) {
        if (id == null || receiptPrice == null || receiptPrice.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        // 校验存在
        validateAccountExists(id);
        // 收款金额累加，账户余额增加（退款时金额为负数，效果相反）
        accountMapper.update(null, new LambdaUpdateWrapper<ErpAccountDO>()
                .eq(ErpAccountDO::getId, id)
                .setSql("receipt_balance = COALESCE(receipt_balance, 0) + " + receiptPrice.toPlainString())
                .setSql("account_balance = COALESCE(account_balance, 0) + " + receiptPrice.toPlainString()));
    }

    @Override
    public List<ErpAccountDO> getAccountList(Collection<Long> ids) {
        return accountMapper.selectByIds(ids);
    }

    @Override
    public PageResult<ErpAccountDO> getAccountPage(ErpAccountPageReqVO pageReqVO) {
        return accountMapper.selectPage(pageReqVO);
    }

}
