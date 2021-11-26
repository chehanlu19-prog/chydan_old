package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName AccountOrCardQueryResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 14:08
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "开户/绑卡查询响应参数")
public class AccountOrCardQueryResDto {

    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "归属父级用户 ID")
    private String parentUserID;
    /**
     * 状态:
     * 10=已受理
     * 15=待短信验证
     * 16=审核通过
     * 17=待被动打款验证
     * 18=被动已打款待验证
     * 20=处理中
     * 30=成功
     * 40=失败
     */
    @ApiModelProperty(value = "状态")
    private String status;
    /**
     * 绑卡状态:
     * 10=已受理
     * 20=处理中
     * 30=成功
     * 40=失败
     */
    @ApiModelProperty(value = "绑卡状态")
    private String bindingStatus;
    @ApiModelProperty(value = "银行账户号码")
    private String bankAccountNumber;
    @ApiModelProperty(value = "电子账户名称")
    private String eAccountName;
    @ApiModelProperty(value = "电子账户号码")
    private String eAccountNumber;
    @ApiModelProperty(value = "剩余可验证次数")
    private String availableVeriCount;
    @ApiModelProperty(value = "打款截止日期")
    private String deadLine;
    /**
     * 线下转账充值开通状态：
     * 10=处理中
     * 20=成功
     * 30=失败
     */
    @ApiModelProperty(value = "线下转账充值开通状态")
    private String transferChargeStatus;
    @ApiModelProperty(value = "收款用户 ID")
    private String payeeUserID;
    @ApiModelProperty(value = "收款用户姓名")
    private String payeeUserName;
    @ApiModelProperty(value = "响应码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
}
