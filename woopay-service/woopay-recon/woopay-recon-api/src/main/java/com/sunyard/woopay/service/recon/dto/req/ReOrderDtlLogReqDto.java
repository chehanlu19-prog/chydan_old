package com.sunyard.woopay.service.recon.dto.req;

import com.sunyard.woopay.service.recon.entity.ReOrderDtlLog;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 订单对账详情信息请求参数
 * @date 2022-03-06 10:21:29
 * @Version 1.0
 */
@Data
public class ReOrderDtlLogReqDto extends ReOrderDtlLog {

	private String billStartDate;

	private String billEndDate;
}
