import request from '@/utils/request'

// 查询资讯列表
export function listArticle(query) {
  return request({
    url: '/cms/admin/article/list',
    method: 'get',
    params: query
  })
}

// 查询资讯详细
export function getArticle(articleId) {
  return request({
    url: '/cms/admin/article/' + articleId,
    method: 'get'
  })
}

// 新增资讯
export function addArticle(data) {
  return request({
    url: '/cms/admin/article',
    method: 'post',
    data: data
  })
}

// 修改资讯
export function updateArticle(data) {
  return request({
    url: '/cms/admin/article',
    method: 'put',
    data: data
  })
}

// 修改资讯状态
export function changeArticleStatus(data) {
  return request({
    url: '/cms/admin/article/changeStatus',
    method: 'put',
    data: data
  })
}

// 删除资讯
export function delArticle(articleIds) {
  const ids = Array.isArray(articleIds) ? articleIds.join(',') : articleIds
  return request({
    url: '/cms/admin/article/' + ids,
    method: 'delete'
  })
}

// 查询资讯分类（启用）
export function listArticleCategories() {
  return request({
    url: '/cms/admin/article-categories',
    method: 'get'
  })
}
