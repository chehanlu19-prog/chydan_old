package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName SplitItem
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 16:34
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "分账结算域")
public class SplitItem {

    @ApiModelProperty(value = "分账结算交易流水号")
    private String splitTxSN;
    @ApiModelProperty(value = "分账用户 ID")
    private String splitUserID;
    @ApiModelProperty(value = "分账账户号码")
    private String splitAccountNumber;
    @ApiModelProperty(value = "绑定流水号")
    private String splitBindingTxSN;
    @ApiModelProperty(value = "银行账户类型,11=个人账户,12=企业账户")
    private String splitBankAccountType;
    @ApiModelProperty(value = "银行 ID")
    private String splitBankID;
    @ApiModelProperty(value = "账户名称")
    private String splitBankAccountName;
    @ApiModelProperty(value = "账户号码")
    private String splitBankAccountNumber;
    @ApiModelProperty(value = "结算金额 单位：元")
    private String splitAmount;
    @ApiModelProperty(value = "分账备注")
    private String note;
    @ApiModelProperty(value = "人民银行联行号")
    private String cNAPSCode;
	@ApiModelProperty(value = "原分账交易流水号")
	private String splitPaymentTxSN;
}
