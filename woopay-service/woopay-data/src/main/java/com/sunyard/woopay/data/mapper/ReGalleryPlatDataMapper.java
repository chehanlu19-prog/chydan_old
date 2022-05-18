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
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.ReGalleryPlatData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 平台通道数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Mapper
public interface ReGalleryPlatDataMapper extends WoopayBaseMapper<ReGalleryPlatData> {

	void removeReGalleryPlatData(String billDate);

	int getSplitMax(String billDate);

	int getSplitMax1(String billDate);

	int getGalleryMax(String billDate);

	int insertReGalleryPlatDataForSplit(@Param("processId") String processId, @Param("billDay") String billDay, @Param("pageOne") int pageOne, @Param("pageTwo") int pageTwo);

	int insertReGalleryPlatDataForSplit1(@Param("processId") String processId, @Param("billDay") String billDay, @Param("pageOne") int pageOne, @Param("pageTwo") int pageTwo);

	int insertReGalleryPlatDataForGallery(@Param("processId") String processId, @Param("billDay") String billDay,@Param("pageOne") int pageOne,@Param("pageTwo") int pageTwo);

	List<String> findPlatBillData(String processId);

	int updateBatchByGalleryId(List<ReGalleryPlatData> dataList);

	int updateBatchFaildByGalleryId(List<ReGalleryPlatData> dataList);

	int updateReconStatusInitial(@Param("processId") String processId ,@Param("galleryId") String galleryId);

	List<OrderLogGallery> getGalleryRemark(String billDate);

	int insertReGalleryPlatDataForGalleryRemark(List<ReGalleryPlatData> reGalleryPlatData);
}
