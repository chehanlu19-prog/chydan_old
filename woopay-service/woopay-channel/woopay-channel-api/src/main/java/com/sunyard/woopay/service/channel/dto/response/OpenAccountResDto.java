package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName OpenAccountResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 14:03
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "开户响应参数")
public class OpenAccountResDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "开户流水号")
    private String txSN;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    /**
     * 状态:
     * 10=受理成功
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
    @ApiModelProperty(value = "电子账户名称")
    private String eAccountName;
    @ApiModelProperty(value = "电子账户号码")
    private String eAccountNumber;
    @ApiModelProperty(value = "响应码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;

}
