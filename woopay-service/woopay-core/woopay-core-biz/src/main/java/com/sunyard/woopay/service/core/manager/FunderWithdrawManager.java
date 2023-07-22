package com.sunyard.woopay.service.core.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.dto.req.FunderWithdrawReqDto;
import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
import com.kuye.chydan.service.core.dto.resp.FunderWithdrawRespDto;
import com.kuye.chydan.service.order.dto.req.account.BookQueryReqDto;
import com.kuye.chydan.service.order.dto.req.account.TransElecDto;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import com.sunyard.woopay.service.core.service.impl.AsynWithdrawService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Description:资方提现
 * User: li.xiang
 * Date:2022/7/27 11:29
 */

@Slf4j
@Service
public class FunderWithdrawManager {

	@Autowired
	private ChydanAcctFeign chydanAcctFeign;


	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private AsynWithdrawService withdrawService;

	@Autowired
	private CoreInnerInvokeManager coreInnerInvokeManager;

	@Autowired
	private BankAcctBindInfoService bankAcctBindInfoService;

	@Autowired
	private OrderLogFundService orderLogFundService;

	public SingleResponse<FunderWithdrawRespDto> funderWithdraw(FunderWithdrawReqDto reqDto){
		log.info("资方提现入参:{}",reqDto);
		//参数检验
		reqDto.validateParam();
		if(!"1".equals(reqDto.getWithdrawType())){
			return  SingleResponse.buildFailure("FAILED","只支持隔日到账");
		}
		Map<String, Object> context=new HashMap<>();
		//校验
		Rresult reqResult = bizValidate(reqDto , context);
		if(reqResult.isFail()){
			return   SingleResponse.buildFailure(reqResult.getCode(),reqResult.getMsg());
		}
		//提现
		Rresult<FunderWithdrawRespDto> makeWithdrawRe = makeWithdraw(reqDto , context);
		if(makeWithdrawRe.isFail()){
			return  SingleResponse.buildFailure(makeWithdrawRe.getCode(),makeWithdrawRe.getMsg());
		}
		return SingleResponse.buildSuccess(makeWithdrawRe.getData());

	}


	public Rresult bizValidate(FunderWithdrawReqDto reqDto, Map<String, Object> context) {

		//根据外部订单号查询提现订单信息
		OrderLogFund fundInfo = orderLogFundService.queryWithdraw(reqDto.getOutOrderId());
		if( null !=fundInfo){
			log.info("重复的外部请求流水:{}", fundInfo);
			return Rresult.failed("REPEAT_OUT_REQUEST", "重复的外部请求！");
		}
		// 根据所属源类型和所属源编号检验用户是否存在
		R<CoreOrganInfo> organInfoResult = coreInnerInvokeManager.queryOrgInfoByCondition(OrganInfoQueryDto.build(reqDto.getUserType(), reqDto.getUserId()));
		if (organInfoResult.isFail() || organInfoResult.getData() == null) {
			log.info("调用核心服务查询机构信息异常:{}",organInfoResult.getMsg());
			return Rresult.failed("QUERY_ORGAN_FAILD",  "查询资方基本信息失败，失败原因："+organInfoResult.getMsg());
		}
		log.info("调用核心服务查询机构信息:{}",organInfoResult.getData());
		if(!"F".equals(organInfoResult.getData().getType())){
			return Rresult.failed("WITHDRAE_TYPE_FAILD", "暂时只支持资方提现");
		}
		context.put("coreOrganInfo", organInfoResult.getData());

		//调用账户中心服务查询绑定银行卡信息
		BankAcctBindInfo bandInfoResult = bankAcctBindInfoService.getById(reqDto.getBankAcctId());
		log.info("查询绑定银行卡信息出参:{}",bandInfoResult);
		if(bandInfoResult == null){
			return Rresult.failed("QUERY_BINDINFO_FAILD", "未查询到已绑定的银行卡信息！");
		}
		log.info("查询绑定银行卡信息:{}",bandInfoResult);
		context.put("bankAcctBindInfo", bandInfoResult);

		//资方余额账簿 所有来源需校验账户余额---当前流程首次判断余额是否足够(高并发时不可靠, 所以在账户中心还有一次控制)
		SingleResponse<BookQueryRespDto> resp = chydanAcctFeign.queryAcctBookById(new BookQueryReqDto(reqDto.getUserId(),reqDto.getUserType(), reqDto.getBookType()), SecurityConstants.FROM_IN);
		if (!resp.isSuccess() || resp.getData() == null) {
			log.info("查询电子账簿信息异常:{}",resp.getErrMessage());
			return Rresult.failed("QUERY_ACCTBOOK_FAILD", "查询电子账簿信息失败,失败原因："+resp.getErrMessage());
		}
		BookQueryRespDto bookQueryRespDto = resp.getData();
		log.info("查询电子账簿信息{}:",bookQueryRespDto);
		if (!StringUtils.equals(AcctBookStatusEnum.NORMAL.getType(), bookQueryRespDto.getStatus())) {
			log.info("账户状态异常, 请联系管理员");
			return Rresult.failed("ACCT_BOOK_STATUS_NOT_NORMAL", "账户状态异常, 请联系管理员");
		}
		//TODO 默认T+1 不计算不可提现金额
		// 可提现金额
		/**BigDecimal usableAmt = bookQueryRespDto.getUsableAmt();
		// 发起提现金额
		BigDecimal actionAmt = new BigDecimal(reqDto.getAmount());
		if (actionAmt.compareTo(usableAmt) == 1) {
			log.info("可提现金额不足");
			return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
		}*/
		context.put("bookQueryRespDto", bookQueryRespDto);
		return Rresult.ok();
	}


	public Rresult<FunderWithdrawRespDto> makeWithdraw(FunderWithdrawReqDto reqDto, Map<String, Object> context) {

		// 参数校验时查询的账簿信息
		BookQueryRespDto bookQueryRespDto = (BookQueryRespDto) context.get("bookQueryRespDto");
		CoreOrganInfo coreOrganInfo = (CoreOrganInfo) context.get("coreOrganInfo");
		BankAcctBindInfo bankAcctBindInfo = (BankAcctBindInfo) context.get("bankAcctBindInfo");
		// 组装提现订单
		OrderLogFund orderLogFund = pack(reqDto, bookQueryRespDto, coreOrganInfo, bankAcctBindInfo);
		log.info("组装的提现订单参数:[{}]",orderLogFund);
//		Boolean saveWithdrawRe = orderLogFundService.save(orderLogFund);
		R<Boolean> saveWithdrawRe=orderLogFundService.saveFundLog(orderLogFund);
		if (saveWithdrawRe.isFail()||!saveWithdrawRe.getData()) {
			log.info("订单服务下单-(提现)失败");
			return Rresult.failed("SAVE_WITHDRAW_FAILD", "中金提现失败,失败原因:系统异常");
		}
		OrderLogFund fundInfo = orderLogFundService.queryWithdraw(reqDto.getOutOrderId());
		if(fundInfo==null){
			log.info("查询提现订单失败:{}", fundInfo);
			return Rresult.failed("F", "查询提现订单失败");
		}
		//账簿内做资金划转，可用转冻结
		TransElecDto transElecDto=pack(orderLogFund,bookQueryRespDto);
		SingleResponse rr=chydanAcctFeign.transAcctBooK(transElecDto, SecurityConstants.FROM_IN);
		if (!rr.isSuccess()) {
			log.info("调账户中心可用余额转冻结-失败");
			return Rresult.failed("ABLE_TO_FREE_FAILD", "调账户中心可用余额转冻结失败,"+rr.getErrMessage());
		}
		//同步执行中金提现操作
		withdrawService.sysExecute(orderLogFund, bookQueryRespDto);

		FunderWithdrawRespDto respDto = new FunderWithdrawRespDto();
		respDto.setAmount(reqDto.getAmount());
		respDto.setOrderId(orderLogFund.getOrderId());
		respDto.setOutOrderId(reqDto.getOutOrderId());
		respDto.setCreatedTime(fundInfo.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyy-MM-dd HH:mm:ss")));
		respDto.setStatus("01");//01-处理中 02-成功 03-失败
		respDto.setResult("S");
		respDto.setResultMsg("成功");
		return Rresult.ok(respDto,"提现申请已受理");
	}

	private OrderLogFund pack(FunderWithdrawReqDto reqDto, BookQueryRespDto bookQueryRespDto, CoreOrganInfo coreOrganInfo, BankAcctBindInfo bankAcctBindInfo) {

		String orderId = sequence.nextNo();
		String requestDate= DateUtils.getDate();
		String requestTime= DateUtils.getTime();
		String str=bankAcctBindInfo.getBankAcctNo().substring(bankAcctBindInfo.getBankAcctNo().length()-4);
		String cashierName=bankAcctBindInfo.getBankName()+"("+ str+")";
		OrderLogFundBuilder builder = OrderLogFundBuilder.init()
				.orderId(orderId)
				.outOrderId(reqDto.getOutOrderId())
				.actionType("1")//0-充值 1-提现 2 账簿划转
				.requestDate(requestDate)
				.requestTime(requestTime)
				.blngSrcTp(reqDto.getUserType())
				.blngSrcId(reqDto.getUserId())
				.acctNo(bookQueryRespDto.getAcctNo())
				.bookType(bookQueryRespDto.getBookType())
				.bookNo(bookQueryRespDto.getBookNo())
				.actionAmt(new BigDecimal(reqDto.getAmount()).setScale(2))
				.payerId(bookQueryRespDto.getBookNo())
				.payerName(bookQueryRespDto.getBookName())
				.cashierId(bankAcctBindInfo.getBindLogId())
				.cashierName(cashierName);
		if (StringUtils.equals(reqDto.getWithdrawType(), "0")) {
			// 快速到账
			switch (coreOrganInfo.getUserType()) {
				case "00":
					// 企业快速提现
					builder.feeAmt(new BigDecimal("2.00"));
					break;
				case "01":
					// 个体快速提现
					builder.feeAmt(new BigDecimal("0.40"));
					break;
				default:
					break;
			}

		} else {
			// 普通到账
			switch (coreOrganInfo.getUserType()) {
				case "00":
					// 企业普通到账
					builder.feeAmt(new BigDecimal("1.00"));
					break;
				case "01":
					// 个体普通到账
					builder.feeAmt(new BigDecimal("0.20"));
					break;
				default:
					break;
			}
		}
		return builder.bkAcctId(reqDto.getBankAcctId())
				.bkAcctNo(bankAcctBindInfo.getBankAcctNo())
				.operatorSource("0")//0-接口 1-管理端
				.operatorId(reqDto.getOperatorId())
				.operatorName(reqDto.getOperatorName())
				.bankId(bankAcctBindInfo.getBankId())
				.reserve1(reqDto.getWithdrawType())
				.build();
	}

	private TransElecDto pack(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
		TransElecDto condition = new TransElecDto();
		condition.setBlngSrcTp(orderLogFund.getBlngSrcTp());
		condition.setBlngSrcId(orderLogFund.getBlngSrcId());
		condition.setGalleryId(bookQueryRespDto.getGalleryId());
		condition.setBookType(orderLogFund.getBookType());
		condition.setTransType("0");//划转类型 可用转冻结
		condition.setTransAmt(orderLogFund.getActionAmt().toString());
		condition.setTradeNo(orderLogFund.getOrderId());
		if(StringUtils.isNotEmpty(orderLogFund.getRemark())){
			condition.setRemark(orderLogFund.getRemark());
		}
		return condition;
	}
}
