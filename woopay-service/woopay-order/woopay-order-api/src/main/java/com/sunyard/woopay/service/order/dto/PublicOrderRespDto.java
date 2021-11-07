package com.sunyard.woopay.service.order.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @Description 订单查询应答参数
 * @Author : diao.w
 * @Date : 2021/1/27 16:20
 * @Version : 1.0
 */
@Data
@ApiModel(value = "下单应答业务参数")
public class PublicOrderRespDto extends ApiRespContentDto {


	private OrdLog ordLog;

	private List<MchOrdLog> mchOrdLog;

	private MchOrdOnlinePayLog mchOrdOnlinePayLog;

}
