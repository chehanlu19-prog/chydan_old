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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.ReOrderPlatData;
import com.sunyard.woopay.data.po.ReOrderPlatDataPo;

import java.util.List;

/**
 * 平台订单数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
public interface ReOrderPlatDataService extends IService<ReOrderPlatData> {

	void removeReOrderPlatData(String billDate);

	/*R insertReOrderPlatDataForOrder(String processId,String billDate);

	R insertReOrderPlatDataForReFund(String processId,String billDate);*/

	R insertReOrderPlatDate(String processId,String billDate) throws Exception;

	int count(String processId, String billDate, String nextReconFlag);

	List<ReOrderPlatDataPo> page(int size, int index, String processId, String billDate, String nextReconFlag);
}
