package com.sunyard.woopay.data.dto.resp;

import com.sunyard.woopay.data.entity.ReOrganBillFileLog;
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
public class ReOrganBillFileLogRespDto extends ReOrganBillFileLog {

	/**
	 * 机构名称
	 */
	@ApiModelProperty(value="机构名称")
	private String organName;
}
