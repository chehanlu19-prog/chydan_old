package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.kuye.chydan.api.common.constant.enums.ChannelTypeEnum;
import com.kuye.chydan.api.common.constant.enums.MessageTransType;
import com.kuye.chydan.api.common.constant.enums.ReceiverType;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.channel.dto.notify.RechargeOrWithdrawNotifyDto;
import com.kuye.chydan.service.core.dto.WithdrawrechargeNotifyDto;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.EventReqParam;
import com.kuye.chydan.service.message.dto.MessageSendNotifyRequestDto;
import com.kuye.chydan.service.order.dto.builder.AmtTradeAcctReqDtoBuilder;
import com.kuye.chydan.service.order.dto.common.EmailInfoDto;
import com.kuye.chydan.service.order.dto.req.account.AmtTradeAcctReqDto;
import com.kuye.chydan.service.order.dto.req.account.BookQueryReqDto;
import com.kuye.chydan.service.order.dto.req.account.ElecBookPo;
import com.kuye.chydan.service.order.dto.req.account.TransElecDto;
import com.kuye.chydan.service.order.dto.resp.account.AmtTradeAcctRespDto;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.exception.NewBizException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.HashMap;
import java.util.Map;

/**
 * @author ：hwx
 * @date ：Created in 2022/7/26 11:27
 * @description：提现/充值结果通知
 * @modified By：
 * @version: 1.0
 */
@Slf4j
@Service
@AllArgsConstructor
public class RecWithdNotifyManager {

    @Autowired
    private OrderLogFundService orderLogFundService;

    @Autowired
    private ChydanAcctFeign accountServiceFeign;

    @Autowired
    private FunderManager funderManager;

	@Resource
	private ChydanMessageNotifyFeign messageNotifyFeign;


    @RabbitListener(bindings = @QueueBinding(
            key = "${mq.config.recharge_withdraw_notify.queue.routeKey}",
            value = @Queue(value = "${mq.config.recharge_withdraw_notify.queue.name}", durable = "true"),
            exchange = @Exchange(name = "${mq.config.exchange.name}", type = "x-delayed-message", arguments = @Argument(name = "x-delayed-type", value = "direct"))))
    @RabbitHandler
    public void getPayResultNotify(Message message, Channel channel) throws IOException {
        log.info("接收到提现/充值结果通知消息:{}",new String(message.getBody()));
        MessageDto messageDto = JSONUtil.toBean(new String(message.getBody()),MessageDto.class);
        RechargeOrWithdrawNotifyDto rechargeOrWithdrawNotifyDto =JSONUtil.toBean(messageDto.getMessageData(),RechargeOrWithdrawNotifyDto.class);
        try {
            OrderLogFundPo orderLogFundPo=orderLogFundService.queryByTradeNo(rechargeOrWithdrawNotifyDto.getSourceTxSN());
			if(orderLogFundPo==null){
				log.error("不存在的提现流水，tradeNo:{},SourceTxSN:{}",rechargeOrWithdrawNotifyDto.getSourceTxSN(),rechargeOrWithdrawNotifyDto.getSourceTxSN());
//				channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
				sendMessage(rechargeOrWithdrawNotifyDto.getSourceTxCode(),
						rechargeOrWithdrawNotifyDto.getSourceTxSN(),"不存在的提现流水");
				return;
			}
            if("4641".equals(rechargeOrWithdrawNotifyDto.getSourceTxCode())){
                log.info("4641-充值结果通知");
                rechargeNotifyResult(rechargeOrWithdrawNotifyDto,orderLogFundPo);
            }else if("4643".equals(rechargeOrWithdrawNotifyDto.getSourceTxCode())){
                log.info("4643-提现结果通知");
                withdNotifyResult(rechargeOrWithdrawNotifyDto,orderLogFundPo);
            }
            // 确认消息，从队列移除
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
        } catch (Exception e) {
            //重新回到队列
            //requeue =true 重回队列，false 丢弃
			sendMessage(rechargeOrWithdrawNotifyDto.getSourceTxCode(),
					rechargeOrWithdrawNotifyDto.getSourceTxSN(),e.getMessage());
            channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
        }
    }

    @Klock(keys = {"#dto.sourceTxSN"})
	@Transactional(rollbackFor = NewBizException.class)
    public void withdNotifyResult(RechargeOrWithdrawNotifyDto dto,OrderLogFundPo orderLogFundPo){
        SingleResponse<BookQueryRespDto> resp = accountServiceFeign.queryAcctBookById(new BookQueryReqDto(orderLogFundPo.getBlngSrcId(),orderLogFundPo.getBlngSrcTp(), orderLogFundPo.getBookType()), SecurityConstants.FROM_IN);
        if (!resp.isSuccess() || resp.getData() == null) {
            log.info("调用账户中心服务查询电子账簿信息异常:",resp.getErrMessage());
            // 下次继续
            return;
        }
        BookQueryRespDto bookQueryRespDto = resp.getData();
//        log.info("第[{}]笔同步查询通道返回结果:[{}]", i + "", JSONUtil.toJsonStr(r.getData()));
        //  处理中
        if (StringUtils.equals("20", dto.getStatus())) {
            log.info("判定结果为处理中,下次继续");
            return;
        }
		OrderLogFundPo orderLogFundpo=orderLogFundService.queryByTradeNo(dto.getSourceTxSN());
		if(orderLogFundpo.getOrderStatus().equals("4")||orderLogFundpo.getOrderStatus().equals("5")||orderLogFundpo.getOrderStatus().equals("6")){
			log.info("提现处理完成,不做处理：{}",orderLogFundPo.getRespMsg());
			return;
		}
		// 设置完成时间
		try {
			if (dto.getResponseTime() != null) {
				DateTimeFormatter formatter = new DateTimeFormatterBuilder().appendPattern("yyyyMMddHHmmss")
						.appendValue(ChronoField.MILLI_OF_SECOND, 3).toFormatter();
				orderLogFundPo.setCompTime(LocalDateTime.parse(dto.getResponseTime(), formatter));
			}
		}catch (Exception e){
			log.info("时间格式化[yyyyMMddHHmmssSSS]错误：{}",dto.getResponseTime());
			orderLogFundPo.setCompTime(LocalDateTime.now());
		}
		// 把响应结果存储下来
		orderLogFundPo.setRespCode(dto.getResponseCode());
		orderLogFundPo.setRespMsg(dto.getResponseMessage());

		// 明确成功
		if (StringUtils.equals("30", dto.getStatus())) {
			log.info("提现结果为成功的");
			orderLogFundPo.setOrderStatus("4");
			orderLogFundPo.setOrderStatusDesc("处理完成");
			orderLogFundPo.setTrxStatus("3");
			orderLogFundPo.setUpdatedTime(LocalDateTime.now());
			// 更新充值订单和通道订单为明确成功, 未记账
			orderLogFundService.updateOrderStatus(orderLogFundPo);
			AmtTradeAcctReqDto amtTradeAcctReqDto = pack(orderLogFundPo, bookQueryRespDto);
			log.info("组装的资金记账参数:[{}]", amtTradeAcctReqDto);
			// 下单成功后先去账户中心扣除提现金额
			log.info("下单成功后先去账户中心扣除提现金额,记账，入参{}", amtTradeAcctReqDto);
			SingleResponse<AmtTradeAcctRespDto> rr = accountServiceFeign.withRechargeAcctBooK(amtTradeAcctReqDto, SecurityConstants.FROM_IN);
			if (!rr.isSuccess()) {
				throw new NewBizException(SystemError.UNKNOWN_ERROR.getCode(), rr.getErrMessage());
			}
			// 记账成功更新提现状态
			OrderLogFund orderLogFund = new OrderLogFund();
			orderLogFund.setOrderId(orderLogFundPo.getOrderId());
			orderLogFund.setAcctStatus("1");
			orderLogFund.setRespCode("30");
			orderLogFund.setRespMsg("提现成功");
			orderLogFundService.updateById(orderLogFund);
		}
		// 明确失败
		if (StringUtils.equals("40", dto.getStatus())) {
			orderLogFundPo.setOrderStatus("6");
			orderLogFundPo.setOrderStatusDesc("交易失败");
			orderLogFundPo.setTrxStatus("4");
			orderLogFundPo.setUpdatedTime(LocalDateTime.now());
			orderLogFundPo.setRespCode("40");
			orderLogFundPo.setRespMsg(dto.getResponseMessage());
			// 更新提现订单和通道订单为明确失败
			orderLogFundService.updateOrderStatus(orderLogFundPo);
			// 回退账户提现金额
			log.info("提现结果为明确失败");
			TransElecDto transElecDto = packBack(orderLogFundPo, bookQueryRespDto);
			log.info("通道处理返回结果明确失败，资金回退(冻结转回余额)，入参{}", transElecDto);
			SingleResponse result=accountServiceFeign.transAcctBooK(transElecDto, SecurityConstants.FROM_IN);
			if(!result.isSuccess()){
				log.error("执行记账异常：{}",result.getErrMessage());
				throw new NewBizException(result.getErrCode(),result.getErrMessage());
			}
		}
		//TODO 通知资方结果
		if ("F".equals(orderLogFundPo.getBlngSrcTp())) {
			notifyFunder(orderLogFundPo);
		}
	}


	public void notifyFunder(OrderLogFundPo orderLogFundPo) {
		log.info("充值/提现结果通知资方");
		WithdrawrechargeNotifyDto notifyDto = new WithdrawrechargeNotifyDto();
		notifyDto.setOutOrderId(orderLogFundPo.getOutOrderId());
		notifyDto.setOrderId(orderLogFundPo.getOrderId());
		notifyDto.setAmount(orderLogFundPo.getActionAmt().toString());
		notifyDto.setNotifyType(orderLogFundPo.getActionType());
		String status;
		if (StringUtils.equals("4", orderLogFundPo.getOrderStatus())) {
			status = "02";
		} else if (StringUtils.equals("6", orderLogFundPo.getOrderStatus())) {
			status = "03";
		} else {
			status = "01";
		}
		notifyDto.setStatus(status);
		notifyDto.setRespMsg(orderLogFundPo.getRespMsg());
		notifyDto.setCreatedTime(orderLogFundPo.getCreatedTime().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_FULL)));
		notifyDto.setCompTime(orderLogFundPo.getCompTime().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_FULL)));
		try {
			funderManager.withdrawrechargeNotify(notifyDto);
		}catch (Exception e){
			log.info("发送充值提现结果通知异常：{}", e.getMessage());
		}

    }

	@Klock(keys = {"#dto.sourceTxSN"})
	public void rechargeNotifyResult(RechargeOrWithdrawNotifyDto dto, OrderLogFundPo orderLogFundPo) {
		OrderLogFundPo orderLogFundpo=orderLogFundService.queryByTradeNo(dto.getSourceTxSN());
		if(orderLogFundpo.getOrderStatus().equals("4")||orderLogFundpo.getOrderStatus().equals("5")||orderLogFundpo.getOrderStatus().equals("6")){
			log.info("充值处理完成,不做处理",orderLogFundPo.getRespMsg());
			return;
		}
		//0-已下单 1-通道处理中 2-通道处理完成 3-账户处理中 4-已完成 5-已关闭 6-已失败
		if (StringUtils.equals("10", dto.getStatus()) || StringUtils.equals("20", dto.getStatus())) {
			log.info("充值-通道状态为处理中，时间未超过24小时，不做处理。");
			Duration duration = Duration.between(orderLogFundPo.getCreatedTime(), LocalDateTime.now());
			if (duration.toHours() > 24) {
				// 直接关闭订单
				log.info("充值-通道状态为处理中，时间已超过24小时，关闭通道单和更新资金操作流水表");
				orderLogFundService.close(orderLogFundPo, "6", "已失败");
				//TODO 通知资方结果
				if ("F".equals(orderLogFundPo.getBlngSrcTp())) {
					notifyFunder(orderLogFundPo);
				}
			}
			return;
		}
		// 设置完成时间
		try {
			if (dto.getResponseTime() != null) {
				DateTimeFormatter formatter = new DateTimeFormatterBuilder().appendPattern("yyyyMMddHHmmss")
						.appendValue(ChronoField.MILLI_OF_SECOND, 3).toFormatter();
				orderLogFundPo.setCompTime(LocalDateTime.parse(dto.getResponseTime(), formatter));
			}
		}catch (Exception e){
			log.info("时间格式化[yyyyMMddHHmmssSSS]错误：{}",dto.getResponseTime());
			orderLogFundPo.setCompTime(LocalDateTime.now());
		}
//        OrderLogFundPo orderLogFundPo=orderLogFundService.queryByGalleryId(dto.getSourceTxSN());
		// 把响应结果存储下来
		orderLogFundPo.setRespCode(dto.getResponseCode());
		orderLogFundPo.setRespMsg(dto.getResponseMessage());

		// 明确成功
		if (StringUtils.equals("30", dto.getStatus())) {
			log.info("充值-通道状态为成功");
			orderLogFundPo.setOrderStatus("2");
			orderLogFundPo.setOrderStatusDesc("通道处理完成");
			orderLogFundPo.setTrxStatus("3");
			orderLogFundPo.setUpdatedTime(LocalDateTime.now());
			orderLogFundPo.setRespCode("30");
			orderLogFundPo.setRespMsg("充值成功");
			// 更新充值订单和通道订单为明确成功, 未记账
			orderLogFundService.updateOrderStatus(orderLogFundPo);
			// 执行记账
			log.info("执行记账:{}",orderLogFundPo);
			keepAccount(orderLogFundPo);
		} else if (StringUtils.equals("40", dto.getStatus())) {
			log.info("充值-通道状态为失败");
			orderLogFundPo.setOrderStatus("6");
			orderLogFundPo.setOrderStatusDesc("已失败");
			orderLogFundPo.setTrxStatus("4");
			orderLogFundPo.setUpdatedTime(LocalDateTime.now());
			orderLogFundPo.setRespCode("40");
			orderLogFundPo.setRespMsg(dto.getResponseMessage());
			// 更新充值订单和通道订单为明确失败
			orderLogFundService.updateOrderStatus(orderLogFundPo);
		}
		//TODO 通知资方结果
		if ("F".equals(orderLogFundPo.getBlngSrcTp())) {
			notifyFunder(orderLogFundPo);
		}
	}

	public void keepAccount(OrderLogFundPo orderLogFundPo) {
		// 查询电子账簿信息
		SingleResponse<ElecBookPo> r = accountServiceFeign.findOne(orderLogFundPo.getAcctNo(), orderLogFundPo.getBookType(), SecurityConstants.FROM_IN);
		if (!r.isSuccess()) {
			log.warn("记账前查询电子账簿失败, 账户号:[{}], 账簿类型:[{}]", orderLogFundPo.getAcctNo(), orderLogFundPo.getBookType());
			return;
		}
		// 更新充值流水为记账处理中
		orderLogFundPo.setOrderStatus("3");
		orderLogFundPo.setOrderStatusDesc("账户处理中");
		orderLogFundPo.setUpdatedTime(LocalDateTime.now());
		orderLogFundService.updateById(orderLogFundPo);
		// 记账
		SingleResponse<AmtTradeAcctRespDto> r2 = accountServiceFeign.withRechargeAcctBooK(AmtTradeAcctReqDtoBuilder.instance()
				.blngSrcTp(orderLogFundPo.getBlngSrcTp())
				.blngSrcId(orderLogFundPo.getBlngSrcId())
				.galleryId(r.getData().getGalleryId())
				.bookType(orderLogFundPo.getBookType())
				.trxScenes(AcctTrxScenesEnum.RECHARGEE.getCode())
				.orderId(orderLogFundPo.getOrderId())
				.acctAmt(orderLogFundPo.getActionAmt())
				.build(), SecurityConstants.FROM_IN);
		if (!r2.isSuccess()) {
			log.warn("充值记账失败, 账户号:[{}], 账簿类型:[{}], 订单流水号:[{}]", orderLogFundPo.getAcctNo(), orderLogFundPo.getBookType(), orderLogFundPo.getOrderId());
			return;
		}
		// 记账成功, 更新充值流水
		orderLogFundPo.setOrderStatus("4");
		orderLogFundPo.setOrderStatusDesc("已完成");
		orderLogFundPo.setAcctStatus("1");
		orderLogFundPo.setUpdatedTime(LocalDateTime.now());
		orderLogFundService.updateById(orderLogFundPo);

	}

    private AmtTradeAcctReqDto pack(OrderLogFundPo orderLogFund, BookQueryRespDto bookQueryRespDto) {
        log.info("调用账户中心服务查询电子账簿信息{}:",bookQueryRespDto);
        AmtTradeAcctReqDto condition = new AmtTradeAcctReqDto();
        condition.setBlngSrcTp(orderLogFund.getBlngSrcTp());
        condition.setBlngSrcId(orderLogFund.getBlngSrcId());
        condition.setGalleryId(bookQueryRespDto.getGalleryId());
        condition.setBookType(orderLogFund.getBookType());
        condition.setTrxScenes(AcctTrxScenesEnum.WITHDRAW.getCode());
        condition.setOrderId(orderLogFund.getOrderId());
        condition.setAcctAmt(orderLogFund.getActionAmt());
		if(StringUtils.isNotEmpty(orderLogFund.getRemark())){
			condition.setRemark(orderLogFund.getRemark());
		}
        return condition;
    }

    /**
     * 组装回退资金入参
     * @param orderLogFundPo
     * @param bookQueryRespDto
     * @return
     */
    private TransElecDto packBack(OrderLogFundPo orderLogFundPo, BookQueryRespDto bookQueryRespDto) {
        TransElecDto condition = new TransElecDto();
        condition.setBlngSrcTp(orderLogFundPo.getBlngSrcTp());
        condition.setBlngSrcId(orderLogFundPo.getBlngSrcId());
        condition.setGalleryId(bookQueryRespDto.getGalleryId());
        condition.setBookType(orderLogFundPo.getBookType());
        condition.setTransType("1");//划转类型 冻结转可用
        condition.setTransAmt(orderLogFundPo.getActionAmt().toString());
		condition.setTradeNo(orderLogFundPo.getTradeNo());
		if(StringUtils.isNotEmpty(orderLogFundPo.getRemark())){
			condition.setRemark(orderLogFundPo.getRemark());
		}
        return condition;
    }

	/**
	 * 异常发送飞书
	 * @param
	 */
	private void sendMessage(String orderType,String orderId,String errorMsg) {

		//封装消息参数
		MessageSendNotifyRequestDto messageSendNotifyRequestDto = new MessageSendNotifyRequestDto();
		messageSendNotifyRequestDto.setRouteMeth(ChannelTypeEnum.FEI_SHU_ROBOT.getCode()); //路由方式-飞书机器人
		messageSendNotifyRequestDto.setTransType(MessageTransType.RECHARGE_WITHDRAW_EXEC.getCode()); //充值提现处理异常预警
		messageSendNotifyRequestDto.setReceiveType(ReceiverType.P.getCode()); //平台接收
		EventReqParam eventReqParam = new EventReqParam();

		Map<String, Object> map = new HashMap();
		//日期
		if("4641".equals(orderType)){
			map.put("orderType", "充值");
		}else if("4643".equals(orderType)){
			map.put("orderType", "提现");
		}
		map.put("orderId", orderId);
		map.put("errorMsg", errorMsg);
		eventReqParam.setTemplateParam(map);
		messageSendNotifyRequestDto.setEventParam(eventReqParam);
		log.info("发送飞书入参:【{}】", JSON.toJSON(messageSendNotifyRequestDto));
		messageNotifyFeign.sendMessage(messageSendNotifyRequestDto,SecurityConstants.FROM_IN);

	}
}
