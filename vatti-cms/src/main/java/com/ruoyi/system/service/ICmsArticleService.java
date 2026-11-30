package com.ruoyi.system.service;

import com.ruoyi.system.domain.CmsArticle;
import java.util.List;

public interface ICmsArticleService {
    List<CmsArticle> selectPublishedArticleList(CmsArticle article);
    CmsArticle selectPublishedArticleById(Long articleId);
    List<CmsArticle> selectArticleList(CmsArticle article);
    CmsArticle selectArticleById(Long articleId);
    int insertArticle(CmsArticle article);
    int updateArticle(CmsArticle article);
    int updateArticleStatus(CmsArticle article);
    int deleteArticleByIds(Long[] articleIds);
}
