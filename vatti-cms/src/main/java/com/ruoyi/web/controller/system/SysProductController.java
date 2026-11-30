package com.ruoyi.web.controller.system;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.ArrayUtils;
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
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.SysProduct;
import com.ruoyi.system.service.ISysProductService;

/**
 * 产品管理
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/product")
public class SysProductController extends BaseController
{
    @Autowired
    private ISysProductService productService;

    /**
     * 获取产品列表
     */
     // @PreAuthorize("@ss.hasPermi('system:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysProduct product)
    {
        startPage();
        List<SysProduct> list = productService.selectProductList(product);
        return getDataTable(list);
    }

    @Log(title = "产品管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:product:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysProduct product)
    {
        List<SysProduct> list = productService.selectProductList(product);
        ExcelUtil<SysProduct> util = new ExcelUtil<SysProduct>(SysProduct.class);
        util.exportExcel(response, list, "产品数据");
    }

    /**
     * 根据产品编号获取详细信息
     */
    // @PreAuthorize("@ss.hasPermi('system:product:query')")
    @Anonymous
    @GetMapping(value = { "/", "/{productId}" })
    public AjaxResult getInfo(@PathVariable(value = "productId", required = false) Long productId)
    {
        if (StringUtils.isNotNull(productId))
        {
            return success(productService.selectProductById(productId));
        }
        return success();
    }

    /**
     * 新增产品
     */
    @PreAuthorize("@ss.hasPermi('system:product:add')")
    @Log(title = "产品管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysProduct product)
    {
        product.setCreateBy(getUsername());
        int result = productService.insertProduct(product);
        if (result > 0) {
            return AjaxResult.success(product);
        } else {
            return AjaxResult.error("新增产品失败");
        }
    }

    /**
     * 修改产品
     */
    @PreAuthorize("@ss.hasPermi('system:product:edit')")
    @Log(title = "产品管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysProduct product)
    {
        product.setUpdateBy(getUsername());
        return toAjax(productService.updateProduct(product));
    }

    /**
     * 提交审核
     */
    @PreAuthorize("@ss.hasPermi('system:product:submit')")
    @Log(title = "产品管理", businessType = BusinessType.UPDATE)
    @PostMapping("/submit/{productId}")
    public AjaxResult submit(@PathVariable Long productId)
    {
        productService.changeStatus(productId, "submit", null, getUsername());
        return success();
    }

    /**
     * 审核通过
     */
    @PreAuthorize("@ss.hasPermi('system:product:audit')")
    @Log(title = "产品管理", businessType = BusinessType.UPDATE)
    @PostMapping("/approve/{productId}")
    public AjaxResult approve(@PathVariable Long productId)
    {
        productService.changeStatus(productId, "approve", null, getUsername());
        return success();
    }

    /**
     * 审核驳回
     */
    @PreAuthorize("@ss.hasPermi('system:product:audit')")
    @Log(title = "产品管理", businessType = BusinessType.UPDATE)
    @PostMapping("/reject")
    public AjaxResult reject(@RequestBody SysProduct product)
    {
        productService.changeStatus(product.getProductId(), "reject", product.getAuditRemark(), getUsername());
        return success();
    }

    /**
     * 发布
     */
    @PreAuthorize("@ss.hasPermi('system:product:publish')")
    @Log(title = "产品管理", businessType = BusinessType.UPDATE)
    @PostMapping("/publish/{productId}")
    public AjaxResult publish(@PathVariable Long productId)
    {
        productService.changeStatus(productId, "publish", null, getUsername());
        return success();
    }

    /**
     * 下架
     */
    @PreAuthorize("@ss.hasPermi('system:product:publish')")
    @Log(title = "产品管理", businessType = BusinessType.UPDATE)
    @PostMapping("/offline/{productId}")
    public AjaxResult offline(@PathVariable Long productId)
    {
        productService.changeStatus(productId, "offline", null, getUsername());
        return success();
    }

    /**
     * 重新编辑（已下架 → 草稿）
     */
    @PreAuthorize("@ss.hasPermi('system:product:edit')")
    @Log(title = "产品管理", businessType = BusinessType.UPDATE)
    @PostMapping("/reedit/{productId}")
    public AjaxResult reedit(@PathVariable Long productId)
    {
        productService.changeStatus(productId, "reedit", null, getUsername());
        return success();
    }

    /**
     * 删除产品
     */
    @PreAuthorize("@ss.hasPermi('system:product:remove')")
    @Log(title = "产品管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{productIds}")
    public AjaxResult remove(@PathVariable Long[] productIds)
    {
        return toAjax(productService.deleteProductByIds(productIds));
    }
}