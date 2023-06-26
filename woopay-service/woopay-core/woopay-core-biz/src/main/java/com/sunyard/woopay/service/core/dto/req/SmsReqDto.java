package com.sunyard.woopay.service.core.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ：hwx
 * @date ：Created in 2022/5/20 18:10
 * @description：提现/划转短信验证码请求dto
 * @modified By：
 * @version: 1.0
 */
@Data
public class SmsReqDto {

//    @ApiModelProperty("手机号")
//    private String PhoneNumber;

    @ApiModelProperty("金额")
    private String amount;

    @ApiModelProperty("类型：01-提现 02-划转 AUTO-自动提现")
    private String type;

//    @ApiModelProperty("操作人id")
//    private String userId;

}
