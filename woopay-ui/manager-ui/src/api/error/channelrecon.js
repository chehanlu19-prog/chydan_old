import request from '@/router/axios'

export function fetchList(obj) {
  return request({
    url: '/recon/reconciliation/chnCheckAcctErrResultDetail/queryPage',
    method: 'get',
    params: obj
  })
}

export function fetchDeal(obj) {
  return request({
    url: '/recon/reconciliation/chnCheckAcctErrResultDetail/deal',
    method: 'put',
    params: obj
  })
}