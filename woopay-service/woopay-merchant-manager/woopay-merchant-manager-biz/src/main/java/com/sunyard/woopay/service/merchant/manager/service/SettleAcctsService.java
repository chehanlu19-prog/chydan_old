package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsDeleteProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsQueryUserProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.res.SettleAcctRes;
import com.unionpay.upyzt.resp.SettleAcctDeleteResp;
import com.unionpay.upyzt.resp.SettleAcctListResp;
import com.unionpay.upyzt.resp.SettleAcctResp;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 16:00
 */
public interface SettleAcctsService {
	ResponseDto<SettleAcctRes> settleAccts(SettleAcctsProvideReqDto req);

	ResponseDto<SettleAcctResp> settleAcctsSysQuery(SettleAcctsQueryProvideReqDto req);

//	ResponseDto<SettleAcctResp> settleAcctsOutQuery(SettleAcctsQueryReq req);

	ResponseDto<SettleAcctListResp> settleAcctsUserIdQuery(SettleAcctsQueryUserProvideReqDto req);

	ResponseDto<SettleAcctDeleteResp> settleAcctsDelete(SettleAcctsDeleteProvideReqDto req);
}
