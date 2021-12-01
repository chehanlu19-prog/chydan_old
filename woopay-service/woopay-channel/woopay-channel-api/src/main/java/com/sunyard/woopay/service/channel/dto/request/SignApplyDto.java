package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName SignApplyDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 用户签约申请请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:20
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户签约申请请求参数")
public class SignApplyDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "申请流水号")
    private String applyNo;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "协议模板编号")
    private String protocolNumber;
    @ApiModelProperty(value = "协议签署人类型,10-企业法人,20-经办人,30-个体工商户自身")
    private String protocolSignerType;
    @ApiModelProperty(value = "经办人手机号")
    private String agentPhoneNumber;
    @ApiModelProperty(value = "经办人姓名")
    private String agentName;
    @ApiModelProperty(value = "经办人身份证号")
    private String agentIDNumber;
    @ApiModelProperty(value = "协议签署人手机号")
    private String protocolSignPhoneNumber;
    @ApiModelProperty(value = "立即签约,10-是,20-否")
    private String immediatelySign;
    @ApiModelProperty(value = "后台通知地址")
    private String noticeURL;
    @ApiModelProperty(value = "操作类型，10-签约(默认)，20-绑卡并签约")
    private String operationType;
    @ApiModelProperty(value = "银行账户绑定流水号")
    private String bindingTxSN;
    @ApiModelProperty(value = "绑定银行 ID")
    private String bankID;
    @ApiModelProperty(value = "账户名称")
    private String bankAccountName;
    @ApiModelProperty(value = "账户号码")
    private String bankAccountNumber;
    @ApiModelProperty(value = "人民银行联行号")
    private String cNAPSCode;
    @ApiModelProperty(value = "分支行名称")
    private String branchName;
    @ApiModelProperty(value = "省份")
    private String province;
    @ApiModelProperty(value = "城市")
    private String city;
}
