package com.sunyard.woopay.service.account.dto.issue.trade;

import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 退款请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Data
@ApiModel(value = "退款下账请求")
public class RefundIssueReqDto implements BaseReqDto {

    /**
     * 业务系统
     */
    @ApiModelProperty(value = "业务系统编号")
    private String bizSysId;

    /**
     * 业务系统用户
     */
    @ApiModelProperty(value = "业务系统用户")
    private String bizUsrId;

    /**
     * 请求退款订单号
     */
    @ApiModelProperty(value = "请求退款订单号")
    private String reqRefundId;

    /**
     * 平台交易流水号（主单）
     */
    @ApiModelProperty(value = "平台交易流水号（主单）")
    private String srcTransId;

    /**
     * 平台交易流水号（商户）
     */
    @ApiModelProperty(value = "平台交易流水号（商户）")
    private String srcMchTransId;

    /**
     * 退款金额
     */
    @ApiModelProperty(value = "退款金额")
    private BigDecimal amount;


    @Override
    public void validateParam() {

    }
}
