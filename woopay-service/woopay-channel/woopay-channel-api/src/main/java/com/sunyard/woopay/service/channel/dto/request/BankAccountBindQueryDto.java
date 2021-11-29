package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName BankAccountBindQueryDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 绑定银行账户查询请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:49
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "绑定银行账户查询请求参数")
public class BankAccountBindQueryDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
}
