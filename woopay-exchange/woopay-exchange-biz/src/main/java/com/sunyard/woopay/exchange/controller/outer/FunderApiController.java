package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.credit.dto.req.DepositCancelNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.DepositNotifyReqDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.exchange.dto.QueryFunderAccountReqDto;
import com.sunyard.woopay.exchange.manager.DepositManager;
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
	public ApiRespDto<String> queryFunderAccount(@RequestBody ApiReqDto<QueryFunderAccountReqDto> reqDto) throws Exception {
		log.info("资金方查询账户信息请求参数:{}", JSON.toJSON(reqDto));
		return queryFunderAccountManager.queryFunderAccount(reqDto, reqDto.getContent());
	}

	@Inner(value = false)
	@ApiSign
	@ApiOperation(value = "资方保证金通知", notes = "资方保证金通知")
	@PostMapping(value = "/security/deposit/change/notify")
	public ApiRespDto<ResultRespDto> depositChange(@RequestBody ApiReqDto<DepositNotifyReqDto> reqDto) {
		log.info("资方保证金通知请求参数:{}", JSON.toJSON(reqDto));

		return depositManager.notify(reqDto);
	}

	@Inner(value = false)
	@ApiSign
	@ApiOperation(value = "资金方取消收买通知", notes = "资金方取消收买通知")
	@PostMapping(value = "/loan/cancel/notify")
	public ApiRespDto<ResultRespDto> depositCancelNotify(@RequestBody ApiReqDto<DepositCancelNotifyReqDto> reqDto) {
		log.info("资金方取消收买通知请求参数:{}", JSON.toJSON(reqDto));
		return  depositManager.depositCancelNotify(reqDto);
	}

}
