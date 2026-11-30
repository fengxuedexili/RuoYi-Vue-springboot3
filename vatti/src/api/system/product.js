import request from '@/utils/request'
import { parseStrEmpty } from "@/utils/ruoyi"

// 查询产品列表
export function listProduct(query) {
  return request({
    url: '/system/product/list',
    method: 'get',
    params: query,
    headers: { isToken: false }
  })
}

// 查询产品详细
export function getProduct(productId) {
  return request({
    url: '/system/product/' + parseStrEmpty(productId),
    method: 'get',
    headers: { isToken: false }
  })
}

// 新增产品
export function addProduct(data) {
  return request({
    url: '/system/product',
    method: 'post',
    data: data
  })
}

// 修改产品
export function updateProduct(data) {
  return request({
    url: '/system/product',
    method: 'put',
    data: data
  })
}

// 删除产品
export function delProduct(productId) {
  // 确保 productId 是一个字符串
  const ids = Array.isArray(productId) ? productId.join(',') : productId;
  return request({
    url: '/system/product/' + ids,
    method: 'delete'
  })
}