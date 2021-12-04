package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.enums.ParamValidateError;
import com.sunyard.woopay.api.response.PrecreateRepayOrderResponse;
import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName PrecreateRepayOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 还款订单预创建请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/3 16:59
 * @Version: V1.0
 */
@Data
public class PrecreateRepayOrderRequest implements WoopayRequestContent<PrecreateRepayOrderResponse> {

	/**
	 * 外部订单号
	 */
	private String outOrderId;

	/**
	 * 业务渠道
	 */
	private String bizChannel;

	/**
	 * 支付场景
	 */
	private String bizScenes;

	/**
	 * ip及其他设备信息
	 */
	private Object devcInfo;

	/**
	 * 返回地址
	 */
	private String returnUrl;

	/**
	 * 中断地址
	 */
	private String quitUrl;

	/**
	 * 通知地址
	 */
	private String notifyUrl;

	/**
	 * 支付超时时间
	 */
	private String overTime;

	/**
	 * 客户编号
	 */
	private String customerId;

	/**
	 * 订单信息
	 */
	private PrecreateRepayOrderReqOrderInfoDto orderInfo;



	@Override
	public void validateParam() {
		//必输性校验
		//外部订单号
		if(StringUtils.isEmpty(outOrderId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_OUT_ORDER_ID_ERROR);
		}
		//业务渠道
		if( StringUtils.isEmpty(bizChannel)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_BIZ_CHANNEL_ERROR);
		}
		//支付场景
		if( StringUtils.isEmpty(bizScenes)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_BIZ_SENCES_ERROR);
		}
		//订单信息
		if( orderInfo == null){
			throw new ParamValidateMissException(ParamValidateError.ORDER_INFO_NULL_ERROR);
		}
		//订单标题
		if(StringUtils.isEmpty(orderInfo.getSubject())){
			throw new ParamValidateMissException(ParamValidateError.ORDER_INFO_SUBJECT_NULL_ERROR);
		}

		//规则校验
		//外部订单号只能是字母数字下划线
		if(!RegularUtil.regularEx(Regulars.regEx2,this.outOrderId) || this.outOrderId.length()>64){
			throw new ParamValidateIllegalException(ParamValidateError.OUT_ORDER_ID_ILL_ERROR);
		}
		//网址正则校验
		if(!(RegularUtil.regularEx(Regulars.regEx3,this.returnUrl) ||
				RegularUtil.regularEx(Regulars.regEx12,this.returnUrl) ||
				RegularUtil.regularEx(Regulars.regEx13,this.returnUrl)  ||
				RegularUtil.regularEx(Regulars.regEx14,this.returnUrl)) ||
				this.returnUrl.length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.RETURNURL_ILL_ERROR);
		}
		if(!(RegularUtil.regularEx(Regulars.regEx3,this.notifyUrl) ||
				RegularUtil.regularEx(Regulars.regEx12,this.notifyUrl) ||
				RegularUtil.regularEx(Regulars.regEx13,this.notifyUrl) ||
				RegularUtil.regularEx(Regulars.regEx14,this.notifyUrl)) ||
				this.notifyUrl.length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.NOTIFYURL_ILL_ERROR);
		}
		if(!(RegularUtil.regularEx(Regulars.regEx3,this.quitUrl) ||
				RegularUtil.regularEx(Regulars.regEx12,this.quitUrl) ||
				RegularUtil.regularEx(Regulars.regEx13,this.quitUrl) ||
				RegularUtil.regularEx(Regulars.regEx14,this.quitUrl)) ||
				this.quitUrl.length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.QUITURL_ILL_ERROR);
		}
		//支付超时时间只能是非零整数
		if(StringUtils.isNotEmpty(overTime) && !RegularUtil.regularEx(Regulars.regEx1,overTime)){
			throw new ParamValidateIllegalException(ParamValidateError.OVER_TIME_ILL_ERROR);
		}
		//支付超时时间限制
		if((StringUtils.isNotEmpty(overTime) && !(Integer.parseInt(overTime)>=5 && Integer.parseInt(overTime)<=1440))){
			throw new ParamValidateIllegalException(ParamValidateError.OVER_TIME_LENGTH_ILL_ERROR);
		}
		//订单标题长度限制
		if(orderInfo.getSubject().length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.SUBJECT_ILL_ERROR);
		}
		//金额规则校验
		if(!RegularUtil.regularEx(Regulars.regEx11,orderInfo.getSumAmt().toString())){
			throw new ParamValidateIllegalException(ParamValidateError.AMT_ILL_ERROR);
		}
		//订单总金额>0
		if(orderInfo.getSumAmt() == null || orderInfo.getSumAmt().compareTo(BigDecimal.ZERO)<=0){
			throw new ParamValidateIllegalException(ParamValidateError.AMT_LESS_ZERO_ERROR);
		}
		//子订单信息数目
		if(orderInfo.getNum() != orderInfo.getSubOrderList().size()){
			throw new ParamValidateIllegalException(ParamValidateError.SUB_LIST_NUM_ERROR);
		}


	}

	@Override
	public String getTxnCode() {
		return "2004";
	}

	@Override
	public String getUrl() {
		return "/exchange/order/repayment/precreate";
	}

	@Override
	public Class<PrecreateRepayOrderResponse> getResponseClass() {
		return PrecreateRepayOrderResponse.class;
	}

	@Data
	public static class PrecreateRepayOrderReqOrderInfoDto{
		/**
		 * 订单标题
		 */
		private String subject;

		/**
		 * 订单总金额
		 */
		private BigDecimal sumAmt;

		/**
		 * 子订单条数
		 */
		private int num;

		/**
		 * 子订单列表
		 */
		private List<SubRrecreateRepayOrderInfoDto> subOrderList;
	}

	@Data
	public static class SubRrecreateRepayOrderInfoDto{
		/**
		 * 外部子订单号
		 */
		private String subOutOrdId;

		/**
		 * 资方编号
		 */
		private String funderId;

		/**
		 * 订单金额
		 */
		private BigDecimal amt;

		/**
		 * 商品描述
		 */
		private String description;

		/**
		 * 还款原订单号
		 */
		private String oriOrderId;

		/**
		 * 借据号
		 */
		private String iouId;

		/**
		 * 还款计划编号
		 */
		private String repayPlanId;
	}
}
