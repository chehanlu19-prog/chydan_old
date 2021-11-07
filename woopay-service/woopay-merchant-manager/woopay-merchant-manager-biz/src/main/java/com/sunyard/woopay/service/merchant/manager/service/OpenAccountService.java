package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.AcctPasswordResetReq;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.AcctPasswordSmsCodesReq;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.AcctPasswordsReq;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.SettleAcctsValidateReq;
import com.unionpay.upyzt.resp.AcctPasswordResp;
import com.unionpay.upyzt.resp.MediaResp;

public interface OpenAccountService {

	ResponseDto<AcctPasswordResp> acctPasswords(AcctPasswordsReq req);

	ResponseDto<AcctPasswordResp> acctPasswordSmsCodes(AcctPasswordSmsCodesReq req);

	ResponseDto<AcctPasswordResp> acctPasswordReset(AcctPasswordResetReq req);

	ResponseDto<MediaResp> settleAcctsValidate(SettleAcctsValidateReq req);
}
