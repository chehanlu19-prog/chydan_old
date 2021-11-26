package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName UserInfoQuerResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 16:08
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户信息查询响应参数")
public class UserInfoQuerResDto {

    @ApiModelProperty(value = "用户名称")
    private String userName;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "归属父级用户 ID")
    private String parentUserID;
    @ApiModelProperty(value = "可用账户余额")
    private String balance;
    @ApiModelProperty(value = "到账余额")
    private String receivedBalance;
    @ApiModelProperty(value = "在途余额")
    private String receivableBalance;
    @ApiModelProperty(value = "冻结账户余额")
    private String frozenAmount;
    /**
     * 用户类型：
     * 10=个人用户
     * 15=个体工商户用户
     * 20=企业用户
     * 40=匿名用户
     */
    @ApiModelProperty(value = "用户类型")
    private String userType;
    @ApiModelProperty(value = "账户状态：10=正常 30=冻结 35=止付")
    private String status;
}
