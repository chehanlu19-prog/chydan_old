package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 客户操作流水入参
 * @author: ali.lv
 * @create: 2022/03/07
 **/
@Data
public class CustOperateReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="操作流水编号")
	private String operateId;

	@ApiModelProperty(value="订单号")
	private String orderId;

	@ApiModelProperty(value="客户号")
	private String customerId;

	/**
	 * 00-实名认证
	 * 01-人脸识别
	 * 02-全额付
	 * 03-四次付
	 */
	@ApiModelProperty(value="调用类型")
	private String invokeType;

	@ApiModelProperty(value="请求头信息")
	private String headInfo;

	@Override
	public void validateParam() {
		IntoException.isEmpty("客户号",customerId);
	}
}
