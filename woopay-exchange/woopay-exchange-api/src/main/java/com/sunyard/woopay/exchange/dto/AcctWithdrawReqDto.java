package com.sunyard.woopay.exchange.dto;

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
    @ApiModelProperty(value = "外部提现订单号")
    private String outWithdrawId;

    /**
     * 所属源类型
     */
    @ApiModelProperty(value = "所属源类型")
    private String blngSrcTp;

    /**
     * 所属源编号
     */
    @ApiModelProperty(value = "所属源编号")
    private String blngSrcId;

    /**
     * 账簿号
     */
    @ApiModelProperty(value = "账户号")
    private String acctNo;

    /**
     * 提现金额
     */
    @ApiModelProperty(value = "提现金额")
    private String amt;

    /**
     * 银行收款账户编号
     */
    @ApiModelProperty(value = "银行收款账户编号")
    private String bkAcctId;


    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }

}
