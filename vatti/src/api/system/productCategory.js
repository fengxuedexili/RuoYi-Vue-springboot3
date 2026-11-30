import request from '@/utils/request'

// 查询产品分类列表
export function listCategory(query) {
  return request({
    url: '/system/productCategory/list',
    method: 'get',
    params: query,
    headers: { isToken: false }
  })
}

// 查询产品分类详细
export function getCategory(categoryId) {
  return request({
    url: '/system/productCategory/' + categoryId,
    method: 'get'
  })
}

// 新增产品分类
export function addCategory(data) {
  return request({
    url: '/system/productCategory',
    method: 'post',
    data: data
  })
}

// 修改产品分类
export function updateCategory(data) {
  return request({
    url: '/system/productCategory',
    method: 'put',
    data: data
  })
}

// 删除产品分类
export function delCategory(categoryId) {
  return request({
    url: '/system/productCategory/' + categoryId,
    method: 'delete'
  })
}

// 获取产品分类树
export function treeCategory() {
  return request({
    url: '/system/productCategory/tree',
    method: 'get',
    headers: { isToken: false }
  })
}