package com.lz.module.infra.service.printTemplate;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import com.lz.module.infra.controller.admin.printTemplate.vo.*;
import com.lz.module.infra.dal.dataobject.printTemplate.PrintTemplateDO;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.util.object.BeanUtils;

import com.lz.module.infra.dal.mysql.printTemplate.PrintTemplateMapper;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.convertList;
import static com.lz.framework.common.util.collection.CollectionUtils.diffList;
import static com.lz.module.infra.enums.ErrorCodeConstants.*;

/**
 * 打印模板 Service 实现类
 *
 * @author 荔枝软件
 */
@Service
@Validated
public class PrintTemplateServiceImpl implements PrintTemplateService {

    @Resource
    private PrintTemplateMapper printTemplateMapper;

    @Override
    public Long createPrintTemplate(PrintTemplateSaveReqVO createReqVO) {
        // 插入
        PrintTemplateDO printTemplate = BeanUtils.toBean(createReqVO, PrintTemplateDO.class);
        printTemplateMapper.insert(printTemplate);

        // 返回
        return printTemplate.getId();
    }

    @Override
    public void updatePrintTemplate(PrintTemplateSaveReqVO updateReqVO) {
        // 校验存在
        validatePrintTemplateExists(updateReqVO.getId());
        // 更新
        PrintTemplateDO updateObj = BeanUtils.toBean(updateReqVO, PrintTemplateDO.class);
        printTemplateMapper.updateById(updateObj);
    }

    @Override
    public void deletePrintTemplate(Long id) {
        // 校验存在
        validatePrintTemplateExists(id);
        // 删除
        printTemplateMapper.deleteById(id);
    }

    @Override
        public void deletePrintTemplateListByIds(List<Long> ids) {
        // 删除
        printTemplateMapper.deleteByIds(ids);
        }


    private PrintTemplateDO validatePrintTemplateExists(Long id) {
        PrintTemplateDO printTemplate =printTemplateMapper.selectById(id);
        if (printTemplate == null) {
            throw exception(PRINT_TEMPLATE_NOT_EXISTS);
        }
        return printTemplate;
    }

    @Override
    public PrintTemplateDO getPrintTemplate(Long id) {
        return printTemplateMapper.selectById(id);
    }

    @Override
    public PageResult<PrintTemplateDO> getPrintTemplatePage(PrintTemplatePageReqVO pageReqVO) {
        return printTemplateMapper.selectPage(pageReqVO);
    }


}
