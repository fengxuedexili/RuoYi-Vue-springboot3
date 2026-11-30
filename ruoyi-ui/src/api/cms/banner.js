import request from '@/utils/request'

// 查询轮播列表
export function listBanner(query) {
  return request({
    url: '/cms/admin/banner/list',
    method: 'get',
    params: query
  })
}

// 查询轮播详细
export function getBanner(bannerId) {
  return request({
    url: '/cms/admin/banner/' + bannerId,
    method: 'get'
  })
}

// 新增轮播
export function addBanner(data) {
  return request({
    url: '/cms/admin/banner',
    method: 'post',
    data: data
  })
}

// 修改轮播
export function updateBanner(data) {
  return request({
    url: '/cms/admin/banner',
    method: 'put',
    data: data
  })
}

// 修改轮播状态
export function changeBannerStatus(data) {
  return request({
    url: '/cms/admin/banner/changeStatus',
    method: 'put',
    data: data
  })
}

// 删除轮播
export function delBanner(bannerIds) {
  const ids = Array.isArray(bannerIds) ? bannerIds.join(',') : bannerIds
  return request({
    url: '/cms/admin/banner/' + ids,
    method: 'delete'
  })
}
