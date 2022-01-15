package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.enums.CreditTemplateTypeEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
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

	public void sendToMessageNotify(OrderLogPay orderLogPay){
		log.info("<<=====================================支付结果通知发送至消息服务");
		//判断 线上订单/线下静态码订单
		if("03".equals(orderLogPay.getBizScenes())){//客户主扫静态码--发送短信
			log.info("客户主扫静态码---发送短信至门店,门店信息:门店编号【{}】，门店名称【{}】",orderLogPay.getStoreId(),orderLogPay.getStoreName());

		}else if("00".equals(orderLogPay.getBizScenes())){//线上支付

		}
	}

	/**
	 * 短信发消息中心
	 */
	public boolean PhoneSendMsg(CrIouInfo iouInfo, CrRepaymentPlan repaymentPlan){
		try {
			boolean flag = true;
			log.info("");
			//查询用户手机号
			CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
			coreCustomerInf.setCustomerId(iouInfo.getCustomerId());
			R<CoreCustomerInf> r1 = coreFeign.queryCustomerInfByCondition(coreCustomerInf);
			CoreCustomerInf coreCustomerInfo = r1.getData();
			if(null == coreCustomerInfo){
				log.info("用户信息不存在");
				flag = false;
			}
			MessageNotifyRequestDto sendMessageNotifyReqDto = new MessageNotifyRequestDto();
			sendMessageNotifyReqDto.setEventId("");
			EventParam eventParam = new EventParam();
			eventParam.setAddress(coreCustomerInfo.getPhoneNumber());
			Map map = new HashMap();
			map.put("brandName",iouInfo.getMerchantName());
			map.put("homeAddr","");//TODO
			if(CreditTemplateTypeEnum.PENGING_REPAY.getCode().equals(repaymentPlan.getTemplateId())){
				map.put("payTimes",repaymentPlan.getCurrentDay().toString());
			}else if(CreditTemplateTypeEnum.OVERDUE_WARN.getCode().equals(repaymentPlan.getTemplateId())){
				map.put("payAmount",repaymentPlan.getPlanRepayAmt().toString());
			}else if(CreditTemplateTypeEnum.OVERDUE_NOTIFY.getCode().equals(repaymentPlan.getTemplateId())){
				map.put("payAmount",repaymentPlan.getPlanRepayAmt().add(repaymentPlan.getOverdueAmt()).toString());
			}
			eventParam.setTemplateParam(map);
			sendMessageNotifyReqDto.setEventParam(eventParam);

			//TODO 调消息中心
			log.info("调消息中心入参数{}"+sendMessageNotifyReqDto);
			R r = messageNotifyFeign.sendNotify(sendMessageNotifyReqDto);
			if(r.isFail() || null == r.getData()){
				return false;
			}
			return flag;
		} catch (Exception e) {
			e.printStackTrace();
			log.error("短信发消息中心异常");
			return false;
		}
	}


}
