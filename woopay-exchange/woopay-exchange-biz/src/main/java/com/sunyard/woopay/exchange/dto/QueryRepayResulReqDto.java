package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ：hwx
 * @date ：Created in 2022/2/22 14:02
 * @description：还款结果查询请求业务参数
 * @modified By：
 * @version: 1.0
 */
@Data
@ApiModel(value = "还款结果查询请求业务参数")
public class QueryRepayResulReqDto implements ApiReqContentDto {

    /**
     * 平台订单号
     */
    @ApiModelProperty(value="平台订单号")
    private String orderId;

    /**
     * 外部订单号
     */
    @ApiModelProperty(value="外部订单号")
    private String outOrderId;

    @Override
    public void validateParam() {
        if(StringUtils.isEmpty(orderId) && StringUtils.isEmpty(outOrderId)){
            throw new ParamValidateMissException(ParamValidateError.OUT_ORDER_ID_AND_ORDER_ID_ERROR);
        }
    }
}
