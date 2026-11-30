import request from '@/utils/request'

// 查询规格参数列表
export function listSpec(query) {
  return request({
    url: '/system/productSpec/list',
    method: 'get',
    params: query
  })
}

// 查询产品规格参数
export function getSpecByProductId(productId) {
  return request({
    url: '/system/productSpec/product/' + productId,
    method: 'get',
    headers: { isToken: false }
  })
}

// 查询规格参数详细
export function getSpec(specId) {
  return request({
    url: '/system/productSpec/' + specId,
    method: 'get'
  })
}

// 新增规格参数
export function addSpec(data) {
  return request({
    url: '/system/productSpec',
    method: 'post',
    data: data
  })
}

// 修改规格参数
export function updateSpec(data) {
  return request({
    url: '/system/productSpec',
    method: 'put',
    data: data
  })
}

// 删除规格参数
export function delSpec(specId) {
  return request({
    url: '/system/productSpec/' + specId,
    method: 'delete'
  })
}

// 删除产品规格参数
export function delSpecByProductId(productId) {
  return request({
    url: '/system/productSpec/product/' + productId,
    method: 'delete'
  })
}