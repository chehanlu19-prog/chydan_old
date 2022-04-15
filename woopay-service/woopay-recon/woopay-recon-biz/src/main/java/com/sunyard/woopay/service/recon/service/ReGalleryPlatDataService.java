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

package com.sunyard.woopay.service.recon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.ReGalleryPlatData;

import java.util.List;

/**
 * 平台通道数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
public interface ReGalleryPlatDataService extends IService<ReGalleryPlatData> {

	void removeReGalleryPlatData(String billDate);

/*	R insertReGalleryPlatDataForSplit(String processId,String billDate);

	R insertReGalleryPlatDataForGallery(String processId,String billDate);*/

	R insertReGalleryPlatData(String processId,String billDate) throws Exception;

	List<String> findPlatBillData(String processId);

	int updateBatchByGalleryId(List<ReGalleryPlatData> dataList);

	int updateBatchFaildByGalleryId(List<ReGalleryPlatData> dataList);

	int updateReconStatusInitial(String processId,String galleryId);

}
