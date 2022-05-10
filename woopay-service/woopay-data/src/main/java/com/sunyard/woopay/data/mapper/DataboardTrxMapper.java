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

package com.sunyard.woopay.data.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.entity.DataboardTrx;
import com.sunyard.woopay.data.po.TrxQueryReqDto;
import com.sunyard.woopay.data.po.TrxQueryRespPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 交易看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Mapper
public interface DataboardTrxMapper extends WoopayBaseMapper<DataboardTrx> {

	int updateTrx(@Param("databoardTrx") DataboardTrx databoardTrx,@Param("nowDate") String nowDate);

	Page<TrxQueryRespPo> trxQuery(@Param("page") Page page, @Param("query") TrxQueryReqDto trxQueryReqDto);

}
