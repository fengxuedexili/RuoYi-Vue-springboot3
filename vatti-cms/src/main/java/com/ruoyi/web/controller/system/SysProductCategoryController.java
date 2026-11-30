package com.ruoyi.web.controller.system;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.SysProductCategory;
import com.ruoyi.system.service.ISysProductCategoryService;
import com.ruoyi.web.controller.cms.CmsPublicController;

/**
 * 产品分类管理
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/productCategory")
public class SysProductCategoryController extends BaseController
{
    @Autowired
    private ISysProductCategoryService categoryService;

    @Autowired
    private RedisCache redisCache;

    /**
     * 清除前台分类缓存
     */
    private void clearCategoryCache()
    {
        redisCache.deleteObject(CmsPublicController.CACHE_CATEGORIES);
    }

    /**
     * 获取产品分类列表
     */
    @GetMapping("/list")
    public TableDataInfo list(SysProductCategory category)
    {
        startPage();
        List<SysProductCategory> list = categoryService.selectCategoryList(category);
        return getDataTable(list);
    }

    @Log(title = "产品分类管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:productCategory:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysProductCategory category)
    {
        List<SysProductCategory> list = categoryService.selectCategoryList(category);
        ExcelUtil<SysProductCategory> util = new ExcelUtil<SysProductCategory>(SysProductCategory.class);
        util.exportExcel(response, list, "产品分类数据");
    }

    /**
     * 根据产品分类编号获取详细信息
     */
    // @PreAuthorize("@ss.hasPermi('system:productCategory:query')")
    @GetMapping(value = { "/", "/{categoryId}" })
    public AjaxResult getInfo(@PathVariable(value = "categoryId", required = false) Long categoryId)
    {
        if (StringUtils.isNotNull(categoryId))
        {
            return success(categoryService.selectCategoryById(categoryId));
        }
        return success();
    }

    /**
     * 新增产品分类
     */
    @PreAuthorize("@ss.hasPermi('system:productCategory:add')")
    @Log(title = "产品分类管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysProductCategory category)
    {
        category.setCreateBy(getUsername());
        int rows = categoryService.insertCategory(category);
        clearCategoryCache();
        return toAjax(rows);
    }

    /**
     * 修改产品分类
     */
    @PreAuthorize("@ss.hasPermi('system:productCategory:edit')")
    @Log(title = "产品分类管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysProductCategory category)
    {
        category.setUpdateBy(getUsername());
        int rows = categoryService.updateCategory(category);
        clearCategoryCache();
        return toAjax(rows);
    }

    /**
     * 删除产品分类
     */
    @PreAuthorize("@ss.hasPermi('system:productCategory:remove')")
    @Log(title = "产品分类管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{categoryIds}")
    public AjaxResult remove(@PathVariable Long[] categoryIds)
    {
        int rows = categoryService.deleteCategoryByIds(categoryIds);
        clearCategoryCache();
        return toAjax(rows);
    }

    /**
     * 获取产品分类树
     */
    @GetMapping("/tree")
    public AjaxResult tree()
    {
        List<SysProductCategory> categories = categoryService.selectCategoryTree();
        return success(categories);
    }
}