package com.sunyard.woopay.data.dto.resp;

import com.sunyard.woopay.data.entity.ReStatisticsCollectMch;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 订单对账结果明细响应
 * @date 2022-03-22 19:10:55
 * @Version 1.0
 */
@Data
public class RePlatBillFileLogRespDto extends ReStatisticsCollectMch {

	/**
	 * 机构名称
	 */
	@ApiModelProperty(value="机构名称")
	private String organName;

	/**
	 * 机构类型
	 */
	@ApiModelProperty(value="机构类型")
	private String organType;

	/**
	 * 文件类型
	 */
	@ApiModelProperty(value="文件类型")
	private String fileType;

	/**
	 * 文件编号
	 */
	@ApiModelProperty(value="文件编号")
	private String billFileId;

	/**
	 * 文件名称
	 */
	@ApiModelProperty(value="文件名称")
	private String billFileName;

	/**
	 * 账单标识：01-已生成 02-未生成 03-无收支
	 */
	@ApiModelProperty(value="账单标识")
	private String billFlag;
}
