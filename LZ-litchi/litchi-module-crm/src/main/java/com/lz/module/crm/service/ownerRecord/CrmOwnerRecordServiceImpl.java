package com.lz.module.crm.service.ownerRecord;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import com.lz.module.crm.controller.admin.ownerRecord.vo.*;
import com.lz.module.crm.dal.dataobject.ownerRecord.CrmOwnerRecordDO;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.util.object.BeanUtils;

import com.lz.module.crm.dal.mysql.ownerRecord.CrmOwnerRecordMapper;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.convertList;
import static com.lz.framework.common.util.collection.CollectionUtils.diffList;
import static com.lz.module.crm.enums.ErrorCodeConstants.*;

/**
 * CRM 负责人流转记录 Service 实现类
 *
 * @author 荔枝软件
 */
@Service
@Validated
public class CrmOwnerRecordServiceImpl implements CrmOwnerRecordService {

    @Resource
    private CrmOwnerRecordMapper ownerRecordMapper;

    @Override
    public Long createOwnerRecord(CrmOwnerRecordSaveReqVO createReqVO) {
        // 插入
        CrmOwnerRecordDO ownerRecord = BeanUtils.toBean(createReqVO, CrmOwnerRecordDO.class);
        ownerRecordMapper.insert(ownerRecord);

        // 返回
        return ownerRecord.getId();
    }

    @Override
    public void updateOwnerRecord(CrmOwnerRecordSaveReqVO updateReqVO) {
        // 校验存在
        validateOwnerRecordExists(updateReqVO.getId());
        // 更新
        CrmOwnerRecordDO updateObj = BeanUtils.toBean(updateReqVO, CrmOwnerRecordDO.class);
        ownerRecordMapper.updateById(updateObj);
    }

    @Override
    public void deleteOwnerRecord(Long id) {
        // 校验存在
        validateOwnerRecordExists(id);
        // 删除
        ownerRecordMapper.deleteById(id);
    }

    @Override
        public void deleteOwnerRecordListByIds(List<Long> ids) {
        // 删除
        ownerRecordMapper.deleteByIds(ids);
        }


    private CrmOwnerRecordDO validateOwnerRecordExists(Long id) {
        CrmOwnerRecordDO ownerRecord =ownerRecordMapper.selectById(id);
        if (ownerRecord == null) {
            throw exception(OWNER_RECORD_NOT_EXISTS);
        }
        return ownerRecord;
    }

    @Override
    public CrmOwnerRecordDO getOwnerRecord(Long id) {
        return ownerRecordMapper.selectById(id);
    }

    @Override
    public PageResult<CrmOwnerRecordDO> getOwnerRecordPage(CrmOwnerRecordPageReqVO pageReqVO) {
        return ownerRecordMapper.selectPage(pageReqVO);
    }


}
