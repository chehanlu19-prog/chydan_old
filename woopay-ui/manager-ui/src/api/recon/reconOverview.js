import request from '@/router/axios'

export function fetchList(query) {
  return request({
    url: '/recon/reconciliation/transReportTrend/queryList',
    method: 'get',
    params: query
  })
}

export function statistics(query) {
  return request({
    url: '/recon/reconciliation/transReportTrend/sum',
    method: 'get',
    params: query
  })
}
