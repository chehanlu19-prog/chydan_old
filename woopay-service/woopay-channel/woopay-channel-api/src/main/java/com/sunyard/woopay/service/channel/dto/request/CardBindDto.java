package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName CardBindDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 绑卡请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 9:32
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "绑卡请求参数")
public class CardBindDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "银行账户绑定流水号")
    private String bindingTxSN;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "收款用户 ID")
    private String payeeUserID;
    @ApiModelProperty(value = "确权方式")
    private String acceptanceConfirmType;
    @ApiModelProperty(value = "卡类型，10=借记账户，20=贷记账户")
    private String bankCardType;
    @ApiModelProperty(value = "操作标识，10=绑卡，20=解绑，30=升级")
    private String operationFlag;
    @ApiModelProperty(value = "绑卡升级交易流水号")
    private String upgradeTxSN;
    @ApiModelProperty(value = "绑卡验证方式，10=短信验证，20=小额打款，30=静默绑卡")
    private String bindingWay;
    @ApiModelProperty(value = "证件类型，0=身份证")
    private String credentialType;
    @ApiModelProperty(value = "身份证号")
    private String credentialNumber;
    @ApiModelProperty(value = "绑定银行 ID")
    private String bankID;
    @ApiModelProperty(value = "账户类型，11=个人账户，12=企业账户")
    private String bankAccountType;
    @ApiModelProperty(value = "账户名称")
    private String bankAccountName;
    @ApiModelProperty(value = "账户号码")
    private String bankAccountNumber;
    @ApiModelProperty(value = "银行卡预留手机号码")
    private String bankPhoneNumber;
    @ApiModelProperty(value = "分支行名称")
    private String branchName;
    @ApiModelProperty(value = "人民银行联行号")
    private String cNAPSCode;
    @ApiModelProperty(value = "省份")
    private String province;
    @ApiModelProperty(value = "城市")
    private String city;
    @ApiModelProperty(value = "信用卡有效期")
    private String validDate;
    @ApiModelProperty(value = "信用卡背面的末3位数字")
    private String cVN2;
    @ApiModelProperty(value = "转账充值开通标识，0=不开通，1=开通")
    private String transferChargeFlag;
    @ApiModelProperty(value = "后台通知地址")
    private String noticeURL;
    @ApiModelProperty(value = "页面通知地址")
    private String pageURL;
}
