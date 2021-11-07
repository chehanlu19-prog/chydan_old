package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.exchange.dto.BalanceQueryRespDto;
import com.sunyard.woopay.exchange.dto.BalancelQueryReqDto;
import com.sunyard.woopay.exchange.dto.UserBalance;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.account.dto.issue.trade.BalanceQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.BalanceQueryIssueRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author daoq.c
 * @program: woopay
 * @description: 电子账簿查询业务处理
 * @date 2021-05-11 10:16:38
 * @Version 1.0
 */
@Slf4j
@Service("balanceQueryService")
public class BalanceQueryServiceImpl extends AbstractCommonReqService<BalancelQueryReqDto> {

	@Autowired
	private ApplicationApi applicationApi;

	@Override
	public void bizValidate(ApiReqDto request, BalancelQueryReqDto reqContentDto, Map<String, Object> context) {}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, BalancelQueryReqDto reqContentDto, Map<String, Object> context) {
		// 组装请求参数
		BalanceQueryIssueReqDto balanceQueryIssueReqDto = packParams(reqContentDto);

		// 调用查询接口
		R responseDto = applicationApi.balanceQuery(balanceQueryIssueReqDto);
		if(responseDto.getCode() == 1 && responseDto.getData() == null){
			log.error("查询用户电子账簿数据失败：{}", JSONObject.toJSON(responseDto));
			throw new OrderPayDealException(OrderPayDealError.ACCT_SERVICE_ERROR);
		}
		// 处理响应结果数据
		return buildResponse(responseDto, reqContentDto);
	}

	private ApiRespDto buildResponse(R responseDto, BalancelQueryReqDto reqContentDto) {
		// 解析转换数据
		List<UserBalance> userBalances = new ArrayList<>();
		JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(responseDto.getData()));
		jsonArray.stream().forEach(obj -> {
			// 解析数据
			String jsonObject = JSON.toJSONString(obj);
			BalanceQueryIssueRespDto balanceQueryIssueRespDto = JSONObject.parseObject(jsonObject, BalanceQueryIssueRespDto.class);
			// 转换对账数据
			UserBalance userBalance = buildBalanceQueryRespDto(balanceQueryIssueRespDto);
			userBalances.add(userBalance);
		});
		BalanceQueryRespDto balanceQueryRespDto = new BalanceQueryRespDto();
		balanceQueryRespDto.setUserBalances(userBalances);
		return ApiRespDto.success(ResponseDto.successResp(balanceQueryRespDto));
	}

	private UserBalance buildBalanceQueryRespDto(BalanceQueryIssueRespDto balanceQueryIssueRespDto) {
		UserBalance userBalance = new UserBalance();
		userBalance.setBizUserId(balanceQueryIssueRespDto.getBizUserId());
		userBalance.setAccountSysId(balanceQueryIssueRespDto.getRefSysId());
		userBalance.setAccountSysName(balanceQueryIssueRespDto.getRefSysName());
		userBalance.setBalanceAcctId(balanceQueryIssueRespDto.getBalanceAcctId());
		userBalance.setExpensingAmount(balanceQueryIssueRespDto.getExpensingAmount());
		userBalance.setSettledAmount(balanceQueryIssueRespDto.getSettledAmount());
		return userBalance;
	}

	private BalanceQueryIssueReqDto packParams(BalancelQueryReqDto reqContentDto) {
		BalanceQueryIssueReqDto balanceQueryIssueReqDto = new BalanceQueryIssueReqDto();
		balanceQueryIssueReqDto.setBizUserId(reqContentDto.getBizUserId());
		balanceQueryIssueReqDto.setBalanceAcctId(reqContentDto.getBalanceAcctId());
		return balanceQueryIssueReqDto;
	}
}
