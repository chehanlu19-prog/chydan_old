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
package com.sunyard.woopay.service.order.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.entity.DataboardCusum;
import com.sunyard.woopay.data.mapper.DataboardCusumMapper;
import com.sunyard.woopay.data.po.CusumQueryPo;
import com.sunyard.woopay.data.po.CusumQueryReqDto;
import com.sunyard.woopay.data.po.CusumQueryRespPo;
import com.sunyard.woopay.service.order.sendMerchant.util.StringUtil;
import com.sunyard.woopay.service.order.service.DataboardCusumService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 累计看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Service
public class DataboardCusumServiceImpl extends ServiceImpl<DataboardCusumMapper, DataboardCusum> implements DataboardCusumService {

	@Override
	public int saveOrUpdate(DataboardCusum databoardCusum,String nowDate) {
		//查询有无当日数据
		QueryWrapper todayWq = new QueryWrapper();
		todayWq.eq("cusum_date",nowDate);
		DataboardCusum todayCusum = baseMapper.selectOne(todayWq);
		if(null == todayCusum){
			QueryWrapper yesterdayWq = new QueryWrapper();
			yesterdayWq.eq("cusum_date", LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			DataboardCusum yesterdayCusum = baseMapper.selectOne(yesterdayWq);
			if(null != yesterdayCusum){
				yesterdayCusum.setId(null);
				yesterdayCusum.setCusumDate(LocalDateTime.now());
				yesterdayCusum.setTodayOvdOrderNum(0);
				yesterdayCusum.setCreatedTime(null);
				yesterdayCusum.setUpdatedTime(null);
				baseMapper.insert(yesterdayCusum);//复制昨日数据
			}
		}
		return baseMapper.updateCusum(databoardCusum,nowDate);//update
	}

	@Override
	public List<CusumQueryRespPo> cusumQuery(Page page, CusumQueryReqDto cusumQueryReqDto) {
		List<CusumQueryRespPo> respList = new ArrayList<>();
		List<CusumQueryRespPo> listPage = baseMapper.cusumQuery(page,cusumQueryReqDto);
		for(CusumQueryRespPo cusumPo:listPage){
			CusumQueryRespPo ydayCusumPo = baseMapper.cusumQueryByDate(cusumPo.getCusumDate().minusDays(1).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			if(null != ydayCusumPo){
				CusumQueryPo ydayCusumResultPo = cacl(cusumPo,ydayCusumPo);
				cusumPo.setYdayCusumPerc(ydayCusumResultPo);
			}
			CusumQueryRespPo lweekCusumPo = baseMapper.cusumQueryByDate(cusumPo.getCusumDate().minusDays(7).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			if(null != lweekCusumPo){
				CusumQueryPo lweekCusumResultPo = cacl(cusumPo,lweekCusumPo);
				cusumPo.setLweekCusumPerc(lweekCusumResultPo);
			}
			respList.add(cusumPo);
		}
		return respList;
	}


	public CusumQueryPo cacl(CusumQueryRespPo cusumPo,CusumQueryRespPo caclCusumPo){
		CusumQueryPo cusumQueryPo = new CusumQueryPo();
		//累计下单人数

		if(null != cusumPo.getCusumOrderNum() && null != caclCusumPo.getCusumOrderNum()){
			cusumQueryPo.setOrderNumPerc(cacl(new BigDecimal(cusumPo.getCusumOrderNum().toString()),new BigDecimal(caclCusumPo.getCusumOrderNum().toString())));
		}
		//累计下单客户数
		if(null != cusumPo.getCusumCustNum() && null != caclCusumPo.getCusumCustNum()){
			cusumQueryPo.setCustNumPerc(cacl(new BigDecimal(cusumPo.getCusumCustNum().toString()),new BigDecimal(caclCusumPo.getCusumCustNum().toString())));
		}
		//累计授信成功用户数
		if(null != cusumPo.getCusumCreditSuccNum() && null != caclCusumPo.getCusumCreditSuccNum()){
			cusumQueryPo.setCreditSuccNumPerc(cacl(new BigDecimal(cusumPo.getCusumCreditSuccNum().toString()),new BigDecimal(caclCusumPo.getCusumCreditSuccNum().toString())));
		}
		//累计交易总金额
		cusumQueryPo.setGmvPerc(cacl(cusumPo.getCusumGmv(),caclCusumPo.getCusumGmv()));
//		if(null != cusumPo.getCusumGmv() && null != caclCusumPo.getCusumGmv() && !BigDecimal.ZERO.equals(caclCusumPo.getCusumGmv())) {
//			cusumQueryPo.setGmvPerc(cusumPo.getCusumGmv().subtract(caclCusumPo.getCusumGmv()).divide(caclCusumPo.getCusumGmv(),4,BigDecimal.ROUND_HALF_UP).toString());
//		}
		//累计签约商户数
		if(null != cusumPo.getCusumContractorNum() && null != caclCusumPo.getCusumContractorNum()){
//			cusumQueryPo.setContractorNumPerc(String.valueOf((cusumPo.getCusumContractorNum()-caclCusumPo.getCusumContractorNum())/caclCusumPo.getCusumContractorNum()));
			cusumQueryPo.setContractorNumPerc(cacl(new BigDecimal(cusumPo.getCusumContractorNum().toString()),new BigDecimal(caclCusumPo.getCusumContractorNum().toString())));
		}
		//累计违约率
		if(StringUtil.isNotEmpty(cusumPo.getCusumDefaultRate()) && StringUtil.isNotEmpty(caclCusumPo.getCusumDefaultRate()) && !"0.00".equals(caclCusumPo.getCusumDefaultRate())){
//			cusumQueryPo.setDefaultRatePerc(new BigDecimal(cusumPo.getCusumDefaultRate()).subtract(new BigDecimal(caclCusumPo.getCusumDefaultRate())).divide(new BigDecimal(caclCusumPo.getCusumDefaultRate()),4,BigDecimal.ROUND_HALF_UP).toString());
			cusumQueryPo.setDefaultRatePerc(cacl(new BigDecimal(cusumPo.getCusumDefaultRate()),new BigDecimal(caclCusumPo.getCusumDefaultRate())));
		}
		//累计曾违约客户数
		if(null != cusumPo.getCusumDefCustNum() && null != caclCusumPo.getCusumDefCustNum()){
//			cusumQueryPo.setDefCustNumPerc(String.valueOf((cusumPo.getCusumDefCustNum()-caclCusumPo.getCusumDefCustNum())/caclCusumPo.getCusumDefCustNum()));
			cusumQueryPo.setDefCustNumPerc(cacl(new BigDecimal(cusumPo.getCusumDefCustNum().toString()),new BigDecimal(caclCusumPo.getCusumDefCustNum())));
		}
		//逾期订单率
		if(StringUtil.isNotEmpty(cusumPo.getOverdueOrderRate()) && StringUtil.isNotEmpty(caclCusumPo.getOverdueOrderRate()) && !"0.00".equals(caclCusumPo.getOverdueOrderRate())){
//			cusumQueryPo.setOverdueOrderRatePerc((new BigDecimal(cusumPo.getOverdueOrderRate()).subtract(new BigDecimal(caclCusumPo.getOverdueOrderRate())).divide(new BigDecimal(caclCusumPo.getOverdueOrderRate()),4,BigDecimal.ROUND_HALF_UP)).toString());
			cusumQueryPo.setOverdueOrderRatePerc(cacl(new BigDecimal(cusumPo.getOverdueOrderRate()),new BigDecimal(caclCusumPo.getOverdueOrderRate())));
		}
		//累计服务费收入
		cusumQueryPo.setServiceFeePerc(cacl(cusumPo.getCusumServiceFee(),caclCusumPo.getCusumServiceFee()));
//		if(null != cusumPo.getCusumServiceFee() && null != caclCusumPo.getCusumServiceFee() && !BigDecimal.ZERO.equals(caclCusumPo.getCusumServiceFee())){
//			cusumQueryPo.setServiceFeePerc((cusumPo.getCusumServiceFee().subtract(caclCusumPo.getCusumServiceFee()).divide(caclCusumPo.getCusumServiceFee(),4,BigDecimal.ROUND_HALF_UP)).toString());
//		}
		//平均费率
		if(StringUtil.isNotEmpty(cusumPo.getFeeAverageRate()) && StringUtil.isNotEmpty(caclCusumPo.getFeeAverageRate()) && !"0.00".equals(caclCusumPo.getFeeAverageRate())){
//			cusumQueryPo.setFeeAverageRatePerc((new BigDecimal(cusumPo.getFeeAverageRate()).subtract(new BigDecimal(caclCusumPo.getFeeAverageRate())).divide(new BigDecimal(caclCusumPo.getFeeAverageRate()),4,BigDecimal.ROUND_HALF_UP)).toString());
			cusumQueryPo.setFeeAverageRatePerc(cacl(new BigDecimal(cusumPo.getFeeAverageRate()),new BigDecimal(caclCusumPo.getFeeAverageRate())));
		}
		//累计全平台订单数
		if(null != cusumPo.getCusumTotalOrderNum() && null != caclCusumPo.getCusumTotalOrderNum()){
//			cusumQueryPo.setTotalOrderNumPerc(String.valueOf((cusumPo.getCusumTotalOrderNum()-caclCusumPo.getCusumTotalOrderNum())/caclCusumPo.getCusumTotalOrderNum()));
			cusumQueryPo.setTotalOrderNumPerc(cacl(new BigDecimal(cusumPo.getCusumTotalOrderNum().toString()),new BigDecimal(caclCusumPo.getCusumTotalOrderNum().toString())));
		}
		//累计全平台客户数
		if(null != cusumPo.getCusumTotalCustNum() && null != caclCusumPo.getCusumTotalCustNum()){
//			cusumQueryPo.setTotalCustNumPerc(String.valueOf((cusumPo.getCusumTotalCustNum()-caclCusumPo.getCusumTotalCustNum())/caclCusumPo.getCusumTotalCustNum()));
			cusumQueryPo.setTotalCustNumPerc(cacl(new BigDecimal(cusumPo.getCusumTotalCustNum().toString()),new BigDecimal(caclCusumPo.getCusumTotalCustNum().toString())));
		}
		//累计全平台交易总金额
		cusumQueryPo.setTotalGmvPerc(cacl(cusumPo.getCusumTotalGmv(),caclCusumPo.getCusumTotalGmv()));
//		if(null != cusumPo.getCusumTotalGmv() && null != caclCusumPo.getCusumTotalGmv() && !BigDecimal.ZERO.equals(caclCusumPo.getCusumTotalGmv())){
////			cusumQueryPo.setTotalGmvPerc(String.valueOf(cusumPo.getCusumTotalGmv().subtract(caclCusumPo.getCusumTotalGmv()).divide(caclCusumPo.getCusumTotalGmv(),4,BigDecimal.ROUND_HALF_UP)));
//		}
		return cusumQueryPo;
	}

	public String cacl(BigDecimal newNum,BigDecimal oldNum){
		String caclNum = "";
		if(null != oldNum && null != newNum && !BigDecimal.ZERO.equals(oldNum)){
			caclNum = String.valueOf(newNum.subtract(oldNum).divide(oldNum,4,BigDecimal.ROUND_HALF_UP));
		}
		return caclNum;
	}
}
