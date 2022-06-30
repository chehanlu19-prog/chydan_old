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
package com.sunyard.woopay.credit.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.credit.dto.req.LoanCancelNotifyReqDto;
import com.sunyard.woopay.credit.dto.resp.LoanCancelListRespDto;
import com.sunyard.woopay.credit.entity.CrLoanCancelNotify;
import com.sunyard.woopay.credit.mapper.CrLoanCancelNotifyMapper;
import com.sunyard.woopay.credit.service.CrLoanCancelNotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 资方放款取消通知表
 *
 * @author pigx code generator
 * @date 2022-05-30 17:14:31
 */
@Service
public class CrLoanCancelNotifyServiceImpl extends ServiceImpl<CrLoanCancelNotifyMapper, CrLoanCancelNotify> implements CrLoanCancelNotifyService {



}
