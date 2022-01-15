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

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.entity.CoreCodeInfo;
import com.sunyard.woopay.data.po.StaticCodeFilePathQueryDto;
import com.sunyard.woopay.data.po.StoreStaticCodeDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 静态码信息表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:22
 */
@Mapper
public interface CoreCodeInfoMapper extends WoopayBaseMapper<CoreCodeInfo> {

	int updateDel(@Param("codeId")String codeId);

	List<StoreStaticCodeDto> querAllStaticCodeInfoByCondition(@Param("organId") String organId, @Param("storeId") String storeId);

	StaticCodeFilePathQueryDto queryStaticCodeFile(@Param("storeId") String storeId);
}
