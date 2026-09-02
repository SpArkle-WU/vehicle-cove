import request from '@/utils/request'

// 查询试驾列表
export function listDriveInfo(query) {
  return request({
    url: '/business/driveInfo/list',
    method: 'get',
    params: query
  })
}

// 查询试驾详细
export function getDriveInfo(id) {
  return request({
    url: '/business/driveInfo/' + id,
    method: 'get'
  })
}

// 新增试驾
export function addDriveInfo(data) {
  return request({
    url: '/business/driveInfo',
    method: 'post',
    data: data
  })
}

// 修改试驾
export function updateDriveInfo(data) {
  return request({
    url: '/business/driveInfo',
    method: 'put',
    data: data
  })
}

// 试驾反馈（局部修改）
export function updateDriveInfoOne(data) {
  return request({
    url: '/business/driveInfo/feedback',
    method: 'patch',
    data: data
  })
}

// 软删除（局部修改）
export function delDriveInfo(id) {
  return request({
    url: '/business/driveInfo/' + id,
    method: 'patch'
  })
}