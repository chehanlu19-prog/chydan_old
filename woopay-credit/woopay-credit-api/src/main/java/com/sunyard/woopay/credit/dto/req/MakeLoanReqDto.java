package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 发起放款
 * @author: ali.lv
 * @create: 2021/11/22 3:11 下午
 **/
@Data
public class MakeLoanReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="支付订单编号")
	private String payOrderID;

	@ApiModelProperty(value="客户编号")
	private String customerId;

	@ApiModelProperty(value="客户名称")
	private String customerName;

	@ApiModelProperty(value="商户编号")
	private String merchantId;

	@ApiModelProperty(value="商户名称")
	private String merchantName;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="资方名称")
	private String funderName;

	@ApiModelProperty(value="收单通道编号")
	private String galleryId;

	@ApiModelProperty(value="收单通道名称")
	private String galleryName;

	@ApiModelProperty(value="放款金额")
	private String loanAmt;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(payOrderID)){
			throw IntoException.FILE_NAME_NO_DATA;
		}
		if(StringUtils.isEmpty(loanAmt)){
			throw IntoException.CREATED_USER_ID_NO_DATA;
		}
	}
}
