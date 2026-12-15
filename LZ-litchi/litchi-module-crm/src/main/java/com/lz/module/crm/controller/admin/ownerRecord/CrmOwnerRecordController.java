package com.lz.module.crm.controller.admin.ownerRecord;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.pojo.CommonResult;
import com.lz.framework.common.util.object.BeanUtils;
import static com.lz.framework.common.pojo.CommonResult.success;

import com.lz.framework.excel.core.util.ExcelUtils;
import cn.hutool.core.util.StrUtil;

import com.lz.framework.apilog.core.annotation.ApiAccessLog;
import static com.lz.framework.apilog.core.enums.OperateTypeEnum.*;

import com.lz.module.crm.controller.admin.ownerRecord.vo.*;
import com.lz.module.crm.dal.dataobject.ownerRecord.CrmOwnerRecordDO;
import com.lz.module.crm.service.ownerRecord.CrmOwnerRecordService;
import static com.lz.framework.excel.core.annotations.ExcelDirection.ONLY_IMPORT;

/**
 * CRM 负责人流转记录 Controller
 *
 * @author 荔枝软件
 */
@Tag(name = "管理后台 - CRM 负责人流转记录")
@RestController
@RequestMapping("/crm/owner-record")
@Validated
public class CrmOwnerRecordController {

    @Resource
    private CrmOwnerRecordService ownerRecordService;

    /**
     * 创建CRM 负责人流转记录
     */
    @PostMapping("/create")
    @Operation(summary = "创建CRM 负责人流转记录")
    @PreAuthorize("@ss.hasPermission('crm:owner-record:create')")
    public CommonResult<Long> createOwnerRecord(@Valid @RequestBody CrmOwnerRecordSaveReqVO createReqVO) {
        return success(ownerRecordService.createOwnerRecord(createReqVO));
    }

    /**
     * 更新CRM 负责人流转记录
     */
    @PutMapping("/update")
    @Operation(summary = "更新CRM 负责人流转记录")
    @PreAuthorize("@ss.hasPermission('crm:owner-record:update')")
    public CommonResult<Boolean> updateOwnerRecord(@Valid @RequestBody CrmOwnerRecordSaveReqVO updateReqVO) {
        ownerRecordService.updateOwnerRecord(updateReqVO);
        return success(true);
    }

    /**
     * 删除CRM 负责人流转记录
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除CRM 负责人流转记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:owner-record:delete')")
    public CommonResult<Boolean> deleteOwnerRecord(@RequestParam("id") Long id) {
        ownerRecordService.deleteOwnerRecord(id);
        return success(true);
    }

    /**
     * 批量删除CRM 负责人流转记录
     */
    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除CRM 负责人流转记录")
                @PreAuthorize("@ss.hasPermission('crm:owner-record:delete')")
    public CommonResult<Boolean> deleteOwnerRecordList(@RequestParam("ids") List<Long> ids) {
        ownerRecordService.deleteOwnerRecordListByIds(ids);
        return success(true);
    }

    /**
     * 获取CRM 负责人流转记录详情
     */
    @GetMapping("/get")
    @Operation(summary = "获得CRM 负责人流转记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:owner-record:query')")
    public CommonResult<CrmOwnerRecordRespVO> getOwnerRecord(@RequestParam("id") Long id) {
        CrmOwnerRecordDO ownerRecord = ownerRecordService.getOwnerRecord(id);
        return success(BeanUtils.toBean(ownerRecord, CrmOwnerRecordRespVO.class));
    }

    /**
     * 获取CRM 负责人流转记录分页
     */
    @GetMapping("/page")
    @Operation(summary = "获得CRM 负责人流转记录分页")
    @PreAuthorize("@ss.hasPermission('crm:owner-record:query')")
    public CommonResult<PageResult<CrmOwnerRecordRespVO>> getOwnerRecordPage(@Valid CrmOwnerRecordPageReqVO pageReqVO) {
        PageResult<CrmOwnerRecordDO> pageResult = ownerRecordService.getOwnerRecordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmOwnerRecordRespVO.class));
    }

    /**
     * 导出CRM 负责人流转记录 Excel
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出CRM 负责人流转记录 Excel")
    @PreAuthorize("@ss.hasPermission('crm:owner-record:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportOwnerRecordExcel(@Valid CrmOwnerRecordPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CrmOwnerRecordDO> list = ownerRecordService.getOwnerRecordPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "CRM 负责人流转记录.xls", "数据", CrmOwnerRecordExcelVO.class,
                        BeanUtils.toBean(list, CrmOwnerRecordExcelVO.class));
    }


}