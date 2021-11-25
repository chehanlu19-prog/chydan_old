package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName BankAccount
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 16:26
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "银卡账户列表，出现0…n 次")
public class BankAccount {

    @ApiModelProperty(value = "银行账户绑定流水号")
    private String bindingTxSN;
    @ApiModelProperty(value = "开户行 ID")
    private String bankID;
    @ApiModelProperty(value = "账户类型：11=个人账户 12=企业账户")
    private String bankAccountType;
    @ApiModelProperty(value = "账户名称")
    private String bankAccountName;
    @ApiModelProperty(value = "账户号码")
    private String bankAccountNumber;
    @ApiModelProperty(value = "分支行名称")
    private String branchName;
    @ApiModelProperty(value = "银行卡预留手机号码")
    private String bankPhoneNumber;
    @ApiModelProperty(value = "绑定卡类型：10=快捷卡 20=提现卡")
    private String cardBusinessType;
    @ApiModelProperty(value = "线下转账充值开通标识：10=未开通 20=已开通 30=已取消")
    private String transferChargeFlag;
    @ApiModelProperty(value = "收款用户 ID")
    private String payeeUserID;
    @ApiModelProperty(value = "收款用户姓名")
    private String payeeUserName;
}
