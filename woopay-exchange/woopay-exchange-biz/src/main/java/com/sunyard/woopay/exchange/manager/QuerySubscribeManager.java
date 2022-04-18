package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.SubscribeQueryReqDto;
import com.sunyard.woopay.credit.entity.CrSubscribeRegInfo;
import com.sunyard.woopay.exchange.dto.QuerySubscribeDto;
import com.sunyard.woopay.exchange.dto.QuerySubscribeRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @description:查询订阅信息
 * @author: ali.lv
 * @create: 2022/3/31 5:00 下午
 **/
@Slf4j
@Service
public class QuerySubscribeManager {

	@Autowired(required = false)
	private IntoFeign intoFeign;

	/**
	 * 查询订阅信息
	 * @param querySubscribeDto
	 * @return
	 */
	public ApiRespDto querySubscribe(QuerySubscribeDto querySubscribeDto){
		QuerySubscribeRespDto querySubscribeRespDto = new QuerySubscribeRespDto();
		querySubscribeDto.validateParam();
		//去信贷中心查询订阅通知
		SubscribeQueryReqDto subscribeReqDto = BeanUtils.copyProperties(querySubscribeDto,SubscribeQueryReqDto.class);
		log.info("查询订阅通知入参"+subscribeReqDto);
		R querySubResp =  intoFeign.subscribeQuery(subscribeReqDto);
		log.info("查询订阅通知出参{}"+querySubResp.getData());
		if(querySubResp.isFail()){
			throw new OrderPayDealException(OrderPayDealError.QUERY_SUBSCRIBE_FAILD.getCode(),querySubResp.getMsg());
		}
		List<QuerySubscribeRespDto.SubscribeList> list = new ArrayList<>();
		List<CrSubscribeRegInfo> subscribeRegInfoList = (List<CrSubscribeRegInfo>) querySubResp.getData();
		if(subscribeRegInfoList.isEmpty()){
			querySubscribeRespDto.setResultMsg("交易成功,该用户无订阅");
		}else{
			for(CrSubscribeRegInfo subscribeRegInfo:subscribeRegInfoList){
				QuerySubscribeRespDto.SubscribeList subscribeList = new QuerySubscribeRespDto.SubscribeList();
				subscribeList.setSubscribeStatus(subscribeRegInfo.getOperationType());
				BeanUtils.copyProperties(subscribeRegInfo,subscribeList);
				list.add(subscribeList);
			}
			querySubscribeRespDto.setResultMsg("交易成功");
		}
		querySubscribeRespDto.setResult("S");
		querySubscribeRespDto.setSubscribeList(list);
		return ApiRespDto.success(ResponseDto.successResp(querySubscribeRespDto));
	}
}
