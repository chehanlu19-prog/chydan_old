package com.sunyard.woopay.service.channel.dto.notify;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

/**
 * @ClassName TradeAuthNotifyDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.notify
 * @Description: 交易权限开通情况通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/9 15:58
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "交易权限开通情况通知")
public class TradeAuthNotifyDto {

	@ApiModelProperty(value = "用户 ID")
	private String userID;
	@ApiModelProperty(value = "用户权限开通明细，出现 0-n 次")
	private ArrayList<AuthTypeItem> authInfoList;
}
