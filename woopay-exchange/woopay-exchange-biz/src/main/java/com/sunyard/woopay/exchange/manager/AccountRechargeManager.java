package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.service.channel.dto.request.RechargeDto;
import com.sunyard.woopay.service.channel.dto.request.WithDrawalDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * @author weix.h
 * @description 账户提现
 * @createTime 2021/10/05 10:05
 */
@Slf4j
@Service
public class AccountRechargeManager {

	@Autowired
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	public R acctRecharge(){
		//校验商户是否正常


		return R.ok();
	}


	public RechargeDto buildRechargeDto(AcctInfoMain acctInfoMain){
		RechargeDto rechargeDto=new RechargeDto();


		return rechargeDto;
	}

	/**
	 * 发送充值请求至通道前置
	 * @param rechargeDto
	 * @return
	 */
	private R sendWithDrawalRequest(RechargeDto rechargeDto) {
		try {
			R result = cpcnServiceFeign.recharge(rechargeDto);
			return result;
		} catch (Exception e) {
			log.error("发送充值请求至通道前置，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

}
