package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.repay.QueryRepayResultReq;
import com.kuye.chydan.service.order.dto.resp.repay.QueryRepayResultRes;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.order.OrderInfoList;
import com.sunyard.woopay.exchange.dto.order.query.CustomerInfo;
import com.sunyard.woopay.exchange.dto.order.query.DiscountInfoList;
import com.sunyard.woopay.exchange.dto.order.query.MerchantInfo;
import com.sunyard.woopay.exchange.dto.order.query.PayInfoList;
import com.sunyard.woopay.exchange.dto.order.repay.QueryRepayResultReqDto;
import com.sunyard.woopay.exchange.dto.order.repay.QueryRepayResultResDto;
import com.sunyard.woopay.exchange.enums.PayStatus;
import com.sunyard.woopay.exchange.enums.RepayStatus;
import com.sunyard.woopay.exchange.enums.RepayStatus;
import com.sunyard.woopay.exchange.util.CopyUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @description:还款支付结果查询
 * @author: ali.lv
 * @create: 2022/8/30 4:34 下午
 **/
@Slf4j
@Service
public class RepayResultQueryManager {

	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;

	public NewApiRespDto repayResultQuery(QueryRepayResultReqDto req){
		log.info("校验参数");
		req.validateParam();
		QueryRepayResultResDto queryRepayResultResDto = new QueryRepayResultResDto();
		NewResponseDto newResponseDto = new NewResponseDto();
		//查询订单信息
		SingleResponse<QueryRepayResultRes> resDto = chydanOrderFeign.repayResultQuery(QueryRepayResultReq.build(req.getRepayOrderId()));
		if(!resDto.isSuccess()){
			newResponseDto.setCode(resDto.getErrCode());
			newResponseDto.setMsg(resDto.getErrMessage());
			return NewApiRespDto.fail(newResponseDto);
		}
		if(null == resDto){
			newResponseDto.setCode(BizDealError.ORDER_QUERY_ERROR.getCode());
			newResponseDto.setMsg(BizDealError.ORDER_QUERY_ERROR.getMsg());
			return NewApiRespDto.fail(newResponseDto);
		}
		QueryRepayResultRes queryRepayResultRes = resDto.getData();
		if(RepayStatus.REPAY_ING.getCode().equals(queryRepayResultRes.getRepayStatus())){
			newResponseDto.setCode("REPAY_PROCESSING");
			newResponseDto.setMsg("支付处理中，请稍候...");
			return NewApiRespDto.fail(newResponseDto);
		}
		BeanUtils.copyProperties(queryRepayResultRes,queryRepayResultResDto);
		List<OrderInfoList> orderInfoLists = new ArrayList<>();
		if(null !=queryRepayResultRes.getOrderInfoList() && !queryRepayResultRes.getOrderInfoList().isEmpty()){
			for(com.kuye.chydan.service.order.dto.common.OrderInfoList orderInfoList:queryRepayResultRes.getOrderInfoList()){
				OrderInfoList infoList = new OrderInfoList();
				BeanUtils.copyProperties(orderInfoList,infoList);
				if(null != orderInfoList.getPayInfoList() && !orderInfoList.getPayInfoList().isEmpty()){
					List<PayInfoList> payInfoLists = CopyUtil.copyList(orderInfoList.getPayInfoList() ,PayInfoList::new);
					infoList.setPayInfoList(payInfoLists);
				}
				MerchantInfo merchantInfo = new MerchantInfo();
				BeanUtils.copyProperties(orderInfoList.getMerchantInfo(),merchantInfo);
				infoList.setMerchantInfo(merchantInfo);
				if(null != orderInfoList.getDiscountInfoList() && !orderInfoList.getDiscountInfoList().isEmpty()){
					List<DiscountInfoList> discountInfoList = CopyUtil.copyList(orderInfoList.getDiscountInfoList(), DiscountInfoList::new);
					infoList.setDiscountInfoList(discountInfoList);
				}
				orderInfoLists.add(infoList);
			}
		}
		queryRepayResultResDto.setOrderInfoList(orderInfoLists);
		if(null !=queryRepayResultRes.getDiscountInfoList() && !queryRepayResultRes.getDiscountInfoList().isEmpty()){
			List<DiscountInfoList> discountInfoList = CopyUtil.copyList(queryRepayResultRes.getDiscountInfoList(),DiscountInfoList::new);
			queryRepayResultResDto.setDiscountInfoList(discountInfoList);
		}
		CustomerInfo customerInfo = new CustomerInfo();
		BeanUtils.copyProperties(queryRepayResultRes.getCustomerInfo(),customerInfo);
		queryRepayResultResDto.setCustomerInfo(customerInfo);
		return NewApiRespDto.success(NewResponseDto.successResp(queryRepayResultResDto));
	}

}
