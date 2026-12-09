package com.lz.module.crm.api.contract;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.common.biz.crm.contract.CrmContractCommonApi;
import com.lz.framework.common.biz.crm.contract.dto.CrmContractCommonVO;
import com.lz.framework.common.biz.crm.contract.dto.CrmContractSaveCommonVO;
import com.lz.framework.common.biz.erp.sale.dto.ErpSaleOrderCommonVO;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.crm.controller.admin.contract.vo.contract.CrmContractSaveReqVO;
import com.lz.module.crm.dal.dataobject.contract.CrmContractDO;
import com.lz.module.crm.service.contract.CrmContractService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Crm合同通用Api实现类
 *
 * @Project: LZ-litchi
 * @Author: YY
 * @CreateTime: 2026-11-26  15:49
 * @Version: 1.0
 */
@Service
public class CrmContractCommonApiImpl implements CrmContractCommonApi {

    @Resource
    private CrmContractService contractService;

    @Override
    public Long createContract(CrmContractSaveCommonVO createReqVO, Long userId) {
        CrmContractSaveReqVO saveReqVO = BeanUtils.toBean(createReqVO, CrmContractSaveReqVO.class);
        if (createReqVO.getProducts() != null) {
            saveReqVO.setProducts(BeanUtils.toBean(createReqVO.getProducts(), CrmContractSaveReqVO.Product.class));
        }
        return contractService.createContract(saveReqVO, userId);
    }

    @Override
    public void updateContract(CrmContractSaveCommonVO updateReqVO) {
        CrmContractSaveReqVO saveReqVO = BeanUtils.toBean(updateReqVO, CrmContractSaveReqVO.class);
        if (updateReqVO.getProducts() != null) {
            saveReqVO.setProducts(BeanUtils.toBean(updateReqVO.getProducts(), CrmContractSaveReqVO.Product.class));
        }
        contractService.updateContract(saveReqVO);
    }

    @Override
    public List<ErpSaleOrderCommonVO.Item> getContractProductListByContractId(Long crmContractId) {
        return contractService.getContractProductListByContractId(crmContractId);
    }

    @Override
    public CrmContractCommonVO getContract(Long id) {
        if (id == null) {
            return null;
        }
        // 注意：这里使用 getContractList 而不是 getContract，
        // 因为 getContract 带 CRM 数据权限校验，而 ERP 侧只需展示合同信息
        List<CrmContractCommonVO> contractList = getContractList(List.of(id));
        return CollUtil.isEmpty(contractList) ? null : contractList.get(0);
    }

    @Override
    public List<CrmContractCommonVO> getContractList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        List<CrmContractDO> contractList = contractService.getContractList(ids);
        return BeanUtils.toBean(contractList, CrmContractCommonVO.class);
    }

    @Override
    public void submitContract(Long id, Long userId) {
        contractService.submitContract(id, userId);
    }

    @Override
    public void updateContractAuditStatus(Long id, Integer auditStatus) {
        contractService.updateContractAuditStatusByAuditStatus(id, auditStatus);
    }

    @Override
    public void cancelContractAudit(Long id) {
        contractService.cancelContractAudit(id);
    }

    @Override
    public void updateContractTotalReceivablePrice(Long id, BigDecimal totalReceivablePrice) {
        contractService.updateContractTotalReceivablePrice(id, totalReceivablePrice);
    }

    @Override
    public void updateContractAmount(Long id, BigDecimal totalProductPrice, BigDecimal discountPercent,
                                     BigDecimal totalPrice) {
        contractService.updateContractAmount(id, totalProductPrice, discountPercent, totalPrice);
    }

}
