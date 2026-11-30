import request from '@/utils/request'
import { parseStrEmpty } from "@/utils/ruoyi"

// 查询产品列表
export function listProduct(query) {
  return request({
    url: '/system/product/list',
    method: 'get',
    params: query
  })
}

// 查询产品详细
export function getProduct(productId) {
  return request({
    url: '/system/product/' + parseStrEmpty(productId),
    method: 'get'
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

// 提交审核
export function submitProduct(productId) {
  return request({
    url: '/system/product/submit/' + productId,
    method: 'post'
  })
}

// 审核通过
export function approveProduct(productId) {
  return request({
    url: '/system/product/approve/' + productId,
    method: 'post'
  })
}

// 审核驳回
export function rejectProduct(data) {
  return request({
    url: '/system/product/reject',
    method: 'post',
    data: data
  })
}

// 发布
export function publishProduct(productId) {
  return request({
    url: '/system/product/publish/' + productId,
    method: 'post'
  })
}

// 下架
export function offlineProduct(productId) {
  return request({
    url: '/system/product/offline/' + productId,
    method: 'post'
  })
}

// 重新编辑（已下架 → 草稿）
export function reeditProduct(productId) {
  return request({
    url: '/system/product/reedit/' + productId,
    method: 'post'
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