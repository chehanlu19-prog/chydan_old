package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.service.core.dto.resp.FunderRechargeRespContent;
import com.kuye.chydan.service.core.dto.resp.FunderWithdrawRespDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.dto.account.AcctFundRechargeDto;
import com.sunyard.woopay.exchange.dto.account.BankAcctReqDto;
import com.sunyard.woopay.exchange.manager.DepositManager;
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

	@Autowired
	private DepositManager depositManager;

	/**
	 * 资金方查询账户信息
	 *
	 * @param reqDto
	 * @return
	 */
	@Inner(value = false)
	@ApiSign
	@PostMapping(value = "account/query")
	public ApiRespDto<String> queryFunderAccount(@RequestBody ApiReqDto<QueryFunderAccountReqDto> reqDto) {
		log.info("资金方查询账户信息请求参数:{}", JSON.toJSON(reqDto));
		return queryFunderAccountManager.queryFunderAccount(reqDto);
	}

	@Inner(value = false)
	@ApiSign
	@ApiOperation(value = "资方提现", notes = "资方提现")
	@PostMapping(value = "account/withdraw")
	public ApiRespDto<FunderWithdrawRespDto> funderWithdraw(@RequestBody ApiReqDto<FunderWithdrawReqDto> reqDto) {
		log.info("资方提现请求参数:{}", JSON.toJSON(reqDto));
		return  funderManager.funderWithdraw(reqDto);
	}

	@Inner(value = false)
	@ApiSign
	@ApiOperation(value = "资方充值", notes = "资方充值")
	@PostMapping(value = "account/recharge")
	public ApiRespDto<FunderRechargeRespContent> recharge(@RequestBody ApiReqDto<AcctFundRechargeDto> reqDto) {
		log.info("资金方充值请求参数:{}", JSON.toJSON(reqDto));
		return  funderManager.funderRecharge(reqDto);
	}

	@Inner(value = false)
	@ApiSign
	@PostMapping(value = "bankacct/query")
	public ApiRespDto queryBankAcct(@RequestBody ApiReqDto<BankAcctReqDto> reqDto)  {
		log.info("资方绑定银行账户查询请求参数:{}", JSON.toJSON(reqDto));
		return queryFunderAccountManager.queryBankAcct(reqDto);
	}

	@Inner(value = false)
	@ApiSign
	@ApiOperation(value = "资方保证金通知", notes = "资方保证金通知")
	@PostMapping(value = "/security/deposit/change/notify")
	public ApiRespDto<ResultRespDto> depositChange(@RequestBody ApiReqDto<DepositFunderNotifyReqDto> reqDto) {
		log.info("资方保证金通知请求参数:{}", JSON.toJSON(reqDto));
		return depositManager.depositChange(reqDto);
	}

	@Inner(value = false)
	@ApiSign
	@ApiOperation(value = "资金方取消收买通知", notes = "资金方取消收买通知")
	@PostMapping(value = "/loan/cancel/notify")
	public ApiRespDto<ResultRespDto> depositCancelNotify(@RequestBody ApiReqDto<DepositCancelNotifyReqDto> reqDto) {
		log.info("资金方撤销放款通知请求参数:{}", JSON.toJSON(reqDto));
		return  depositManager.depositCancelNotify(reqDto);
	}

	/**
	 *提现充值结果查询
	 * @param reqDto
	 * @return
	 */
	@Inner(value = false)
	@ApiSign
	@ApiOperation(value = "提现充值结果查询", notes = "提现充值结果查询")
	@PostMapping(value = "/account/withdrawrecharge/query")
	public ApiRespDto<ResultRespDto> queryWithdrawrecharge(@RequestBody ApiReqDto<QueryFunderWithDrawReqDto> reqDto) {
		log.info("资方提现充值结果查询:{}", JSON.toJSON(reqDto));
		return  funderManager.queryFunderWithdraw(reqDto.getContent());
	}


}
