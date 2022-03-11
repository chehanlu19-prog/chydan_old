import request from '@/router/axios'

export function fetchList(query) {
  return request({
    url: '/recon/reconciliation/transReportTrend/queryList',
    method: 'get',
    params: query
  })
}