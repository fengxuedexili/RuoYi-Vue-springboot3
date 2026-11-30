package com.ruoyi.system.service.impl;

import com.ruoyi.common.utils.html.HTMLFilter;
import com.ruoyi.system.domain.CmsArticle;
import com.ruoyi.system.mapper.CmsArticleMapper;
import com.ruoyi.system.service.ICmsArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CmsArticleServiceImpl implements ICmsArticleService {

    @Autowired
    private CmsArticleMapper articleMapper;

    @Override
    public List<CmsArticle> selectPublishedArticleList(CmsArticle article) {
        return articleMapper.selectPublishedArticleList(article);
    }

    @Override
    public CmsArticle selectPublishedArticleById(Long articleId) {
        return articleMapper.selectPublishedArticleById(articleId);
    }

    @Override
    public List<CmsArticle> selectArticleList(CmsArticle article) {
        return articleMapper.selectArticleList(article);
    }

    @Override
    public CmsArticle selectArticleById(Long articleId) {
        return articleMapper.selectArticleById(articleId);
    }

    @Override
    public int insertArticle(CmsArticle article) {
        article.setContent(filterContent(article.getContent()));
        return articleMapper.insertArticle(article);
    }

    @Override
    public int updateArticle(CmsArticle article) {
        article.setContent(filterContent(article.getContent()));
        return articleMapper.updateArticle(article);
    }

    @Override
    public int updateArticleStatus(CmsArticle article) {
        return articleMapper.updateArticleStatus(article);
    }

    @Override
    public int deleteArticleByIds(Long[] articleIds) {
        return articleMapper.deleteArticleByIds(articleIds);
    }

    /**
     * 富文本白名单清洗，防止 XSS
     */
    private String filterContent(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        return new HTMLFilter().filter(content);
    }
}
