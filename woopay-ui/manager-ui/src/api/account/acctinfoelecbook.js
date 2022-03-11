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
    url: '/data/acctinfoelecbook/page',
    method: 'get',
    params: query
  })
}

export function addObj(obj) {
  return request({
    url: '/data/acctinfoelecbook',
    method: 'post',
    data: obj
  })
}
export function addRecharge(obj) {
  return request({
    url: '/exchange/exchange/order/inner/recharge',
    method: 'post',
    data: obj
  })
}
export function addObjBook(obj) {
  return request({
    url: '/account/acctinfoelecbook/openBook',
    method: 'post',
    data: obj
  })
}

export function getObjs(id) {
  return request({
    url: '/account/acctinfoelecbook/' + id,
    method: 'get'
  })
}

export function getObj(id) {
  return request({
    url: '/account/acctinfoelecbook/' + id,
    method: 'get'
  })
}

export function delObj(id) {
  return request({
    url: '/account/acctinfoelecbook/' + id,
    method: 'delete'
  })
}

export function putObj(obj) {
  return request({
    url: '/data/acctinfoelecbook',
    method: 'put',
    data: obj
  })
}

//提现方式
export function selectOrganWithdraw(obj) {
  return request({
    url: '/account/bankacctbindinfo/selectOrganWithdraw',
    method: 'post',
    data: obj
  })
}
//提现
export function withdraw(obj) {
  return request({
    url: '/exchange/exchange/acct/inner/withdraw',
    method: 'post',
    data: obj
  })
}
