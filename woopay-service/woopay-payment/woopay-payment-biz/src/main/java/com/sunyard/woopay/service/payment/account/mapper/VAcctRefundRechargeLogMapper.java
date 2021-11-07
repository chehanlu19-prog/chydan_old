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

package com.sunyard.woopay.service.payment.account.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.payment.account.entity.VAcctRefundRechargeLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 虚拟账退款流水表
 *
 * @author daoq.c
 * @date 2021-04-11 11:28:19
 */
@Mapper
@DS("woopayx_account")
public interface VAcctRefundRechargeLogMapper extends WoopayBaseMapper<VAcctRefundRechargeLog> {

}
