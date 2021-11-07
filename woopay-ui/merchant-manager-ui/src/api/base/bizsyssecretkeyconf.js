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
    url: '/base/bizsyssecretkeyconf/page',
    method: 'get',
    params: query
  })
}//查询分页数据

export function addObj(obj) {
  return request({
    url: '/base/bizsyssecretkeyconf',
    method: 'post',
    data: obj
  })
}

export function getObj(id) {
  return request({
    url: '/base/bizsyssecretkeyconf/' + id,
    method: 'get'
  })
}

export function delObj(id) {
  return request({
    url: '/base/bizsyssecretkeyconf/' + id,
    method: 'delete'
  })
}

export function putObj(obj) {
  return request({
    url: '/base/bizsyssecretkeyconf',
    method: 'put',
    data: obj
  })
}
export function putRemake(obj) {
  return request({
    url: '/base/bizsyssecretkeyconf/remake',
    method: 'put',
    data: obj
  })
}
