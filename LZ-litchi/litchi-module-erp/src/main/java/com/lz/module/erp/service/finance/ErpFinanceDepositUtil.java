package com.lz.module.erp.service.finance;

import cn.hutool.core.util.StrUtil;
import com.lz.framework.common.util.i18n.I18nUtils;
import com.lz.framework.common.util.string.StrUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * ERP 财务：定金抵扣计算工具
 *
 * <p>业务背景：销售订单 / 采购订单上可以约定「定金」。
 * 当订单下的出库单 / 入库单生成应收单 / 应付单时，这笔定金需要从应收总额中抵扣，
 * 客户 / 供应商实际需要支付（或收到）的现金就变少了。
 *
 * <p>抵扣规则（FIFO）：
 * <ol>
 *     <li>按业务单据（出库单 / 入库单）的创建顺序依次抵扣；</li>
 *     <li>同一业务单据下有多张应收单 / 应付单时，按应收单 / 应付单的创建顺序依次抵扣；</li>
 *     <li>每张单据最多抵扣到自己的金额为止。</li>
 * </ol>
 *
 * <p>守恒口径：Σ(实际金额) + Σ(已抵扣定金) = Σ(应收 / 应付总额)。
 *
 * <p>例如：订单定金 10000，出库单依次为 3000、3000、3000、3000。
 * 前 3 张应收单的实际金额为 0（被定金全额抵扣），第 4 张为 2000。
 *
 * <p>关于说明文案：抵扣结果写入应收单 / 应付单的 {@code actualPriceRemark} 字段
 * （实际金额说明），它与用户自己填写的 {@code remark} 完全无关，两者分开存放。
 *
 * @author 荔枝源码
 */
public class ErpFinanceDepositUtil {

    /**
     * 单据的「总额 / 实际金额 / 已抵扣定金」计算结果
     *
     * @param totalPrice   应收 / 应付总额（业务单据的金额）
     * @param actualPrice  实际应收 / 应付现金金额（扣除已抵扣定金后）
     * @param depositPrice 已抵扣的定金金额
     */
    public record AllocateResult(BigDecimal totalPrice, BigDecimal actualPrice, BigDecimal depositPrice) {
    }

    /**
     * 计算一张应收单 / 应付单的分摊结果
     *
     * @param itemTotalPrice 该单据的应收 / 应付总额
     * @param remainDeposit   剩余可抵扣的定金
     * @return 分摊结果
     */
    public static AllocateResult allocate(BigDecimal itemTotalPrice, BigDecimal remainDeposit) {
        BigDecimal total = itemTotalPrice == null ? BigDecimal.ZERO : itemTotalPrice;
        BigDecimal remain = remainDeposit == null ? BigDecimal.ZERO : remainDeposit;
        // 抵扣金额不能超过该单据自身的总额，也不能为负
        BigDecimal deposit = remain.min(total).max(BigDecimal.ZERO);
        return new AllocateResult(total, total.subtract(deposit), deposit);
    }

    /**
     * 生成「定金抵扣说明」的文案
     *
     * <p>例如：「应收总额 15000 元，已抵扣订单定金 10000 元，实际应收 5000 元」。
     *
     * <p>金额统一保留两位小数，避免出现「1000.000000 元」这样的长串小数。
     *
     * @param i18nKey     国际化键名
     * @param defaultMsg 默认文案（翻译缺失时的兜底），使用 {} 占位符
     * @param totalPrice  应收 / 应付总额
     * @param actualPrice 实际应收 / 应付现金金额
     * @return 说明文案；未发生定金抵扣时返回 null
     */
    public static String buildDepositRemark(String i18nKey, String defaultMsg,
                                            BigDecimal totalPrice, BigDecimal actualPrice) {
        BigDecimal total = totalPrice == null ? BigDecimal.ZERO : totalPrice;
        BigDecimal actual = actualPrice == null ? BigDecimal.ZERO : actualPrice;
        BigDecimal deposit = total.subtract(actual);
        // 没有发生定金抵扣，不需要生成说明
        if (deposit.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        String template = I18nUtils.getMessage(i18nKey, defaultMsg);
        if (StrUtil.isBlank(template)) {
            template = defaultMsg;
        }
        // 金额保留两位小数
        return StrUtils.format(template, formatAmount(total), formatAmount(deposit), formatAmount(actual));
    }

    /**
     * 格式化金额：保留两位小数
     *
     * <p>例如：1000.000000 -> 1000.00
     *
     * @param amount 金额
     * @return 格式化后的金额字符串
     */
    private static String formatAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

}