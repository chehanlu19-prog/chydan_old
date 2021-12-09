package com.sunyard.woopay.service.channel.dto.notify;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName AuthTypeItem
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.notify
 * @Description: 用户权限开通明细，出现 0-n 次
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/9 15:59
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户权限开通明细，出现 0-n 次")
public class AuthTypeItem {

	/**
	 * 权限类型：
	 * 10-余额支付
	 * 20-用户收单
	 * 30-用户代付
	 * 80-线上签约
	 * 90-用户验证
	 */
	@ApiModelProperty(value = "权限类型")
	private String authType;
	@ApiModelProperty(value = "权限开通情况：0-未开通,1-已开通")
	private String authFlag;
	@ApiModelProperty(value = "权限未开通原因")
	private String authInfo;
}
