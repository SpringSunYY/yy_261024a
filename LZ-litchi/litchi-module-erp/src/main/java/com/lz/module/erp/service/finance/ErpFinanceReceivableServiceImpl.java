package com.lz.module.erp.service.finance;

import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableSaveReqVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.util.*;

import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.object.BeanUtils;

import com.lz.module.erp.dal.mysql.finance.ErpFinanceReceivableMapper;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.convertList;
import static com.lz.module.erp.enums.ErrorCodeConstants.*;

/**
 * 应收单 Service 实现类
 *
 * @author 荔枝软件
 */
@Service
@Validated
public class ErpFinanceReceivableServiceImpl implements ErpFinanceReceivableService {

    @Resource
    private ErpFinanceReceivableMapper financeReceivableMapper;

    @Override
    public Long createFinanceReceivable(ErpFinanceReceivableSaveReqVO createReqVO) {
        // 插入
        ErpFinanceReceivableDO financeReceivable = BeanUtils.toBean(createReqVO, ErpFinanceReceivableDO.class);
        financeReceivableMapper.insert(financeReceivable);

        // 返回
        return financeReceivable.getId();
    }

    @Override
    public void updateFinanceReceivable(ErpFinanceReceivableSaveReqVO updateReqVO) {
        // 校验存在
        validateFinanceReceivableExists(updateReqVO.getId());
        // 更新
        ErpFinanceReceivableDO updateObj = BeanUtils.toBean(updateReqVO, ErpFinanceReceivableDO.class);
        financeReceivableMapper.updateById(updateObj);
    }

    @Override
    public void deleteFinanceReceivable(Long id) {
        // 校验存在
        validateFinanceReceivableExists(id);
        // 删除
        financeReceivableMapper.deleteById(id);
    }

    @Override
        public void deleteFinanceReceivableListByIds(List<Long> ids) {
        // 删除
        financeReceivableMapper.deleteByIds(ids);
        }


    private ErpFinanceReceivableDO validateFinanceReceivableExists(Long id) {
        ErpFinanceReceivableDO financeReceivable =financeReceivableMapper.selectById(id);
        if (financeReceivable == null) {
            throw exception(FINANCE_RECEIVABLE_NOT_EXISTS);
        }
        return financeReceivable;
    }

    @Override
    public ErpFinanceReceivableDO getFinanceReceivable(Long id) {
        return financeReceivableMapper.selectById(id);
    }

    @Override
    public PageResult<ErpFinanceReceivableDO> getFinanceReceivablePage(ErpFinanceReceivablePageReqVO pageReqVO) {
        return financeReceivableMapper.selectPage(pageReqVO);
    }


}
