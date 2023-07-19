package com.sunyard.woopay.service.core.controller;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.channel.dto.request.AcctInfoRespDto;
import com.kuye.chydan.service.core.dto.account.BankAcctListRespDto;
import com.kuye.chydan.service.core.dto.account.BankAcctReqDto;
import com.kuye.chydan.service.core.dto.funder.FunderAllDto;
import com.kuye.chydan.service.core.dto.req.AcctFundRechargeDto;
import com.kuye.chydan.service.core.dto.req.FunderWithdrawReqDto;
import com.kuye.chydan.service.core.dto.req.QueryFunderReqDto;
import com.kuye.chydan.service.core.dto.resp.FunderRechargeRespContent;
import com.kuye.chydan.service.core.dto.resp.FunderWithdrawRespDto;
import com.kuye.chydan.service.core.dto.resp.OrderLogFundRes;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.dto.req.AcctRechargeReqContent;
import com.sunyard.woopay.service.core.dto.req.PlatAcctTransReqDto;
import com.sunyard.woopay.service.core.dto.req.WithdrawReqDto;
import com.sunyard.woopay.service.core.manager.*;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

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

    @Autowired
    private AcctWithdrawManager acctWithdrawManager;

    @Autowired
    private AcctRechargeManager acctRechargeManager;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

	@Autowired
	private  OrderLogFundService orderLogFundService;

	@Autowired
	private CoreOrganInfoService organInfoService;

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


    /**
     * 管理控制台提现_资方
     *
     * @param reqDto
     * @return
     */
    @ApiOperation(value = "管理控制台提现_资方", notes = "管理控制台提现_资方")
    @PostMapping(value = "/withdraw")
//    @PreAuthorize("@pms.hasPermission('funder_withdraw)" )
    public NewApiRespDto funderWithdraw(@RequestBody WithdrawReqDto reqDto) {
        log.info("资方-控制台提现请求参数:{}", JSON.toJSON(reqDto));
        return acctWithdrawManager.withdraw(reqDto);
    }

    /**
     * 管理控制台充值_资方
     * @param reqDto
     * @return
     */
    @ApiOperation(value = "管理控制台充值_资方", notes = "管理控制台充值_资方")
    @PostMapping(value = "/recharge")
//    @PreAuthorize("@pms.hasPermission('funder_recharge)" )
    public NewApiRespDto funderAcctRecharge(@RequestBody AcctRechargeReqContent reqDto) {
        log.info("资方-管理控制台充值入参(新):{}", JSON.toJSON(reqDto));
        return (acctRechargeManager.recharge(reqDto));
    }

    /**
     * 获取账户账簿信息
     *
     * @return
     */
    @ApiOperation(value = "获取账户账簿信息", notes = "获取账户账簿信息")
    @GetMapping("/getDetail")
    public NewApiRespDto queryPlatAcct() {
        return acctInfoMainService.getDetailAcct();
    }


	@Inner(value = false)
	@ApiOperation(value = "查询充值/提现订单", notes = "查询充值/提现订单")
	@RequestMapping(value = "/withdrawandrecharge/query")
	public SingleResponse<OrderLogFundRes> queryWithdrawAndRecharge(@RequestParam("outOrderId") String outOrderId) {
		OrderLogFund logFund = orderLogFundService.queryWithdrawandRecharge(outOrderId, null);
		OrderLogFundRes res = new OrderLogFundRes();
		BeanUtils.copyProperties(logFund, res);
		return SingleResponse.buildSuccess(res);
	}

	@Inner(value = false)
	@ApiOperation(value = "获取资金方信息列表", notes = "获取资金方信息列表")
	@GetMapping("/query/list")
	public Rresult<List<FunderAllDto>> queryList() {
		log.info("查询资金方信息");
    	return Rresult.ok(organInfoService.queryFunderList());
	}


}
