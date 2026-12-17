package com.lz.module.crm.service.customer;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.crm.controller.admin.customer.vo.customer.*;
import com.lz.module.crm.dal.dataobject.customer.CrmCustomerDO;
import com.lz.module.crm.service.customer.bo.CrmCustomerCreateReqBO;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static com.lz.framework.common.util.collection.CollectionUtils.convertMap;

/**
 * 客户 Service 接口
 *
 * @author Wanwan
 */
public interface CrmCustomerService {

    /**
     * 创建客户
     *
     * @param createReqVO 创建信息
     * @param userId      用户编号
     * @return 编号
     */
    Long createCustomer(@Valid CrmCustomerSaveReqVO createReqVO, Long userId);

    /**
     * 更新客户
     *
     * @param updateReqVO 更新信息
     */
    void updateCustomer(@Valid CrmCustomerSaveReqVO updateReqVO);

    /**
     * 更新客户的跟进状态
     *
     * @param id         编号
     * @param dealStatus 跟进状态
     */
    void updateCustomerDealStatus(Long id, Boolean dealStatus);

    /**
     * 更新客户的初次成交时间
     *
     * @param id                 编号
     * @param firstTransactionTime 初次成交时间
     */
    void updateCustomerFirstTransactionTime(Long id, LocalDateTime firstTransactionTime);

    /**
     * 更新客户相关的跟进信息
     *
     * @param id                 编号
     * @param contactNextTime    下次联系时间
     * @param contactLastContent 最后联系内容
     */
    void updateCustomerFollowUp(Long id, LocalDateTime contactNextTime, String contactLastContent);

    /**
     * 处理客户「连续联系不上」的后果
     *
     * <p>根据自动分配规则中的「放入公海额度」与「下一个用户额度」处理：
     * <ol>
     *     <li>总的连续失败次数达到「放入公海额度」时，将客户放入公海（负责人保持不变）；</li>
     *     <li>否则，当前负责人任期内连续失败次数达到「下一个用户额度」时，将客户转交给下一个用户作为负责人。</li>
     * </ol>
     *
     * <p>两个额度都为 0 时不做任何处理；自动分配规则未开启时同样不做任何处理。
     *
     * @param id             客户编号
     * @param totalFailCount 总的连续联系不上的次数（用于判断「放入公海额度」）
     * @param ownerFailCount 当前负责人任期内连续联系不上的次数（用于判断「下一个用户额度」）
     */
    void handleCustomerFollowUpFail(Long id, int totalFailCount, int ownerFailCount);

    /**
     * 删除客户
     *
     * @param id 编号
     */
    void deleteCustomer(Long id);

    /**
     * 获得客户
     *
     * @param id 编号
     * @return 客户
     */
    CrmCustomerDO getCustomer(Long id);

    /**
     * 获得客户列表
     *
     * @param ids 客户编号数组
     * @return 客户列表
     * @author ljlleo
     */
    List<CrmCustomerDO> getCustomerList(Collection<Long> ids);

    /**
     * 获得客户 Map
     *
     * @param ids 客户编号数组
     * @return 客户 Map
     */
    default Map<Long, CrmCustomerDO> getCustomerMap(Collection<Long> ids) {
        return convertMap(getCustomerList(ids), CrmCustomerDO::getId);
    }

    /**
     * 获得客户分页
     *
     * @param pageReqVO 分页查询
     * @param userId    用户编号
     * @return 客户分页
     */
    PageResult<CrmCustomerDO> getCustomerPage(CrmCustomerPageReqVO pageReqVO, Long userId);

    /**
     * 获得客户分页（下拉选择器专用）
     *
     * <p>业务管理员可查询全部客户；普通用户仅可查询自己负责或拥有写权限的客户。
     * 不走通用分页的场景权限过滤，避免精简选择器拿不到已授权客户。
     */
    PageResult<CrmCustomerDO> getCustomerSimplePage(CrmCustomerPageReqVO pageReqVO, Long userId);

    /**
     * 客户查重分页：按手机号 / 客户名称查询，【不受数据权限限制】
     *
     * @param pageReqVO 分页查询
     * @return 客户分页
     */
    PageResult<CrmCustomerDO> getDuplicateCustomerPage(CrmCustomerPageReqVO pageReqVO);

    /**
     * 根据手机号获得客户（用于手机号唯一性校验），【不受数据权限限制】
     *
     * @param mobile    手机号
     * @param excludeId 需要排除的客户编号（修改场景，排除自身），为空时不排除
     * @return 客户；不存在时返回 null
     */
    CrmCustomerDO getCustomerByMobile(String mobile, Long excludeId);

    /**
     * 获得放入公海提醒的客户分页
     *
     * @param pageVO 分页查询
     * @param userId 用户编号
     * @return 客户分页
     */
    PageResult<CrmCustomerDO> getPutPoolRemindCustomerPage(CrmCustomerPageReqVO pageVO, Long userId);

    /**
     * 获得待进入公海的客户数量
     *
     * @param userId 用户编号
     * @return 提醒数量
     */
    Long getPutPoolRemindCustomerCount(Long userId);

    /**
     * 获得今日需联系客户数量
     *
     * @param userId 用户编号
     * @return 提醒数量
     */
    Long getTodayContactCustomerCount(Long userId);

    /**
     * 获得分配给我的客户数量
     *
     * @param userId 用户编号
     * @return 提醒数量
     */
    Long getFollowCustomerCount(Long userId);

    /**
     * 校验客户是否存在
     *
     * @param id 编号
     */
    void validateCustomer(Long id);

    /**
     * 客户转移
     *
     * @param reqVO  请求
     * @param userId 用户编号
     */
    void transferCustomer(CrmCustomerTransferReqVO reqVO, Long userId);

    /**
     * 锁定/解锁客户
     *
     * @param lockReqVO 更新信息
     * @param userId    用户编号
     */
    void lockCustomer(@Valid CrmCustomerLockReqVO lockReqVO, Long userId);

    /**
     * 创建客户
     *
     * @param customerCreateReq 请求信息
     * @param userId            用户编号
     * @return 客户列表
     */
    Long createCustomer(CrmCustomerCreateReqBO customerCreateReq, Long userId);

    /**
     * 批量导入客户
     *
     * @param importCustomers 导入客户列表
     * @param importReqVO     请求
     * @return 导入结果
     */
    CrmCustomerImportRespVO importCustomerList(List<CrmCustomerImportExcelVO> importCustomers, CrmCustomerImportReqVO importReqVO);

    // ==================== 公海相关操作 ====================

    /**
     * 客户放入公海
     *
     * @param id 客户编号
     */
    void putCustomerPool(Long id);

    /**
     * 领取 / 分配公海客户
     *
     * @param ids         要领取的客户编号数组
     * @param ownerUserId 负责人
     * @param isReceive   是/否领取；true - 领取；false - 分配
     */
    void receiveCustomer(List<Long> ids, Long ownerUserId, Boolean isReceive);

    /**
     * 分配公海客户给负责人
     *
     * <p>与 {@link #receiveCustomer} 的区别：负责人可以为空，此时走自动分配规则
     * （触发动作 = 公海分配），每个客户单独计算出各自的负责人。
     *
     * @param ids         要分配的客户编号数组
     * @param ownerUserId 负责人，为空时走自动分配规则
     */
    void distributeCustomer(List<Long> ids, Long ownerUserId);

    /**
     * 【系统】客户自动掉入公海
     *
     * @return 掉入公海数量
     */
    int autoPutCustomerPool();

}
