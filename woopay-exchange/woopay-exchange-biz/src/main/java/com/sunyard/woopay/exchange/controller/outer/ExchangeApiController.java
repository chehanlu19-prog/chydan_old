package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.service.recon.dto.DownloadBillRespDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginResDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerPhoneUpdReqDto;
import com.sunyard.woopay.exchange.manager.*;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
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
	private RechargeManager rechargeManager;

	@Autowired
	private SubscribeManager subscribeManager;

	@Autowired
	private QuerySubscribeManager querySubscribeManager;


	@Autowired
	@Qualifier(value = "queryMktAcctService")
	private AbstractCommonReqService queryMktAcctService;

	@Autowired
	@Qualifier(value = "queryCodeStoreService")
	private AbstractCommonReqService queryCodeStoreService;

	@Autowired
	private UserContractManager userContractManager;

	@Autowired
	@Qualifier(value = " applyMktAcctService")
	private AbstractCommonReqService applyMktAcctService;

	@Autowired
	@Qualifier(value = " appendMktAcctService")
	private AbstractCommonReqService appendMktAcctService;

	@Autowired
	@Qualifier(value = "releaseMktAcctService")
	private AbstractCommonReqService releaseMktAcctService;

	@Autowired
	private PlatAcctTransManager platAcctTransManager;

	@Autowired
	private CustomerPhoneManager customerPhoneManager;

	@Autowired
	private PlatWithdrawManager platWithdrawManager;

	@Autowired
	private NewAcctRechargeManager newAcctRechargeManager;

	@Autowired
	private CustomerLoginManager customerLoginManager;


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
	public ApiRespDto<DownloadBillRespDto> downloadBill(@RequestBody ApiReqDto<DownloadReconBillReqDto> reqDto) {
		log.info("对账单下载请求参数:{}", JSON.toJSON(reqDto));
		return downloadBillService.service(reqDto);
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
	 * 用户合同查询
	 *
	 * @param reqDto ApiReqDto请求报文头<UserContractQueryReqDto请求报文体>
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping(value = "order/contract/queryByUser")
	public ApiRespDto<String> userContractQuery(@RequestBody ApiReqDto<UserContractQueryReqDto> reqDto) {
		log.info("用户合同查询请求参数:{}", JSON.toJSON(reqDto));
		ResponseDto responseDto = userContractManager.queryContractPage(reqDto.getContent());
		return ApiRespDto.success(responseDto);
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
		log.info("用户根据订单号下载合同文件,请请求参数:{}", JSON.toJSON(apiReqDto));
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
		log.info("用户根据合同id下载分期合同,请求参数{}", JSON.toJSON(apiReqDto));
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
		return applyMktAcctService.service(reqDto);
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
	public ApiRespDto<String> phoneUpd(@RequestBody ApiReqDto<CustomerPhoneUpdReqDto> reqDto) {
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
	 *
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

	@ApiSign
	@Inner(value = false)
	@PostMapping(value = "/core/customer/login")
	public ApiRespDto<CustomerLoginResDto> customerLogin(@RequestBody ApiReqDto<CustomerLoginReqDto> reqDto) {
		log.info("用户登录请求:{}", JSON.toJSON(reqDto));
		return customerLoginManager.service(reqDto.getContent());
	}

}
