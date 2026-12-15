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
import com.lz.module.crm.dal.mysql.customer.CrmCustomerMapper;
import com.lz.module.crm.dal.mysql.contact.CrmContactMapper;
import com.lz.module.crm.dal.mysql.business.CrmBusinessMapper;
import com.lz.module.crm.dal.mysql.contract.CrmContractMapper;
import com.lz.module.crm.dal.mysql.clue.CrmClueMapper;
import com.lz.module.crm.dal.dataobject.customer.CrmCustomerDO;
import com.lz.module.crm.dal.dataobject.contact.CrmContactDO;
import com.lz.module.crm.dal.dataobject.business.CrmBusinessDO;
import com.lz.module.crm.dal.dataobject.contract.CrmContractDO;
import com.lz.module.crm.dal.dataobject.clue.CrmClueDO;
import com.lz.module.crm.enums.ownerRecord.CrmOwnerRecordBizTypeEnum;
import com.lz.module.system.api.user.AdminUserApi;
import com.lz.module.system.api.user.dto.AdminUserRespDTO;
import java.util.stream.Collectors;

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
    @Resource
    private CrmCustomerMapper customerMapper;
    @Resource
    private CrmContactMapper contactMapper;
    @Resource
    private CrmBusinessMapper businessMapper;
    @Resource
    private CrmContractMapper contractMapper;
    @Resource
    private CrmClueMapper clueMapper;
    @Resource
    private AdminUserApi adminUserApi;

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

    @Override
    public void recordOwnerRecord(Integer bizType, Long bizId, Integer actionType, Integer assignType,
                                  Long oldOwnerUserId, Long currentOwnerUserId, String remark) {
        if (bizId == null) {
            return;
        }
        CrmOwnerRecordDO record = CrmOwnerRecordDO.builder()
                .bizType(bizType).bizId(bizId).actionType(actionType).assignType(assignType)
                .oldOwnerUserId(oldOwnerUserId).currentOwnerUserId(currentOwnerUserId).remark(remark)
                .build();
        ownerRecordMapper.insert(record);
    }

    @Override
    public CrmOwnerRecordRespVO getOwnerRecordResp(Long id) {
        CrmOwnerRecordDO record = ownerRecordMapper.selectById(id);
        if (record == null) {
            return null;
        }
        CrmOwnerRecordRespVO resp = BeanUtils.toBean(record, CrmOwnerRecordRespVO.class);
        fillRespEcho(Collections.singletonList(resp));
        return resp;
    }

    @Override
    public PageResult<CrmOwnerRecordRespVO> getOwnerRecordRespPage(CrmOwnerRecordPageReqVO pageReqVO) {
        PageResult<CrmOwnerRecordDO> pageResult = ownerRecordMapper.selectPage(pageReqVO);
        List<CrmOwnerRecordRespVO> list = BeanUtils.toBean(pageResult.getList(), CrmOwnerRecordRespVO.class);
        fillRespEcho(list);
        return new PageResult<>(list, pageResult.getTotal());
    }

    @Override
    public List<CrmOwnerRecordExcelVO> getOwnerRecordExcelList(CrmOwnerRecordPageReqVO pageReqVO) {
        List<CrmOwnerRecordDO> list = ownerRecordMapper.selectPage(pageReqVO).getList();
        List<CrmOwnerRecordExcelVO> excelList = BeanUtils.toBean(list, CrmOwnerRecordExcelVO.class);
        fillExcelEcho(list, excelList);
        return excelList;
    }

    /** 批量 IN 回显：业务名称（按 bizType 分组后一次 IN 查询）+ 负责人姓名（一次 IN 查询） */
    private void fillRespEcho(List<CrmOwnerRecordRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        Map<String, String> bizNameMap = buildBizNameMap(list.stream()
                .map(r -> CrmOwnerRecordDO.builder().bizType(r.getBizType()).bizId(r.getBizId()).build()).collect(Collectors.toList()));
        Map<Long, AdminUserRespDTO> userMap = buildUserMap(list);
        list.forEach(r -> {
            r.setBizName(bizNameMap.get(r.getBizType() + ":" + r.getBizId()));
            if (r.getOldOwnerUserId() != null && userMap.containsKey(r.getOldOwnerUserId())) {
                r.setOldOwnerUserName(userMap.get(r.getOldOwnerUserId()).getNickname());
            }
            if (r.getCurrentOwnerUserId() != null && userMap.containsKey(r.getCurrentOwnerUserId())) {
                r.setCurrentOwnerUserName(userMap.get(r.getCurrentOwnerUserId()).getNickname());
            }
        });
    }

    private void fillExcelEcho(List<CrmOwnerRecordDO> records, List<CrmOwnerRecordExcelVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        Map<String, String> bizNameMap = buildBizNameMap(records);
        Map<Long, AdminUserRespDTO> userMap = buildUserMap(list);
        // 以 DO 列表顺序回填（Excel 与 DO 一一对应）
        for (int i = 0; i < list.size(); i++) {
            CrmOwnerRecordDO r = records.get(i);
            CrmOwnerRecordExcelVO e = list.get(i);
            e.setBizName(bizNameMap.get(r.getBizType() + ":" + r.getBizId()));
            if (r.getOldOwnerUserId() != null && userMap.containsKey(r.getOldOwnerUserId())) {
                e.setOldOwnerUserName(userMap.get(r.getOldOwnerUserId()).getNickname());
            }
            if (r.getCurrentOwnerUserId() != null && userMap.containsKey(r.getCurrentOwnerUserId())) {
                e.setCurrentOwnerUserName(userMap.get(r.getCurrentOwnerUserId()).getNickname());
            }
        }
    }

    private Map<Long, AdminUserRespDTO> buildUserMap(List<?> list) {
        Set<Long> userIds = new HashSet<>();
        list.forEach(item -> {
            if (item instanceof CrmOwnerRecordRespVO r) {
                if (r.getOldOwnerUserId() != null) userIds.add(r.getOldOwnerUserId());
                if (r.getCurrentOwnerUserId() != null) userIds.add(r.getCurrentOwnerUserId());
            } else if (item instanceof CrmOwnerRecordExcelVO e) {
                if (e.getOldOwnerUserId() != null) userIds.add(e.getOldOwnerUserId());
                if (e.getCurrentOwnerUserId() != null) userIds.add(e.getCurrentOwnerUserId());
            }
        });
        return userIds.isEmpty() ? Collections.emptyMap() : adminUserApi.getUserMap(userIds);
    }

    /** 按业务类型分组，每组一次 IN(selectByIds) 查询，禁止逐条查询 */
    private Map<String, String> buildBizNameMap(List<CrmOwnerRecordDO> records) {
        Map<String, String> map = new HashMap<>();
        if (CollUtil.isEmpty(records)) {
            return map;
        }
        Map<Integer, Set<Long>> bizIdsByType = records.stream()
                .filter(r -> r.getBizType() != null && r.getBizId() != null)
                .collect(Collectors.groupingBy(CrmOwnerRecordDO::getBizType,
                        Collectors.mapping(CrmOwnerRecordDO::getBizId, Collectors.toSet())));
        bizIdsByType.forEach((bizType, bizIds) -> {
            if (CrmOwnerRecordBizTypeEnum.BIZ_TYPE_1.getStatus().equals(bizType)) {
                customerMapper.selectByIds(bizIds).forEach(d -> map.put(bizType + ":" + d.getId(), d.getName()));
            } else if (CrmOwnerRecordBizTypeEnum.BIZ_TYPE_2.getStatus().equals(bizType)) {
                contactMapper.selectByIds(bizIds).forEach(d -> map.put(bizType + ":" + d.getId(), d.getName()));
            } else if (CrmOwnerRecordBizTypeEnum.BIZ_TYPE_3.getStatus().equals(bizType)) {
                contractMapper.selectByIds(bizIds).forEach(d -> map.put(bizType + ":" + d.getId(), d.getName()));
            } else if (CrmOwnerRecordBizTypeEnum.BIZ_TYPE_4.getStatus().equals(bizType)) {
                businessMapper.selectByIds(bizIds).forEach(d -> map.put(bizType + ":" + d.getId(), d.getName()));
            } else if (CrmOwnerRecordBizTypeEnum.BIZ_TYPE_5.getStatus().equals(bizType)) {
                clueMapper.selectByIds(bizIds).forEach(d -> map.put(bizType + ":" + d.getId(), d.getName()));
            }
        });
        return map;
    }


}
