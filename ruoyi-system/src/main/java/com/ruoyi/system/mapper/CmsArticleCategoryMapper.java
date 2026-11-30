package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.CmsArticleCategory;
import java.util.List;

public interface CmsArticleCategoryMapper {
    List<CmsArticleCategory> selectEnabledCategoryList();
}
