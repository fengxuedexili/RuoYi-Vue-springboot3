package com.ruoyi.web.controller.cms;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.ICmsArticleCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 资讯分类（管理端下拉）
 */
@RestController
@RequestMapping("/cms/admin/article-categories")
public class CmsArticleCategoryController extends BaseController {

    @Autowired
    private ICmsArticleCategoryService articleCategoryService;

    /**
     * 启用的资讯分类列表
     */
    @PreAuthorize("@ss.hasPermi('cms:article:list')")
    @GetMapping
    public AjaxResult list() {
        return success(articleCategoryService.selectEnabledCategoryList());
    }
}
