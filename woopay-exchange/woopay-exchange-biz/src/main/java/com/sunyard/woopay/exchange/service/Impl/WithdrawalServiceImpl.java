package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.FeeTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.UseDafultBankEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.fee.FeeUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.exchange.dto.WithdrawalReqDto;
import com.sunyard.woopay.exchange.dto.WithdrawalRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.account.dto.detail.info.BankAcctInfo;
import com.sunyard.woopay.service.account.dto.issue.trade.WithdrawalsIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.WithdrawalsIssueRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.FeeBizSysConf;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 二级商户提现业务实现
 * @date 2021-05-10 19:52:40
 * @Version 1.0
 */
@Slf4j
@Service("withdrawalService")
public class WithdrawalServiceImpl extends AbstractCommonReqService<WithdrawalReqDto> {

	@Autowired
	private ApplicationApi applicationApi;

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	@Override
	public void bizValidate(ApiReqDto request, WithdrawalReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, WithdrawalReqDto reqContentDto, Map<String, Object> context) {
		WithdrawalsIssueReqDto withdrawalsIssueReqDto = pageWithdrawalsIssueReqDto(request,reqContentDto);
		ResponseDto responseDto = applicationApi.create(withdrawalsIssueReqDto);
		if(responseDto == null){
			log.error("账户服务访问异常！");
			throw new OrderPayDealException(OrderPayDealError.ACCT_SERVICE_ERROR);
		}
		if(!responseDto.isSuccess()){
			log.error("账户服务返回提现业务失败！失败原因：",responseDto.getSubMsg());
			throw new OrderPayDealException(responseDto.getSubCode(),responseDto.getSubMsg());
		}
		WithdrawalsIssueRespDto withdrawalsIssueRespDto = JSONUtil.toBean(JSONUtil.parseObj(responseDto.getBizContent()), WithdrawalsIssueRespDto.class);
		WithdrawalRespDto withdrawalRespDto = pageWithdrawalRespDto(withdrawalsIssueRespDto);
		responseDto.setBizContent(withdrawalRespDto);
		return ApiRespDto.success(responseDto);
	}

	private WithdrawalRespDto pageWithdrawalRespDto(WithdrawalsIssueRespDto withdrawalsIssueRespDto) {
		WithdrawalRespDto withdrawalRespDto = new WithdrawalRespDto();
		withdrawalRespDto.setReqWithdrawalsId(withdrawalsIssueRespDto.getReqWithdrawalsId());
		withdrawalRespDto.setAmount(withdrawalsIssueRespDto.getAmount());
		withdrawalRespDto.setWithdrawalsId(withdrawalsIssueRespDto.getWithdrawalsId());
		withdrawalRespDto.setStatus(withdrawalsIssueRespDto.getStatus());
		return withdrawalRespDto;
	}

	private WithdrawalsIssueReqDto pageWithdrawalsIssueReqDto(ApiReqDto request, WithdrawalReqDto reqContentDto) {
		WithdrawalsIssueReqDto withdrawalsIssueReqDto = new WithdrawalsIssueReqDto();
		withdrawalsIssueReqDto.setReqWithdrawalsId(reqContentDto.getReqWithdrawalsId());
		withdrawalsIssueReqDto.setBizSysId(request.getSourceId());
		withdrawalsIssueReqDto.setBizUsrId(reqContentDto.getBizUsrId());
		withdrawalsIssueReqDto.setAmount(reqContentDto.getAmount());
		if(reqContentDto.getFeeAmount().compareTo(BigDecimal.ZERO)==0){
			// 计算提现手续费
			BigDecimal feeAmount = calcFeeAmount(request, reqContentDto);
			withdrawalsIssueReqDto.setFeeAmount(feeAmount);
		} else {
			withdrawalsIssueReqDto.setFeeAmount(reqContentDto.getFeeAmount());
		}
		withdrawalsIssueReqDto.setBusinessType(reqContentDto.getBusinessType());
		withdrawalsIssueReqDto.setUseDafultBank(reqContentDto.getUseDafultBank());
		withdrawalsIssueReqDto.setBalanceId(reqContentDto.getBalanceId());
		if(!UseDafultBankEnum.DEFAULT.getCode().equals(reqContentDto.getUseDafultBank())){
			BankAcctInfo bankAcctInfo = PageBankAcctInfo(reqContentDto.getBankAcctInfo());
			withdrawalsIssueReqDto.setBankAcctInfo(bankAcctInfo);
		}
		withdrawalsIssueReqDto.setMobileNumber(reqContentDto.getMobileNumber());
		withdrawalsIssueReqDto.setMetadata(reqContentDto.getMetadata());
		return withdrawalsIssueReqDto;
	}

	/**
	 * 计算提现手续费
	 * @param request
	 * @param reqContentDto
	 * @return
	 */
	private BigDecimal calcFeeAmount(ApiReqDto request, WithdrawalReqDto reqContentDto) {
		// 查询业务系统提现手续费配置
		R responseDto = woopayOrderFeign.findFeeBizSysConf(request.getSourceId(), FeeTypeEnum.WITHDRAWAL.getType(),ParamResolver.getStr("FEE_TYPE"), SecurityConstants.FROM_IN);
		log.info("提现手续费规则：【{}】", JSONObject.toJSON(responseDto));
		if(responseDto.getData()!=null){
			try {
				FeeBizSysConf feeBizSysConf = JSONUtil.toBean(JSONUtil.parseObj(responseDto.getData()), FeeBizSysConf.class);
				BigDecimal feeAmount = FeeUtils.getFeeAmt(feeBizSysConf.getFormula(), reqContentDto.getAmount());
				return feeAmount;
			} catch (Exception e) {
				log.error("提现手续费计算失败：", e);
				throw new OrderPayDealException(OrderPayDealError.CALC_WITHDRAWAL_FEE_ERROR);
			}
		} else {
			return BigDecimal.ZERO;
		}
	}

	private BankAcctInfo PageBankAcctInfo(com.sunyard.woopay.exchange.dto.BankAcctInfo bankAcctInfo) {
		BankAcctInfo bankAcctInfo1 = new BankAcctInfo();
		bankAcctInfo1.setBankAcctNo(bankAcctInfo.getBankAcctNo());
		bankAcctInfo1.setBankAcctType(bankAcctInfo.getBankAcctType());
		bankAcctInfo1.setBankBranchCode(bankAcctInfo.getBankBranchCode());
		bankAcctInfo1.setBankCode(bankAcctInfo.getBankCode());
		bankAcctInfo1.setName(bankAcctInfo.getName());
		bankAcctInfo1.setBankMemo(bankAcctInfo.getBankMemo());
		return bankAcctInfo1;
	}


}
