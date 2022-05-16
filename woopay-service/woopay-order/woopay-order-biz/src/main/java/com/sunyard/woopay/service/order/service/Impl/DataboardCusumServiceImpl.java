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
import com.sunyard.woopay.data.po.ComparePo;
import com.sunyard.woopay.data.po.CusumOrderPo;
import com.sunyard.woopay.data.po.CusumQueryReqDto;
import com.sunyard.woopay.data.po.CusumQueryRespPo;
import com.sunyard.woopay.service.order.dto.resp.CusumCompareRespDto;
import com.sunyard.woopay.service.order.dto.resp.CusumQueryRespDto;
import com.sunyard.woopay.service.order.sendMerchant.util.StringUtil;
import com.sunyard.woopay.service.order.service.DataboardCusumService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
	public CusumQueryRespDto cusumQuery(Page page, CusumQueryReqDto cusumQueryReqDto) {
		CusumQueryRespDto cusumQueryRespDto = new CusumQueryRespDto();
		Page<CusumQueryRespPo> listPage = baseMapper.cusumQuery(page,cusumQueryReqDto);
		List<CusumQueryRespPo> list = listPage.getRecords();
		cusumQueryRespDto.setList(list);
		cusumQueryRespDto.setTotal(listPage.getTotal());
		cusumQueryRespDto.setCurrent(listPage.getCurrent());
		cusumQueryRespDto.setSize(listPage.getSize());
		return cusumQueryRespDto;
	}

	@Override
	public CusumCompareRespDto cusumCompare(CusumQueryReqDto cusumQueryReqDto) {
		CusumCompareRespDto cusumCompareRespDto = new CusumCompareRespDto();
		CusumQueryRespPo respPo = baseMapper.cusumQuery(cusumQueryReqDto);
		if(null == respPo){
			return null;
		}
		//查询昨日
		CusumQueryRespPo ydayCusumPo = baseMapper.cusumQueryByDate(respPo.getCusumDate().minusDays(1).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		//查询上周
		CusumQueryRespPo lweekCusumPo = baseMapper.cusumQueryByDate(respPo.getCusumDate().minusDays(7).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));

		cusumCompareRespDto = cacl(respPo,ydayCusumPo,lweekCusumPo);

		return cusumCompareRespDto;
	}

	/**
	 * 跑批更新累计看板数据
	 * @param
	 * @return
	 */
	@Override
	public int cusumDataboard(String merchantId) {
		DataboardCusum databoardCusum = new DataboardCusum();
		//累计订单数 累计下单人数 累计交易总金额 累计服务费收入
		CusumOrderPo stagePo = baseMapper.cusumStageOrder(merchantId);
		if(null != stagePo){
			databoardCusum.setCusumOrderNum(stagePo.getCusumOrderNum());
			databoardCusum.setCusumCustNum(stagePo.getCusumCustNum());
			databoardCusum.setCusumGmv(stagePo.getCusumGmv());
			databoardCusum.setCusumServiceFee(stagePo.getCusumServiceFee());
		}
		//累计全平台订单数 累计全平台下单人数 累计全平台交易总金额
		CusumOrderPo allPo = baseMapper.cusumAllOrder(merchantId);
		if(null != allPo){
			databoardCusum.setCusumTotalOrderNum(allPo.getCusumTotalOrderNum());
			databoardCusum.setCusumTotalCustNum(allPo.getCusumTotalCustNum());
			databoardCusum.setCusumTotalGmv(allPo.getCusumTotalGmv());
		}
		//累计授信成功用户数
		String creditSucc = baseMapper.cusumCreditOrder();
		if(StringUtil.isNotEmpty(creditSucc)){
			databoardCusum.setCusumCreditSuccNum(Integer.valueOf(creditSucc));
		}
		//累计签约商户数
		String contractorNum = baseMapper.cusumContractor();
		if(StringUtil.isNotEmpty(contractorNum)){
			databoardCusum.setCusumContractorNum(Integer.valueOf(contractorNum));
		}
		//累计逾期订单数 累计曾违约用户数
		CusumOrderPo defPo = baseMapper.cusumOvdOrder(merchantId);
		if(null != defPo){
			databoardCusum.setCusumOvdOrderNum(defPo.getCusumOvdOrderNum());
			databoardCusum.setCusumDefCustNum(defPo.getCusumDefCustNum());
		}
		//当日在逾期状态订单数
		String todayOvdOrderNum = baseMapper.todayOvdOrder(merchantId);
		if(StringUtil.isNotEmpty(todayOvdOrderNum)){
			databoardCusum.setTodayOvdOrderNum(Integer.valueOf(todayOvdOrderNum));
		}
		//累计提前清账数
		String earlyClear = baseMapper.cusumEarlyclear(null,merchantId);
		if(StringUtil.isNotEmpty(earlyClear)){
			databoardCusum.setCusumEarlyclearNum(Integer.valueOf(earlyClear));
		}
		databoardCusum.setCusumDate(LocalDateTime.now().minusDays(1));

		//查询今日数据
		QueryWrapper yesterdayWq = new QueryWrapper();
		yesterdayWq.eq("cusum_date", LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		DataboardCusum yesterdayCusum = baseMapper.selectOne(yesterdayWq);
		if(null != yesterdayCusum){
			baseMapper.deleteById(yesterdayCusum.getId());
		}
		return baseMapper.insert(databoardCusum);
	}


	public CusumCompareRespDto cacl(CusumQueryRespPo cusumPo,CusumQueryRespPo caclCusumPo,CusumQueryRespPo lweekCusumPo){
		CusumCompareRespDto cusumQueryPo = new CusumCompareRespDto();
		if(null == caclCusumPo && null == lweekCusumPo){
			//累计下单人数
			if(null != cusumPo.getCusumOrderNum()){
				cusumQueryPo.setCusumOrderNum(calc(new BigDecimal(cusumPo.getCusumOrderNum().toString()),null,null));
			}
			//累计下单客户数
			if(null != cusumPo.getCusumCustNum()){
				cusumQueryPo.setCusumCustNum(calc(new BigDecimal(cusumPo.getCusumCustNum().toString()),null,null));
			}
			//累计授信成功用户数
			if(null != cusumPo.getCusumCreditSuccNum()){
				cusumQueryPo.setCusumCreditSuccNum(calc(new BigDecimal(cusumPo.getCusumCreditSuccNum().toString()),null,null));
			}
			//累计交易总金额
			cusumQueryPo.setCusumGmv(calc(cusumPo.getCusumGmv(),null,null));
			//累计签约商户数
			if(null != cusumPo.getCusumContractorNum()){
				cusumQueryPo.setCusumContractorNum(calc(new BigDecimal(cusumPo.getCusumContractorNum().toString()),null,null));
			}
			//累计违约率
			if(StringUtil.isNotEmpty(cusumPo.getCusumDefaultRate())){
				cusumQueryPo.setCusumDefaultRate(calc(new BigDecimal(cusumPo.getCusumDefaultRate()),null,null));
			}
			//累计曾违约客户数
			if(null != cusumPo.getCusumDefCustNum()){
				cusumQueryPo.setCusumDefCustNum(calc(new BigDecimal(cusumPo.getCusumDefCustNum().toString()),null,null));
			}
			//逾期订单率
			if(StringUtil.isNotEmpty(cusumPo.getOverdueOrderRate())){
				cusumQueryPo.setOverdueOrderRate(calc(new BigDecimal(cusumPo.getOverdueOrderRate()),null,null));
			}
			//累计服务费收入
			cusumQueryPo.setCusumServiceFee(calc(cusumPo.getCusumServiceFee(),null,null));
			//平均费率
			if(StringUtil.isNotEmpty(cusumPo.getFeeAverageRate())){
				cusumQueryPo.setFeeAverageRate(calc(new BigDecimal(cusumPo.getFeeAverageRate()),null,null));
			}
			//累计全平台订单数
			if(null != cusumPo.getCusumTotalOrderNum()){
				cusumQueryPo.setCusumTotalOrderNum(calc(new BigDecimal(cusumPo.getCusumTotalOrderNum().toString()),null,null));
			}
			//累计全平台客户数
			if(null != cusumPo.getCusumTotalCustNum()){
				cusumQueryPo.setCusumTotalCustNum(calc(new BigDecimal(cusumPo.getCusumTotalCustNum().toString()),null,null));
			}
			//累计全平台交易总金额
			cusumQueryPo.setCusumTotalGmv(calc(cusumPo.getCusumTotalGmv(),null,null));
		}else if(null == caclCusumPo && null != lweekCusumPo){
			//累计下单人数
			if(null != cusumPo.getCusumOrderNum() && null != lweekCusumPo.getCusumOrderNum()){
				cusumQueryPo.setCusumOrderNum(calc(new BigDecimal(cusumPo.getCusumOrderNum().toString()),null,new BigDecimal(lweekCusumPo.getCusumOrderNum().toString())));
			}
			//累计下单客户数
			if(null != cusumPo.getCusumCustNum() && null != lweekCusumPo.getCusumCustNum()){
				cusumQueryPo.setCusumCustNum(calc(new BigDecimal(cusumPo.getCusumCustNum().toString()),null,new BigDecimal(lweekCusumPo.getCusumCustNum().toString())));
			}
			//累计授信成功用户数
			if(null != cusumPo.getCusumCreditSuccNum() && null != lweekCusumPo.getCusumCreditSuccNum()){
				cusumQueryPo.setCusumCreditSuccNum(calc(new BigDecimal(cusumPo.getCusumCreditSuccNum().toString()),null,new BigDecimal(lweekCusumPo.getCusumCreditSuccNum().toString())));
			}
			//累计交易总金额
			cusumQueryPo.setCusumGmv(calc(cusumPo.getCusumGmv(),caclCusumPo.getCusumGmv(),null));
			//累计签约商户数
			if(null != cusumPo.getCusumContractorNum() && null != lweekCusumPo.getCusumContractorNum()){
				cusumQueryPo.setCusumContractorNum(calc(new BigDecimal(cusumPo.getCusumContractorNum().toString()),null,new BigDecimal(lweekCusumPo.getCusumContractorNum().toString())));
			}
			//累计违约率
			if(StringUtil.isNotEmpty(cusumPo.getCusumDefaultRate()) && StringUtil.isNotEmpty(lweekCusumPo.getCusumDefaultRate()) && !"0.00".equals(lweekCusumPo.getCusumDefaultRate())){
				cusumQueryPo.setCusumDefaultRate(calc(new BigDecimal(cusumPo.getCusumDefaultRate()),null,new BigDecimal(lweekCusumPo.getCusumDefaultRate())));
			}
			//累计曾违约客户数
			if(null != cusumPo.getCusumDefCustNum() && null != lweekCusumPo.getCusumDefCustNum()){
				cusumQueryPo.setCusumDefCustNum(calc(new BigDecimal(cusumPo.getCusumDefCustNum().toString()),null,new BigDecimal(lweekCusumPo.getCusumDefCustNum())));
			}
			//逾期订单率
			if(StringUtil.isNotEmpty(cusumPo.getOverdueOrderRate()) && StringUtil.isNotEmpty(lweekCusumPo.getOverdueOrderRate()) && !"0.00".equals(lweekCusumPo.getOverdueOrderRate())){
				cusumQueryPo.setOverdueOrderRate(calc(new BigDecimal(cusumPo.getOverdueOrderRate()),null,new BigDecimal(lweekCusumPo.getOverdueOrderRate())));
			}
			//累计服务费收入
			cusumQueryPo.setCusumServiceFee(calc(cusumPo.getCusumServiceFee(),null,lweekCusumPo.getCusumServiceFee()));
			//平均费率
			if(StringUtil.isNotEmpty(cusumPo.getFeeAverageRate()) && StringUtil.isNotEmpty(lweekCusumPo.getFeeAverageRate()) && !"0.00".equals(lweekCusumPo.getFeeAverageRate())){
				cusumQueryPo.setFeeAverageRate(calc(new BigDecimal(cusumPo.getFeeAverageRate()),null,new BigDecimal(lweekCusumPo.getFeeAverageRate())));
			}
			//累计全平台订单数
			if(null != cusumPo.getCusumTotalOrderNum() && null != lweekCusumPo.getCusumTotalOrderNum()){
				cusumQueryPo.setCusumTotalOrderNum(calc(new BigDecimal(cusumPo.getCusumTotalOrderNum().toString()),null,new BigDecimal(lweekCusumPo.getCusumTotalOrderNum().toString())));
			}
			//累计全平台客户数
			if(null != cusumPo.getCusumTotalCustNum() && null != lweekCusumPo.getCusumTotalCustNum()){
				cusumQueryPo.setCusumTotalCustNum(calc(new BigDecimal(cusumPo.getCusumTotalCustNum().toString()),null,new BigDecimal(lweekCusumPo.getCusumTotalCustNum().toString())));
			}
			//累计全平台交易总金额
			cusumQueryPo.setCusumTotalGmv(calc(cusumPo.getCusumTotalGmv(),null,lweekCusumPo.getCusumTotalGmv()));
		}else if(null !=caclCusumPo && null == lweekCusumPo){
			//累计下单人数
			if(null != cusumPo.getCusumOrderNum() && null != caclCusumPo.getCusumOrderNum()){
				cusumQueryPo.setCusumOrderNum(calc(new BigDecimal(cusumPo.getCusumOrderNum().toString()),new BigDecimal(caclCusumPo.getCusumOrderNum().toString()),null));
			}
			//累计下单客户数
			if(null != cusumPo.getCusumCustNum() && null != caclCusumPo.getCusumCustNum()){
				cusumQueryPo.setCusumCustNum(calc(new BigDecimal(cusumPo.getCusumCustNum().toString()),new BigDecimal(caclCusumPo.getCusumCustNum().toString()),null));
			}
			//累计授信成功用户数
			if(null != cusumPo.getCusumCreditSuccNum() && null != caclCusumPo.getCusumCreditSuccNum()){
				cusumQueryPo.setCusumCreditSuccNum(calc(new BigDecimal(cusumPo.getCusumCreditSuccNum().toString()),new BigDecimal(caclCusumPo.getCusumCreditSuccNum().toString()),null));
			}
			//累计交易总金额
			cusumQueryPo.setCusumGmv(calc(cusumPo.getCusumGmv(),caclCusumPo.getCusumGmv(),null));
			//累计签约商户数
			if(null != cusumPo.getCusumContractorNum() && null != caclCusumPo.getCusumContractorNum()){
				cusumQueryPo.setCusumContractorNum(calc(new BigDecimal(cusumPo.getCusumContractorNum().toString()),new BigDecimal(caclCusumPo.getCusumContractorNum().toString()),null));
			}
			//累计违约率
			if(StringUtil.isNotEmpty(cusumPo.getCusumDefaultRate()) && StringUtil.isNotEmpty(caclCusumPo.getCusumDefaultRate()) && !"0.00".equals(caclCusumPo.getCusumDefaultRate())){
				cusumQueryPo.setCusumDefaultRate(calc(new BigDecimal(cusumPo.getCusumDefaultRate()),new BigDecimal(caclCusumPo.getCusumDefaultRate()),null));
			}
			//累计曾违约客户数
			if(null != cusumPo.getCusumDefCustNum() && null != caclCusumPo.getCusumDefCustNum()){
				cusumQueryPo.setCusumDefCustNum(calc(new BigDecimal(cusumPo.getCusumDefCustNum().toString()),new BigDecimal(caclCusumPo.getCusumDefCustNum()),null));
			}
			//逾期订单率
			if(StringUtil.isNotEmpty(cusumPo.getOverdueOrderRate()) && StringUtil.isNotEmpty(caclCusumPo.getOverdueOrderRate()) && !"0.00".equals(caclCusumPo.getOverdueOrderRate())){
				cusumQueryPo.setOverdueOrderRate(calc(new BigDecimal(cusumPo.getOverdueOrderRate()),new BigDecimal(caclCusumPo.getOverdueOrderRate()),null));
			}
			//累计服务费收入
			cusumQueryPo.setCusumServiceFee(calc(cusumPo.getCusumServiceFee(),caclCusumPo.getCusumServiceFee(),null));
			//平均费率
			if(StringUtil.isNotEmpty(cusumPo.getFeeAverageRate()) && StringUtil.isNotEmpty(caclCusumPo.getFeeAverageRate()) && !"0.00".equals(caclCusumPo.getFeeAverageRate())){
				cusumQueryPo.setFeeAverageRate(calc(new BigDecimal(cusumPo.getFeeAverageRate()),new BigDecimal(caclCusumPo.getFeeAverageRate()),null));
			}
			//累计全平台订单数
			if(null != cusumPo.getCusumTotalOrderNum() && null != caclCusumPo.getCusumTotalOrderNum()){
				cusumQueryPo.setCusumTotalOrderNum(calc(new BigDecimal(cusumPo.getCusumTotalOrderNum().toString()),new BigDecimal(caclCusumPo.getCusumTotalOrderNum().toString()),null));
			}
			//累计全平台客户数
			if(null != cusumPo.getCusumTotalCustNum() && null != caclCusumPo.getCusumTotalCustNum()){
				cusumQueryPo.setCusumTotalCustNum(calc(new BigDecimal(cusumPo.getCusumTotalCustNum().toString()),new BigDecimal(caclCusumPo.getCusumTotalCustNum().toString()),null));
			}
			//累计全平台交易总金额
			cusumQueryPo.setCusumTotalGmv(calc(cusumPo.getCusumTotalGmv(),caclCusumPo.getCusumTotalGmv(),null));
		}else{
			//累计下单人数
			if(null != cusumPo.getCusumOrderNum() && null != caclCusumPo.getCusumOrderNum() && null != lweekCusumPo.getCusumOrderNum()){
				cusumQueryPo.setCusumOrderNum(calc(new BigDecimal(cusumPo.getCusumOrderNum().toString()),new BigDecimal(caclCusumPo.getCusumOrderNum().toString()),new BigDecimal(lweekCusumPo.getCusumOrderNum().toString())));
			}
			//累计下单客户数
			if(null != cusumPo.getCusumCustNum() && null != caclCusumPo.getCusumCustNum() && null != lweekCusumPo.getCusumCustNum()){
				cusumQueryPo.setCusumCustNum(calc(new BigDecimal(cusumPo.getCusumCustNum().toString()),new BigDecimal(caclCusumPo.getCusumCustNum().toString()),new BigDecimal(lweekCusumPo.getCusumCustNum().toString())));
			}
			//累计授信成功用户数
			if(null != cusumPo.getCusumCreditSuccNum() && null != caclCusumPo.getCusumCreditSuccNum() && null != lweekCusumPo.getCusumCreditSuccNum()){
				cusumQueryPo.setCusumCreditSuccNum(calc(new BigDecimal(cusumPo.getCusumCreditSuccNum().toString()),new BigDecimal(caclCusumPo.getCusumCreditSuccNum().toString()),new BigDecimal(lweekCusumPo.getCusumCreditSuccNum().toString())));
			}
			//累计交易总金额
			cusumQueryPo.setCusumGmv(calc(cusumPo.getCusumGmv(),caclCusumPo.getCusumGmv(),lweekCusumPo.getCusumGmv()));
			//累计签约商户数
			if(null != cusumPo.getCusumContractorNum() && null != caclCusumPo.getCusumContractorNum() && null != lweekCusumPo.getCusumContractorNum()){
				cusumQueryPo.setCusumContractorNum(calc(new BigDecimal(cusumPo.getCusumContractorNum().toString()),new BigDecimal(caclCusumPo.getCusumContractorNum().toString()),new BigDecimal(lweekCusumPo.getCusumContractorNum().toString())));
			}
			//累计违约率
			if(StringUtil.isNotEmpty(cusumPo.getCusumDefaultRate()) && StringUtil.isNotEmpty(caclCusumPo.getCusumDefaultRate()) && !"0.00".equals(caclCusumPo.getCusumDefaultRate())
			&& StringUtil.isNotEmpty(lweekCusumPo.getCusumDefaultRate()) && !"0.00".equals(lweekCusumPo.getCusumDefaultRate())){
				cusumQueryPo.setCusumDefaultRate(calc(new BigDecimal(cusumPo.getCusumDefaultRate()),new BigDecimal(caclCusumPo.getCusumDefaultRate()),new BigDecimal(lweekCusumPo.getCusumDefaultRate())));
			}
			//累计曾违约客户数
			if(null != cusumPo.getCusumDefCustNum() && null != caclCusumPo.getCusumDefCustNum() && null != lweekCusumPo.getCusumDefCustNum()){
				cusumQueryPo.setCusumDefCustNum(calc(new BigDecimal(cusumPo.getCusumDefCustNum().toString()),new BigDecimal(caclCusumPo.getCusumDefCustNum()),new BigDecimal(lweekCusumPo.getCusumDefCustNum())));
			}
			//逾期订单率
			if(StringUtil.isNotEmpty(cusumPo.getOverdueOrderRate()) && StringUtil.isNotEmpty(caclCusumPo.getOverdueOrderRate()) && !"0.00".equals(caclCusumPo.getOverdueOrderRate())
			&& StringUtil.isNotEmpty(lweekCusumPo.getOverdueOrderRate()) && !"0.00".equals(lweekCusumPo.getOverdueOrderRate())){
				cusumQueryPo.setOverdueOrderRate(calc(new BigDecimal(cusumPo.getOverdueOrderRate()),new BigDecimal(caclCusumPo.getOverdueOrderRate()),new BigDecimal(lweekCusumPo.getOverdueOrderRate())));
			}
			//累计服务费收入
			cusumQueryPo.setCusumServiceFee(calc(cusumPo.getCusumServiceFee(),caclCusumPo.getCusumServiceFee(),lweekCusumPo.getCusumServiceFee()));
			//平均费率
			if(StringUtil.isNotEmpty(cusumPo.getFeeAverageRate()) && StringUtil.isNotEmpty(caclCusumPo.getFeeAverageRate()) && !"0.00".equals(caclCusumPo.getFeeAverageRate())
					&& StringUtil.isNotEmpty(lweekCusumPo.getFeeAverageRate()) && !"0.00".equals(lweekCusumPo.getFeeAverageRate())){
				cusumQueryPo.setFeeAverageRate(calc(new BigDecimal(cusumPo.getFeeAverageRate()),new BigDecimal(caclCusumPo.getFeeAverageRate()),new BigDecimal(lweekCusumPo.getFeeAverageRate())));
			}
			//累计全平台订单数
			if(null != cusumPo.getCusumTotalOrderNum() && null != caclCusumPo.getCusumTotalOrderNum() && null != lweekCusumPo.getCusumTotalOrderNum()){
				cusumQueryPo.setCusumTotalOrderNum(calc(new BigDecimal(cusumPo.getCusumTotalOrderNum().toString()),new BigDecimal(caclCusumPo.getCusumTotalOrderNum().toString()),new BigDecimal(lweekCusumPo.getCusumTotalOrderNum().toString())));
			}
			//累计全平台客户数
			if(null != cusumPo.getCusumTotalCustNum() && null != caclCusumPo.getCusumTotalCustNum() && null != lweekCusumPo.getCusumTotalCustNum()){
				cusumQueryPo.setCusumTotalCustNum(calc(new BigDecimal(cusumPo.getCusumTotalCustNum().toString()),new BigDecimal(caclCusumPo.getCusumTotalCustNum().toString()),new BigDecimal(lweekCusumPo.getCusumTotalCustNum().toString())));
			}
			//累计全平台交易总金额
			cusumQueryPo.setCusumTotalGmv(calc(cusumPo.getCusumTotalGmv(),caclCusumPo.getCusumTotalGmv(),lweekCusumPo.getCusumTotalGmv()));
		}
		return cusumQueryPo;
	}

	public ComparePo calc(BigDecimal todayNum, BigDecimal ydayNum, BigDecimal lastWeekNum){
		ComparePo comparePo = new ComparePo();
		BigDecimal ydaycaclNum = BigDecimal.ZERO;
		BigDecimal lastWeekcalcNum = BigDecimal.ZERO;
		if(null != ydayNum && !(BigDecimal.ZERO.compareTo(ydayNum) ==0)){
			ydaycaclNum = todayNum.subtract(ydayNum).divide(ydayNum,4,BigDecimal.ROUND_HALF_UP);
		}
		if(null != lastWeekNum && !(BigDecimal.ZERO.compareTo(lastWeekNum) ==0)){
			lastWeekcalcNum = todayNum.subtract(lastWeekNum).divide(lastWeekNum,4,BigDecimal.ROUND_HALF_UP);
		}
		if(null != todayNum){
			comparePo.setValue(todayNum.toString());
		}
		comparePo.setCompareYesterday(ydaycaclNum);
		comparePo.setCompareLastWeek(lastWeekcalcNum);
		return comparePo;
	}
}
