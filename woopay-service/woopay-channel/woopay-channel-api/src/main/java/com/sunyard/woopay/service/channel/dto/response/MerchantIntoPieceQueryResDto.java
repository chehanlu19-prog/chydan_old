package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName MerchantIntoPieceQueryResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 16:00
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "商户进件状态查询响应参数")
public class MerchantIntoPieceQueryResDto {

    /**
     * 进件状态
     * 20 - 受理成功
     * 30 - 正反扫权限已获取，其他待处理
     * 40 - 全部权限已获取
     * 50 - 失败
     */
    @ApiModelProperty(value = "进件状态")
    private String status;
    @ApiModelProperty(value = "商户号授权状态:10=未授权 20=已授权")
    private String authStatus;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
    @ApiModelProperty(value = "响应时间格式：yyyyMMddhh24mmss")
    private String responseTime;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "商户号")
    private String merchantID;
}
