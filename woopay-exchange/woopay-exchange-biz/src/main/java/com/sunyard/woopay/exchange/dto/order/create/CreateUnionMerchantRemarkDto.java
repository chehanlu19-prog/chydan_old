package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.exchange.dto.CustHstCspInfo;
import com.sunyard.woopay.exchange.dto.MbrInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 商户备用字段
 * @Author : zyf
 * @Date : 2021/12/06 14:22
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户额外信息 ")
public class CreateUnionMerchantRemarkDto {

    /**
     * 用户消费行为信息
     */
    @Validated
    @ApiModelProperty(value = "用户消费行为信息")
    private CustHstCspInfo hstCspInfo;

    /**
     * 会员信息
     */
    @Validated
    @ApiModelProperty(value = "会员信息")
    private MbrInfo mbrInfo;

    private String outCustomerId;

    private String remark;
}
