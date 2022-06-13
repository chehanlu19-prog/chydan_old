package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.dto.staticdto.PrecreatePayOrderStaticReqDto;
import com.sunyard.woopay.exchange.manager.*;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.core.dto.CustomerPhoneUpdDto;
import com.sunyard.woopay.service.recon.dto.DownloadBillReqDto;
import com.sunyard.woopay.service.recon.dto.DownloadBillRespDto;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * @Description
 * @Author : zyf
 * @Date : 2021/11/23 17:23
 * @Version : 1.0
 */
@Slf4j
@RequestMapping(value = "/exchange/")
@RestController
public class ExchangeApiController {

    @Autowired
    @Qualifier(value = "orderAdjustService")
    private AbstractCommonReqService orderAdjustService;

    @Autowired
    @Qualifier(value = "orderRepayAdjustService")
    private AbstractCommonReqService orderRepayAdjustService;

    @Autowired
    @Qualifier(value = "queryPayOrderService")
    private AbstractCommonReqService queryPayOrderService;

    @Autowired
    @Qualifier(value = "precreateRepayOrderService")
    private AbstractCommonReqService precreateRepayOrderService;

    @Autowired
    @Qualifier(value = "queryRepayOrderService")
    private AbstractCommonReqService queryRepayOrderService;

	@Autowired
	@Qualifier(value = "queryOrderRepayPlanService")
	private AbstractCommonReqService queryOrderRepayPlanService;

	@Autowired
    @Qualifier(value = "refundOrderService")
    private AbstractCommonReqService refundOrderService;

    @Autowired
    @Qualifier(value = "queryRefundOrderService")
    private AbstractCommonReqService queryRefundOrderService;

    @Autowired
    @Qualifier(value = "queryAcctService")
    private AbstractCommonReqService queryAcctService;

    @Autowired
    @Qualifier(value = "queryBankacctService")
    private AbstractCommonReqService queryBankacctService;

    @Autowired
    @Qualifier(value = "acctWithdrawService")
    private AbstractCommonReqService acctWithdrawService;

    @Autowired
    @Qualifier(value = "queryWithdrawService")
    private AbstractCommonReqService queryWithdrawService;

    @Autowired
    @Qualifier(value = "downloadBillService")
    private AbstractCommonReqService downloadBillService;

    @Autowired
    @Qualifier(value = "pagingQueryPayOrderService")
    private AbstractCommonReqService pagingQueryPayOrderService;

    @Autowired
    private PrePayOrderManager prePayOrderManager;

    @Autowired
    private GalleryOrderManager galleryOrderManager;

    @Autowired
    private GalleryRepayOrderManager galleryRepayOrderManager;

    @Autowired
    private RechargeManager rechargeManager;

    @Autowired
    private SubscribeManager subscribeManager;

    @Autowired
    private PreStaticPayOrderManager preOrderCreateStatic;

	@Autowired
	private QuerySubscribeManager querySubscribeManager;

    @Autowired
    @Qualifier(value = "queryPayOrderInfoService")
    private AbstractCommonReqService queryPayOrderInfoService;

    @Autowired
    @Qualifier(value = "queryMktAcctService")
    private AbstractCommonReqService queryMktAcctService;

    @Autowired
    @Qualifier(value = "queryCodeStoreService")
    private AbstractCommonReqService queryCodeStoreService;

    @Autowired
    @Qualifier(value = "queryRepayResultService")
    private AbstractCommonReqService queryRepayResultService;

	@Autowired
	private UserContractManager userContractManager;

    @Autowired
    @Qualifier(value = " applyMktAcctService")
    private AbstractCommonReqService  applyMktAcctService;

    @Autowired
    @Qualifier(value = " appendMktAcctService")
    private AbstractCommonReqService  appendMktAcctService;

    @Autowired
    @Qualifier(value = "releaseMktAcctService")
    private AbstractCommonReqService  releaseMktAcctService;

	@Autowired
	private PlatAcctTransManager  platAcctTransManager;

    @Autowired
    private CustomerPhoneManager customerPhoneManager;

    @Autowired
    private PlatWithdrawManager platWithdrawManager;

    @Autowired
    private NewAcctRechargeManager newAcctRechargeManager;

	@Autowired
	private CustomerLoginManager customerLoginManager;

	/**
	 * 支付订单预创建
	 *
	 * @param reqDto
	 * @return
	 */
	@Inner(value = false)
	@ApiSign
	@PostMapping(value = "order/pay/precreate")
	public ApiRespDto<String> preOrderCreate(@RequestBody ApiReqDto<PrecreatePayOrderReqDto> reqDto) throws Exception {
		log.info("支付订单预创建请求参数:{}", JSON.toJSON(reqDto));
		return prePayOrderManager.preOrderCreate(reqDto, reqDto.getContent());
	}

    /**
     * 支付订单调整
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "order/pay/adjust")
    public ApiRespDto<String> orderAdjust(@RequestBody ApiReqDto<OrderAdjustReqDto> reqDto) {
        log.info("支付订单调整请求参数:{}", JSON.toJSON(reqDto));
        return orderAdjustService.service(reqDto);
    }

    /**
     * 还款订单调整
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "order/repayment/adjust")
    public ApiRespDto<String> repayAdjust(@RequestBody ApiReqDto<OrderAdjustReqDto> reqDto) {
        log.info("还款订单调整请求参数:{}", JSON.toJSON(reqDto));
        return orderRepayAdjustService.service(reqDto);
    }

    /**
     * 通道订单创建
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "order/pay")
    public ApiRespDto<String> galleryOrderCreate(@RequestBody ApiReqDto<OrderPayReqDto> reqDto) {
        log.info("通道订单创建请求参数:{}", JSON.toJSON(reqDto));
        return galleryOrderManager.galleryOrderCreate(reqDto.getContent());
    }

    /**
     * 订阅通知
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "subscribe")
    public ApiRespDto<String> subscribe(@RequestBody ApiReqDto<SubscribeDto> reqDto) {
        log.info("订阅通知请求参数:{}", JSON.toJSON(reqDto));
        return subscribeManager.subscribe(reqDto.getContent());
    }

	/**
	 * 查询订阅通知
	 *
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping(value = "wechat/subscribe/queryByUser")
	public ApiRespDto<String> querySubscribe(@RequestBody ApiReqDto<QuerySubscribeDto> reqDto) {
		log.info("订阅通知查询请求参数:{}", JSON.toJSON(reqDto));
		return querySubscribeManager.querySubscribe(reqDto.getContent());
	}

    /**
     * 支付订单查询-SDK
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/order/pay/queryInfo")
    public ApiRespDto<String> queryPayOrder(@RequestBody ApiReqDto<QueryPayOrderReqDto> reqDto) {
        log.info("支付订单查询请求参数:{}", JSON.toJSON(reqDto));
        return queryPayOrderService.service(reqDto);
    }

	/**
	 * 支付订单查询-SDK-解决无还款计划生成问题
	 *
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping(value = "/order/pay/queryInfo/result")
	public ApiRespDto<String> queryOrderRepayPlan(@RequestBody ApiReqDto<QueryPayOrderReqDto> reqDto) {
		log.info("支付订单查询请求参数:{}", JSON.toJSON(reqDto));
		return queryOrderRepayPlanService.service(reqDto);
	}

    /**
     * 支付订单查询
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/order/pay/query")
    public ApiRespDto<String> queryPayOrderInfo(@RequestBody ApiReqDto<QueryPayOrderReqDto> reqDto) {
        log.info("支付订单查询请求参数:{}", JSON.toJSON(reqDto));
        return queryPayOrderInfoService.service(reqDto);
    }

    /**
     * 还款订单预创建
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "order/repayment/precreate")
    public ApiRespDto<String> precreateRepayOrder(@RequestBody ApiReqDto<PrecreateRepayOrderReqDto> reqDto) {
        log.info("还款订单预创建请求参数:{}", JSON.toJSON(reqDto));
        return precreateRepayOrderService.service(reqDto);
    }

    /**
     * 还款通道订单创建
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "order/repayment/pay")
    public ApiRespDto<String> galleryRepayOrderCreate(@RequestBody ApiReqDto<OrderRepaymentPayReqDto> reqDto) {
        log.info("通道订单创建请求参数:{}", JSON.toJSON(reqDto));
        return galleryRepayOrderManager.galleryRepayOrderCreate(reqDto.getContent());
    }

    /**
     * 还款订单查询
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/order/repayment/query")
    public ApiRespDto<String> queryRepayOrder(@RequestBody ApiReqDto<QueryRepayOrderReqDto> reqDto) {
        log.info("还款订单查询请求参数:{}", JSON.toJSON(reqDto));
        return queryRepayOrderService.service(reqDto);
    }

    /**
     * 订单退款
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/order/refund")
    public ApiRespDto<String> refundOrder(@RequestBody ApiReqDto<RefundOrderReqDto> reqDto) {
        log.info("订单退款请求参数:{}", JSON.toJSON(reqDto));
        return refundOrderService.service(reqDto);
    }

    /**
     * 退款订单查询
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/refund/query")
    public ApiRespDto<String> queryRefundOrder(@RequestBody ApiReqDto<QueryRefundOrderReqDto> reqDto) {
        log.info("退款订单查询，请求参数:{}", JSON.toJSON(reqDto));
        return queryRefundOrderService.service(reqDto);
    }

    /**
     * 电子账簿查询
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/acct/query")
    public ApiRespDto<String> queryAcct(@RequestBody ApiReqDto<QueryAcctReqDto> reqDto) {
        log.info("电子账簿查询请求参数:{}", JSON.toJSON(reqDto));
        return queryAcctService.service(reqDto);
    }

    /**
     * 机构绑定银行账户查询
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/bankacct/query")
    public ApiRespDto<String> queryBankacct(@RequestBody ApiReqDto<QueryBankacctReqDto> reqDto) {
        log.info("机构绑定银行账户查询请求参数:{}", JSON.toJSON(reqDto));
        return queryBankacctService.service(reqDto);
    }

    /**
     * 提现
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/acct/withdraw")
    public ApiRespDto<String> acctWithdraw(@RequestBody ApiReqDto<AcctWithdrawReqDto> reqDto) {
        log.info("提现请求参数:{}", JSON.toJSON(reqDto));
        if (!StringUtils.equals(reqDto.getContent().getOperatorSource(), "0")) {
            ParamValidateUtils.throwIllegalParamException("operatorSource");
        }
        return acctWithdrawService.service(reqDto);
    }

    /**
     * 订单退款-管理控制台
     *
     * @param reqDto
     * @return
     */
    @ApiOperation(value = "管理控制台提现", notes = "管理控制台提现")
    @PostMapping(value = "/acct/inner/withdraw")
    public ApiRespDto<RefundOrderRespDto> acctWithdrawInner(@RequestBody ApiReqDto<AcctWithdrawReqDto> reqDto) {
        log.info("控制台提现请求参数:{}", JSON.toJSON(reqDto));
        if (StringUtils.isEmpty(reqDto.getReqDate())) {
            ParamValidateUtils.throwMissParamException("reqDate");
        }
        if (StringUtils.isEmpty(reqDto.getReqTime())) {
            ParamValidateUtils.throwMissParamException("reqTime");
        }
        if (!StringUtils.equals(reqDto.getContent().getOperatorSource(), "1")) {
            ParamValidateUtils.throwIllegalParamException("operatorSource");
        }
        return acctWithdrawService.service(reqDto);
    }

    /**
     * 提现查询
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/withdraw/query")
    public ApiRespDto<String> queryWithdraw(@RequestBody ApiReqDto<QueryWithdrawReqDto> reqDto) {
        log.info("提现查询请求参数:{}", JSON.toJSON(reqDto));
        return queryWithdrawService.service(reqDto);
    }

    /**
     * 对账单下载
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/bill/download")
    public ApiRespDto<DownloadBillRespDto> downloadBill(@RequestBody ApiReqDto<DownloadBillReqDto> reqDto) {
        log.info("对账单下载请求参数:{}", JSON.toJSON(reqDto));
        return downloadBillService.service(reqDto);
    }


    /**
     * 用户订单列表查询
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/order/pay/paging/query")
    public ApiRespDto<String> pagingQueryPayOrder(@RequestBody ApiReqDto<PagingQueryPayOrderReqDto> reqDto) {
        log.info("用户订单列表查询请求参数:{}", JSON.toJSON(reqDto));
        return pagingQueryPayOrderService.service(reqDto);
    }


    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/order/recharge")
    public ApiRespDto<OrderPayRechargeRespContent> recharge(@RequestBody ApiReqDto<OrderPayRechargeReqContent> reqDto) {
        return ApiRespDto.success().build(rechargeManager.service(reqDto));
    }

    @ApiOperation(value = "管理控制台充值", notes = "管理控制台充值")
    @PostMapping(value = "/order/inner/recharge")
    public ApiRespDto<OrderPayRechargeRespContent> rechargeInner(@RequestBody ApiReqDto<OrderPayRechargeReqContent> reqDto) {
        reqDto.getContent().validateParam();
        if (StringUtils.isEmpty(reqDto.getReqDate())) {
            ParamValidateUtils.throwMissParamException("reqDate");
        }
        if (StringUtils.isEmpty(reqDto.getReqTime())) {
            ParamValidateUtils.throwMissParamException("reqTime");
        }
        return ApiRespDto.success().build(rechargeManager.service(reqDto));
    }

    /**
     * 订单退款-管理控制台
     *
     * @param reqDto
     * @return
     */
    @ApiOperation(value = "管理控制台退款", notes = "管理控制台退款")
    @PostMapping(value = "/order/inner/refund")
    public ApiRespDto<RefundOrderRespDto> refundOrderInner(@RequestBody ApiReqDto<RefundOrderReqDto> reqDto) {
        log.info("控制台订单退款请求参数:{}", JSON.toJSON(reqDto));
        if (StringUtils.isEmpty(reqDto.getReqDate())) {
            ParamValidateUtils.throwMissParamException("reqDate");
        }
        if (StringUtils.isEmpty(reqDto.getReqTime())) {
            ParamValidateUtils.throwMissParamException("reqTime");
        }
        return refundOrderService.service(reqDto);
    }

    /**
     * 营销账簿信息查询
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @PostMapping(value = "/mkt/acct/query")
    public ApiRespDto<String> queryMktAcct(@RequestBody ApiReqDto<QueryMktAcctReqDto> reqDto) {
        log.info("营销账簿信息查询请求参数:{}", JSON.toJSON(reqDto));
        return queryMktAcctService.service(reqDto);
    }


    /**
     * 静态码订单预创建
     *
     * @param reqDto
     * @return
     */
    @Inner(value = false)
    @ApiSign
    @PostMapping(value = "order/static/precreate")
    public ApiRespDto<String> preOrderCreateStatic(@RequestBody ApiReqDto<PrecreatePayOrderStaticReqDto> reqDto) throws Exception {
        log.info("静态码订单预创建请求参数:{}", JSON.toJSON(reqDto));
        return preOrderCreateStatic.preOrderCreateStatic(reqDto, reqDto.getContent());
    }


    /**
     * 二维码信息查询
     *
     * @param reqDto
     * @return
     */
    @Inner(value = false)
    @ApiSign
    @PostMapping(value = "qr/query")
    public ApiRespDto<String> preCodeStore(@RequestBody ApiReqDto<QueryCodeStoreDto> reqDto) throws Exception {
        log.info("二维码信息查询请求参数:{}", JSON.toJSON(reqDto));
        return queryCodeStoreService.service(reqDto);
    }

    /**
     * 还款结果查询（支持合并还款）
     *
     * @param reqDto
     * @return
     */
    @Inner(value = false)
    @ApiSign
    @PostMapping(value = "order/repayment/result/query")
    public ApiRespDto<String> queryRepayResult(@RequestBody ApiReqDto<QueryRepayResulReqDto> reqDto) throws Exception {
        log.info("还款结果查询（支持合并还款）请求参数:{}", JSON.toJSON(reqDto));
        return queryRepayResultService.service(reqDto);
    }

	/**
	 * 用户合同查询
	 *
	 * @param reqDto ApiReqDto请求报文头<UserContractQueryReqDto请求报文体>
	 * @return
	 *
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping(value = "order/contract/queryByUser")
	public ApiRespDto<String> userContractQuery(@RequestBody ApiReqDto<UserContractQueryReqDto> reqDto) {
		log.info("用户合同查询请求参数:{}", JSON.toJSON(reqDto));
		ResponseDto responseDto = userContractManager.queryContractPage(reqDto.getContent());
		return  ApiRespDto.success(responseDto);
	}

	/**
	 * 用户文件下载
	 *
	 * @param response
	 */
	@Inner(value = false)
	@ApiSign
	@PostMapping(value = "order/contract/downloadByOrder")
	public void downloadByOrder(@RequestBody ApiReqDto<ApiReqContractDto> apiReqDto, HttpServletResponse response) {
		log.info("用户根据订单号下载合同文件,请请求参数:{}",JSON.toJSON(apiReqDto));
		userContractManager.downloadByOrder(apiReqDto.getContent(), response);
	}

	/**
	 * 根据分期合同id下载分期合同
	 *
	 * @param response
	 */
	@Inner(value = false)
	@ApiSign
	@PostMapping(value = "order/contract/downloadByContractId")
	public void downloadTsByContract(@RequestBody ApiReqDto<ContractDownReqDto> apiReqDto, HttpServletResponse response) {
		log.info("用户根据合同id下载分期合同,请求参数{}",JSON.toJSON(apiReqDto));
		userContractManager.downloadTsByContract(apiReqDto.getContent(), response);
	}

    /**
     * 营销池资金申请
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @SysLog("营销池资金申请")
    @Inner(value = false)
    @PostMapping(value = "/mkt/account/apply")
    public ApiRespDto<String> applyMkt(@RequestBody ApiReqDto<MktApplyReqDto> reqDto) {
        log.info("营销池资金申请请求参数:{}", JSON.toJSON(reqDto));
        return  applyMktAcctService.service(reqDto);
    }

    /**
     * 营销池资金释放
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @SysLog("营销池资金释放")
    @Inner(value = false)
    @PostMapping(value = "/mkt/account/release")
    public ApiRespDto<String> releaseMkt(@RequestBody ApiReqDto<MktReleaseReqDto> reqDto) {
        log.info("营销池资金释放请求参数:{}", JSON.toJSON(reqDto));
        return releaseMktAcctService.service(reqDto);
    }

    /**
     * 营销池资金追加
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @SysLog("营销池资金追加")
    @Inner(value = false)
    @PostMapping(value = "/mkt/account/append")
    public ApiRespDto<String> appendMkt(@RequestBody ApiReqDto<MktAppendReqDto> reqDto) {
        log.info("营销池资金追加请求参数:{}", JSON.toJSON(reqDto));
        return appendMktAcctService.service(reqDto);
    }

    /**
     * 手机号修改
     *
     * @param reqDto
     * @return
     */
    @ApiSign
    @SysLog("手机号修改")
    @Inner(value = false)
    @PostMapping(value = "/customer/phone/update")
    public ApiRespDto<String> phoneUpd(@RequestBody ApiReqDto<CustomerPhoneUpdDto> reqDto) {
        log.info("手机号修改:{}", JSON.toJSON(reqDto));
        return customerPhoneManager.phoneUpd(reqDto.getContent());
    }

    /**
     * 管理控制台提现_平台
     *
     * @param reqDto
     * @return
     */
    @ApiOperation(value = "管理控制台提现_平台", notes = "管理控制台提现_平台")
    @PostMapping(value = "/platform/withdraw")
    public Rresult platWithdrawInner(@RequestBody PlatWithdrawReqDto reqDto) {
        log.info("控制台提现请求参数:{}", JSON.toJSON(reqDto));
        return platWithdrawManager.platWithdraw(reqDto);
    }

	/**
	 * 管理控制台_平台账簿划转
	 * @param reqDto
	 * @return
	 */
	@ApiOperation(value = "管理控制台_平台账簿划转", notes = "管理控制台_平台账簿划转")
	@PostMapping(value = "/platform/trans")
	public Rresult platAcctTrans(@RequestBody PlatAcctTransReqDto reqDto) {
		log.info("平台账簿划转请求参数:{}", JSON.toJSON(reqDto));
		return platAcctTransManager.platAcctTrans(reqDto);
	}

    @ApiOperation(value = "管理控制台充值(新)", notes = "管理控制台充值(新)")
    @PostMapping(value = "/acct/recharge")
    public Rresult platAcctRecharge(@RequestBody AcctRechargeReqContent reqDto) {
        log.info("管理控制台充值入参(新):{}", JSON.toJSON(reqDto));
        return (newAcctRechargeManager.service(reqDto));
    }

	@ApiOperation(value = "用户登录", notes = "小程序同步用户信息")
	@PostMapping(value = "/core/customer/login")
	public Rresult customerLogin(@RequestBody CustomerLoginReqDto reqDto) {
		log.info("用户登录请求:{}", JSON.toJSON(reqDto));
		return (customerLoginManager.service(reqDto));
	}

}
