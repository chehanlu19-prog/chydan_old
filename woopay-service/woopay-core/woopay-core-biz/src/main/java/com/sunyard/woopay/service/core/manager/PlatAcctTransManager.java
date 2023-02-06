package com.sunyard.woopay.service.core.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.common.core.util.StringUtils;
import com.kuye.chydan.service.order.dto.OrderLogFundDto;
import com.kuye.chydan.service.order.dto.account.QueryAcctInfoReq;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoBookDto;
import com.kuye.chydan.service.order.dto.req.account.AmtSplitAcctReqDto;
import com.kuye.chydan.service.order.dto.req.account.TransAcctReqDto;
import com.kuye.chydan.service.order.dto.resp.account.AmtSplitAcctRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.dto.req.PlatAcctTransReqDto;
import com.sunyard.woopay.service.core.dto.resp.ElecBookQueryRespDto;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Description:平台账簿划转
 * User: li.xiang
 * Date:2022/5/24 14:50
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PlatAcctTransManager {

	private final StringRedisTemplate stringRedisTemplate;

	@Autowired(required = false)
	private ChydanOrderFeign chydanAcctFeign;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private OrderLogFundService orderLogFundService;

	@Autowired(required = false)
	private ChydanOrderFeign woopayOrderFeign;

	@Autowired
	private ChydanAcctFeign acctFeign;

	Map<String, Object> context =  new HashMap<>();

	public NewApiRespDto platAcctTrans(PlatAcctTransReqDto reqContentDto){
		//业务规则校验
		bizValidate(reqContentDto);
		//业务逻辑处理
		//返回处理成功
		return  trans(reqContentDto);
	}

	public void bizValidate(PlatAcctTransReqDto reqContentDto) {
		//1.验证短信验证码
		WoopayUser woopayUser= SecurityUtils.getUser();
		//校验验证码
		//存放验证码的key
		String redisKey="phone:smsCode:trans:";
		String flag=stringRedisTemplate.opsForValue().get(redisKey+woopayUser.getPhone());
		if(StringUtils.isEmpty(flag)){
			log.info("验证码过期！请重新进行账簿划转");
			throw new BusinessProcessFailException("FAIL", "验证码过期，账簿划转失败！请重新获取验证码");
		}
		if(!flag.equals(reqContentDto.getSmsCode())){
			throw new BusinessProcessFailException("FAIL", "验证码错误，账簿划转失败！请输入正确验证码");
		}
		stringRedisTemplate.delete(redisKey+woopayUser.getPhone());
		// 管理端发起需获取当前用户信息
		WoopayUser user = getUser();
		context.put("operatorId",user.getId().toString());
		context.put("operatorName",user.getUsername());
		// 管理控制台需要校验登录用户信息与提现信息是否一致
		if (!StringUtils.equals(user.getOrganId(), reqContentDto.getOrganId()) || !StringUtils.equals(user.getOrganType(), reqContentDto.getOrganType())) {
			throw new AuthValidateException(com.sunyard.woopay.common.core.util.enums.OrderPayDealError.USER_NO_AUTH);
		}
	}

	public NewApiRespDto trans(PlatAcctTransReqDto reqContentDto) {

		//根据电子账簿号查询账簿名称
		//出账账簿
		QueryAcctInfoReq queryAcctInfoReq=new QueryAcctInfoReq();
		queryAcctInfoReq.setBookNo(reqContentDto.getBookNo());
		SingleResponse<List<AcctInfoBookDto>> bookNoResult=acctFeign.listBooks(queryAcctInfoReq,SecurityConstants.FROM_IN);
		if(!bookNoResult.isSuccess()||bookNoResult.getData().size()==0){
			return NewApiRespDto.fail(NewResponseDto.failureResp(SystemError.UNKNOWN_ERROR.getCode(),"划转出账账簿不存在"));
		}
		AcctInfoBookDto respDto  = bookNoResult.getData().get(0);
		//划转入账账簿
		queryAcctInfoReq.setBookNo(reqContentDto.getTransBookNo());
		SingleResponse<List<AcctInfoBookDto>> transBookNoResult=acctFeign.listBooks(queryAcctInfoReq,SecurityConstants.FROM_IN);
		if(!transBookNoResult.isSuccess()||transBookNoResult.getData().size()==0){
			return NewApiRespDto.fail(NewResponseDto.failureResp(SystemError.UNKNOWN_ERROR.getCode(),"划转入账账簿不存在"));
		}
		AcctInfoBookDto respDto2  = transBookNoResult.getData().get(0);
		//2.调订单中心登记资金操作订单流水表，状态：已下单
		OrderLogFund orderLogFund = pack(reqContentDto,context,respDto,respDto2);
		com.sunyard.woopay.common.core.util.R<Boolean> r = orderLogFundService.saveFundLog(orderLogFund);
		if (r.isFail() || !r.getData()) {
			log.error("订单服务下单-(账簿划转)失败:{}", r.getMsg());
			return NewApiRespDto.fail(NewResponseDto.failureResp(SystemError.UNKNOWN_ERROR.getCode(),r.getMsg()));
		}
		//3.更新资金操作订单流水表状态：账户处理中
		orderLogFund.setOrderStatus("3");
		orderLogFund.setOrderStatusDesc("账户处理中");
		OrderLogFundDto orderLogFundDto1 = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
		R<Boolean> upResult =orderLogFundService.updateFundLog(orderLogFund);
		if(upResult.isFail() || !upResult.getData()){
//			throw new BusinessProcessFailException("ORDER_UPDATE_FIALE", "更新资金操作记录表失败");
			return NewApiRespDto.fail(NewResponseDto.failureResp("ORDER_UPDATE_FIALE","更新资金操作记录表失败"));
		}
		//4.调账户中心接口，进行账簿金额的划转
		TransAcctReqDto transAcctReqDto = pack(orderLogFund, reqContentDto);
		log.info("调订单服务，进行账簿划转入参:{}",transAcctReqDto);
		SingleResponse rr = acctFeign.transBook(transAcctReqDto, SecurityConstants.FROM_IN);
		log.info("调订单服务，进行账簿划转出参:{}",rr);
		if (!rr.isSuccess()) {
			//3.更新资金操作订单流水表状态：账户处理中
			orderLogFund.setOrderStatus("6");
			orderLogFund.setOrderStatusDesc("已失败");
			R<Boolean> upResultFail =orderLogFundService.updateFundLog(orderLogFund);
			if(upResultFail.isFail() || !upResultFail.getData()){
//				throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), "更新资金操作记录表失败");
				return NewApiRespDto.fail(NewResponseDto.failureResp(SystemError.UNKNOWN_ERROR.getCode(),"更新资金操作记录表失败"));
			}
//			throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), "进行账簿划转失败");
			return NewApiRespDto.fail(NewResponseDto.failureResp(SystemError.UNKNOWN_ERROR.getCode(),"进行账簿划转失败"));
		}
		//5.更新资金操作订单流水表，状态：已完成。
		orderLogFund.setAcctStatus("1");
		orderLogFund.setOrderStatus("4");
		orderLogFund.setOrderStatusDesc("已完成");
		R<Boolean> upResult1 = orderLogFundService.updateFundLog(orderLogFund);
		if(upResult1.isFail() || !upResult1.getData()){
			return NewApiRespDto.fail(NewResponseDto.failureResp("ORDER_UPDATE_FIALE","更新资金操作记录表失败"));
		}
		return NewApiRespDto.success();
	}

	private TransAcctReqDto pack(OrderLogFund orderLogFund, PlatAcctTransReqDto reqContentDto) {
		TransAcctReqDto condition = new TransAcctReqDto();
		condition.setPayBookNo(orderLogFund.getPayerId());
		condition.setRecvBookNo(orderLogFund.getCashierId());
		condition.setAmount(String.valueOf(orderLogFund.getActionAmt()));
		condition.setTradeNo(orderLogFund.getOrderId());
		condition.setPayAcctkNo(reqContentDto.getAcctNo());
		condition.setRecvAcctNo(reqContentDto.getAcctNo());
		return condition;
	}

	private WoopayUser getUser() {
		WoopayUser user = SecurityUtils.getUser();
		if (user == null || user.getId() == null || StringUtils.isEmpty(user.getId().toString())) {
			throw new AuthValidateException(com.sunyard.woopay.common.core.util.enums.OrderPayDealError.USER_NOT_LOGIN);
		}
		return user;
	}

	private OrderLogFund pack(PlatAcctTransReqDto reqContentDto,Map<String, Object> context,AcctInfoBookDto payerElecBook,AcctInfoBookDto cashierElecBook) {
		String orderId = sequence.nextNo();
		OrderLogFundBuilder builder = OrderLogFundBuilder.init()
				.orderId(orderId)
				.actionType("2")//2 账簿划转
				.requestDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")))
				.requestTime(LocalTime.now().format(DateTimeFormatter.ofPattern("HHmmss")))
				.blngSrcTp(reqContentDto.getOrganType())
				.blngSrcId(reqContentDto.getOrganId())
				.acctNo(reqContentDto.getAcctNo())
				.bookType(payerElecBook.getBookType())
				.bookNo(reqContentDto.getBookNo())
				.remark(reqContentDto.getRemark())
				.payerId(reqContentDto.getBookNo())
				.payerName(payerElecBook.getBookName())
				.cashierId(reqContentDto.getTransBookNo())
				.cashierName(cashierElecBook.getBookName())
				.actionAmt(new BigDecimal(reqContentDto.getAmount()).setScale(2));
		return builder
				.operatorSource("1")
				.operatorId((String) context.get("operatorId"))
				.operatorName((String) context.get("operatorName"))
				.build();
	}
}
