package com.ruoyi.web.controller.cms;

import com.github.pagehelper.PageHelper;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.CmsArticle;
import com.ruoyi.system.domain.CmsBanner;
import com.ruoyi.system.domain.SysProduct;
import com.ruoyi.system.domain.SysProductCategory;
import com.ruoyi.system.domain.SysProductSpec;
import com.ruoyi.system.service.ICmsArticleCategoryService;
import com.ruoyi.system.service.ICmsArticleService;
import com.ruoyi.system.service.ICmsBannerService;
import com.ruoyi.system.service.ISysProductCategoryService;
import com.ruoyi.system.service.ISysProductService;
import com.ruoyi.system.service.ISysProductSpecService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * CMS 公共只读接口：仅返回已发布且在生效期内的内容
 */
@Anonymous
@RestController
@RequestMapping("/cms/public")
public class CmsPublicController extends BaseController {

    /** 已发布状态 */
    private static final String STATUS_PUBLISHED = "2";

    /** 公共接口单页最大条数 */
    private static final int MAX_PAGE_SIZE = 100;

    /** 分类缓存 key（后台变更时同步清除） */
    public static final String CACHE_CATEGORIES = "cms:public:categories";

    /** 轮播缓存 key 前缀（后台变更时按前缀清除） */
    public static final String CACHE_BANNERS = "cms:public:banners:";

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysProductService productService;

    @Autowired
    private ISysProductCategoryService productCategoryService;

    @Autowired
    private ISysProductSpecService productSpecService;

    @Autowired
    private ICmsBannerService bannerService;

    @Autowired
    private ICmsArticleService articleService;

    @Autowired
    private ICmsArticleCategoryService articleCategoryService;

    /**
     * 已发布产品分页
     */
    @GetMapping("/products")
    public TableDataInfo products(SysProduct product) {
        product.setProductStatus(STATUS_PUBLISHED);
        product.setPublishedOnly(true);
        startPublicPage();
        List<SysProduct> list = productService.selectProductList(product);
        list.forEach(this::maskProduct);
        return getDataTable(list);
    }

    /**
     * 已发布产品详情
     */
    @GetMapping("/products/{productId}")
    public AjaxResult productDetail(@PathVariable Long productId) {
        SysProduct product = productService.selectProductById(productId);
        if (!isPublicProduct(product)) {
            return AjaxResult.error(HttpStatus.NOT_FOUND, "内容不存在或未发布");
        }
        maskProduct(product);
        return success(product);
    }

    /**
     * 已发布产品的规格参数
     */
    @GetMapping("/products/{productId}/specs")
    public AjaxResult productSpecs(@PathVariable Long productId) {
        SysProduct product = productService.selectProductById(productId);
        if (!isPublicProduct(product)) {
            return AjaxResult.error(HttpStatus.NOT_FOUND, "内容不存在或未发布");
        }
        List<SysProductSpec> specs = productSpecService.selectSpecByProductId(productId);
        return success(specs);
    }

    /**
     * 启用的产品分类（缓存 10 分钟）
     */
    @GetMapping("/categories")
    public AjaxResult categories() {
        Object cached = redisCache.getCacheObject(CACHE_CATEGORIES);
        if (cached != null) {
            return success(cached);
        }
        List<SysProductCategory> list = productCategoryService.selectEnabledCategoryTree();
        redisCache.setCacheObject(CACHE_CATEGORIES, list, 10, TimeUnit.MINUTES);
        return success(list);
    }

    /**
     * 已发布轮播（按位置缓存 10 分钟）
     */
    @GetMapping("/banners")
    public AjaxResult banners(CmsBanner banner) {
        String position = StringUtils.isEmpty(banner.getPosition()) ? "all" : banner.getPosition();
        String cacheKey = CACHE_BANNERS + position;
        Object cached = redisCache.getCacheObject(cacheKey);
        if (cached != null) {
            return success(cached);
        }
        List<CmsBanner> list = bannerService.selectPublishedBannerList(banner);
        list.forEach(this::maskBanner);
        redisCache.setCacheObject(cacheKey, list, 10, TimeUnit.MINUTES);
        return success(list);
    }

    /**
     * 已发布资讯分页
     */
    @GetMapping("/articles")
    public TableDataInfo articles(CmsArticle article) {
        article.setStatus(STATUS_PUBLISHED);
        startPublicPage();
        List<CmsArticle> list = articleService.selectPublishedArticleList(article);
        list.forEach(this::maskArticle);
        return getDataTable(list);
    }

    /**
     * 已发布资讯详情
     */
    @GetMapping("/articles/{articleId}")
    public AjaxResult articleDetail(@PathVariable Long articleId) {
        CmsArticle article = articleService.selectPublishedArticleById(articleId);
        if (article == null) {
            return AjaxResult.error(HttpStatus.NOT_FOUND, "内容不存在或未发布");
        }
        maskArticle(article);
        return success(article);
    }

    /**
     * 启用的资讯分类
     */
    @GetMapping("/article-categories")
    public AjaxResult articleCategories() {
        return success(articleCategoryService.selectEnabledCategoryList());
    }

    /**
     * 产品是否已发布且发布时间已到
     */
    private boolean isPublicProduct(SysProduct product) {
        if (product == null || !STATUS_PUBLISHED.equals(product.getProductStatus())) {
            return false;
        }
        return product.getPublishTime() == null || !product.getPublishTime().after(new Date());
    }

    /**
     * 公共接口分页：单页最多 100 条
     */
    private void startPublicPage() {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        int pageNum = pageDomain.getPageNum() == null ? 1 : pageDomain.getPageNum();
        int pageSize = pageDomain.getPageSize() == null ? 10 : pageDomain.getPageSize();
        if (pageSize > MAX_PAGE_SIZE) {
            pageSize = MAX_PAGE_SIZE;
        }
        PageHelper.startPage(pageNum, pageSize);
    }

    /**
     * 屏蔽产品内部字段
     */
    private void maskProduct(SysProduct product) {
        product.setCreateBy(null);
        product.setUpdateBy(null);
        product.setRemark(null);
        product.setAuditBy(null);
        product.setAuditTime(null);
        product.setAuditRemark(null);
        product.setVersion(null);
    }

    /**
     * 屏蔽资讯内部字段
     */
    private void maskArticle(CmsArticle article) {
        article.setCreateBy(null);
        article.setUpdateBy(null);
        article.setAuditBy(null);
        article.setAuditTime(null);
        article.setAuditRemark(null);
        article.setVersion(null);
    }

    /**
     * 屏蔽轮播内部字段
     */
    private void maskBanner(CmsBanner banner) {
        banner.setCreateBy(null);
        banner.setUpdateBy(null);
    }
}
