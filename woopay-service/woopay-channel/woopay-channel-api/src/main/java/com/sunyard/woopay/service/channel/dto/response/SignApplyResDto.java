package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName SignApplyResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 15:50
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户签约申请响应参数")
public class SignApplyResDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "申请流水号")
    private String applyNo;
    @ApiModelProperty(value = "受理状态，10=受理成功，20=受理失败")
    private String status;
    @ApiModelProperty(value = "实际签署人手机号")
    private String phoneNumber;
}
