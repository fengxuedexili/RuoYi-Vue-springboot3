import request from '@/utils/request'

// 已发布产品分页
export function listPublicProducts(query) {
  return request({
    url: '/cms/public/products',
    method: 'get',
    params: query,
    headers: { isToken: false }
  })
}

// 已发布产品详情
export function getPublicProduct(productId) {
  return request({
    url: '/cms/public/products/' + productId,
    method: 'get',
    headers: { isToken: false, silent: true }
  })
}

// 已发布产品规格参数
export function listPublicProductSpecs(productId) {
  return request({
    url: '/cms/public/products/' + productId + '/specs',
    method: 'get',
    headers: { isToken: false, silent: true }
  })
}

// 启用的产品分类
export function listPublicCategories() {
  return request({
    url: '/cms/public/categories',
    method: 'get',
    headers: { isToken: false }
  })
}

// 已发布轮播
export function listPublicBanners(query) {
  return request({
    url: '/cms/public/banners',
    method: 'get',
    params: query,
    headers: { isToken: false }
  })
}

// 已发布资讯分页
export function listPublicArticles(query) {
  return request({
    url: '/cms/public/articles',
    method: 'get',
    params: query,
    headers: { isToken: false }
  })
}

// 已发布资讯详情
export function getPublicArticle(articleId) {
  return request({
    url: '/cms/public/articles/' + articleId,
    method: 'get',
    headers: { isToken: false, silent: true }
  })
}

// 启用的资讯分类
export function listPublicArticleCategories() {
  return request({
    url: '/cms/public/article-categories',
    method: 'get',
    headers: { isToken: false }
  })
}
