package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.repay.QueryRepayResultReq;
import com.kuye.chydan.service.order.dto.resp.repay.QueryRepayRes;
import com.kuye.chydan.service.order.dto.resp.repay.RepaymentOrderInfoList;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.order.query.CustomerInfo;
import com.sunyard.woopay.exchange.dto.order.query.DiscountInfoList;
import com.sunyard.woopay.exchange.dto.order.query.MerchantInfo;
import com.sunyard.woopay.exchange.dto.order.query.PayInfoList;
import com.sunyard.woopay.exchange.dto.order.repay.QueryRepayResDto;
import com.sunyard.woopay.exchange.dto.order.repay.QueryRepayResultReqDto;
import com.sunyard.woopay.exchange.util.CopyUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @description:还款订单查询
 * @author: ali.lv
 * @create: 2022/9/13 2:46 下午
 **/
@Slf4j
@Service
public class RepaymentManager {
	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;

	public NewApiRespDto repaymentQuery(QueryRepayResultReqDto req){
		log.info("校验参数");
		req.validateParam();
		QueryRepayResDto queryRepayResultResDto = new QueryRepayResDto();
		NewResponseDto newResponseDto = new NewResponseDto();
		//查询订单信息
		SingleResponse<QueryRepayRes> resDto = chydanOrderFeign.repaymentQuery(QueryRepayResultReq.build(req.getRepayOrderId()));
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
		QueryRepayRes queryRepayRes = resDto.getData();
		BeanUtils.copyProperties(queryRepayRes,queryRepayResultResDto);
		List<com.sunyard.woopay.exchange.dto.order.RepaymentOrderInfoList> orderInfoLists = new ArrayList<>();
		if(null !=queryRepayRes.getOrderInfoList() && !queryRepayRes.getOrderInfoList().isEmpty()){
			for(RepaymentOrderInfoList orderInfoList:queryRepayRes.getOrderInfoList()){
				com.sunyard.woopay.exchange.dto.order.RepaymentOrderInfoList infoList = new com.sunyard.woopay.exchange.dto.order.RepaymentOrderInfoList();
				BeanUtils.copyProperties(orderInfoList,infoList);
				if(null != orderInfoList.getPayInfo() && !orderInfoList.getPayInfo().isEmpty()){
					List<PayInfoList> payInfoLists = CopyUtil.copyList(orderInfoList.getPayInfo() ,PayInfoList::new);
					infoList.setPayInfoList(payInfoLists);
				}
				MerchantInfo merchantInfo = new MerchantInfo();
				BeanUtils.copyProperties(orderInfoList.getMerchantInfo(),merchantInfo);
				infoList.setMerchantInfo(merchantInfo);
				orderInfoLists.add(infoList);
			}
		}
		queryRepayResultResDto.setOrderInfoList(orderInfoLists);
		if(null !=queryRepayRes.getDiscountInfoList() && !queryRepayRes.getDiscountInfoList().isEmpty()){
			List<DiscountInfoList> discountInfoList = CopyUtil.copyList(queryRepayRes.getDiscountInfoList(),DiscountInfoList::new);
			queryRepayResultResDto.setDiscountInfoList(discountInfoList);
		}
		CustomerInfo customerInfo = new CustomerInfo();
		BeanUtils.copyProperties(queryRepayRes.getCustomerInfo(),customerInfo);
		queryRepayResultResDto.setCustomerInfo(customerInfo);
		return NewApiRespDto.success(NewResponseDto.successResp(queryRepayResultResDto));
	}

}
