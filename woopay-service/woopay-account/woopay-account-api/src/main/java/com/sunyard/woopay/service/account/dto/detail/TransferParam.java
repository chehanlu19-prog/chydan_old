package com.sunyard.woopay.service.account.dto.detail;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 分账参数
 * Created by Administrator on 2021/3/31 0031.
 */
@Getter
@Setter
@ApiModel(value = "分账请求DTO")
public class TransferParam {

    /**
     * 收款方电子账簿ID
     */
    @ApiModelProperty(value = "收款方电子账簿ID（平台）")
    private String recvBalanceId;

    /**
     * 交易金额
     */
    @ApiModelProperty(value = "交易金额")
    private BigDecimal amount;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * 自定义参数
     */
    @ApiModelProperty(value = "自定义参数")
    private Object metadata;

    /**
     * 扩展参数
     */
    @ApiModelProperty(value = "扩展参数")
    private Extra extra;
}
