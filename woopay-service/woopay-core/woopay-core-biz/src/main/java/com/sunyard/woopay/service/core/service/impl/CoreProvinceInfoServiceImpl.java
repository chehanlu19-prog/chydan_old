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
package com.sunyard.woopay.service.core.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.dto.resp.ProvinceResp;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreProvinceInfo;
import com.sunyard.woopay.data.mapper.CoreProvinceInfoMapper;
import com.sunyard.woopay.service.core.service.CoreCustomerInfService;
import com.sunyard.woopay.service.core.service.CoreProvinceInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 省份信息表
 *
 * @author pigx code generator
 * @date 2022-08-15 10:43:40
 */
@Service
public class CoreProvinceInfoServiceImpl extends ServiceImpl<CoreProvinceInfoMapper, CoreProvinceInfo> implements CoreProvinceInfoService {

	@Autowired
	private CoreCustomerInfService coreCustomerInfService;

	@Override
	public SingleResponse<ProvinceResp> getArea(String customerId) {

		CoreCustomerInf customerInf = coreCustomerInfService.getOne(Wrappers.lambdaQuery(CoreCustomerInf.class)
				.eq(CoreCustomerInf::getCustomerId,customerId)
				.eq(CoreCustomerInf::getDeletedFlag, "0"));
		if (customerInf == null) {
			return SingleResponse.buildFailure(BizDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg());
		}
		//根据身份证号获取用户户籍地
		ProvinceResp provinceResp = new ProvinceResp();
		String province = "";
		String city = "";
		String twoAreaCode = customerInf.getIdNo().substring(0,2);
		CoreProvinceInfo provinceQuery = super.getOne(Wrappers.lambdaQuery(CoreProvinceInfo.class)
				.eq(CoreProvinceInfo::getNumber,twoAreaCode+"0000"));
		if(null != provinceQuery){
			province = provinceQuery.getArea();
		}
		//直辖市
		if("11".equals(twoAreaCode) || "31".equals(twoAreaCode) || "50".equals(twoAreaCode) || "12".equals(twoAreaCode)){
			city = province;
		}else{
			CoreProvinceInfo cityQuery = super.getOne(Wrappers.lambdaQuery(CoreProvinceInfo.class)
					.eq(CoreProvinceInfo::getNumber,customerInf.getIdNo().substring(0,4)+"00"));
			if(null != cityQuery){
				city = cityQuery.getArea();
			}
		}
		provinceResp.setProvince(province);
		provinceResp.setCity(city);
		return SingleResponse.buildSuccess(provinceResp);
	}
}
