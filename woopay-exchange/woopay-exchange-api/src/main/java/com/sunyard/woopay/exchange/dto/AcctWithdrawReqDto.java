package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 退款
 * @Author : zyf
 * @Date : 2021/11/28 09：13
 * @Version : 1.0
 */
@Data
@ApiModel(value = "提现请求业务参数")
public class AcctWithdrawReqDto implements ApiReqContentDto {

    /**
     * 外部提现订单号
     */
    @MaxLength(64)
    @NotContainChinese
    @NotContainSpecialChar
    @ApiModelProperty(value = "外部提现订单号")
    private String outWithdrawId;

    /**
     * 所属源类型
     */
    @NotNull
    @RangeValues({"P", "M", "F"})
    @ApiModelProperty(value = "所属源类型")
    private String blngSrcTp;

    /**
     * 所属源编号
     */
    @NotNull
    @MaxLength(64)
    @NotContainChinese
    @NotContainSpecialChar
    @ApiModelProperty(value = "所属源编号")
    private String blngSrcId;

    /**
     * 账户编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "账户编号")
    private String acctNo;

    /**
     * 提现金额
     */
    @NotNull
    @Amount
    @ApiModelProperty(value = "提现金额")
    private String amt;

    /**
     * 银行收款账户编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "银行账户绑定编号")
    private String bindLogId;


    /**
     * 操作来源
     */
    @NotNull
    @RangeValues({"0", "1"})
    @ApiModelProperty(value = "操作来源:0-接口 1-管理端")
    private String operatorSource;

    /**
     * 操作者编号
     */
    @MaxLength(64)
    @NotContainChinese
    @ApiModelProperty(value = "操作者编号")
    private String operatorId;

    /**
     * 操作者名称
     */
    @MaxLength(32)
    @ApiModelProperty(value = "操作者名称")
    private String operatorName;

    /**
     * 提现方式
     */
    @NotNull
    @RangeValues({"0", "1"})
    @ApiModelProperty(value = "提现方式:0-快速到账 1-普通到账")
    private String withdrawType;

    @ApiModelProperty(value = "手机号")
    private String phoneNumber;

    @ApiModelProperty(value = "短信验证码")
    private String smsCode;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }

}
