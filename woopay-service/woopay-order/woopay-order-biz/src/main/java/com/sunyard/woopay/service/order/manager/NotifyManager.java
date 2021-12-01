package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.MakeLoanReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.dto.req.PayResultnNotifyReqDto;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * @Description: 通知相关服务
 * @Auther: li.xiang
 * @create: 2021/12/1
 */
@Slf4j
@Service
@AllArgsConstructor
public class NotifyManager {


	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private IntoFeign intoFeign;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;
	private final OrderLogAdjustService orderLogAdjustService;
	private final OrderLogGalleryService orderLogGalleryService;
	/**
	 * 支付结果通知
	 * 1.入参校验
	 * 2.更新支付订单流水表和订单支付通道流水表的订单状态
	 * 3.调消息中心，通知商户或者woopay支付结果
	 * 4.如果支付成功，则调信贷中心，额度冻结
	 * 5.如果支付失败，则调信贷中心，额度接除冻结
	 * 6.支付成功则调账户中心分账接口
	 * 7.登记分账信息表，服务费分账，营销分账，退款备付金分账
	 * 8.调营销系统，核销营销活动
	 * 9.调信贷中心，发起放款
	 * @param reqDto
	 * @return
	 */
	public R payResultnNotify(PayResultnNotifyReqDto reqDto) {
		try {
			//入参校验
			reqDto.validateParam();
			/**
			 * 更新支付订单流水表的支付状态
			 */
			OrderLogPay orderLogPay = new OrderLogPay();
			orderLogPay.setOrderId(reqDto.getOrderId());
			orderLogPay.setOrderStatus(reqDto.getOrderStatus());//3 支付成功、4支付失败
			orderLogPayService.updateById(orderLogPay);
			//通过id查询订单信息
			OrderLogPay ordPay = orderLogPayService.getById(orderLogPay.getOrderId());
			/**
			 * 更新支付通道流水表状态
			 */
			OrderLogGallery orderLogGallery = new OrderLogGallery();
			orderLogGallery.setTrxStatus(reqDto.getOrderStatus());//3 已支付、4支付失败
			orderLogGallery.setActualAmt(reqDto.getPayAmt());//00-支付、01-退款、02-充值、03-提现、04分账、05放款
			orderLogGalleryService.updateByOrderInfo(reqDto.getOrderId(),"00",orderLogGallery);
			//todo 调消息中心，通知商户或者woopay支付结果

			QuotaChangeReqDto changeReqDto = new QuotaChangeReqDto();
			changeReqDto.setChangeAmout(ordPay.getPayAmt());
			changeReqDto.setCustomerId(ordPay.getCustomerId());
			changeReqDto.setMerchantId(ordPay.getMerchantId());

			//支付成功
			if(reqDto.getOrderStatus().equals("3")){
				//调信贷中心扣除额度
				changeReqDto.setChangeType(ParamResolver.getStr("DEDUCT"));
				R result = intoFeign.quotaChange(changeReqDto);
				log.info("result:【{}】",result);
				if(result.isFail()){
					log.info("调信贷中心扣除额度服务失败，失败原因：【{}】",result.getMsg());
				}
				//todo 调账户中心分账 给我分账列表

				/**
				 * 登记分账信息表，服务费分账，营销分账，退款备付金分账
				 * 付款账款为商户收款户，即收单通道的收款户
				 */
				OrderLogSplit orderLogSplit = new OrderLogSplit();
				orderLogSplit.setSplitId(sequence.nextNo());
				orderLogSplitService.save(orderLogSplit);

				//todo 调通道前置 进行转账

				//todo 更新分账结果
				orderLogSplit.setSplitStatus("");
				orderLogSplitService.updateById(orderLogSplit);

				//调信贷中心 发起放款 todo 接口提供
				intoFeign.makeLoan(new MakeLoanReqDto());
			}else if(reqDto.getOrderStatus().equals("4")){
				//调信贷中心解除额度冻结
				changeReqDto.setChangeType(ParamResolver.getStr("DISMISS"));
				R result = intoFeign.quotaChange(changeReqDto);
				log.info("result:【{}】",result);
				if(result.isFail()){
					return result;
				}
			}
			return R.ok();
		} catch (Exception e) {
			log.error("支付结果通知失败！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}
}
