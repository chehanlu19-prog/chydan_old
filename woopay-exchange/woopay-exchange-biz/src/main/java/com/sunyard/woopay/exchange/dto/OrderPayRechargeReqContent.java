package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Nemo
 * @description 充值请求业务参数
 * @createTime 2021/12/16 20:16
 */
@Data
@ApiModel(value = "充值请求业务参数")
public class OrderPayRechargeReqContent implements ApiReqContentDto {

    /**
     * 外部订单编号
     */
    @MaxLength(64)
    @NotContainChinese
    @NotContainSpecialChar
    @ApiModelProperty(value = "外部订单编号")
    private String outOrderId;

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
     * 账簿类型
     */
    @NotNull
    @RangeValues({"01", "02", "03", "04", "05"})
    @ApiModelProperty(value = "电子账簿类型:01-收款账簿 02-退款备付金账簿 03-营销账簿 04-服务费账簿 05-资金账簿")
    private String bookType;

    /**
     * 操作金额
     */
    @NotNull
    @Amount
    @ApiModelProperty(value = "操作金额")
    private String actionAmt;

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
     * 回调 URL 地址
     */
    @MatchPatternList(regexp = {Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
    @RangeLength(min = 8, max = 255)
    @ApiModelProperty(value = "回调 URL 地址")
    private String pageURL;

    /**
     * 银行ID
     */
    @NotNull
    @RangeLength(min = 3, max = 5)
    @ApiModelProperty(value = "银行ID")
    private String bankId;

    /**
     * 账户类型：11=个人账户 12=企业账户
     */
    @NotNull
    @RangeValues({"11", "12"})
    @ApiModelProperty(value = "账户类型：11=个人账户 12=企业账户")
    private String bankAccountType;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
        // 依赖参数校验
        if (StringUtils.equals(this.operatorSource, "0") && StringUtils.isEmpty(this.outOrderId)) {
            ParamValidateUtils.throwMissParamException("outOrderId");
        }
    }
}
