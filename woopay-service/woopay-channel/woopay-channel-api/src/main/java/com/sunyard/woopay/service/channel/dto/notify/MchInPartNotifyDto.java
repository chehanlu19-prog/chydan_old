package com.sunyard.woopay.service.channel.dto.notify;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName MchInPartNotifyDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.notify
 * @Description: 商户进件状态变更通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/9 16:51
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "商户进件状态变更通知")
public class MchInPartNotifyDto {

	/**
	 * 30 - 正反扫权限已获取，其他待处理
	 * 40 - 全部权限已获取
	 * 50 - 失败
	 */
	@ApiModelProperty(value = "进件状态")
	private String status;
	@ApiModelProperty(value = "商户号授权状态:(在接口进件支付方式为微信时返回):10=未授权,20=已授权")
	private String authStatus;
	@ApiModelProperty(value = "响应代码")
	private String responseCode;
	@ApiModelProperty(value = "响应消息")
	private String responseMessage;
	@ApiModelProperty(value = "响应时间 格式：yyyyMMddhh24mmss")
	private String responseTime;
	@ApiModelProperty(value = "申请流水号")
	private String applyNo;
	@ApiModelProperty(value = "用户 ID")
	private String userID;
	@ApiModelProperty(value = "商户号")
	private String merchantID;
}
