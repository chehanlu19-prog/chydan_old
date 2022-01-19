package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizScenesEnum;
import com.sunyard.woopay.common.core.constant.enums.BizSysTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.CreditTemplateTypeEnum;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.exchange.dto.StageInfoDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.dto.MessageNotifyResponseDto;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.order.exception.OrderException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import springfox.documentation.spring.web.json.Json;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 支付结果发送通知 线上/线下静态码
 */
@Slf4j
@AllArgsConstructor
@Service
public class PayOrderMessage {
	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	@Autowired
	private CoreFeign coreFeign;

	public R sendToMessageNotify(OrderLogPay orderLogPay){
		log.info("<<=====================================支付结果通知发送至消息服务");
		R result=new R<>();
		//判断 线上订单/线下静态码订单
		if(orderLogPay.getBizScenes().equals(BizScenesEnum.INITIATIVE_SCAN_STATIC.getCode())){//客户主扫静态码--发送短信
			log.info("客户主扫静态码---发送短信至门店,门店信息:门店编号【{}】，门店名称【{}】",orderLogPay.getStoreId(),orderLogPay.getStoreName());
			result=phoneSendMsg(orderLogPay);


		}else if(BizScenesEnum.ONLINE.getCode().equals(orderLogPay.getBizScenes())){//线上支付
			result=sendMsgNotifyUrl(orderLogPay);

		}
		log.info("支付结果通知发送至消息服务结束=====================================>>");
		return result;
	}

	/**
	 * 短信发消息中心
	 */
	public R phoneSendMsg(OrderLogPay orderLogPay){
		try {

			CoreStoreInfo coreStoreInfo=new CoreStoreInfo();
			coreStoreInfo.setStoreId(orderLogPay.getStoreId());
			coreStoreInfo.setOrganId(orderLogPay.getSourceId());
			log.info("调核心服务查询门店入参：{}",coreStoreInfo);
			R<CoreStoreInfo> r=coreFeign.queryStaticStore(coreStoreInfo);
			log.info("调核心服务查询门店出参：{}", r);
			if (!r.isSuccess()){
				throw new OrderException("调核心服务查询门店返回错误:"+r.getMsg());
			}
			CoreStoreInfo store=r.getData();
			//判断分期/全额付
			MessageNotifyRequestDto sendMessageNotifyReqDto = new MessageNotifyRequestDto();
			// TODO 支付结果通知模版-分期/全额付 (预留)
			sendMessageNotifyReqDto.setEventId("EventId_00004");
			EventParam eventParam = new EventParam();
			//门店联系人手机号
			eventParam.setAddress(store.getContactPersonPhone());
			Map map = new HashMap();
			map.put("orderId",orderLogPay.getOrderId());
			map.put("orderAmt",orderLogPay.getOrderSumAmt());
			map.put("txnDate",orderLogPay.getTradingDate());
			//获取还款计划
			if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())){
				List<StageInfoDto> stageInfoList= JSONUtil.toBean(orderLogPay.getStageInfo(),List.class);
				map.put("nextDate",DateUtils.formatDateTime(stageInfoList.get(0).getPlanRepayDate(),DateUtils.STYLE_SIMPLE_DATE,DateUtils.STYLE_YYYYMMDD));
			}else {
				map.put("nextDate","");
			}
			map.put("homeAddr","");

			eventParam.setTemplateParam(map);
			sendMessageNotifyReqDto.setEventParam(eventParam);
			log.info("调消息中心入参,{}",sendMessageNotifyReqDto);

			R result = messageNotifyFeign.sendNotify(sendMessageNotifyReqDto,SecurityConstants.FROM_IN);
			log.info("调消息中心出参,{}",result);
			return result;
		} catch (Exception e) {
			e.printStackTrace();
			log.error("短信发消息中心异常");
			throw  new MessageNotifyException("notify_no_found","短信发消息中心异常");
		}
	}

	/**
	 * http发消息中心
	 */
	public R sendMsgNotifyUrl(OrderLogPay orderLogPay){
		try {

//			CoreStoreInfo coreStoreInfo=new CoreStoreInfo();
//			coreStoreInfo.setStoreId(orderLogPay.getStoreId());
//			coreStoreInfo.setOrganId(orderLogPay.getSourceId());
//			log.info("调核心服务查询门店入参：{}",coreStoreInfo);
//			R<CoreStoreInfo> r=coreFeign.queryStaticStore(coreStoreInfo);
//			log.info("调核心服务查询门店出参：{}", r);
//			if (!r.isSuccess()){
//				throw new OrderException("调核心服务查询门店返回错误:"+r.getMsg());
//			}
//			CoreStoreInfo store=r.getData();
			//判断分期/全额付
			MessageNotifyRequestDto sendMessageNotifyReqDto = new MessageNotifyRequestDto();
			// TODO 支付结果通知模版-分期/全额付 (预留)
//			if(orderLogPay.getBizType().equals(BizTypeEnum.)){
				sendMessageNotifyReqDto.setEventId("EventId_00006");
				EventParam eventParam = new EventParam();
				//门店联系人手机号
				eventParam.setAddress(orderLogPay.getNotifyUrl());
				Map map = new HashMap();
				map.put("brandName",orderLogPay.getMerchantName());
				map.put("orderAmt",orderLogPay.getOrderSumAmt());
				//获取还款计划
				if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())){
					String stafeInfo=orderLogPay.getStageInfo();
 					List<StageInfoDto> stageInfoList= JSONUtil.toBean(JSONUtil.toJsonStr(stafeInfo),List.class);
					map.put("nextDate",DateUtils.formatDateTime(stageInfoList.get(0).getPlanRepayDate(),DateUtils.STYLE_SIMPLE_DATE,DateUtils.STYLE_YYYYMMDD));
				}else {
					map.put("nextDate","");
				}
				map.put("homeAddr","");

				eventParam.setTemplateParam(map);
				sendMessageNotifyReqDto.setEventParam(eventParam);
//			}

			log.info("调消息中心入参,{}",sendMessageNotifyReqDto);

			R dto = messageNotifyFeign.sendNotify(sendMessageNotifyReqDto,SecurityConstants.FROM_IN);
			log.info("调消息中心出参,{}",dto);
			return dto;
		} catch (Exception e) {
			e.printStackTrace();
			log.error("短信发消息中心异常");
			throw  new MessageNotifyException("notify_no_found","短信发消息中心异常");
		}
	}


}
