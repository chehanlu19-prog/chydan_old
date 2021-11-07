package com.sunyard.woopay.service.account.dto.issue.trade;

import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 担保确认请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Data
@ApiModel(value = "担保确认请求DTO")
public class GuaranteeConfirmIssueReqDto implements BaseReqDto{

    /**
     * 请求订单号
     */
    @ApiModelProperty(value = "请求订单号")
    private String reqConfirmId;

    /**
     * 确认订单号（商户支付单号）
     */
    @ApiModelProperty(value = "确认订单号（商户支付单号）")
    private String confirmOrderId;

    /**
     * 业务系统编号
     */
    @ApiModelProperty(value = "业务系统编号")
    private String bizSysId;

    /**
     * 业务系统用户
     */
    @ApiModelProperty(value = "业务系统用户（商户号）")
    private String bizUsrId;

    @Override
    public void validateParam() {

    }
}
