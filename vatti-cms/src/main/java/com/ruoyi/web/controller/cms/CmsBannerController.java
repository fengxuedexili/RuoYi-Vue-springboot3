package com.ruoyi.web.controller.cms;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.CmsBanner;
import com.ruoyi.system.service.ICmsBannerService;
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
 * 首页轮播管理
 */
@RestController
@RequestMapping("/cms/admin/banner")
public class CmsBannerController extends BaseController {

    @Autowired
    private ICmsBannerService bannerService;

    @Autowired
    private RedisCache redisCache;

    /**
     * 清除前台轮播缓存
     */
    private void clearBannerCache() {
        redisCache.deleteObject(redisCache.keys(CmsPublicController.CACHE_BANNERS + "*"));
    }

    /**
     * 轮播列表
     */
    @PreAuthorize("@ss.hasPermi('cms:banner:list')")
    @GetMapping("/list")
    public TableDataInfo list(CmsBanner banner) {
        startPage();
        List<CmsBanner> list = bannerService.selectBannerList(banner);
        return getDataTable(list);
    }

    /**
     * 轮播详情
     */
    @PreAuthorize("@ss.hasPermi('cms:banner:query')")
    @GetMapping("/{bannerId}")
    public AjaxResult getInfo(@PathVariable Long bannerId) {
        return success(bannerService.selectBannerById(bannerId));
    }

    /**
     * 新增轮播
     */
    @PreAuthorize("@ss.hasPermi('cms:banner:add')")
    @Log(title = "轮播管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CmsBanner banner) {
        banner.setCreateBy(getUsername());
        int rows = bannerService.insertBanner(banner);
        clearBannerCache();
        return toAjax(rows);
    }

    /**
     * 修改轮播
     */
    @PreAuthorize("@ss.hasPermi('cms:banner:edit')")
    @Log(title = "轮播管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CmsBanner banner) {
        banner.setUpdateBy(getUsername());
        int rows = bannerService.updateBanner(banner);
        clearBannerCache();
        return toAjax(rows);
    }

    /**
     * 修改轮播状态
     */
    @PreAuthorize("@ss.hasPermi('cms:banner:edit')")
    @Log(title = "轮播管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody CmsBanner banner) {
        banner.setUpdateBy(getUsername());
        int rows = bannerService.updateBannerStatus(banner);
        clearBannerCache();
        return toAjax(rows);
    }

    /**
     * 删除轮播
     */
    @PreAuthorize("@ss.hasPermi('cms:banner:remove')")
    @Log(title = "轮播管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{bannerIds}")
    public AjaxResult remove(@PathVariable Long[] bannerIds) {
        int rows = bannerService.deleteBannerByIds(bannerIds);
        clearBannerCache();
        return toAjax(rows);
    }
}
