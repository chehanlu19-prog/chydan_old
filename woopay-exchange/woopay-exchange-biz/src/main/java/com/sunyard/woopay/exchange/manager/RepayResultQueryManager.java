package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.service.order.dto.req.repay.QueryRepayResultReq;
import com.kuye.chydan.service.order.dto.resp.repay.QueryRepayResultRes;
import com.kuye.chydan.service.order.dto.resp.repay.RepayResultInfoRes;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.order.query.DeferredPayInfo;
import com.sunyard.woopay.exchange.dto.order.query.DiscountAmount;
import com.sunyard.woopay.exchange.dto.order.query.DiscountInfo;
import com.sunyard.woopay.exchange.dto.order.repay.QueryRepayResultReqDto;
import com.sunyard.woopay.exchange.dto.order.repay.QueryRepayResultResDto;
import com.sunyard.woopay.exchange.dto.order.repay.RepayResultInfoResDto;
import com.sunyard.woopay.exchange.util.CopyUtil;
import lombok.extern.slf4j.Slf4j;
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
		QueryRepayResultRes queryRepayResultRes = resDto.getData();
		if(!queryRepayResultRes.getRepayResultInfo().isEmpty()){
			List<RepayResultInfoResDto> repayResultInfoResDtos = new ArrayList<>();
			for(RepayResultInfoRes repayResultInfoRes:queryRepayResultRes.getRepayResultInfo()){
				RepayResultInfoResDto resultInfoResDto = new RepayResultInfoResDto();
				BeanUtils.copyProperties(repayResultInfoRes,resultInfoResDto);
				List<DeferredPayInfo> deferredPayInfoList = CopyUtil.copyList(repayResultInfoRes.getDeferredPayInfo(),DeferredPayInfo::new);
				List<DiscountInfo> discountInfoList = new ArrayList<>();
				for(com.kuye.chydan.service.order.dto.common.DiscountInfo info:repayResultInfoRes.getDiscountInfo()){
					DiscountInfo discountInfo = new DiscountInfo();
					org.springframework.beans.BeanUtils.copyProperties(info,discountInfo);
					DiscountAmount discountAmount = new DiscountAmount();
					org.springframework.beans.BeanUtils.copyProperties(info.getDiscountAmount(),discountAmount);
					discountInfo.setDiscountAmount(discountAmount);
					discountInfoList.add(discountInfo);
				}
//				List<DiscountInfo> discountInfoList = CopyUtil.copyList(repayResultInfoRes.getDiscountInfo(), DiscountInfo::new);
				resultInfoResDto.setDeferredPayInfo(deferredPayInfoList);
				resultInfoResDto.setDiscountInfo(discountInfoList);
				repayResultInfoResDtos.add(resultInfoResDto);
			}
			queryRepayResultResDto.setRepayResultInfo(repayResultInfoResDtos);
		}
		if(!queryRepayResultRes.getDiscountInfo().isEmpty()){
			List<DiscountInfo> discountInfoList = new ArrayList<>();
			for(com.kuye.chydan.service.order.dto.common.DiscountInfo info:queryRepayResultRes.getDiscountInfo()){
				DiscountInfo discountInfo = new DiscountInfo();
				org.springframework.beans.BeanUtils.copyProperties(info,discountInfo);
				DiscountAmount discountAmount = new DiscountAmount();
				org.springframework.beans.BeanUtils.copyProperties(info.getDiscountAmount(),discountAmount);
				discountInfo.setDiscountAmount(discountAmount);
				discountInfoList.add(discountInfo);
			}
			queryRepayResultResDto.setDiscountInfo(discountInfoList);
		}
		queryRepayResultResDto.setRepaymentAmount(queryRepayResultRes.getRepaymentAmount());
		return NewApiRespDto.success(NewResponseDto.successResp(queryRepayResultResDto));
	}

}
