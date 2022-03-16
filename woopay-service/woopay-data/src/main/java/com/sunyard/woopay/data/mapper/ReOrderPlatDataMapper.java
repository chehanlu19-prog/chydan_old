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
import com.sunyard.woopay.data.entity.ReOrderPlatData;
import com.sunyard.woopay.data.po.ReOrderPlatDataPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 平台订单数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Mapper
public interface ReOrderPlatDataMapper extends WoopayBaseMapper<ReOrderPlatData> {

	void removeReOrderPlatData(String billDate);

	int getOrderLogMax(String billDate);

	int getRefundMax(String billDate);

	int insertReOrderPlatDataForOrder(@Param("processId") String processId,@Param("BillDay") String BillDay,@Param("pageOne") int pageOne,@Param("pageTwo") int pageTwo);

	int insertReOrderPlatDataForReFund(@Param("processId") String processId,@Param("BillDay") String BillDay,@Param("pageOne") int pageOne,@Param("pageTwo") int pageTwo);

	int countPlatData(@Param("processId") String processId, @Param("nextReconFlag") String nextReconFlag);

	List<ReOrderPlatDataPo> pageQueryPlatData(@Param("pageSize") int pageSize, @Param("startIndex") int startIndex, @Param("processId") String processId, @Param("nextReconFlag") String nextReconFlag);


}
