package com.lz.module.infra.controller.admin.printTemplate;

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

import com.lz.module.infra.controller.admin.printTemplate.vo.*;
import com.lz.module.infra.dal.dataobject.printTemplate.PrintTemplateDO;
import com.lz.module.infra.service.printTemplate.PrintTemplateService;
import static com.lz.framework.excel.core.annotations.ExcelDirection.ONLY_IMPORT;

/**
 * 打印模板 Controller
 *
 * @author 荔枝软件
 */
@Tag(name = "管理后台 - 打印模板")
@RestController
@RequestMapping("/infra/print-template")
@Validated
public class PrintTemplateController {

    @Resource
    private PrintTemplateService printTemplateService;

    /**
     * 创建打印模板
     */
    @PostMapping("/create")
    @Operation(summary = "创建打印模板")
    @PreAuthorize("@ss.hasPermission('infra:print-template:create')")
    public CommonResult<Long> createPrintTemplate(@Valid @RequestBody PrintTemplateSaveReqVO createReqVO) {
        return success(printTemplateService.createPrintTemplate(createReqVO));
    }

    /**
     * 更新打印模板
     */
    @PutMapping("/update")
    @Operation(summary = "更新打印模板")
    @PreAuthorize("@ss.hasPermission('infra:print-template:update')")
    public CommonResult<Boolean> updatePrintTemplate(@Valid @RequestBody PrintTemplateSaveReqVO updateReqVO) {
        printTemplateService.updatePrintTemplate(updateReqVO);
        return success(true);
    }

    /**
     * 删除打印模板
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除打印模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:print-template:delete')")
    public CommonResult<Boolean> deletePrintTemplate(@RequestParam("id") Long id) {
        printTemplateService.deletePrintTemplate(id);
        return success(true);
    }

    /**
     * 批量删除打印模板
     */
    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除打印模板")
                @PreAuthorize("@ss.hasPermission('infra:print-template:delete')")
    public CommonResult<Boolean> deletePrintTemplateList(@RequestParam("ids") List<Long> ids) {
        printTemplateService.deletePrintTemplateListByIds(ids);
        return success(true);
    }

    /**
     * 获取打印模板详情
     */
    @GetMapping("/get")
    @Operation(summary = "获得打印模板")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('infra:print-template:query')")
    public CommonResult<PrintTemplateRespVO> getPrintTemplate(@RequestParam("id") Long id) {
        PrintTemplateDO printTemplate = printTemplateService.getPrintTemplate(id);
        return success(BeanUtils.toBean(printTemplate, PrintTemplateRespVO.class));
    }

    /**
     * 获取打印模板分页
     */
    @GetMapping("/page")
    @Operation(summary = "获得打印模板分页")
    @PreAuthorize("@ss.hasPermission('infra:print-template:query')")
    public CommonResult<PageResult<PrintTemplateRespVO>> getPrintTemplatePage(@Valid PrintTemplatePageReqVO pageReqVO) {
        PageResult<PrintTemplateDO> pageResult = printTemplateService.getPrintTemplatePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, PrintTemplateRespVO.class));
    }

    /**
     * 导出打印模板 Excel
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出打印模板 Excel")
    @PreAuthorize("@ss.hasPermission('infra:print-template:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportPrintTemplateExcel(@Valid PrintTemplatePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<PrintTemplateDO> list = printTemplateService.getPrintTemplatePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "打印模板.xls", "数据", PrintTemplateExcelVO.class,
                        BeanUtils.toBean(list, PrintTemplateExcelVO.class));
    }


}