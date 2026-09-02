import request from '@/utils/request'
import dart from 'highlight.js/lib/languages/dart'

// 查询服务项列表
export function listServiceItem(query) {
  return request({
    url: '/business/serviceItem/list',
    method: 'get',
    params: query
  })
}

// 查询服务项详细
export function getServiceItem(id) {
  return request({
    url: '/business/serviceItem/' + id,
    method: 'get'
  })
}

// 新增服务项
export function addServiceItem(data) {
  return request({
    url: '/business/serviceItem',
    method: 'post',
    data: data
  })
}

// 修改服务项
export function updateServiceItem(data) {
  return request({
    url: '/business/serviceItem',
    method: 'put',
    data: data
  })
}

// 删除服务项
export function delServiceItem(id) {
  return request({
    url: '/business/serviceItem/' + id,
    method: 'delete'
  })
}

// 上架服务项
export function saleOn(id) {
  return request({
    url: '/business/serviceItem/'+ id ,
    method: 'patch',
    headers:{'cmd':'saleOn'}
  })
}

// 下架服务项
export function saleOff(id) {
  return request({
    url: '/business/serviceItem/' + id,
    method: 'patch',
    headers: { 'cmd': 'saleOff' }
  })
}

// 将已上架服务项加载到结算明细表的服务项部分
export function listStatementServiceItem(query) {
  return request({
    url: '/business/serviceItem/list/notpage',
    method: 'get',
    params: query
  })
}
// 获取审核信息
export function getAuditInfo(id) {
  return request({
    url: '/business/serviceItem/auditInfo/' + id,
    method: 'get'
  })
}

// 提交审核信息
export function submitAudit(data) {
  return request({
    url: '/business/serviceItem/submitAudit',
    method: 'post',
    data:data
  })
}