package com.sunyard.woopay.service.core.manager;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.common.core.util.StringUtils;
import com.kuye.chydan.service.order.dto.OrderLogFundDto;
import com.kuye.chydan.service.order.dto.req.account.AmtSplitAcctReqDto;
import com.kuye.chydan.service.order.dto.resp.account.AmtSplitAcctRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.dto.req.PlatAcctTransReqDto;
import com.sunyard.woopay.service.core.dto.resp.ElecBookQueryRespDto;
import lombok.AllArgsConstructor;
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

	@Autowired(required = false)
	private ChydanOrderFeign woopayOrderFeign;
	Map<String, Object> context =  new HashMap<>();

	public Rresult platAcctTrans(PlatAcctTransReqDto reqContentDto){
		//业务规则校验
		bizValidate(reqContentDto);
		//业务逻辑处理
		doBiz(reqContentDto);
		//返回处理成功
		return  Rresult.ok();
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
		if (!StringUtils.equals(user.getOrganId(), reqContentDto.getBlngSrcId()) || !StringUtils.equals(user.getOrganType(), reqContentDto.getBlngSrcTp())) {
			throw new AuthValidateException(com.sunyard.woopay.common.core.util.enums.OrderPayDealError.USER_NO_AUTH);
		}
	}

	public void doBiz(PlatAcctTransReqDto reqContentDto) {

		//根据电子账簿号查询账簿名称
		R bookNoResult = chydanAcctFeign.queryElecBook(reqContentDto.getBookNo());
		if (bookNoResult.isFail() || bookNoResult.getData() == null ) {
			throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), bookNoResult.getMsg());
		}
		ElecBookQueryRespDto respDto  = ConvertUtils.convertData(bookNoResult.getData(), ElecBookQueryRespDto.class);
		R transBookNoResult = chydanAcctFeign.queryElecBook(reqContentDto.getTransBookNo());
		if (transBookNoResult.isFail() || transBookNoResult.getData() == null) {
			throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), transBookNoResult.getMsg());
		}
		ElecBookQueryRespDto respDto2  = ConvertUtils.convertData(transBookNoResult.getData(),ElecBookQueryRespDto.class);
		//2.调订单中心登记资金操作订单流水表，状态：已下单
		OrderLogFund orderLogFund = pack(reqContentDto,context,respDto,respDto2);
		OrderLogFundDto orderLogFundDto = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
		R<Boolean> r = woopayOrderFeign.saveWithdraw(orderLogFundDto);
		if (r.isFail() || !r.getData()) {
			log.error("订单服务下单-(账簿划转)失败:{}", r.getMsg());
			throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
		}
		//3.更新资金操作订单流水表状态：账户处理中
		orderLogFund.setOrderStatus("3");
		orderLogFund.setOrderStatusDesc("账户处理中");
		OrderLogFundDto orderLogFundDto1 = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
		R<Boolean> upResult =woopayOrderFeign.updateWithdraw(orderLogFundDto1);
		if(upResult.isFail() || !upResult.getData()){
			throw new BusinessProcessFailException("ORDER_UPDATE_FIALE", "调订单中心，更新资金操作记录表失败");
		}
		//4.调账户中心接口，进行账簿金额的划转
		AmtSplitAcctReqDto amtSplitAcctReqDto = pack(orderLogFund, reqContentDto);
		log.info("调账户中心接口，进行账簿划转入参:{}",amtSplitAcctReqDto);
		R<AmtSplitAcctRespDto> rr = chydanAcctFeign.tradeAcctSplit(amtSplitAcctReqDto, SecurityConstants.FROM_IN);
		log.info("调账户中心接口，进行账簿划转出参:{}",rr);
		if (rr.isFail() || rr.getData() == null || StringUtils.equals("F", rr.getData().getResult())) {
			//3.更新资金操作订单流水表状态：账户处理中
			orderLogFund.setOrderStatus("6");
			orderLogFund.setOrderStatusDesc("已失败");
			OrderLogFundDto orderLogFundDto2 = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
			R<Boolean> upResultFail =woopayOrderFeign.updateWithdraw(orderLogFundDto2);
			if(upResultFail.isFail() || !upResultFail.getData()){
				throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), rr.getMsg()+ "，调订单中心，更新资金操作记录表失败");
			}
			throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), rr.getMsg());
		}
		//5.更新资金操作订单流水表，状态：已完成。
		orderLogFund.setAcctStatus("1");
		orderLogFund.setOrderStatus("4");
		orderLogFund.setOrderStatusDesc("已完成");
		OrderLogFundDto orderLogFundDto2 = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
		R<Boolean> upResult1 = woopayOrderFeign.updateWithdraw(orderLogFundDto2);
		if(upResult1.isFail() || !upResult1.getData()){
			throw new BusinessProcessFailException("ORDER_UPDATE_FIALE", "调订单中心，更新资金操作记录表失败");
		}

	}

	private AmtSplitAcctReqDto pack(OrderLogFund orderLogFund, PlatAcctTransReqDto reqContentDto) {
		AmtSplitAcctReqDto condition = new AmtSplitAcctReqDto();
		List<AmtSplitAcctReqDto.SplitInfo> splitInfosList  = new ArrayList<>();
		AmtSplitAcctReqDto.SplitInfo splitInfo = new AmtSplitAcctReqDto.SplitInfo();
		splitInfo.setTrxScenes(AcctTrxScenesEnum.INNER_SPLIT.getCode());
		splitInfo.setPayBookNo(orderLogFund.getPayerId());
		splitInfo.setRecvBookNo(orderLogFund.getCashierId());
		splitInfo.setSplitAmount(String.valueOf(orderLogFund.getActionAmt()));
		splitInfo.setSplitId(orderLogFund.getOrderId());
		splitInfosList.add(splitInfo);
		condition.setSplitInfos(splitInfosList);
		return condition;
	}

	private WoopayUser getUser() {
		WoopayUser user = SecurityUtils.getUser();
		if (user == null || user.getId() == null || StringUtils.isEmpty(user.getId().toString())) {
			throw new AuthValidateException(com.sunyard.woopay.common.core.util.enums.OrderPayDealError.USER_NOT_LOGIN);
		}
		return user;
	}

	private OrderLogFund pack(PlatAcctTransReqDto reqContentDto,Map<String, Object> context,ElecBookQueryRespDto payerElecBook,ElecBookQueryRespDto cashierElecBook) {
		String orderId = sequence.nextNo();
		OrderLogFundBuilder builder = OrderLogFundBuilder.init()
				.orderId(orderId)
				.actionType("2")//2 账簿划转
				.requestDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")))
				.requestTime(LocalTime.now().format(DateTimeFormatter.ofPattern("HHmmss")))
				.blngSrcTp(reqContentDto.getBlngSrcTp())
				.blngSrcId(reqContentDto.getBlngSrcId())
				.acctNo(reqContentDto.getAcctNo())
				.bookType(payerElecBook.getBookType())
				.bookNo(reqContentDto.getBookNo())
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
