package com.sunyard.woopay.data.dto.resp;

import com.sunyard.woopay.data.entity.ReOrderDtlLog;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 订单对账详情信息响应参数
 * @date 2022-03-06 10:21:29
 * @Version 1.0
 */
@Data
public class ReOrderDtlLogRespDto extends ReOrderDtlLog {

	private String reconStartDate;

	private String reconEndDate;

	private String organId;

}
