package com.sunyard.woopay.service.core.controller;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.channel.dto.request.AcctInfoRespDto;
import com.kuye.chydan.service.core.dto.account.BankAcctListRespDto;
import com.kuye.chydan.service.core.dto.account.BankAcctReqDto;
import com.kuye.chydan.service.core.dto.req.AcctFundRechargeDto;
import com.kuye.chydan.service.core.dto.req.FunderWithdrawReqDto;
import com.kuye.chydan.service.core.dto.req.QueryFunderReqDto;
import com.kuye.chydan.service.core.dto.resp.FunderRechargeRespContent;
import com.kuye.chydan.service.core.dto.resp.FunderWithdrawRespDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.service.core.manager.FunderAcctQueryManager;
import com.sunyard.woopay.service.core.manager.FunderRechargeManager;
import com.sunyard.woopay.service.core.manager.FunderWithdrawManager;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ：hwx
 * @date ：Created in 2022/8/29 17:23
 * @description：
 * @modified By：
 * @version:
 */
@RestController
@Slf4j
@RequestMapping("/core/funder")
public class FunderController {

    @Autowired
    private FunderAcctQueryManager queryFunderAccountManager;

    @Autowired
    private FunderWithdrawManager funderWithdrawManager;

    @Autowired
    private FunderRechargeManager funderRechargeManager;

    /**
     * 资金方查询账户信息
     *
     * @param reqDto
     * @return
     */
    @Inner(value = false)
    @PostMapping(value = "acct/query")
    public AcctInfoRespDto queryFunderAccount(@RequestBody QueryFunderReqDto reqDto) throws Exception {
        log.info("资金方查询账户信息请求参数:{}", JSON.toJSON(reqDto));
        return queryFunderAccountManager.queryFunderAccount(reqDto);
    }

    @Inner(value = false)
    @ApiOperation(value = "资方提现", notes = "资方提现")
    @PostMapping(value = "/acct/withdraw")
    public  SingleResponse<FunderWithdrawRespDto> funderWithdraw(@RequestBody FunderWithdrawReqDto reqDto) {
        log.info("资方提现请求参数:{}", JSON.toJSON(reqDto));
        return  funderWithdrawManager.funderWithdraw(reqDto);
    }

    @Inner(value = false)
    @ApiOperation(value = "资方充值", notes = "资方充值")
    @PostMapping(value = "/acct/recharge")
    public SingleResponse<FunderRechargeRespContent> recharge(@RequestBody AcctFundRechargeDto reqDto) {
        log.info("资金方充值请求参数:{}", JSON.toJSON(reqDto));
        return  funderRechargeManager.funderRechanrge(reqDto);
    }

    @Inner(value = false)
    @ApiOperation(value = "资方绑定银行账户查询",notes = "资方绑定银行账户查询")
    @PostMapping(value = "/bankacct/query")
    public SingleResponse<BankAcctListRespDto> queryBankAcct(@RequestBody BankAcctReqDto reqDto)  {
        log.info("资方绑定银行账户查询请求参数:{}", JSON.toJSON(reqDto));
        return queryFunderAccountManager.queryBankAcct(reqDto);
    }
}
