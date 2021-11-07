package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AsyncFunctionFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.RefStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.TradeStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.exchange.dto.OrderRefundReqDto;
import com.sunyard.woopay.exchange.dto.OrderRefundRespDto;
import com.sunyard.woopay.exchange.dto.PublicOrderDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.rabbitmq.service.RabbitService;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.exchange.token.util.JsonUtils;
import com.sunyard.woopay.service.order.dto.OrderStatusDealDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @author wd
 * @program: woopay
 * @description: 订单退款实现类
 * @date 2021-03-02 15:41:10
 */
@Slf4j
@Service("orderRefundService")
public class OrderRefundServiceImpl extends AbstractCommonReqService<OrderRefundReqDto> {

	@Autowired
	private WoopayOrderFeign orderServiceFeign;

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${order.direct1.exchange.name}")
	private String exchangeName;

	@Value("${order.direct1.report.key}")
	private String routeKey;


	@Override
	public void bizValidate(ApiReqDto request, OrderRefundReqDto reqContentDto, Map<String, Object> context) {
		//1. 通过商户订单号或商户支付订单号查询其商户订单和商户线上支付订单，商户线上支付渠道订单，主订单等
		PublicOrderDto publicOrderDto = queryOrders(request,reqContentDto);
		//2. 校验订单信息及状态
		validateOrders(publicOrderDto,reqContentDto);
		//3. 创建退款流水
		RefOrdLog refOrdLog = refundOrderAndUpdateOrders(publicOrderDto,reqContentDto);
		//将订单信息暂存到context中
		context.put("ordLog",publicOrderDto.getOrdLog());
		context.put("refOrdLog",refOrdLog);
	}

	/**
	 * 创建退款流水
	 * @param publicOrderDto
	 * @param reqContentDto
	 */
	private RefOrdLog refundOrderAndUpdateOrders(PublicOrderDto publicOrderDto, OrderRefundReqDto reqContentDto) {
		//获取各订单信息
		MchOrdOnlinePayLog mchOrdOnlinePayLog = publicOrderDto.getMchOrdOnlinePayLog();
		MchOrdLog mchOrdLog = publicOrderDto.getMchOrdLog();
		OrdLog ordLog = publicOrderDto.getOrdLog();
		//查询请求退款流水号是否重复
		ResponseDto<RefOrdLog> refOrdLogResponseDto = orderServiceFeign.selectRefundLogByReqRef(mchOrdLog.getBizSysId(),reqContentDto.getReqRefOrdId(),reqContentDto.getSellerId());
        if(refOrdLogResponseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		RefOrdLog refOrdLog = refOrdLogResponseDto.getBizContent();
        //判断请求退款订单号重复
		if(refOrdLog!=null){
			throw new OrderPayDealException(OrderPayDealError.REQ_REF_ORDID_IS_REPEAT_ERROR);
		}
        //1. 查询订单退款主流水表已受理退款金额(根据商户支付订单号查询已处理成功的和已受理状态的退款订单流水列表)查询成功或受理状态的所有该订单下的请求退款流水
		log.debug("请求订单服务查询成功或初始状态的所有该订单下的请求退款流水：【系统编号：{},收款方用户号:{},商户请求订单号：{},商户支付订单号:{},订单状态：{}】" , mchOrdLog.getBizSysId(),reqContentDto.getSellerId(),reqContentDto.getMchOrdId(),reqContentDto.getMchPayOrdId(),"I,W,S");
		ResponseDto<List<RefOrdLog>> refOrdLogsResponseDto = orderServiceFeign.selectRefOrdLogs(mchOrdLog.getBizSysId(),reqContentDto.getSellerId(),reqContentDto.getMchOrdId(),reqContentDto.getMchPayOrdId(),RefStatusEnum.INIT.getCode()+","+RefStatusEnum.WAIT.getCode()+","+RefStatusEnum.SUCCESS.getCode());
		if(refOrdLogsResponseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		//获取到已经受理和退款成功的所有退款订单流水列表
		List<RefOrdLog> refOrdLogs = refOrdLogsResponseDto.getBizContent();
		log.debug("收到订单服务返回的退款订单信息【{}】：" , JSONObject.toJSON(refOrdLogs));
		if(refOrdLogs == null || refOrdLogs.size()==0){
			//开始创建退款流水
			return createRefundOrders(mchOrdOnlinePayLog,reqContentDto,ordLog);
		}else{
			//该笔商户订单已经申请退款的总金额
			BigDecimal applyRefAmt = BigDecimal.ZERO;
			for(RefOrdLog refOrdLog0:refOrdLogs){
				applyRefAmt = applyRefAmt.add(refOrdLog0.getRefAmt());
			}
			applyRefAmt = applyRefAmt.add(reqContentDto.getRefAmt());
			//该商户已申请的退款总金额+本次申请退款金额 > 该商户原订单总金额  ，则拒绝退款申请
			if(applyRefAmt.compareTo(mchOrdOnlinePayLog.getOrdAmt())>0){
				throw new OrderPayDealException(OrderPayDealError.ORDER_REF_AMT_MORE_THAN_MCH_ORDER_AMT_ERROR);
			}
			//对比该退款金额与商户支付订单金额是否一致//申请退款金额与原商户支付订单金额不一致（商户订单支持多笔退款取消该校验）
//			if(mchOrdOnlinePayLog.getOrdAmt().compareTo(reqContentDto.getRefAmt())!=0){
//				throw new OrderPayDealException(OrderPayDealError.ORDER_TXN_AMT_DIF_REF_AMT_ERROR);
//			}
			//开始创建退款流水
			return createRefundOrders(mchOrdOnlinePayLog,reqContentDto,ordLog);
		}
	}

	/**
	 * 创建退款相关流水
	 */
	private RefOrdLog createRefundOrders(MchOrdOnlinePayLog mchOrdOnlinePayLog, OrderRefundReqDto reqContentDto,OrdLog ordLog) {
		//创建退款订单流水
		RefOrdLog refOrdLog = createRefundOrder(mchOrdOnlinePayLog,reqContentDto);
		//创建线上退款订单流水
		RefOrdOnlineLog refOrdOnlineLog = createRefundOrdOnlineLog(refOrdLog);
		//发送订单服务准备入库
		Map<String,Object> refMap = pageRefMap(refOrdLog,refOrdOnlineLog);
		ResponseDto responseDto = orderServiceFeign.createRefOrders(refMap);
		if(responseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		boolean result = (boolean) responseDto.getBizContent();
		//退款流水创建失败
		if(!result){
			throw new OrderPayDealException(OrderPayDealError.REFUND_ORDERS_CREATE_ERROR);
		}
		//组装异步传递信息类下账
		OrderStatusDealDto orderStatusDealDto = pageOrderStatusDealDto(mchOrdOnlinePayLog,ordLog,refOrdLog);
		//异步将所要退单的商户订单信息放到消息队列中进行后续处理（RabbitMQ）
		asyncDealRefOrd(orderStatusDealDto);
		return refOrdLog;
	}

	private Map<String, Object> pageRefMap(RefOrdLog refOrdLog, RefOrdOnlineLog refOrdOnlineLog) {
		Map<String, Object> refMap = new HashMap<>();
		refMap.put("refOrdLog",refOrdLog);
		refMap.put("refOrdOnlineLog",refOrdOnlineLog);
		return refMap;
	}

	private OrderStatusDealDto pageOrderStatusDealDto(MchOrdOnlinePayLog mchOrdOnlinePayLog,OrdLog ordLog,RefOrdLog refOrdLog) {
		OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
		//系统编号
		orderStatusDealDto.setBizSysId(mchOrdOnlinePayLog.getBizSysId());
		//收款方用户号
		orderStatusDealDto.setMerChantId(mchOrdOnlinePayLog.getMerchantId());
		//主单请求订单号
		orderStatusDealDto.setReqOrdId(ordLog.getReqOrdId());
		//主单支付订单号
		orderStatusDealDto.setPayOrdId(ordLog.getPayOrdId());
		//商户请求订单号
		orderStatusDealDto.setMchOrdId(mchOrdOnlinePayLog.getMchOrdId());
		//商户支付订单号
		orderStatusDealDto.setMchPayOrdId(mchOrdOnlinePayLog.getMchPayOrdId());
		//退款请求订单号
		orderStatusDealDto.setReqRefOrdId(refOrdLog.getReqRefOrdId());
		//退款流水号
		orderStatusDealDto.setRefOrdId(refOrdLog.getRefOrdId());
		//渠道请求支付订单号
		orderStatusDealDto.setChnReqPayOrdId(ordLog.getChnReqPayOrdId());
		//退款金额
		orderStatusDealDto.setRefAmt(refOrdLog.getRefAmt());
		//功能类型
		orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.REFUND.getCode());
		//订单退款成功（原订单交易状态依然为交易成功，具体逻辑在订单服务分情况功能处理）
		orderStatusDealDto.setTxnStatus(TradeStatusEnum.SUCCESS.getCode());
		//初始化重回队列次数
		orderStatusDealDto.setCount(0);
		return orderStatusDealDto;
	}

	/**
	 *异步处理退款订单
	 * @param orderStatusDealDto
	 */

	@Async("taskExecutor")
	private void asyncDealRefOrd(OrderStatusDealDto orderStatusDealDto) {
		String message = JsonUtils.toJsonString(orderStatusDealDto);
		log.info("放入到队列中的退款信息【{}】：",JSONObject.toJSON(orderStatusDealDto));
		MessageDto messageDto = pageMessageDto(message);
		//将退款订单放入队列中
		rabbitService.sendMsgDelay(exchangeName,routeKey,messageDto,0);
		log.info("信息存放队列成功！");
	}

	/**
	 * 组装队列消息
	 * @param message
	 * @return
	 */
	private MessageDto pageMessageDto(String message) {
		MessageDto messageDto = new MessageDto();
		messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
		messageDto.setNotifyCount(0);
		messageDto.setCreateTime(DateUtils.getDateTime());
		messageDto.setMessageData(message);
		return messageDto;
	}

	/**
	 * 创建线上退款流水
	 * @param refOrdLog
	 */
	private RefOrdOnlineLog createRefundOrdOnlineLog(RefOrdLog refOrdLog) {
		RefOrdOnlineLog refOrdOnlineLog = new RefOrdOnlineLog();
		refOrdOnlineLog.setId(sequence.nextNo());
		refOrdOnlineLog.setBizSysId(refOrdLog.getBizSysId());
		refOrdOnlineLog.setBizUsrId(refOrdLog.getBizUsrId());
		refOrdOnlineLog.setRefOrdId(refOrdLog.getRefOrdId());
		refOrdOnlineLog.setReqRefOrdId(refOrdLog.getReqRefOrdId());
		refOrdOnlineLog.setTxnType(refOrdLog.getTxnType());
		refOrdOnlineLog.setRefAmt(refOrdLog.getRefAmt());
		refOrdOnlineLog.setTxnStatus(refOrdLog.getTxnStatus());
		refOrdOnlineLog.setOrgPayOrdId(refOrdLog.getOrgPayOrdId());
		refOrdOnlineLog.setOrgReqOrdId(refOrdLog.getOrgReqOrdId());
		refOrdOnlineLog.setRespCode(refOrdLog.getRespCode());
		refOrdOnlineLog.setRespMsg(refOrdLog.getRespMsg());
		refOrdOnlineLog.setAcctStatus(refOrdLog.getAcctStatus());
		refOrdOnlineLog.setAcctDate(refOrdLog.getAcctDate());
		refOrdOnlineLog.setAcctSeqId(refOrdLog.getAcctSeqId());
		refOrdOnlineLog.setSource(refOrdLog.getRefundSource());
		refOrdOnlineLog.setBankDate(refOrdLog.getReqRefDate());
		refOrdOnlineLog.setBankSeqId(refOrdLog.getAcctSeqId());
		refOrdOnlineLog.setGateBankId(refOrdLog.getGateBankId());
		refOrdOnlineLog.setGateChnId(refOrdLog.getGateChnId());
		refOrdOnlineLog.setCrtDate(refOrdLog.getCrtDate());
//		refOrdOnlineLog.setCrtTime(refOrdLog.getCrtTime());
//		refOrdOnlineLog.setUpdTime(refOrdLog.getUpdTime());
		return refOrdOnlineLog;
	}

	/**
	 * 创建退款订单流水
	 * @param mchOrdOnlinePayLog
	 * @param reqContentDto
	 */
	private RefOrdLog createRefundOrder(MchOrdOnlinePayLog mchOrdOnlinePayLog, OrderRefundReqDto reqContentDto) {
		RefOrdLog refOrdLog = new RefOrdLog();
		//主键
		refOrdLog.setId(sequence.nextNo());
		//业务系统
		refOrdLog.setBizSysId(mchOrdOnlinePayLog.getBizSysId());
		//收款方用户号
		refOrdLog.setBizUsrId(mchOrdOnlinePayLog.getMerchantId());
		//请求退款订单号
		refOrdLog.setReqRefOrdId(reqContentDto.getReqRefOrdId());
		//退款业务流水号
		refOrdLog.setRefOrdId(sequence.nextNo());
//		refOrdLog.setTxnType();//交易类型
		//请求退款日期
		refOrdLog.setReqRefDate(DateUtils.getDate());
		//请求退款时间
		refOrdLog.setReqRefTime(DateUtils.getTime());
		//退款金额
		refOrdLog.setRefAmt(reqContentDto.getRefAmt());
		//退款交易状态(已受理)
		refOrdLog.setTxnStatus(RefStatusEnum.INIT.getCode());
		//原支付订单号
		refOrdLog.setOrgPayOrdId(mchOrdOnlinePayLog.getMchPayOrdId());
		//原请求订单号
		refOrdLog.setOrgReqOrdId(mchOrdOnlinePayLog.getMchOrdId());
        String refundSource ="";
        String operator = "";
		if(StringUtils.isEmpty(reqContentDto.getOperator())){
			//当操作员编号未传时，默认操作员编号为付款方用户号
			operator = mchOrdOnlinePayLog.getBizUsrId();
			refundSource = "付款方自主退款";
		}else{
			refundSource = "管理端操作员协助退款";
			operator = reqContentDto.getOperator();
		}
		//退款来源
		refOrdLog.setRefundSource(refundSource);
		//操作员
		refOrdLog.setOperator(operator);
		//返回码
//		refOrdLog.setRespCode();
		//返回信息
//		refOrdLog.setRespMsg();
		//对账状态（未对账）
		refOrdLog.setChkStatus(AcctStatusEnum.INIT.getCode());
		//记账状态（未记账）
		refOrdLog.setAcctStatus(AcctStatusEnum.INIT.getCode());
		//记账日期
//		refOrdLog.setAcctDate();
		//记账流水
//		refOrdLog.setAcctSeqId();
		//网关银行
		refOrdLog.setGateBankId(mchOrdOnlinePayLog.getGateBankId());
		//网关渠道
		refOrdLog.setGateChnId(mchOrdOnlinePayLog.getGateChnId());
		//退款原因
		refOrdLog.setRefReason(reqContentDto.getReason());
		//创建日期
		refOrdLog.setCrtDate(DateUtils.getDate());
//		LocalDateTime nowTime = LocalDateTime.now();
		//创建时间
//		refOrdLog.setCrtTime(nowTime);
		//修改时间
//		refOrdLog.setUpdTime(nowTime);
        return refOrdLog;
	}

	/**
	 * 校验订单信息及状态
	 * @param publicOrderDto
	 * @param reqContentDto
	 */
	private void validateOrders(PublicOrderDto publicOrderDto, OrderRefundReqDto reqContentDto) {
		//1.校验商户线上支付订单是否存在
		MchOrdOnlinePayLog mchOrdOnlinePayLog = publicOrderDto.getMchOrdOnlinePayLog();
		MchOrdLog mchOrdLog = publicOrderDto.getMchOrdLog();
		OrdLog ordLog = publicOrderDto.getOrdLog();
		if(mchOrdOnlinePayLog == null){
			throw new OrderPayDealException(OrderPayDealError.MCH_PAY_ORDER_NO_ERROR);
		}
		//2.校验商户订单信息是否存在
		if(mchOrdLog == null){
			throw new OrderPayDealException(OrderPayDealError.MCH_ORDER_NO_ERROR);
		}
		//3.校验主订单信息是否存在
		if(ordLog == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_NO_ERROR);
		}
		//4.校验退款金额（请求退款金额不能大于原商户线上支付订单金额）
		if(reqContentDto.getRefAmt().compareTo(mchOrdOnlinePayLog.getOrdAmt())>0){
			throw new OrderPayDealException(OrderPayDealError.ORDER_NO_REF_AMT_ERROR);
		}
		//5.校验商户订单是否已全部退款
		if(mchOrdOnlinePayLog.getRefAmt().compareTo(mchOrdOnlinePayLog.getOrdAmt())==0){
			throw new OrderPayDealException(OrderPayDealError.ORDER_HAS_BEEN_REFUND_ERROR);
		}
		//6.计算出主订单中待退款金额（请求退款金额不能大于主订单待退款总金额）
		BigDecimal amt = ordLog.getOrdAmt().subtract(ordLog.getRefAmt());
		if(amt.compareTo(reqContentDto.getRefAmt())<0){
			throw new OrderPayDealException(OrderPayDealError.ORDER_REF_AMT_MORE_THAN_ORDER_AMT_ERROR);
		}
		//7.校验商户订单   （1：交易成功或部分退款   2：记账成功)必须满足两个条件
		if(!(AcctStatusEnum.SUCCESS.getCode().equals(mchOrdLog.getAcctStatus()) &&
				(TradeStatusEnum.PART_REF.getCode().equals(mchOrdLog.getTxnStatus()) ||
						TradeStatusEnum.SUCCESS.getCode().equals(mchOrdLog.getTxnStatus())))){
			throw new OrderPayDealException(OrderPayDealError.MCH_ORDER_ACCT_STATUS_ERROR);
		}
		//8.校验商户线上支付流水交易状态（交易成功或部分退款可以再次发起退款）
		if(!(TradeStatusEnum.SUCCESS.getCode().equals(mchOrdOnlinePayLog.getTxnStatus()) ||
				TradeStatusEnum.PART_REF.getCode().equals(mchOrdOnlinePayLog.getTxnStatus()))){
			throw new OrderPayDealException(OrderPayDealError.MCH_PAY_ORDER_TXN_STATUS_ERROR);
		}
		//9.校验主订单 （1：交易成功或部分退款   2：记账成功)必须满足两个条件
		if(!(AcctStatusEnum.SUCCESS.getCode().equals(ordLog.getAcctStatus()) &&
				(TradeStatusEnum.PART_REF.getCode().equals(ordLog.getTxnStatus()) ||
						TradeStatusEnum.SUCCESS.getCode().equals(ordLog.getTxnStatus())))){
			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_TXN_STATUS_ERROR);
		}


	}

	/**
	 * 查询订单信息
	 * @param request
	 * @param reqContentDto
	 */
	private PublicOrderDto queryOrders(ApiReqDto request, OrderRefundReqDto reqContentDto) {
		log.info("请求退款参数：{}",JsonUtils.toJsonString(reqContentDto));
		PublicOrderDto publicOrderDto = new PublicOrderDto();
		//根据商户请求订单号或商户支付订单号查询商户线上支付订单
		log.info("=================》请求订单服务查询商户线上支付订单信息：系统编号：{},收款方用户号：{},商户请求订单号：{},商户支付订单号：{}" ,
				request.getBizSysId(),reqContentDto.getSellerId(),reqContentDto.getMchOrdId(),reqContentDto.getMchPayOrdId());
		MchOrdOnlinePayLog mchOrdOnlinePayLog = orderServiceFeign.selectMchOrdOnlinePayLogByReqOrPay(
				request.getBizSysId(),reqContentDto.getSellerId(),reqContentDto.getMchOrdId(),reqContentDto.getMchPayOrdId()).getBizContent();
		publicOrderDto.setMchOrdOnlinePayLog(mchOrdOnlinePayLog);
		//根据商户订单号查询商户订单流水
		if(null==mchOrdOnlinePayLog){
			return publicOrderDto;
		}
		log.info("=================》请求订单服务查询商户订单信息：系统编号：{},商户请求订单号：{},,收款方用户号：{}",
				request.getBizSysId(),mchOrdOnlinePayLog.getMchOrdId(),reqContentDto.getSellerId());
		MchOrdLog mchOrdLog = orderServiceFeign.selectMchOrdLog(
		request.getBizSysId(),mchOrdOnlinePayLog.getMchOrdId(),reqContentDto.getSellerId()).getBizContent();
		publicOrderDto.setMchOrdLog(mchOrdLog);
		if(mchOrdLog == null){
			return publicOrderDto;
		}
		OrdLog ordLog = orderServiceFeign.findOneByReq(request.getBizSysId(),mchOrdLog.getMasterReqOrdId()).getBizContent();
		publicOrderDto.setOrdLog(ordLog);
		return publicOrderDto;
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, OrderRefundReqDto reqContentDto, Map<String, Object> context) {
		log.debug("订单退款业务正在处理==============================================");
		OrdLog ordLog = (OrdLog) context.get("ordLog");
        RefOrdLog refOrdLog = (RefOrdLog) context.get("refOrdLog");
		OrderRefundRespDto orderRefundRespDto = pageResult(ordLog,refOrdLog);
		return ApiRespDto.success(ResponseDto.successResp(orderRefundRespDto));
	}

	private OrderRefundRespDto pageResult(OrdLog ordLog,RefOrdLog refOrdLog) {
		OrderRefundRespDto orderRefundRespDto = new OrderRefundRespDto();
		//主单请求订单号
		orderRefundRespDto.setReqOrdId(ordLog.getReqOrdId());
		//主单支付订单号
		orderRefundRespDto.setPayOrdId(ordLog.getPayOrdId());
		//原商户请求订单号
		orderRefundRespDto.setMchOrdId(refOrdLog.getOrgReqOrdId());
		//原商户支付订单号
		orderRefundRespDto.setMchPayOrdId(refOrdLog.getOrgPayOrdId());
		//请求退款订单号
		orderRefundRespDto.setReqRefOrdId(refOrdLog.getReqRefOrdId());
		//退款业务订单号
		orderRefundRespDto.setRefOrdId(refOrdLog.getRefOrdId());
		//退款创建时间
		orderRefundRespDto.setCreateTime(DateUtils.getDateTime());
		//退款金额(保留两位小数)
		orderRefundRespDto.setRefAmt(refOrdLog.getRefAmt().setScale(2, BigDecimal.ROUND_HALF_DOWN));
		//退款状态(初次返回都为受理中)
		orderRefundRespDto.setRefStatus(RefStatusEnum.INIT.getCode());
		return orderRefundRespDto;
	}
}
