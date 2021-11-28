package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName SignStatusQueryResSto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 15:54
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户签约状态查询响应参数")
public class SignStatusQueryResSto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "申请流水号")
    private String applyNo;
    @ApiModelProperty(value = "签约状态，10=未签约，20=已签约")
    private String status;
    @ApiModelProperty(value = "签约手机号")
    private String phoneNumber;
    @ApiModelProperty(value = "签约成功时间。例20110712080808888")
    private String signTime;
}
