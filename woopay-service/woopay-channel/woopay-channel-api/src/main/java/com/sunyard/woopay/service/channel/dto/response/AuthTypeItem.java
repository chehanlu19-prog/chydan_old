package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName AuthTypeItem
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 15:43
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户交易权限查询响应参数")
public class AuthTypeItem {

    /**
     * 权限类型：
     * 10-余额支付
     * 20-用户收单
     * 30-用户代付
     * 80-线上签约
     * 90-用户验证
     */
    @ApiModelProperty(value = "权限类型")
    private String authType;
    @ApiModelProperty(value = "权限开通情况：0-未开通 1-已开通")
    private String authFlag;
    @ApiModelProperty(value = "权限未开通原因，权限未开通时，返回")
    private String authInfo;
}
