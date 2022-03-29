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

package com.sunyard.woopay.service.order.controller;

import com.sunyard.woopay.service.order.service.OrderEsealCustInfoService;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 客户电子签章信息表
 *
 * @author pigx code generator
 * @date 2022-03-28 17:39:43
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/order/eseal" )
@Api(value = "eseal", tags = "客户电子签章信息表管理")
public class EsealCustInfoController {

    private final OrderEsealCustInfoService orderEsealCustInfoService;





}
