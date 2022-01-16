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
    url: '/core/corestoreinfo/page',
    method: 'get',
    params: query
  })
}

export function addObj(obj) {
  return request({
    url: '/core/corestoreinfo',
    method: 'post',
    data: obj
  })
}

export function getObj(id) {
  return request({
    url: '/core/corestoreinfo/' + id,
    method: 'get'
  })
}

export function delObj(id) {
  return request({
    url: '/core/corestoreinfo/' + id,
    method: 'delete'
  })
}

export function putObj(obj) {
  return request({
    url: '/core/corestoreinfo',
    method: 'put',
    data: obj
  })
}

//根据部门获取门店所有
export function getStoreByDeptId(deptId) {
  return request({
    url: '/core/corestoreinfo/store/' + deptId,
    method: 'get'
  })
}

/*
* 静态码*/
export function codeDownload(obj) {
  return request({
    url: '/core/corecodeinfo/download',
    method: 'post',
    data: obj
  })
}

export function codeGene(obj) {
  return request({
    url: '/core/corecodeinfo/generate',
    method: 'post',
    data: obj
  })
}

export function codeRegene(obj) {
  return request({
    url: '/core/corecodeinfo/reGenerate',
    method: 'post',
    data: obj
  })
}

export function codeGeneQuery(obj) {
  return request({
    url: '/core/corecodeinfo/allStoreStaticCodeGeneQuery',
    method: 'post',
    data: obj
  })
}
