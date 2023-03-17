package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.FirstPayResultQueryReq;
import com.kuye.chydan.service.order.dto.resp.FirstPayResultQueryRes;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.order.query.*;
import com.sunyard.woopay.exchange.enums.OrderStatus;
import com.sunyard.woopay.exchange.enums.PayStatus;
import com.sunyard.woopay.exchange.enums.OrderStatus;
import com.sunyard.woopay.exchange.util.CopyUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
		NewResponseDto newResponseDto = new NewResponseDto();
		//查询订单信息
		SingleResponse<FirstPayResultQueryRes> resDto = chydanOrderFeign.firstPayResultQuery(FirstPayResultQueryReq.build(req.getOrderId()));
		if(null == resDto){
			newResponseDto.setCode(BizDealError.ORDER_QUERY_ERROR.getCode());
			newResponseDto.setMsg(BizDealError.ORDER_QUERY_ERROR.getMsg());
			return NewApiRespDto.fail(newResponseDto);
		}
		if(!resDto.isSuccess()){
			newResponseDto.setCode(resDto.getErrCode());
			newResponseDto.setMsg(resDto.getErrMessage());
			return NewApiRespDto.fail(newResponseDto);
		}
		FirstPayResultQueryRes firstPayResultQueryRes = resDto.getData();
		log.info("首款支付结果查询出参{}",firstPayResultQueryRes);
		BeanUtils.copyProperties(firstPayResultQueryRes,firstPayResultQueryResDto);
		if(OrderStatus.PAY_ING.getCode().equals(firstPayResultQueryRes.getOrderStatus())){
			newResponseDto.setCode("ORDER_PROCESSING");
			newResponseDto.setMsg("支付处理中，请稍候...");
			return NewApiRespDto.fail(newResponseDto);
		}
		if(null !=firstPayResultQueryRes.getDiscountInfoList() && !firstPayResultQueryRes.getDiscountInfoList().isEmpty()){
			List<DiscountInfoList> discountInfoList = CopyUtil.copyList(firstPayResultQueryRes.getDiscountInfoList(),DiscountInfoList::new);
			firstPayResultQueryResDto.setDiscountInfoList(discountInfoList);
		}
		if(null !=firstPayResultQueryRes.getPayInfoList() && !firstPayResultQueryRes.getPayInfoList().isEmpty()){
			List<PayInfoList> payInfoLists = CopyUtil.copyList(firstPayResultQueryRes.getPayInfoList(), PayInfoList::new);
			firstPayResultQueryResDto.setPayInfoList(payInfoLists);
		}
		if(null != firstPayResultQueryRes.getGoodInfoList() && !firstPayResultQueryRes.getGoodInfoList().isEmpty()){
			List<GoodInfoList> goodInfoList = CopyUtil.copyList(firstPayResultQueryRes.getGoodInfoList(), GoodInfoList::new);
			firstPayResultQueryResDto.setGoodInfoList(goodInfoList);
		}
		MerchantInfo merchantInfo = new MerchantInfo();
		BeanUtils.copyProperties(firstPayResultQueryRes.getMerchantInfo(),merchantInfo);
		firstPayResultQueryResDto.setMerchantInfo(merchantInfo);
		CustomerInfo customerInfo = new CustomerInfo();
		BeanUtils.copyProperties(firstPayResultQueryRes.getCustomerInfo(),customerInfo);
		firstPayResultQueryResDto.setCustomerInfo(customerInfo);
		return NewApiRespDto.success(NewResponseDto.successResp(firstPayResultQueryResDto));
	}

}
