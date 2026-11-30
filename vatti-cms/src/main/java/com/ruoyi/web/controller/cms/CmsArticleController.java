package com.ruoyi.web.controller.cms;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.html.HtmlSanitizer;
import com.ruoyi.system.domain.CmsArticle;
import com.ruoyi.system.service.ICmsArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 资讯文章管理
 */
@RestController
@RequestMapping("/cms/admin/article")
public class CmsArticleController extends BaseController {

    @Autowired
    private ICmsArticleService articleService;

    /**
     * 资讯列表
     */
    @PreAuthorize("@ss.hasPermi('cms:article:list')")
    @GetMapping("/list")
    public TableDataInfo list(CmsArticle article) {
        startPage();
        List<CmsArticle> list = articleService.selectArticleList(article);
        return getDataTable(list);
    }

    /**
     * 资讯详情
     */
    @PreAuthorize("@ss.hasPermi('cms:article:query')")
    @GetMapping("/{articleId}")
    public AjaxResult getInfo(@PathVariable Long articleId) {
        return success(articleService.selectArticleById(articleId));
    }

    /**
     * 新增资讯
     */
    @PreAuthorize("@ss.hasPermi('cms:article:add')")
    @Log(title = "资讯管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CmsArticle article) {
        article.setContent(HtmlSanitizer.clean(article.getContent()));
        article.setSummary(HtmlSanitizer.cleanText(article.getSummary()));
        article.setCreateBy(getUsername());
        return toAjax(articleService.insertArticle(article));
    }

    /**
     * 修改资讯
     */
    @PreAuthorize("@ss.hasPermi('cms:article:edit')")
    @Log(title = "资讯管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CmsArticle article) {
        article.setContent(HtmlSanitizer.clean(article.getContent()));
        article.setSummary(HtmlSanitizer.cleanText(article.getSummary()));
        article.setUpdateBy(getUsername());
        return toAjax(articleService.updateArticle(article));
    }

    /**
     * 修改资讯状态
     */
    @PreAuthorize("@ss.hasPermi('cms:article:edit')")
    @Log(title = "资讯管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody CmsArticle article) {
        article.setUpdateBy(getUsername());
        return toAjax(articleService.updateArticleStatus(article));
    }

    /**
     * 删除资讯
     */
    @PreAuthorize("@ss.hasPermi('cms:article:remove')")
    @Log(title = "资讯管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{articleIds}")
    public AjaxResult remove(@PathVariable Long[] articleIds) {
        return toAjax(articleService.deleteArticleByIds(articleIds));
    }
}
