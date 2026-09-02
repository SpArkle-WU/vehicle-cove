import request from '@/utils/request'
// 查询结算单明细列表
export function getStatementItemList(statementId) {
  return request({
    url: '/business/StatementItem/list',
    method: 'get',
    params: { statementId: statementId }
  })
}

// 保存结算单明细（批量）
export function addStatementItem(data) {
  return request({
    url: '/business/StatementItem/batch',
    method: 'post',
    data: data
  })
}

// 支付
export function payStatementItem(data) {
  return request({
    url: '/business/StatementItem/pay',
    method: 'post',
    data: data
  })
}
