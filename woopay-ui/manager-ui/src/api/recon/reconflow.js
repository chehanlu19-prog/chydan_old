import request from '@/router/axios'

export function fetchList(query) {
  return request({
    url: '/recon/reconciliation/reprocessList/queryPage',
    method: 'get',
    params: query
  })
}