package com.sunyard.woopay.exchange.dto.order.close;

import com.kuye.chydan.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

 /**
  * @Description 
  *   @Author lvzhen
  *   @Date 2023/07/24 14:37:28
  *  @version 1.0
  */
@Data
@AllArgsConstructor
public class OrderCallOffReqDto implements ApiReqContentDto {

    @ApiModelProperty(value = "订单号")
    @NotNull
    private String orderId;

    @NotNull
    private String customerId;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}
