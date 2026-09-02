import request from '@/utils/request'

// 查询客户列表
export function listCustomer(query) {
    return request({
        url: '/business/customerManager/list',
        method: 'get',
        params: query
    })
}

// 查询客户详情
export function getCustomer(id) {
    return request({
        url: '/business/customerManager/' + id,
        method: 'get'
    })
}

// 新增客户
export function addCustomer(data) {
    return request({
        url: '/business/customerManager',
        method: 'post',
        data: data
    })
}

// 修改客户
export function updateCustomer(data) {
    return request({
        url: '/business/customerManager',
        method: 'put',
        data: data
    })
}

// 删除客户
export function delCustomer(ids) {
    return request({
        url: '/business/customerManager/' + ids,
        method: 'delete'
    })
}

// 调整销售人员
export function assignSalesman(data) {
    return request({
        url: '/business/customerManager/assign',
        method: 'put',
        data: data
    })
}

// 更新客户状态
export function updateCustomerStatus(id, status) {
    return request({
        url: '/business/customerManager/status',
        method: 'put',
        params: { id, status }
    })
}

// 查询销售人员列表（用于下拉选择，按权限过滤：店长只看本店，管理员看全部）
export function listSalesman() {
    return request({
        url: '/business/customerManager/salesman/list',
        method: 'get'
    })
}