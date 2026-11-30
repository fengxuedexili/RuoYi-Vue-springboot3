package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.CmsArticleCategory;
import com.ruoyi.system.mapper.CmsArticleCategoryMapper;
import com.ruoyi.system.service.ICmsArticleCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CmsArticleCategoryServiceImpl implements ICmsArticleCategoryService {

    @Autowired
    private CmsArticleCategoryMapper articleCategoryMapper;

    @Override
    public List<CmsArticleCategory> selectEnabledCategoryList() {
        return articleCategoryMapper.selectEnabledCategoryList();
    }
}
