package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRepayInfoDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author ：hwx
 * @date ：Created in 2022/2/22 14:16
 * @description：还款结果查询返回参数
 * @modified By：
 * @version: 1.0
 */
@Data
@ApiModel(value = "还款结果查询返回参数")
public class QueryRepayResultRespDto extends ApiRespContentDto {

    @ApiModelProperty(value="还款关联订单信息")
    private List<RepayOrderInfoDto> orderInfoList;

    /**
     * 处理结果
     */
    @ApiModelProperty(value="处理结果")
    private String result;

    /**
     * 处理结果
     */
    @ApiModelProperty(value="处理结果描述")
    private String resultMsg;
}
