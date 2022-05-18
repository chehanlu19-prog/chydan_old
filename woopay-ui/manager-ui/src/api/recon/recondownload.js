import request from '@/router/axios'

export function fetchList(query) {
  return request({
    url: '/recon/reconciliation/merchantCheckAcctList/queryPage',
    method: 'get',
    params: query
  })
}

export function fetchPlatList(query) {
  return request({
    url: '/recon/reconciliation/platCheckAcctList/queryPage',
    method: 'get',
    params: query
  })
}

export function fetchFundList(query) {
  return request({
    url: '/recon/reconciliation/fundCheckAcctList/queryPage',
    method: 'get',
    params: query
  })
}
