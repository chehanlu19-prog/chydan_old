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

package com.sunyard.woopay.credit.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.credit.dto.req.CrIouInfoReqDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 借据信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:25
 */
@Mapper
public interface CrIouInfoMapper extends WoopayBaseMapper<CrIouInfo> {

    Page<CrIouInfo> queryPage(@Param("page") Page page, @Param("crIouInfo") CrIouInfoReqDto crIouInfo);

}
