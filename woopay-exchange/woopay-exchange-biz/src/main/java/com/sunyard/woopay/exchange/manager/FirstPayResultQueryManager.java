package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.common.DeferredPayInfo;
import com.kuye.chydan.service.order.dto.common.DiscountInfo;
import com.kuye.chydan.service.order.dto.common.GoodInfo;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.FirstPayResultQueryReq;
import com.kuye.chydan.service.order.dto.resp.FirstPayResultQueryRes;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.FirstPayResultQueryReqDto;
import com.sunyard.woopay.exchange.dto.FirstPayResultQueryResDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @description:首款支付结果查询
 * @author: ali.lv
 * @create: 2022/8/16 5:22 下午
 **/
@Slf4j
@Service
public class FirstPayResultQueryManager {

	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;

	public NewApiRespDto firstPayResultQuery(FirstPayResultQueryReqDto req){
		//校验参数
		req.validateParam();
		FirstPayResultQueryResDto firstPayResultQueryResDto = new FirstPayResultQueryResDto();
		//查询订单信息
		SingleResponse<FirstPayResultQueryRes> resDto = chydanOrderFeign.firstPayResultQuery(FirstPayResultQueryReq.build(req.getOrderId()));
		if(null == resDto || !resDto.isSuccess()){
			firstPayResultQueryResDto.setResult(BizDealError.ORDER_QUERY_ERROR.getCode());
			firstPayResultQueryResDto.setResultMsg(BizDealError.ORDER_QUERY_ERROR.getMsg());
			return NewApiRespDto.success(NewResponseDto.successResp(firstPayResultQueryResDto));
		}
		FirstPayResultQueryRes firstPayResultQueryRes = resDto.getData();
		log.info("首款支付结果查询出参{}",firstPayResultQueryRes);
		BeanUtils.copyProperties(firstPayResultQueryRes,firstPayResultQueryResDto);
		List<FirstPayResultQueryResDto.DiscountInfo> discountInfoList = new ArrayList<>();
//		if(!firstPayResultQueryRes.getDiscountInfo().isEmpty()){
//			for(DiscountInfo list:firstPayResultQueryRes.getDiscountInfo()){
//				FirstPayResultQueryResDto.DiscountInfo discountInfo = new FirstPayResultQueryResDto.DiscountInfo();
//				BeanUtils.copyProperties(list,discountInfo);
//				discountInfoList.add(discountInfo);
//			}
//		}
		firstPayResultQueryResDto.setDiscountInfo(discountInfoList);
		List<FirstPayResultQueryResDto.DeferredPayInfo> deferredPayInfoList = new ArrayList<>();
		if(!firstPayResultQueryRes.getDeferredPayInfo().isEmpty()){
			for(DeferredPayInfo list:firstPayResultQueryRes.getDeferredPayInfo()){
				FirstPayResultQueryResDto.DeferredPayInfo deferredPayInfo = new FirstPayResultQueryResDto.DeferredPayInfo();
				BeanUtils.copyProperties(list,deferredPayInfo);
				deferredPayInfoList.add(deferredPayInfo);
			}
		}
		firstPayResultQueryResDto.setDeferredPayInfo(deferredPayInfoList);
		List<FirstPayResultQueryResDto.GoodInfo> goodInfoList = new ArrayList<>();
		if(!firstPayResultQueryRes.getGoodInfo().isEmpty()){
			for(GoodInfo list:firstPayResultQueryRes.getGoodInfo()){
				FirstPayResultQueryResDto.GoodInfo goodInfo = new FirstPayResultQueryResDto.GoodInfo();
				BeanUtils.copyProperties(list,goodInfo);
				goodInfoList.add(goodInfo);
			}
		}
		firstPayResultQueryResDto.setGoodInfo(goodInfoList);
		FirstPayResultQueryResDto.MerchantInfo merchantInfo = new FirstPayResultQueryResDto.MerchantInfo();
		merchantInfo.setMerchantId(firstPayResultQueryRes.getMerchantInfo().getMerchantId());
		merchantInfo.setMerchantName(firstPayResultQueryRes.getMerchantInfo().getMerchantName());
		merchantInfo.setAppId(firstPayResultQueryRes.getMerchantInfo().getAppId());
		merchantInfo.setAliaseName(firstPayResultQueryRes.getMerchantInfo().getAliaseName());
		firstPayResultQueryResDto.setMerchantInfo(merchantInfo);
		FirstPayResultQueryResDto.CustomerInfo customerInfo = new FirstPayResultQueryResDto.CustomerInfo();
		customerInfo.setCustomerId(firstPayResultQueryRes.getCustomerInfo().getCustomerId());
		customerInfo.setCustomerName(firstPayResultQueryRes.getCustomerInfo().getCustomerName());
		firstPayResultQueryResDto.setCustomerInfo(customerInfo);
		return NewApiRespDto.success(NewResponseDto.successResp(firstPayResultQueryResDto));
	}

}
