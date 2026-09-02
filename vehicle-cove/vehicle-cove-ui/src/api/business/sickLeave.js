import request from '@/utils/request'

// 查询病假单列表
export function listSickLeave(query) {
    return request({
        url: '/business/sickLeave/list',
        method: 'get',
        params: query
    })
}

// 获取病假单详情
export function getSickLeave(id) {
    return request({
        url: '/business/sickLeave/' + id,
        method: 'get'
    })
}

// 新增病假单
export function addSickLeave(data) {
    return request({
        url: '/business/sickLeave',
        method: 'post',
        data: data
    })
}

// 修改病假单
export function updateSickLeave(data) {
    return request({
        url: '/business/sickLeave',
        method: 'put',
        data: data
    })
}

// 删除病假单
export function deleteSickLeave(id) {
    return request({
        url: '/business/sickLeave/' + id,
        method: 'delete'
    })
}

// 发起审核
export function submitAudit(id, managerUserId) {
    return request({
        url: '/business/sickLeave/submitAudit/' + id,
        method: 'post',
        params: { managerUserId }
    })
}

// 流程撤销
export function processCancel(id) {
    return request({
        url: '/business/sickLeave/' + id,
        method: 'patch'
    })
}

// 查询流程图
export function getProcessImg(instanceId) {
    return request({
        url: '/business/sickLeave/processImage?instanceId=' + instanceId,
        method: 'get'
    })
}

// 查询我的待办任务列表
export function todotaskList(query) {
    return request({
        url: '/business/sickLeave/todoTaskList',
        method: 'get',
        params: query
    })
}

// 发起审批
export function audit(data) {
    return request({
        url: '/business/sickLeave',
        method: 'patch',
        data: data,
        headers: { cmd: 'audit' }
    })
}

// 我的已办列表
export function doneTaskList(query) {
    return request({
        url: '/business/sickLeave/doneTaskList',
        method: 'get',
        params: query
    })
}

// 查询审批历史
export function getHistoryTaskList(instanceId) {
    return request({
        url: '/business/sickLeave/historyTaskList?instanceId=' + instanceId,
        method: 'get'
    })
}
