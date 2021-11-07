package com.sunyard.woopay.service.merchant.manager.controller.v1;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.AcctPasswordResetReq;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.AcctPasswordSmsCodesReq;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.AcctPasswordsReq;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.SettleAcctsValidateReq;
import com.sunyard.woopay.service.merchant.manager.service.OpenAccountService;
import com.unionpay.upyzt.resp.AcctPasswordResp;
import com.unionpay.upyzt.resp.MediaResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Deprecated
@Slf4j
@RestController
public class OpenAccountController {
	@Autowired
	private OpenAccountService openAccountService;


//	//	创建电子账簿
//	@RequestMapping("/balanceAccts")
//	public ResponseDto<BalanceAcctStoreResp> balanceAccts(@RequestBody BalanceAcctsReq req){
//		return openAccountService.balanceAccts(req);
//	}
//	//	电子账簿查询（电子账簿 ID）
//	@RequestMapping("/balanceAcctsSysQuery")
//	public ResponseDto<BalanceAcctStoreResp> balanceAcctsSysQuery(@RequestBody BalanceAcctsQueryReq req){
//		return openAccountService.balanceAcctsSysQuery(req);
//	}
//	//	电子账簿查询（用户 ID）
//	@RequestMapping("/balanceAcctsOutQuery")
//	public ResponseDto<BalanceAcctListResp> balanceAcctsOutQuery(@RequestBody BalanceAcctsQueryReq req){
//		return openAccountService.balanceAcctsOutQuery(req);
//	}

//	//	冻结/解冻电子账簿
//	@RequestMapping("/freeze")
//	public ResponseDto<BalanceAcctFreezeResp> freeze(@RequestBody FreezeReq req){
//		return openAccountService.freeze(req);
//	}
//	//	冻结/解冻结果查询（系统订单号）
//	@RequestMapping("/freezeSysQuery")
//	public ResponseDto<BalanceAcctFreezeResp> freezeSysQuery(@RequestBody FreezeQueryReq req){
//		return openAccountService.freezeSysQuery(req);
//	}
//	//	冻结/解冻结果查询（平台订单号）
//	@RequestMapping("/freezeOutQuery")
//	public ResponseDto<BalanceAcctFreezeResp> freezeOutQuery(@RequestBody FreezeQueryReq req){
//		return openAccountService.freezeOutQuery(req);
//	}
//
//	//	注销电子账簿
//	@RequestMapping("/balanceAcctsCancel/")
//	public ResponseDto<BalanceAcctDeleteResp> balanceAcctsCancel(@RequestBody BalanceAcctsCancelReq req){
//		return openAccountService.balanceAcctsCancel(req);
//	}
//	//	新增绑定账户
//	@RequestMapping("/settleAccts")
//	public ResponseDto<SettleAcctStoreResp> settleAccts(@RequestBody SettleAcctsReq req){
//		return openAccountService.settleAccts(req);
//	}
	//	绑定账户查询（绑定账户编号）
//	@RequestMapping("/settleAcctsSysQuery")
//	public ResponseDto<SettleAcctResp> settleAcctsSysQuery(@RequestBody SettleAcctsQueryReq req){
//		return openAccountService.settleAcctsSysQuery(req);
//	}
//	//	绑定账户查询（平台订单号）
//	@RequestMapping("/settleAcctsOutQuery")
//	public ResponseDto<SettleAcctResp> settleAcctsOutQuery(@RequestBody SettleAcctsQueryReq req){
//		return openAccountService.settleAcctsOutQuery(req);
//	}
//	//	绑定账户查询（绑定账户编号）
//	@RequestMapping("/settleAcctsUserIdQuery")
//	public ResponseDto<SettleAcctListResp> settleAcctsUserIdQuery(@RequestBody SettleAcctsQueryReq req){
//		return openAccountService.settleAcctsUserIdQuery(req);
//	}
//	//	删除绑定账户
//	@RequestMapping("/settleAcctsDelete")
//	public ResponseDto<SettleAcctDeleteResp> settleAcctsDelete(@RequestBody SettleAcctsDeleteReq req){
//		return openAccountService.settleAcctsDelete(req);
//	}

	//	修改交易授权码
	@RequestMapping("/acctPasswords")
	public ResponseDto<AcctPasswordResp> acctPasswords(@RequestBody AcctPasswordsReq req){
		return openAccountService.acctPasswords(req);
	}
	//	交易授权码重置-获取短信验证码
	@RequestMapping("/acctPasswordSmsCodes")
	public ResponseDto<AcctPasswordResp> acctPasswordSmsCodes(@RequestBody AcctPasswordSmsCodesReq req){
		return openAccountService.acctPasswordSmsCodes(req);
	}
	//	重置交易授权码
	@RequestMapping("/acctPasswordReset")
	public ResponseDto<AcctPasswordResp> acctPasswordReset(@RequestBody AcctPasswordResetReq req){
		return openAccountService.acctPasswordReset(req);
	}

	//	打款金额验证
	@RequestMapping("/mediaImages")
	public ResponseDto<MediaResp> settleAcctsValidate(@RequestBody SettleAcctsValidateReq req){
		return openAccountService.settleAcctsValidate(req);
	}
}
