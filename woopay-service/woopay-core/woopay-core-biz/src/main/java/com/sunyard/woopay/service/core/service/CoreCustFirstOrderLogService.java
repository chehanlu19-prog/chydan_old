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

package com.sunyard.woopay.service.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.core.dto.req.CustFirstOrderReq;
import com.kuye.chydan.service.core.dto.resp.CustFirstOrderResp;
import com.sunyard.woopay.data.entity.CoreCodeInfo;
import com.sunyard.woopay.data.entity.CoreCustFirstOrderLog;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.po.StaticCodeFilePathQueryDto;
import com.sunyard.woopay.data.po.StoreStaticCodeDto;

import java.util.List;

/**
 * 客户首次订单记录
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:22
 */
public interface CoreCustFirstOrderLogService extends IService<CoreCustFirstOrderLog> {

    SingleResponse<CustFirstOrderResp> custFirstOrderQuery(CustFirstOrderReq req);

}
