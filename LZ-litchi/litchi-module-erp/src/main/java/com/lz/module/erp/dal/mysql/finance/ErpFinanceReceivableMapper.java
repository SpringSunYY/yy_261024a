package com.lz.module.erp.dal.mysql.finance;

import com.lz.framework.common.enums.CommonWhetherEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivablePageReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.module.erp.enums.finance.ErpFinanceReceivableBizTypeEnum;
import com.lz.module.erp.enums.finance.ErpFinanceTypeEnum;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 应收单 Mapper
 *
 * @author 荔枝软件
 */
@Mapper
public interface ErpFinanceReceivableMapper extends BaseMapperX<ErpFinanceReceivableDO> {

    default PageResult<ErpFinanceReceivableDO> selectPage(ErpFinanceReceivablePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpFinanceReceivableDO>()
                .likeIfPresent(ErpFinanceReceivableDO::getNo, reqVO.getNo())
                .eqIfPresent(ErpFinanceReceivableDO::getReceiptId, reqVO.getReceiptId())
                .eqIfPresent(ErpFinanceReceivableDO::getIsVerification, reqVO.getIsVerification())
                .eqIfPresent(ErpFinanceReceivableDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ErpFinanceReceivableDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(ErpFinanceReceivableDO::getBizType, reqVO.getBizType())
                .eqIfPresent(ErpFinanceReceivableDO::getBizNo, reqVO.getBizNo())
                .eqIfPresent(ErpFinanceReceivableDO::getType, reqVO.getType())
                .betweenIfPresent(ErpFinanceReceivableDO::getActualPrice, reqVO.getActualPrice())
                .betweenIfPresent(ErpFinanceReceivableDO::getCreateTime, reqVO.getCreateTime())
                .applyOrderDesc(reqVO, ErpFinanceReceivableDO::getId));
    }

    /**
     * 获得指定客户「待核销」的应收单列表
     *
     * <p>待核销 = 已审核通过，且未核销金额大于 0。
     *
     * <p>注意：这里不能用 {@code is_verification} 判断，因为手工事核销支持
     * 「部分核销」（例如定金 2 万核销掉一张 10 万的应收单），
     * 此时该应收单仍未核销完毕，但不能再重复绑定。
     *
     * @param customerId 客户编号，可为空表示不限客户
     * @param no         应收单号，模糊查询，可为空
     * @param receiptId  已绑定的收款单编号，可为空。
     *                   不为空时，该收款单已绑定的应收单也会返回，
     *                   用于编辑收款单时回显勾选状态
     * @return 应收单列表
     */
    default List<ErpFinanceReceivableDO> selectListByCustomerIdAndUnVerification(Long customerId, String no,
                                                                                  Long receiptId) {
        return selectList(new LambdaQueryWrapperX<ErpFinanceReceivableDO>()
                .eq(customerId != null, ErpFinanceReceivableDO::getCustomerId, customerId)
                .likeIfPresent(ErpFinanceReceivableDO::getNo, no)
                .and(wrapper -> {
                    // 未绑定收款单的应收单，可被绑定
                    wrapper.eq(ErpFinanceReceivableDO::getIsBind, CommonWhetherEnum.WHETHER_0.getStatus());
                    if (receiptId != null) {
                        // 已绑定到当前收款单的应收单（编辑场景），允许继续保留
                        wrapper.or().eq(ErpFinanceReceivableDO::getReceiptId, receiptId);
                    }
                })
                .eq(ErpFinanceReceivableDO::getStatus,
                        com.lz.framework.common.enums.CommonAuditStatusEnum.APPROVE.getStatus()));
    }

    /**
     * 获得指定客户「待核销」的应收单列表（按未核销金额 &gt; 0 过滤）
     *
     * <p>用于「一键核销」页面：只列出还有余额需要核销的应收单。
     *
     * @param customerId 客户编号，可为空表示不限客户
     * @param no         应收单号，模糊查询，可为空
     * @return 应收单列表
     */
    default List<ErpFinanceReceivableDO> selectListByCustomerIdAndUnverifiedPrice(Long customerId, String no) {
        return selectList(new LambdaQueryWrapperX<ErpFinanceReceivableDO>()
                .eq(customerId != null, ErpFinanceReceivableDO::getCustomerId, customerId)
                .likeIfPresent(ErpFinanceReceivableDO::getNo, no)
                .gt(ErpFinanceReceivableDO::getActualPrice, BigDecimal.ZERO)
                .eq(ErpFinanceReceivableDO::getStatus,
                        com.lz.framework.common.enums.CommonAuditStatusEnum.APPROVE.getStatus()));
    }

    /**
     * 获得指定客户的「未绑定业务」应收单列表
     *
     * @param customerId 客户编号，可为空表示不限客户
     * @param no         应收单号，模糊查询，可为空
     * @return 应收单列表
     */
    default List<ErpFinanceReceivableDO> selectListByCustomerIdAndBizIdIsNull(Long customerId, String no) {
        return selectList(new LambdaQueryWrapperX<ErpFinanceReceivableDO>()
                .eq(customerId != null, ErpFinanceReceivableDO::getCustomerId, customerId)
                .likeIfPresent(ErpFinanceReceivableDO::getNo, no)
                .isNull(ErpFinanceReceivableDO::getBizId)
                .eq(ErpFinanceReceivableDO::getStatus,
                        com.lz.framework.common.enums.CommonAuditStatusEnum.APPROVE.getStatus()));
    }

    /**
     * 获得指定业务单据绑定的应收单列表
     *
     * <p>注意：业务单据与应收单是「一对多」的关系，
     * 一个销售订单可以绑定多个应收单（例如按批次收款）。
     *
     * @param bizType 业务类型
     * @param bizId   业务编号
     * @return 应收单列表
     */
    default List<ErpFinanceReceivableDO> selectListByBizTypeAndBizId(Integer bizType, Long bizId) {
        return selectList(new LambdaQueryWrapper<ErpFinanceReceivableDO>()
                .eq(ErpFinanceReceivableDO::getBizType, bizType)
                .eq(ErpFinanceReceivableDO::getBizId, bizId));
    }

    /**
     * 获得指定业务类型下多个业务单据的应收单列表（统一 in 查询，避免逐单查询）
     *
     * @param bizType 业务类型
     * @param bizIds  业务编号集合
     * @return 应收单列表
     */
    default List<ErpFinanceReceivableDO> selectListByBizTypeAndBizIds(Integer bizType, Collection<Long> bizIds) {
        if (CollUtil.isEmpty(bizIds)) {
            return Collections.emptyList();
        }
        List<ErpFinanceReceivableDO> result = new ArrayList<>();
        for (List<Long> batch : CollUtil.split(bizIds, IN_BATCH_SIZE)) {
            result.addAll(selectList(new LambdaQueryWrapper<ErpFinanceReceivableDO>()
                    .eq(ErpFinanceReceivableDO::getBizType, bizType)
                    .in(ErpFinanceReceivableDO::getBizId, batch)));
        }
        return result;
    }

    /**
     * 获得指定订单下「定金」应收单列表
     *
     * <p>条件：业务类型 = 销售订单，类型 = 定金，且已审核通过。
     *
     * <p>说明：只有审核通过的定金才能参与抵扣；未审核通过的定金不算数。
     * 一个订单可能存在多笔定金（例如分批支付定金），需要全部累加。
     *
     * @param orderId 销售订单编号
     * @return 定金应收单列表
     */
    default List<ErpFinanceReceivableDO> selectListByOrderDeposit(Long orderId) {
        return selectList(new LambdaQueryWrapper<ErpFinanceReceivableDO>()
                .eq(ErpFinanceReceivableDO::getBizType, ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus())
                .eq(ErpFinanceReceivableDO::getBizId, orderId)
                .eq(ErpFinanceReceivableDO::getType, ErpFinanceTypeEnum.TYPE_2.getStatus())
                .eq(ErpFinanceReceivableDO::getStatus,
                        com.lz.framework.common.enums.CommonAuditStatusEnum.APPROVE.getStatus()));
    }

    /**
     * 获得未绑定业务单据的应收单列表
     *
     * @param customerId 客户编号，可为空表示不限客户
     * @param no         应收单号，模糊查询，可为空
     * @param ids        需要排除的应收单编号
     * @return 应收单列表
     */
    default List<ErpFinanceReceivableDO> selectListByCustomerIdAndUnBind(Long customerId, String no, List<Long> ids) {
        return selectList(new LambdaQueryWrapperX<ErpFinanceReceivableDO>()
                .eq(customerId != null, ErpFinanceReceivableDO::getCustomerId, customerId)
                .likeIfPresent(ErpFinanceReceivableDO::getNo, no)
                .isNull(ErpFinanceReceivableDO::getBizId)
                .notIn(!ids.isEmpty(), ErpFinanceReceivableDO::getId, ids)
                .eq(ErpFinanceReceivableDO::getStatus,
                        com.lz.framework.common.enums.CommonAuditStatusEnum.APPROVE.getStatus()));
    }

    /**
     * 更新应收单的状态（带状态校验）
     *
     * @param id        编号
     * @param status    当前状态
     * @param updateObj 更新对象
     * @return 影响行数
     */
    default int updateByIdAndStatus(Long id, Integer status, ErpFinanceReceivableDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<ErpFinanceReceivableDO>()
                .eq(ErpFinanceReceivableDO::getId, id).eq(ErpFinanceReceivableDO::getStatus, status));
    }

    /**
     * 获得指定收款单绑定的应收单列表
     *
     * <p>绑定关系记录在应收单的 {@code receiptId} 上。
     *
     * @param receiptId 收款单编号
     * @return 应收单列表
     */
    default List<ErpFinanceReceivableDO> selectListByReceiptId(Long receiptId) {
        return selectList(ErpFinanceReceivableDO::getReceiptId, receiptId);
    }

    /**
     * 获得指定收款单绑定的应收单列表
     *
     * @param receiptIds 收款单编号数组
     * @return 应收单列表
     */
    default List<ErpFinanceReceivableDO> selectListByReceiptIds(Collection<Long> receiptIds) {
        return selectList(ErpFinanceReceivableDO::getReceiptId, receiptIds);
    }

    /**
     * 获得指定业务单据的实际应收金额之和
     *
     * <p>用于回写销售出库单的已收款金额。
     *
     * <p>注意：这里统计的是「实际应收金额」（{@code actual_price}），
     * 也就是扣除订单定金抵扣部分之后，真正收到的钱。
     * 只统计已核销（is_verification = 1）的应收单。
     *
     * @param bizType 业务类型
     * @param bizId   业务编号
     * @return 实际应收金额之和
     */
    default BigDecimal selectActualPriceSumByBizTypeAndBizId(Integer bizType, Long bizId) {
        // SQL sum 查询
        List<Map<String, Object>> result = selectMaps(new QueryWrapper<ErpFinanceReceivableDO>()
                .select("SUM(actual_price) AS totalPriceSum")
                .eq("biz_type", bizType)
                .eq("biz_id", bizId)
                .eq("is_verification", CommonWhetherEnum.WHETHER_1.getStatus()));
        // 获得数量
        if (CollUtil.isEmpty(result)) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(MapUtil.getDouble(result.get(0), "totalPriceSum", 0D));
    }

    /**
     * 获得应收单号
     *
     * @param no 应收单号
     * @return 应收单
     */
    default ErpFinanceReceivableDO selectByNo(String no) {
        return selectOne(ErpFinanceReceivableDO::getNo, no);
    }

    /**
     * 解除应收单的业务绑定
     *
     * <p>注意：{@code updateById} 会忽略 null 字段，因此解绑需要用 {@code set} 显式置空。
     *
     * @param id 应收单编号
     */
    default int unbindBiz(Long id) {
        return update(null, new LambdaUpdateWrapper<ErpFinanceReceivableDO>()
                .eq(ErpFinanceReceivableDO::getId, id)
                .set(ErpFinanceReceivableDO::getBizType, null)
                .set(ErpFinanceReceivableDO::getBizId, null)
                .set(ErpFinanceReceivableDO::getBizNo, null));
    }

    /**
     * 解除应收单与收款单的绑定
     *
     * <p>注意：{@code updateById} 会忽略 null 字段，因此解绑需要用 {@code set} 显式置空。
     *
     * @param id 应收单编号
     */
    default int unbindReceipt(Long id) {
        return update(null, new LambdaUpdateWrapper<ErpFinanceReceivableDO>()
                .eq(ErpFinanceReceivableDO::getId, id)
                .set(ErpFinanceReceivableDO::getReceiptId, null)
                .set(ErpFinanceReceivableDO::getIsBind, CommonWhetherEnum.WHETHER_0.getStatus())
                // 同时清空「是否核销」标记，
                // 否则解绑后重新绑定时，会残留上一次的核销状态
                .set(ErpFinanceReceivableDO::getIsVerification, CommonWhetherEnum.WHETHER_0.getStatus()));
    }

    /**
     * 取消应收单的核销
     *
     * <p>注意：只取消「核销」标记，绑定关系（{@code receiptId}、{@code isBind}）保持不变，
     * 这样反审批后，收款单草稿上仍然绑定着该应收单。
     *
     * @param id 应收单编号
     */
    default int unVerification(Long id) {
        return update(null, new LambdaUpdateWrapper<ErpFinanceReceivableDO>()
                .eq(ErpFinanceReceivableDO::getId, id)
                .set(ErpFinanceReceivableDO::getIsVerification, CommonWhetherEnum.WHETHER_0.getStatus()));
    }

    /**
     * 核销应收单
     *
     * <p>核销是「全额」动作：应收单的实际应收金额（{@code actual_price}）
     * 一次性计入业务单据的已收金额，所以只需要把「是否核销」置为「是」。
     *
     * @param id 应收单编号
     * @return 影响行数
     */
    default int verification(Long id) {
        return update(null, new LambdaUpdateWrapper<ErpFinanceReceivableDO>()
                .eq(ErpFinanceReceivableDO::getId, id)
                .set(ErpFinanceReceivableDO::getIsVerification, CommonWhetherEnum.WHETHER_1.getStatus()));
    }

}
