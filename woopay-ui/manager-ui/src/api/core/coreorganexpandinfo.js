/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

import request from '@/router/axios'

export function fetchList(query) {
  return request({
    url: '/core/coreorganexpandinfo/page',
    method: 'get',
    params: query
  })
}

export function addObj(obj) {
  return request({
    url: '/core/coreorganexpandinfo',
    method: 'post',
    data: obj
  })
}

export function getObj(id) {
  return request({
    url: '/core/coreorganexpandinfo/' + id,
    method: 'get'
  })
}

export function delObj(id) {
  return request({
    url: '/core/coreorganexpandinfo/' + id,
    method: 'delete'
  })
}

export function putObj(obj) {
  return request({
    url: '/core/coreorganexpandinfo',
    method: 'put',
    data: obj
  })
}

//【开户】按钮弹窗内的表单数据
export function getOpenWindowData(organId) {
  return request({
    url: '/core/coreorganexpandinfo/getOpenWindowData/' + organId,
    method: 'get'
  })
}


//影印件采集
export function uploadImage(data){
  return request({
    url: '/core/coreorganexpandinfo/uploadImage',
    method: 'post',
    data: data
  })
}
//影印件采集补交
export function uploadImagerRetry(data){
  return request({
    url: '/core/coreorganexpandinfo/retry/uploadImage',
    method: 'post',
    data: data
  })
}

//绑卡提交(organId必传)
export function bindBankCard(data){
  return request({
    url: '/core/coreorganexpandinfo/bindBankCard',
    method: 'post',
    data: data
  })
}
//绑卡确认
export function bindBankCardComfirm(data){
  return request({
    url: '/core/coreorganexpandinfo/bindBankCardComfirm',
    method: 'post',
    data: data
  })
}
//开户(organId必传)
export function accountOpen(data){
  return request({
    url: '/core/coreorganexpandinfo/account/open',
    method: 'post',
    data: data
  })
}
//签约入网
export function signApply(data){
  return request({
    url: '/core/coreorganexpandinfo/sign/apply',
    method: 'post',
    data: data
  })
}
//微信进件
export function incomeApply(data){
  return request({
    url: '/core/coreorganexpandinfo/income/apply',
    method: 'post',
    data: data
  })
}
