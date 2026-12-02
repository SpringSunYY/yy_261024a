package com.lz.module.erp.service.finance;

import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableSaveReqVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.util.*;

import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.object.BeanUtils;

import com.lz.module.erp.dal.mysql.finance.ErpFinancePayableMapper;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.convertList;
import static com.lz.module.erp.enums.ErrorCodeConstants.*;

/**
 * 应付单 Service 实现类
 *
 * @author 荔枝软件
 */
@Service
@Validated
public class ErpFinancePayableServiceImpl implements ErpFinancePayableService {

    @Resource
    private ErpFinancePayableMapper financePayableMapper;

    @Override
    public Long createFinancePayable(ErpFinancePayableSaveReqVO createReqVO) {
        // 插入
        ErpFinancePayableDO financePayable = BeanUtils.toBean(createReqVO, ErpFinancePayableDO.class);
        financePayableMapper.insert(financePayable);

        // 返回
        return financePayable.getId();
    }

    @Override
    public void updateFinancePayable(ErpFinancePayableSaveReqVO updateReqVO) {
        // 校验存在
        validateFinancePayableExists(updateReqVO.getId());
        // 更新
        ErpFinancePayableDO updateObj = BeanUtils.toBean(updateReqVO, ErpFinancePayableDO.class);
        financePayableMapper.updateById(updateObj);
    }

    @Override
    public void deleteFinancePayable(Long id) {
        // 校验存在
        validateFinancePayableExists(id);
        // 删除
        financePayableMapper.deleteById(id);
    }

    @Override
        public void deleteFinancePayableListByIds(List<Long> ids) {
        // 删除
        financePayableMapper.deleteByIds(ids);
        }


    private ErpFinancePayableDO validateFinancePayableExists(Long id) {
        ErpFinancePayableDO financePayable =financePayableMapper.selectById(id);
        if (financePayable == null) {
            throw exception(FINANCE_PAYABLE_NOT_EXISTS);
        }
        return financePayable;
    }

    @Override
    public ErpFinancePayableDO getFinancePayable(Long id) {
        return financePayableMapper.selectById(id);
    }

    @Override
    public PageResult<ErpFinancePayableDO> getFinancePayablePage(ErpFinancePayablePageReqVO pageReqVO) {
        return financePayableMapper.selectPage(pageReqVO);
    }


}
