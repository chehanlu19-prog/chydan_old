package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.*;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceAcctDeleteRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceAcctFreezeRespDto;

/**
 * @author hongfu
 * @version 1.0
 * @Description: 电子账簿
 */
public interface BalanceAcctsService {

    /**
     * 创建电子账簿
     * @param reqDto
     * @return
     */
    ResponseDto create(BalanceAcctsProvideReqDto reqDto);

    /**
     * 电子账簿系统查询
     * @return
     */
    ResponseDto balanceAcctsSysQuery(BalanceAcctsQuerySysProvideReqDto reqDto);

    /**
     * 电子账簿用户查询
     * @return
     */
    ResponseDto balanceAcctsOutQuery(BalanceAcctsQueryUserProvideReqDto reqDto);

	ResponseDto<BalanceAcctFreezeRespDto> freeze(FreezeProvideReqDto req);

	ResponseDto<BalanceAcctFreezeRespDto> freezeSysQuery(FreezeQueryProvideReqDto req);

	ResponseDto<BalanceAcctDeleteRespDto> balanceAcctsCancel(BalanceAcctsCancelPrivideReqDto req);
}
