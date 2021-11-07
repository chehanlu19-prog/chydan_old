package com.sunyard.woopay.service.order.dto;

import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayChnLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 支付订单集
 * @date 2021-04-09 16:32:57
 * @Version 1.0
 */
@Data
@ApiModel(value = "支付订单集")
public class AllOrderSDto {

	private OrdLog ordLog;

	private List<MchOrdLog> mchOrdLogList;

	private List<MchOrdOnlinePayLog> mchOrdOnlinePayLogList;

	private List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList;
}
