package com.sunyard.woopay.service.merchant.manager.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.*;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceAcctDeleteRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceAcctFreezeRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceAcctListRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceAcctRespDto;
import com.sunyard.woopay.service.merchant.manager.service.BalanceAcctsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author hongfu
 * @version 1.0
 * @Description: 电子账簿
 */
@Slf4j
@RestController
public class BalanceAcctsController {

    @Autowired
    private BalanceAcctsService balanceAcctsService;

    /**
     * 创建电子账簿
     * @param req
     * @return
     */
    @Inner(false)
    @PostMapping("/balanceAccts")
    public ResponseDto create(@RequestBody BalanceAcctsProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
        return balanceAcctsService.create(req);
    }

    /**
     * 电子账簿查询(电子账簿 ID)
     * @param req
     * @return
     */
    @Inner(false)
    @PostMapping("/balanceAcctsSysQuery")
	public ResponseDto<BalanceAcctRespDto> balanceAcctsSysQuery(@RequestBody BalanceAcctsQuerySysProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return balanceAcctsService.balanceAcctsSysQuery(req);
	}

	/**
	 * 电子账簿查询(用户 ID)
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/balanceAcctsOutQuery")
	public ResponseDto<BalanceAcctListRespDto> balanceAcctsOutQuery(@RequestBody BalanceAcctsQueryUserProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return balanceAcctsService.balanceAcctsOutQuery(req);
	}

	/**
	 * 冻结/解冻电子账簿
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/freeze")
	public ResponseDto<BalanceAcctFreezeRespDto> freeze(@RequestBody FreezeProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return balanceAcctsService.freeze(req);
	}

	/**
	 * 冻结/解冻结果查询
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/freezeSysQuery")
	public ResponseDto<BalanceAcctFreezeRespDto> freezeSysQuery(@RequestBody FreezeQueryProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return balanceAcctsService.freezeSysQuery(req);
	}

	/**
	 * 注销电子账簿
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/balanceAcctsCancel")
	public ResponseDto<BalanceAcctDeleteRespDto> balanceAcctsCancel(@RequestBody BalanceAcctsCancelPrivideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return balanceAcctsService.balanceAcctsCancel(req);
	}

}


