package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.Amount;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 通道订单创建
 * @Author : zyf
 * @Date : 2021/11/26 16:07
 * @Version : 1.0
 */
@Data
@ApiModel(value = "通道订单创建请求业务参数")
public class OrderPayReqDto implements ApiReqContentDto {

    /**
     * 客户编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "客户编号")
    private String customer;

    /**
     * 订单编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "订单编号")
    private String orderId;

    /**
     * 实付金额
     */
    @NotNull
    @Amount
    @ApiModelProperty(value = "实付金额")
    private String payAmt;

    /**
     * 支付方式编号
     */
    @NotNull
    @MaxLength(32)
    @ApiModelProperty(value = "支付方式编号")
    private String payMethId;

    /**
     * 子支付方式编号
     */
    @MaxLength(32)
    @ApiModelProperty(value = "子支付方式编号")
    private String subMethId;

    /**
     * 用户id
     */
    @MaxLength(64)
    @ApiModelProperty(value = "用户id")
    private String openId;

	/**
	 * ip及其他设备信息
	 */
	@Validated
	@ApiModelProperty(value="ip及其他设备信息")
	private DevcInfo devcInfo;

    @Override
    public void validateParam() {
        //必输性校验
        ParamValidateUtils.validate(this);

		if(devcInfo==null){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_DEVC_INFO_ERROR);
		}
		if(StringUtils.isEmpty(devcInfo.getIp())||devcInfo.getIp()==null){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_DEVC_INFO_ERROR);
		}
		if(StringUtils.isEmpty(devcInfo.getLoginTime())||devcInfo.getLoginTime()==null){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_LOGIN_TIME_ERROR);
		}
    }

}
