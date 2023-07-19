package com.sunyard.woopay.exchange.dto.account;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author hwx
 * @description 充值请求业务参数
 * @createTime 2022/05/25 14:33
 */
@Data
@ApiModel(value = "充值请求业务参数")
public class AcctFundRechargeDto implements ApiReqContentDto {

    /**
     * 外部订单编号
     */
    @MaxLength(64)
    @ApiModelProperty(value = "外部订单编号")
    private String outOrderId;


    /**
     * 账户编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "账户id(账户号)")
    private String acctId;

    /**
     * 账簿类型
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "账簿类型")
    private String bookType;

    /**
     * 充值金额
     */
    @NotNull
    @Amount
    @ApiModelProperty(value = "充值金额")
    private String amount;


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
        //必输性校验
        ParamValidateUtils.validate(this);
    }
}
