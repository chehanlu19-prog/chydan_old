package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 订单查询接口
 * @date 2021-03-03 09:07:41
 * @Version 1.0
 */
@Slf4j
@Service("orderQueryService")
public class OrderQueryServiceImpl  extends AbstractCommonReqService<OrderQueryReqDto> {

	@Autowired
	private WoopayOrderFeign orderServiceFeign;


	@Override
	public void bizValidate(ApiReqDto request, OrderQueryReqDto reqContentDto, Map<String, Object> context) {
		//根据请求订单号或支付订单号查询主订单信息是否存在
		log.debug("请求订单服务查询主订单信息：【系统编号：{},请求订单号：{},支付订单号{}】" , request.getSourceId(),reqContentDto.getReqOrdId(),reqContentDto.getPayOrdId());
		ResponseDto<OrdLog> ordLogResponseDto = orderServiceFeign.selectOrdLog(request.getSourceId(),reqContentDto.getReqOrdId(),reqContentDto.getPayOrdId());
		if(ordLogResponseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		OrdLog ordLog = ordLogResponseDto.getBizContent();
		if(null==ordLog){
			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_NO_ERROR);
		}
		log.debug("收到订单服务返回的主订单信息【{}】：" , JSONObject.toJSON(ordLog));

		List<SubOrder> subOrders = new ArrayList<>();
		SubOrder subOrder = null;
		if(StringUtils.isEmpty(reqContentDto.getMchPayOrdId()) && StringUtils.isEmpty(reqContentDto.getMchOrdId())){//如果未传商户请求订单号和商户支付订单号,则查询主单下的所有商户订单信息
			//根据主订单请求订单号查询商户订单集合
			log.info("请求订单服务查询商户订单信息数组：【系统编号：{},支付订单号{}】" , request.getSourceId(),ordLog.getPayOrdId());
			ResponseDto<List<MchOrdLog>> mchOrdLogListDto = orderServiceFeign.findMchOrdById(request.getSourceId(),ordLog.getPayOrdId());
			if(mchOrdLogListDto == null){
				throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
			}
			List<MchOrdLog> mchOrdLogList = mchOrdLogListDto.getBizContent();
			if(mchOrdLogList == null){
				throw new OrderPayDealException(OrderPayDealError.MCH_ORDER_NO_ERROR);
			}
			log.debug("收到订单服务返回的商户订单信息【{}】：" , JSONObject.toJSON(mchOrdLogList));
			//根据商户订单查询商户线上支付订单列表（后续待优化）
			List<MchOrdOnlinePayLog> mchOrdOnlinePayLogList = new ArrayList<>();
			for(MchOrdLog mchOrdLog : mchOrdLogList){
				MchOrdOnlinePayLog mchOrdOnlinePayLog = orderServiceFeign.findMchOnlineById(
						request.getSourceId(),mchOrdLog.getMchOrdId(),mchOrdLog.getMerchantId()).getBizContent();
				if(mchOrdOnlinePayLog == null){
					throw new OrderPayDealException(OrderPayDealError.MCH_PAY_ORDER_NO_ERROR);
				}
				subOrder = pageSubOrder(mchOrdLog,mchOrdOnlinePayLog);
				subOrders.add(subOrder);
				mchOrdOnlinePayLogList.add(mchOrdOnlinePayLog);
			}
		}else{
			//根据商户请求订单号和商户支付订单号查询商户线上支付订单信息
			log.debug("请求订单服务查询商户线上支付订单信息：【系统编号：{},收款方用户号{},商户请求订单号：{},商户支付订单号{}】" ,request.getSourceId(),reqContentDto.getSellerId(),reqContentDto.getMchOrdId(),reqContentDto.getMchPayOrdId());
			ResponseDto<MchOrdOnlinePayLog> mchOrdOnlinePayLogResponseDto = orderServiceFeign.selectMchOrdOnlinePayLogByReqOrPay(
					request.getSourceId(),reqContentDto.getSellerId(),reqContentDto.getMchOrdId(),reqContentDto.getMchPayOrdId());
			if(mchOrdOnlinePayLogResponseDto == null){
				throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
			}
			MchOrdOnlinePayLog mchOrdOnlinePayLog = mchOrdOnlinePayLogResponseDto.getBizContent();
			log.debug("收到订单服务查询到的商户线上支付订单信息：【{}】：" , JSONObject.toJSON(mchOrdOnlinePayLog));
			if(null == mchOrdOnlinePayLog){
				throw new OrderPayDealException(OrderPayDealError.MCH_PAY_ORDER_NO_ERROR);
			}
			ResponseDto<MchOrdLog> mchOrdLogResponseDto = orderServiceFeign.selectMchOrdLog(request.getSourceId(),mchOrdOnlinePayLog.getMchOrdId(),reqContentDto.getSellerId());
			if(mchOrdLogResponseDto == null){
				throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
			}
			MchOrdLog mchOrdLog = mchOrdLogResponseDto.getBizContent();
			if(null == mchOrdLog){
				throw new OrderPayDealException(OrderPayDealError.MCH_ORDER_NO_ERROR);
			}
			subOrder = pageSubOrder(mchOrdLog,mchOrdOnlinePayLog);
			subOrders.add(subOrder);
		}
		context.put("ordLog",ordLog);
		context.put("subOrder",subOrder);
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, OrderQueryReqDto reqContentDto, Map<String, Object> context) {
		log.debug("订单查询业务正在处理==============================================");
		OrdLog ordLog = (OrdLog) context.get("ordLog");
		List<SubOrder> subOrders = (List<SubOrder>) context.get("subOrders");
		//封装响应结果
		OrderQueryRespDto orderQueryRespDto = pageOrderQueryRespDto(ordLog,subOrders);
		return ApiRespDto.success(ResponseDto.successResp(orderQueryRespDto));
	}

	/**
	 * 响应结果封装
	 * @param ordLog
	 * @param subOrders
	 * @return
	 */
	private OrderQueryRespDto pageOrderQueryRespDto(OrdLog ordLog,List<SubOrder> subOrders) {
		OrderQueryRespDto orderQueryRespDto = new OrderQueryRespDto();
		//场景信息
		SceneInfoDto sceneInfoDto = new SceneInfoDto();
		sceneInfoDto.setBizType(ordLog.getBizType());
		sceneInfoDto.setTerminalType(ordLog.getTerminalType());
		sceneInfoDto.setAppType(ordLog.getAppType());
		sceneInfoDto.setSettleType(ordLog.getSettleType());
        sceneInfoDto.setTerninalIp(ordLog.getTerminalIp());
        //订单信息
		OrderInfoDto orderInfoDto = new OrderInfoDto();
		orderInfoDto.setSubject(ordLog.getSubject());//订单标题
		orderInfoDto.setTotalAmt(ordLog.getOrdAmt());//订单总金额
		orderInfoDto.setTxnStatus(ordLog.getTxnStatus());//交易状态
		orderInfoDto.setRefCnt(ordLog.getRefCnt());//订单已退款次数
		orderInfoDto.setRefAmt(ordLog.getRefAmt());//订单已退款金额
		orderInfoDto.setSubOrders(subOrders);//子订单信息
		PayerInfoDto payerInfoDto = new PayerInfoDto();
		payerInfoDto.setPayerId(ordLog.getBizUsrId());//个人用户号（付款方）
		//订单查询响应体
		orderQueryRespDto.setReqOrdId(ordLog.getReqOrdId());//请求订单号
		orderQueryRespDto.setPayOrdId(ordLog.getPayOrdId());//支付订单号
		orderQueryRespDto.setSceneInfo(sceneInfoDto);//场景信息
		orderQueryRespDto.setOrderInfo(orderInfoDto);//订单信息
		orderQueryRespDto.setPayerInfo(payerInfoDto);//付款方信息
		return orderQueryRespDto;
	}

	private SubOrder pageSubOrder(MchOrdLog mchOrdLog,MchOrdOnlinePayLog mchOrdOnlinePayLog) {
		SubOrder subOrder = new SubOrder();
		subOrder.setSellerId(mchOrdOnlinePayLog.getMerchantId());//收款方用户号(商户号)
		subOrder.setMchOrdId(mchOrdOnlinePayLog.getMchOrdId());//商户请求订单号
		subOrder.setOrdAmt(mchOrdOnlinePayLog.getOrdAmt());//商户订单金额
//		subOrder.setDescription("");//商品描述信息
		subOrder.setRemark(mchOrdOnlinePayLog.getRemark());//备注数据
		subOrder.setSettleStatus(mchOrdLog.getSettleStatus());//结算状态
		subOrder.setMchRefCnt(mchOrdOnlinePayLog.getRefCnt());//商户退款次数
		subOrder.setMchRefAmt(mchOrdOnlinePayLog.getRefAmt());//商户退款金额
		return subOrder;
	}
}
