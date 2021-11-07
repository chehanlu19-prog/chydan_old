package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.exchange.dto.WithdrawalQueryReqDto;
import com.sunyard.woopay.exchange.dto.WithdrawalQueryRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.account.dto.issue.trade.WithdrawalsQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.WithdrawalsQueryIssueRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 提现查询业务处理
 * @date 2021-05-11 10:16:38
 * @Version 1.0
 */
@Slf4j
@Service("withdrawalQueryService")
public class WithDrawalQueryServiceImpl extends AbstractCommonReqService<WithdrawalQueryReqDto> {

	@Autowired
	private ApplicationApi applicationApi;

	@Override
	public void bizValidate(ApiReqDto request, WithdrawalQueryReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, WithdrawalQueryReqDto reqContentDto, Map<String, Object> context) {
		WithdrawalsQueryIssueReqDto withdrawalsQueryIssueReqDto = pageWithdrawalsQueryIssueReqDto(reqContentDto);
		ResponseDto responseDto = applicationApi.withdrawalsQuery(withdrawalsQueryIssueReqDto);
		if(responseDto == null){
			log.error("账户服务访问异常！");
			throw new OrderPayDealException(OrderPayDealError.ACCT_SERVICE_ERROR);
		}
		if(!responseDto.isSuccess()){
			log.error("账户服务返回提现业务失败！失败原因：",responseDto.getSubMsg());
			throw new OrderPayDealException(responseDto.getSubCode(),responseDto.getSubMsg());
		}
		WithdrawalsQueryIssueRespDto withdrawalsQueryIssueRespDto = JSONUtil.toBean(JSONUtil.parseObj(responseDto.getBizContent()), WithdrawalsQueryIssueRespDto.class);
		WithdrawalQueryRespDto withdrawalQueryRespDto = pageWithdrawalQueryRespDto(withdrawalsQueryIssueRespDto);
		responseDto.setBizContent(withdrawalQueryRespDto);
		return ApiRespDto.success(responseDto);
	}

	private WithdrawalQueryRespDto pageWithdrawalQueryRespDto(WithdrawalsQueryIssueRespDto withdrawalsQueryIssueRespDto) {
		WithdrawalQueryRespDto withdrawalQueryRespDto = new WithdrawalQueryRespDto();
		withdrawalQueryRespDto.setReqWithdrawalsId(withdrawalsQueryIssueRespDto.getReqWithdrawalsId());
		withdrawalQueryRespDto.setWithdrawalsId(withdrawalsQueryIssueRespDto.getWithdrawalsId());
		withdrawalQueryRespDto.setAmount(withdrawalsQueryIssueRespDto.getAmount());
		withdrawalQueryRespDto.setStatus(withdrawalsQueryIssueRespDto.getStatus());
		return withdrawalQueryRespDto;
	}

	private WithdrawalsQueryIssueReqDto pageWithdrawalsQueryIssueReqDto(WithdrawalQueryReqDto reqContentDto) {
		WithdrawalsQueryIssueReqDto withdrawalsQueryIssueReqDto = new WithdrawalsQueryIssueReqDto();
		withdrawalsQueryIssueReqDto.setReqWithdrawalsId(reqContentDto.getReqWithdrawalsId());
		withdrawalsQueryIssueReqDto.setWithdrawalsId(reqContentDto.getWithdrawalsId());
		return withdrawalsQueryIssueReqDto;
	}
}
