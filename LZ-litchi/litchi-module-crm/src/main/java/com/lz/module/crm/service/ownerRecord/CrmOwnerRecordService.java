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


}