package com.lz.module.erp.dal.mysql.finance;

import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.enums.CommonWhetherEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayablePageReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import com.lz.module.erp.enums.finance.ErpFinancePayableBizTypeEnum;
import com.lz.module.erp.enums.finance.ErpFinanceTypeEnum;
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
 * 应付单 Mapper
 *
 * @author 荔枝软件
 */
@Mapper
public interface ErpFinancePayableMapper extends BaseMapperX<ErpFinancePayableDO> {

    default PageResult<ErpFinancePayableDO> selectPage(ErpFinancePayablePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpFinancePayableDO>()
                .likeIfPresent(ErpFinancePayableDO::getNo, reqVO.getNo())
                .eqIfPresent(ErpFinancePayableDO::getPaymentId, reqVO.getPaymentId())
                .eqIfPresent(ErpFinancePayableDO::getIsVerification, reqVO.getIsVerification())
                .eqIfPresent(ErpFinancePayableDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ErpFinancePayableDO::getSupplierId, reqVO.getSupplierId())
                .eqIfPresent(ErpFinancePayableDO::getBizType, reqVO.getBizType())
                .eqIfPresent(ErpFinancePayableDO::getBizNo, reqVO.getBizNo())
                .eqIfPresent(ErpFinancePayableDO::getType, reqVO.getType())
                .betweenIfPresent(ErpFinancePayableDO::getActualPrice, reqVO.getActualPrice())
                .betweenIfPresent(ErpFinancePayableDO::getCreateTime, reqVO.getCreateTime())
                .applyOrderDesc(reqVO, ErpFinancePayableDO::getId));
    }

    /**
     * 获得可核销的应付单列表
     *
     * <p>条件：已审批通过，且未被其他付款单核销（{@code payment_id IS NULL}）。
     *
     * @param supplierId 供应商编号，可为空表示不限
     * @param no         应付单号，模糊查询
     * @param paymentId  已绑定的付款单编号，为空表示不限。
     *                   不为空时，该付款单已绑定的应付单也会返回，
     *                   用于编辑付款单时回显勾选状态
     * @return 应付单列表
     */
    default List<ErpFinancePayableDO> selectListBySupplierIdAndUnVerification(Long supplierId, String no,
                                                                                Long paymentId) {
        return selectList(new LambdaQueryWrapperX<ErpFinancePayableDO>()
                .eqIfPresent( ErpFinancePayableDO::getSupplierId, supplierId)
                .likeIfPresent(ErpFinancePayableDO::getNo, no)
                .and(wrapper -> {
                    // 未绑定付款单的应付单，可被绑定
                    wrapper.eq(ErpFinancePayableDO::getIsBind, CommonWhetherEnum.WHETHER_0.getStatus());
                    if (paymentId != null) {
                        // 已绑定到当前付款单的应付单（编辑场景），允许继续保留
                        wrapper.or().eq(ErpFinancePayableDO::getPaymentId, paymentId);
                    }
                })
                .eq(ErpFinancePayableDO::getStatus,
                        CommonAuditStatusEnum.APPROVE.getStatus()));
    }

    /**
     * 获得指定业务单据绑定的应付单列表
     *
     * <p>注意：业务单据与应付单是「一对多」的关系，
     * 一个采购订单可以绑定多个应付单（例如按批次付款）。
     *
     * @param bizType 业务类型
     * @param bizId   业务编号
     * @return 应付单列表
     */
    default List<ErpFinancePayableDO> selectListByBizTypeAndBizId(Integer bizType, Long bizId) {
        return selectList(new LambdaQueryWrapper<ErpFinancePayableDO>()
                .eq(ErpFinancePayableDO::getBizType, bizType)
                .eq(ErpFinancePayableDO::getBizId, bizId));
    }

    /**
     * 获得指定业务类型下多个业务单据的应付单列表（统一 in 查询，避免逐单查询）
     *
     * @param bizType 业务类型
     * @param bizIds  业务编号集合
     * @return 应付单列表
     */
    default List<ErpFinancePayableDO> selectListByBizTypeAndBizIds(Integer bizType, Collection<Long> bizIds) {
        if (CollUtil.isEmpty(bizIds)) {
            return Collections.emptyList();
        }
        List<ErpFinancePayableDO> result = new ArrayList<>();
        for (List<Long> batch : CollUtil.split(bizIds, IN_BATCH_SIZE)) {
            result.addAll(selectList(new LambdaQueryWrapper<ErpFinancePayableDO>()
                    .eq(ErpFinancePayableDO::getBizType, bizType)
                    .in(ErpFinancePayableDO::getBizId, batch)));
        }
        return result;
    }

    /**
     * 获得指定订单下「定金」应付单列表
     *
     * <p>条件：业务类型 = 采购订单，类型 = 定金，且已审核通过。
     *
     * <p>说明：只有审核通过的定金才能参与抵扣；未审核通过的定金不算数。
     * 一个订单可能存在多笔定金（例如分批支付定金），需要全部累加。
     *
     * @param orderId 采购订单编号
     * @return 定金应付单列表
     */
    default List<ErpFinancePayableDO> selectListByOrderDeposit(Long orderId) {
        return selectList(new LambdaQueryWrapper<ErpFinancePayableDO>()
                .eq(ErpFinancePayableDO::getBizType, ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus())
                .eq(ErpFinancePayableDO::getBizId, orderId)
                .eq(ErpFinancePayableDO::getType, ErpFinanceTypeEnum.TYPE_2.getStatus())
                .eq(ErpFinancePayableDO::getStatus, CommonAuditStatusEnum.APPROVE.getStatus()));
    }

    /**
     * 获得未绑定业务单据的应付单列表
     *
     * @param supplierId 供应商编号，可为空表示不限供应商
     * @param no         应付单号，模糊查询，可为空
     * @param ids        需要排除的应付单编号
    * @return 应付单列表
     */
    default List<ErpFinancePayableDO> selectListBySupplierIdAndUnBind(Long supplierId, String no, List<Long> ids) {
        return selectList(new LambdaQueryWrapperX<ErpFinancePayableDO>()
                .eqIfPresent( ErpFinancePayableDO::getSupplierId, supplierId)
                .likeIfPresent(ErpFinancePayableDO::getNo, no)
                .isNull(ErpFinancePayableDO::getBizId)
                .notIn(!ids.isEmpty(), ErpFinancePayableDO::getId, ids)
                .eq(ErpFinancePayableDO::getStatus,
                        com.lz.framework.common.enums.CommonAuditStatusEnum.APPROVE.getStatus()));
    }

    /**
     * 更新应付单的状态（带状态校验）
     *
     * @param id        编号
     * @param status    当前状态
     * @param updateObj 更新对象
     * @return 影响行数
     */
    default int updateByIdAndStatus(Long id, Integer status, ErpFinancePayableDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<ErpFinancePayableDO>()
                .eq(ErpFinancePayableDO::getId, id).eq(ErpFinancePayableDO::getStatus, status));
    }

    /**
     * 获得指定付款单绑定的应付单列表
     *
     * <p>绑定关系记录在应付单的 {@code paymentId} 上。
     *
     * @param paymentId 付款单编号
     * @return 应付单列表
     */
    default List<ErpFinancePayableDO> selectListByPaymentId(Long paymentId) {
        return selectList(ErpFinancePayableDO::getPaymentId, paymentId);
    }

    /**
     * 获得指定付款单绑定的应付单列表
     *
     * @param paymentIds 付款单编号数组
     * @return 应付单列表
     */
    default List<ErpFinancePayableDO> selectListByPaymentIds(Collection<Long> paymentIds) {
        return selectList(ErpFinancePayableDO::getPaymentId, paymentIds);
    }

    /**
     * 获得指定业务单据的实际应付金额之和
     *
     * <p>用于回写采购入库单的已支付金额。
     *
     * <p>注意：这里统计的是「实际应付金额」（{@code actual_price}），
     * 也就是扣除订单定金抵扣部分之后，真正需要付出去的钱。
     * 只统计已核销（is_verification = 1）的应付单。
     *
     * @param bizType 业务类型
     * @param bizId   业务编号
     * @return 实际应付金额之和
     */
    default BigDecimal selectActualPriceSumByBizTypeAndBizId(Integer bizType, Long bizId) {
        // SQL sum 查询
        List<Map<String, Object>> result = selectMaps(new QueryWrapper<ErpFinancePayableDO>()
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
     * 获得应付单号
     *
     * @param no 应付单号
     * @return 应付单
     */
    default ErpFinancePayableDO selectByNo(String no) {
        return selectOne(ErpFinancePayableDO::getNo, no);
    }

    /**
     * 解除应付单的业务绑定
     *
     * <p>注意：{@code updateById} 会忽略 null 字段，因此解绑需要用 {@code set} 显式置空。
     *
     * @param id 应付单编号
     */
    default int unbindBiz(Long id) {
        return update(null, new LambdaUpdateWrapper<ErpFinancePayableDO>()
                .eq(ErpFinancePayableDO::getId, id)
                .set(ErpFinancePayableDO::getBizType, null)
                .set(ErpFinancePayableDO::getBizId, null)
                .set(ErpFinancePayableDO::getBizNo, null));
    }

    /**
     * 解除应付单与付款单的绑定
     *
     * <p>注意：{@code updateById} 会忽略 null 字段，因此解绑需要用 {@code set} 显式置空。
     *
     * @param id 应付单编号
     */
    default int unbindPayment(Long id) {
        return update(null, new LambdaUpdateWrapper<ErpFinancePayableDO>()
                .eq(ErpFinancePayableDO::getId, id)
                .set(ErpFinancePayableDO::getPaymentId, null)
                .set(ErpFinancePayableDO::getIsBind, CommonWhetherEnum.WHETHER_0.getStatus())
                // 同时清空「是否核销」标记，
                // 否则解绑后重新绑定时，会残留上一次的核销状态
                .set(ErpFinancePayableDO::getIsVerification, CommonWhetherEnum.WHETHER_0.getStatus()));
    }

    /**
     * 取消应付单的核销
     *
     * <p>注意：只取消「核销」标记，绑定关系（{@code paymentId}、{@code isBind}）保持不变，
     * 这样反审批后，付款单草稿上仍然绑定着该应付单。
     *
     * @param id 应付单编号
     */
    default int unVerification(Long id) {
        return update(null, new LambdaUpdateWrapper<ErpFinancePayableDO>()
                .eq(ErpFinancePayableDO::getId, id)
                .set(ErpFinancePayableDO::getIsVerification, CommonWhetherEnum.WHETHER_0.getStatus()));
    }

    /**
     * 核销应付单
     *
     * <p>核销是「全额」动作：应付单的实际应付金额（{@code actual_price}）
     * 一次性计入业务单据的已付金额，所以只需要把「是否核销」置为「是」。
     *
     * @param id 应付单编号
     * @return 影响行数
     */
    default int verification(Long id) {
        return update(null, new LambdaUpdateWrapper<ErpFinancePayableDO>()
                .eq(ErpFinancePayableDO::getId, id)
                .set(ErpFinancePayableDO::getIsVerification, CommonWhetherEnum.WHETHER_1.getStatus()));
    }

    /**
     * 获得指定供应商「待核销」的应付单列表（按未核销金额 &gt; 0 过滤）
     *
     * <p>用于「一键核销」页面：只列出还有余额需要核销的应付单。
     *
     * @param supplierId 供应商编号，可为空表示不限供应商
     * @param no         应付单号，模糊查询，可为空
     * @return 应付单列表
     */
    default List<ErpFinancePayableDO> selectListBySupplierIdAndUnverifiedPrice(Long supplierId, String no) {
        return selectList(new LambdaQueryWrapperX<ErpFinancePayableDO>()
                .eqIfPresent(ErpFinancePayableDO::getSupplierId, supplierId)
                .likeIfPresent(ErpFinancePayableDO::getNo, no)
                .gt(ErpFinancePayableDO::getActualPrice, BigDecimal.ZERO)
                .eq(ErpFinancePayableDO::getStatus,
                        CommonAuditStatusEnum.APPROVE.getStatus()));
    }

}
