package com.lz.framework.common.biz.crm.contract;

import com.lz.framework.common.biz.crm.contract.dto.CrmContractCommonVO;
import com.lz.framework.common.biz.crm.contract.dto.CrmContractSaveCommonVO;
import com.lz.framework.common.biz.erp.sale.dto.ErpSaleOrderCommonVO;
import com.lz.framework.common.util.collection.CollectionUtils;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * CRM合同公共接口
 *
 * <p>合同与 ERP 销售订单为「同时创建、同时修改」的一体化数据，
 * 因此 ERP 侧需要通过本接口创建/更新合同时，一并维护对应的销售订单。
 *
 * @author YY
 * @date 2026/11/26
 */
public interface CrmContractCommonApi {

    /**
     * 创建合同（同时创建 ERP 销售订单）
     *
     * @param createReqVO 创建信息
     * @param userId      用户编号
     * @return 合同编号
     */
    Long createContract(CrmContractSaveCommonVO createReqVO, Long userId);

    /**
     * 更新合同（同时更新 ERP 销售订单）
     *
     * @param updateReqVO 更新信息
     */
    void updateContract(CrmContractSaveCommonVO updateReqVO);

    /**
     * 获得合同关联的销售订单项
     *
     * <p>合同与销售订单项（erp_sale_order_items）共用，通过 crm_contract_id 关联。
     *
     * @param crmContractId 合同编号
     * @return 销售订单项列表
     */
    List<ErpSaleOrderCommonVO.Item> getContractProductListByContractId(Long crmContractId);

    /**
     * 获得合同
     *
     * @param id 合同编号
     * @return 合同；不存在时返回 null
     */
    CrmContractCommonVO getContract(Long id);

    /**
     * 获得合同列表
     *
     * @param ids 合同编号集合
     * @return 合同列表
     */
    List<CrmContractCommonVO> getContractList(Collection<Long> ids);

    /**
     * 获得合同 Map
     *
     * @param ids 合同编号集合
     * @return 合同 Map，key 为合同编号
     */
    default Map<Long, CrmContractCommonVO> getContractMap(Collection<Long> ids) {
        return CollectionUtils.convertMap(getContractList(ids), CrmContractCommonVO::getId);
    }

    /**
     * 提交合同审批
     *
     * <p>合同与销售订单一体化，销售订单的审批统一走合同的审批流程。
     *
     * @param id     合同编号
     * @param userId 用户编号
     */
    void submitContract(Long id, Long userId);

    /**
     * 更新合同的审批状态
     *
     * <p>合同与销售订单一体化，销售订单审批通过/驳回时，同步更新合同的审批状态。
     *
     * @param id         合同编号
     * @param auditStatus 审批状态，取值参考 {@link CrmContractCommonVO#getAuditStatus()}
     */
    void updateContractAuditStatus(Long id, Integer auditStatus);

    /**
     * 合同反审批
     *
     * <p>审批状态回退到「未提交」。流程实例历史保留，不删除。
     *
     * @param id 合同编号
     */
    void cancelContractAudit(Long id);

    /**
     * 更新合同的已回款金额
     *
     * <p>合同与销售订单一体化，销售订单的已收金额变化时，需要同步到合同的已回款金额。
     *
     * @param id                   合同编号
     * @param totalReceivablePrice 已回款金额，单位：元
     */
    void updateContractTotalReceivablePrice(Long id, BigDecimal totalReceivablePrice);

    /**
     * 更新合同的金额
     *
     * <p>合同与销售订单一体化，销售订单的金额变化时，需要同步到合同的金额。
     *
     * @param id                合同编号
     * @param totalProductPrice 产品总金额，单位：元
     * @param discountPercent   整单折扣，百分比
     * @param totalPrice        合同金额，单位：元
     */
    void updateContractAmount(Long id, BigDecimal totalProductPrice, BigDecimal discountPercent,
                              BigDecimal totalPrice);

}
