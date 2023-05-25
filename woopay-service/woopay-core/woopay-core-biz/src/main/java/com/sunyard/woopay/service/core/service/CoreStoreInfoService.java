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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.po.CoreStoreCardPo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.po.StoreExcelVo;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 门店信息表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:29
 */
public interface CoreStoreInfoService extends IService<CoreStoreInfo> {

	Page<CoreStoreInfo> pageInfo(Page page,CoreStoreInfo coreStoreInfo);

	R<String> saveInfo(CoreStoreInfo coreStoreInfo);

	R<String> updateInfo(CoreStoreInfo coreStoreInfo);

	R<String> deleteInfo(String id);

	CoreStoreInfo getCoreStore(String storeId,String organId,String storeName);

	R importStore(List<StoreExcelVo> storeVOList, BindingResult bindingResult, WoopayUser woopayUser, MultipartFile file) throws IOException;

	List<CoreStoreInfo> queryStoreInfoListByOrganId(String organId);

	List<CoreStoreInfo> queryStoreInfoListByDeptId(String deptId);

	Boolean countStore(String storeId,String organId,String storeName,String id);

	R importStorePoi(MultipartFile file) ;

	Page<CoreStoreCardPo> getCardInfoPage(Page page, CoreStoreInfo coreStoreInfo);
}
