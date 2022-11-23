package com.sunyard.woopay.common.risk.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:风控当日历史贷款数据
 * @author: ali.lv
 * @create: 2021/12/6 2:46 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HistoryDataDto {

	//YYYY-MM-DD hh24:mm:ss
	@ApiModelProperty("当日历史贷款时间")
	private String hisLoanTime;

	@ApiModelProperty("当日历史贷款金额（元）")
	private String hisLoanAmount;

	@ApiModelProperty("当日历史贷款IMEI设备识别码")
	private String hisLoanImei;

	@ApiModelProperty("当日历史贷款用户IP地址")
	private String hisLoanIp;

}
