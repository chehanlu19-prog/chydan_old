package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description:风控
 * @author: ali.lv
 * @create: 2021/12/6 2:12 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RiskInterfaceReqDto {

	/*@ApiModelProperty("全局流水号")
	private String globalSerialNo;

	//YYYY-MM-DD hh24:mm:ss
	@ApiModelProperty("操作时间")
	private String transTime;*/

	@ApiModelProperty("产品编号")
	private String prodCode;

	@ApiModelProperty("交易类型")
	private String scene;//0-准入 1-授信 2-支用 9-预准入

	@ApiModelProperty("业务流水号")
	private String requestNo;

	@ApiModelProperty("渠道编号")
	private String channelNo;

	@ApiModelProperty("通用数据")
	private CommonDateDto commonData;

	@ApiModelProperty("贷款数据")
	private LoanDataDto loanData;

	@ApiModelProperty("当日历史贷款数据")
	private List<HistoryDataDto> historyData;

	/*@ApiModelProperty("反欺诈数据")
	private AntifraudDataDto antifraudData;*/
	@ApiModelProperty("反欺诈数据")
	private String antifraudData;

	@ApiModelProperty("统计数据")
	private StatDataDto statData;

	@ApiModelProperty("准入数据")
	private AccessDataDto accessData;

	@ApiModelProperty("产品编号")
	private SpouseAccessDataDto spouseAccessData;

	@ApiModelProperty("各产品私有数据")
	private PersonalDataDto personalData;

}
