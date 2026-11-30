import request from '@/utils/request'

// 查询客户列表
export function listCustomer(query) {
  return request({
    url: '/system/customer/list',
    method: 'get',
    params: query
  })
}

// 查询客户详细
export function getCustomer(customerId) {
  return request({
    url: '/system/customer/' + customerId,
    method: 'get'
  })
}

// 新增客户
export function addCustomer(data) {
  return request({
    url: '/system/customer',
    method: 'post',
    data: data
  })
}

// 修改客户
export function updateCustomer(data) {
  return request({
    url: '/system/customer',
    method: 'put',
    data: data
  })
}

// 删除客户
export function delCustomer(customerId) {
  return request({
    url: '/system/customer/' + customerId,
    method: 'delete'
  })
}

// 批量删除客户
export function delCustomers(customerIds) {
  return request({
    url: '/system/customer/' + customerIds,
    method: 'delete'
  })
}

// 重置客户密码
export function resetCustomerPwd(data) {
  return request({
    url: '/system/customer/resetPwd',
    method: 'put',
    data: data
  })
}

// 修改客户状态
export function changeCustomerStatus(data) {
  return request({
    url: '/system/customer/changeStatus',
    method: 'put',
    data: data
  })
}

// 导出客户
export function exportCustomer(query) {
  return request({
    url: '/system/customer/export',
    method: 'post',
    params: query
  })
}
