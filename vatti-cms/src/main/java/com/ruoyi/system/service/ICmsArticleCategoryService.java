package com.ruoyi.system.service;

import com.ruoyi.system.domain.CmsArticleCategory;
import java.util.List;

public interface ICmsArticleCategoryService {
    List<CmsArticleCategory> selectEnabledCategoryList();
}
