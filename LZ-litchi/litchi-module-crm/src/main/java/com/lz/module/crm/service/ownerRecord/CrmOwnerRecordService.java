package com.lz.module.crm.service.ownerRecord;

import java.util.*;
import jakarta.validation.*;
import com.lz.module.crm.controller.admin.ownerRecord.vo.*;
import com.lz.module.crm.dal.dataobject.ownerRecord.CrmOwnerRecordDO;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.pojo.PageParam;

/**
 * CRM 负责人流转记录 Service 接口
 *
 * @author 荔枝软件
 */
public interface CrmOwnerRecordService {

    /**
     * 创建CRM 负责人流转记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createOwnerRecord(@Valid CrmOwnerRecordSaveReqVO createReqVO);

    /**
     * 更新CRM 负责人流转记录
     *
     * @param updateReqVO 更新信息
     */
    void updateOwnerRecord(@Valid CrmOwnerRecordSaveReqVO updateReqVO);

    /**
     * 删除CRM 负责人流转记录
     *
     * @param id 编号
     */
    void deleteOwnerRecord(Long id);

    /**
    * 批量删除CRM 负责人流转记录
    *
    * @param ids 编号
    */
    void deleteOwnerRecordListByIds(List<Long> ids);

    /**
     * 获得CRM 负责人流转记录
     *
     * @param id 编号
     * @return CRM 负责人流转记录
     */
    CrmOwnerRecordDO getOwnerRecord(Long id);

    /**
     * 获得CRM 负责人流转记录分页
     *
     * @param pageReqVO 分页查询
     * @return CRM 负责人流转记录分页
     */
    PageResult<CrmOwnerRecordDO> getOwnerRecordPage(CrmOwnerRecordPageReqVO pageReqVO);

    /**
     * 记录负责人流转（业务代码内部自动调用，无需走 create 接口）
     *
     * @param bizType          业务类型，见 CrmOwnerRecordBizTypeEnum
     * @param bizId            业务编号
     * @param actionType       动作类型，见 CrmOwnerRecordActionTypeEnum（1新增 2转移 3领取公海 4放入公海）
     * @param assignType       分配类型，见 CrmOwnerRecordAssignTypeEnum（1手动分配 2自动分配）
     * @param oldOwnerUserId   老负责人，新增时为 null
     * @param currentOwnerUserId 当前负责人（放入公海时可能是变更后的负责人）
     * @param remark           备注
     */
    void recordOwnerRecord(Integer bizType, Long bizId, Integer actionType, Integer assignType,
                           Long oldOwnerUserId, Long currentOwnerUserId, String remark);

    /** 获得负责人流转记录详情（VO，含业务名称与负责人姓名回显） */
    com.lz.module.crm.controller.admin.ownerRecord.vo.CrmOwnerRecordRespVO getOwnerRecordResp(Long id);

    /** 获得负责人流转记录分页（VO，含业务名称与负责人姓名回显，均为批量 IN 查询） */
    PageResult<com.lz.module.crm.controller.admin.ownerRecord.vo.CrmOwnerRecordRespVO> getOwnerRecordRespPage(CrmOwnerRecordPageReqVO pageReqVO);

    /** 获得负责人流转记录导出列表（VO，含业务名称与负责人姓名回显，均为批量 IN 查询） */
    java.util.List<com.lz.module.crm.controller.admin.ownerRecord.vo.CrmOwnerRecordExcelVO> getOwnerRecordExcelList(CrmOwnerRecordPageReqVO pageReqVO);


}