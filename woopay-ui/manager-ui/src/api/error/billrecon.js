import request from '@/router/axios'

export function fetchList(obj) {
  return request({
    url: '/recon/reconciliation/orderCheckAcctErrResultDetailList/queryPage',
    method: 'get',
    params: obj
  })
}

export function fetchDeal(obj) {
  return request({
    url: '/recon/reconciliation/orderCheckAcctErrResultDetail/deal',
    method: 'put',
    data: obj
  })
}

export function queryList(query) {
  return request({
    url: '/recon/reconciliation/organInfos/queryList',
    method: 'get',
    params: query
  })
}