package com.lz.module.infra.service.printTemplate;

import java.util.*;
import jakarta.validation.*;
import com.lz.module.infra.controller.admin.printTemplate.vo.*;
import com.lz.module.infra.dal.dataobject.printTemplate.PrintTemplateDO;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.pojo.PageParam;

/**
 * 打印模板 Service 接口
 *
 * @author 荔枝软件
 */
public interface PrintTemplateService {

    /**
     * 创建打印模板
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPrintTemplate(@Valid PrintTemplateSaveReqVO createReqVO);

    /**
     * 更新打印模板
     *
     * @param updateReqVO 更新信息
     */
    void updatePrintTemplate(@Valid PrintTemplateSaveReqVO updateReqVO);

    /**
     * 删除打印模板
     *
     * @param id 编号
     */
    void deletePrintTemplate(Long id);

    /**
    * 批量删除打印模板
    *
    * @param ids 编号
    */
    void deletePrintTemplateListByIds(List<Long> ids);

    /**
     * 获得打印模板
     *
     * @param id 编号
     * @return 打印模板
     */
    PrintTemplateDO getPrintTemplate(Long id);

    /**
     * 获得打印模板分页
     *
     * @param pageReqVO 分页查询
     * @return 打印模板分页
     */
    PageResult<PrintTemplateDO> getPrintTemplatePage(PrintTemplatePageReqVO pageReqVO);


}