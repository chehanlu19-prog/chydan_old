package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.service.core.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 客户操作流水入参
 * @author: ali.lv
 * @create: 2022/03/07
 **/
@Data
public class CustOperateLogReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="操作流水编号")
	private String operateId;

	@ApiModelProperty(value="订单号")
	private String orderId;

	@ApiModelProperty(value="客户号")
	private String customerId;

	/**
     * 00-小程序调支付
	 * 01-支付调风控
	 */
	@ApiModelProperty(value="调用方向")
	private String invokeDrctn;

	/**
     * 00-实名认证
	 * 01-人脸识别
	 * 02-全额付
	 * 03-四次付主动
	 * 04-四次付被动
	 * 05-手机号修改
	 */
	@ApiModelProperty(value="调用类型")
	private String invokeType;

	@ApiModelProperty(value="请求头信息")
	private String headInfo;

	@ApiModelProperty(value="请求信息")
	private String reqInfo;

	@ApiModelProperty(value="响应信息")
	private String respInfo;

	@ApiModelProperty(value="调用状态")
	private String invokeStatus;

	@ApiModelProperty(value="返回码")
	private String respCode;

	@ApiModelProperty(value="返回描述")
	private String respMsg;

	@Override
	public void validateParam() {
		IntoException.isEmpty("客户号",customerId);
	}
}
