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
    url: '/calc/calccostrule/page',
    method: 'get',
    params: query
  })
}

export function addObj(obj) {
  return request({
    url: '/calc/calccostrule',
    method: 'post',
    data: obj
  })
}

export function getObj(id) {
  return request({
    url: '/calc/calccostrule/' + id,
    method: 'get'
  })
}

export function delObj(id) {
  return request({
    url: '/calc/calccostrule/' + id,
    method: 'delete'
  })
}

export function putObj(obj) {
  return request({
    url: '/calc/calccostrule',
    method: 'put',
    data: obj
  })
}

//获取所属源
export function selectcoreorganinfo() {
  return request({
    url:'/core/coreorganinfo/all/selectDic',
    method: 'get'
  })
}
//获取人
export function selectUser() {
  return request({
    url:'/admin/user/userSelect',
    method: 'get'
  })
}

//获取所属计费类型
export function selectCalctype() {
  return request({
    url:'/admin/dict/type/calc_type',
    method: 'get'
  })
}
//获取所属计费类目
export function selectCalccategory() {
  return request({
    url:'/admin/dict/type/calc_category',
    method: 'get'
  })
}
//获取状态
export function selectCalcstatus() {
  return request({
    url:'/admin/dict/type/calc_status',
    method: 'get'
  })
}
//获取所属通道
export function getcoreacqgalleryinfo() {
  return request({
    url:'/core/coreacqgalleryinfo/info/selectDic',
    method: 'get'
  })
}

//获取支付方式编号
export function getpaymethodId() {
  return request({
    url:'/core/corepaymethinfo/info/selectDic',
    method: 'get'
  })
}

//获取支付产品类型
export function getpaychannel() {
  return request({
    url:'/admin/dict/type/pay_channel',
    method: 'get'
  })
}

//获取所属源类型即机构类型
export function getblngSrcType() {
  return request({
    url:'/admin/dict/type/core_organ_type',
    method: 'get'
  })
}

//规则名称是否重名
export function validateName(obj) {
  return request({
    url:'/calc/calccostrule/checkRuleName',
    method: 'post',
    data: obj
  })
}
