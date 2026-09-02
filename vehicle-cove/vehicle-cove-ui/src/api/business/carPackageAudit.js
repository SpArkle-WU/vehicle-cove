import request from '@/utils/request'

// 查询审核列表列表
export function listCarPackageAudit(query) {
  return request({
    url: '/business/carPackageAudit/list',
    method: 'get',
    params: query
  })
}

// 查询审核列表详细
export function getProcessImg(instanceId) {
  return request({
    url: '/business/carPackageAudit?instanceId=' + instanceId,
    method: 'get'
  })
}

/** 流程撤销 */
export function processCancel(id) {
  return request({
    url: '/business/carPackageAudit/' + id,
    method: 'patch'
  })
}

/** 查看历史审核列表  getHistoryTaskList */
export function getHistoryTaskList(instanceId) {
  return request({
    url: '/business/carPackageAudit/historyTaskList?instanceId=' + instanceId,
    method: 'get'
  })
}

// 查询我的待办任务列表  
export function todotaskList(query) {
  return request({
    url: '/business/carPackageAudit/todoTaskList',
    method: 'get',
    params: query
  })
}

// 发起审核
export function audit(data) {
  return request({
    url: '/business/carPackageAudit',
    method: 'patch',
    data:data,
    headers:{"cmd":"audit"}
  })
}

// 我的已办列表 doneTaskList
export function doneTaskList(query) {
  return request({
    url: '/business/carPackageAudit/doneTaskList',
    method: 'get',
    params: query
  })
}

