package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.service.core.dto.resp.FunderRechargeRespContent;
import com.kuye.chydan.service.core.dto.resp.FunderWithdrawRespDto;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.exchange.dto.FunderWithdrawReqDto;
import com.sunyard.woopay.exchange.dto.QueryFunderAccountReqDto;
import com.sunyard.woopay.exchange.dto.account.AcctFundRechargeDto;
import com.sunyard.woopay.exchange.dto.account.BankAcctReqDto;
import com.sunyard.woopay.exchange.manager.FunderManager;
import com.sunyard.woopay.exchange.manager.QueryFunderAccountManager;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description
 * @Author : zyf
 * @Date : 2021/12/10 16:33
 * @Version : 1.0
 */
@Slf4j
@RequestMapping(value = "/funder/")
@RestController
public class FunderApiController {

	@Autowired
	private QueryFunderAccountManager queryFunderAccountManager;

	@Autowired
	private FunderManager funderManager;

	/**
	 * 资金方查询账户信息
	 *
	 * @param reqDto
	 * @return
	 */
	@Inner(value = false)
	@NewApiSign
	@PostMapping(value = "account/query")
	public NewApiRespDto<String> queryFunderAccount(@RequestBody NewApiReqDto<QueryFunderAccountReqDto> reqDto) {
		log.info("资金方查询账户信息请求参数:{}", JSON.toJSON(reqDto));
		return queryFunderAccountManager.queryFunderAccount(reqDto);
	}

	@Inner(value = false)
	@NewApiSign
	@ApiOperation(value = "资方提现", notes = "资方提现")
	@PostMapping(value = "account/withdraw")
	public NewApiRespDto<FunderWithdrawRespDto> funderWithdraw(@RequestBody NewApiReqDto<FunderWithdrawReqDto> reqDto) {
		log.info("资方提现请求参数:{}", JSON.toJSON(reqDto));
		return  funderManager.funderWithdraw(reqDto);
	}

	@Inner(value = false)
	@NewApiSign
	@ApiOperation(value = "资方充值", notes = "资方充值")
	@PostMapping(value = "account/recharge")
	public NewApiRespDto<FunderRechargeRespContent> recharge(@RequestBody NewApiReqDto<AcctFundRechargeDto> reqDto) {
		log.info("资金方充值请求参数:{}", JSON.toJSON(reqDto));
		return  funderManager.funderRecharge(reqDto);
	}

	@Inner(value = false)
	@NewApiSign
	@PostMapping(value = "bankacct/query")
	public NewApiRespDto queryBankAcct(@RequestBody NewApiReqDto<BankAcctReqDto> reqDto)  {
		log.info("资方绑定银行账户查询请求参数:{}", JSON.toJSON(reqDto));
		return queryFunderAccountManager.queryBankAcct(reqDto);
	}
}
