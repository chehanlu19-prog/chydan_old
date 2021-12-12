package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSON;
import com.sunyard.woopay.common.core.constant.enums.OrderTypeEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.credit.dto.req.UpdatePaymentPlanReqDto;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/11
 */
@Slf4j
@Service
@AllArgsConstructor
public class RefundNotifyManager {

	@Autowired
	private IntoFeign intoFeign;

	/**
	 * 退款结果通知
	 * 1.入参校验
	 * 2.更新退款订单流水表和退款支付通道流水表的订单状态
	 * 4.如果退款成功，则调信贷中心，额度恢复   TODO 退款失败接着退款直至成功
	 * 5.调信贷中心，更新还款计划
	 * 6.更新分账信息表 资方 营销 商户账户
	 * 7.调营销系统，营销退款回滚
	 * @param reqDto
	 * @return
	 */
	public R refundResultNotify(RefundResultNotifyReqDto reqDto){
		try {
			//TODO 1.根据退款查询接口返回参数
			//2.更新退款订单流水表状态
			OrderLogRefund orderLogRefund = new OrderLogRefund();
			List<JSON> rfndDetailList = reqDto.getRfndDetailList();

			BeanUtils.copyProperties(reqDto, orderLogRefund);

			//更新借据还款计划
			UpdatePaymentPlanReqDto updatePaymentPlanReqDto = new UpdatePaymentPlanReqDto();
			updatePaymentPlanReqDto.setOrderType(OrderTypeEnum.REPAY.getCode());//订单类型 -还款
			updatePaymentPlanReqDto.setOrderId(reqDto.getRfndOrdId());//还款/退款订单编号
			updatePaymentPlanReqDto.setRepayDate(new Date());//日期
			R updateRepaymentPlan = intoFeign.repaymentPlanUpdate(updatePaymentPlanReqDto);
			if(updateRepaymentPlan.isFail()){
				return R.failed(RespCode.FAIL.value(), "更新借据还款计划失败");
			}

			//TODO 恢复额度

			//更新分账信息表
			OrderLogSplit orderLogSplit = new OrderLogSplit();
			orderLogSplit.setOrderId("");
			orderLogSplit.setSplitStatus("");//分账状态 -已记账
			//TODO 调营销系统 营销回退

			return R.ok();
		} catch (Exception e) {
			e.printStackTrace();
			return R.failed();
		}
	}

	/**
	 * 退款成功后恢复额度
	 * @return
	 */
	public void recoverQuota(OrderLogRefund orderLogRefund, BigDecimal amt){
		QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
		//根据源支付订单号查询信息
		quotaChangeReqDto.setMerchantId(orderLogRefund.getMerchantId());//商户编号
		quotaChangeReqDto.setCustomerId(orderLogRefund.getCustomerId());//客户编号
		quotaChangeReqDto.setChangeType("03");//变更类型 -恢复额度
		quotaChangeReqDto.setChangeAmout(amt);//变更金额
		R recoverQuota = intoFeign.quotaChange(quotaChangeReqDto);
		if(recoverQuota.isFail()){
			log.info("调信贷中心恢复额度服务失败，失败原因：【{}】",recoverQuota.getMsg());
		}
	}


}
