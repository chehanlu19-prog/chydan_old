package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName AccountOrCardQueryDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 开户/绑卡查询请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 9:57
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "开户/绑卡查询请求参数")
public class AccountOrCardQueryDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "原业务流水号")
    private String sourceTxSN;
    /**
     * 原业务交易编码：
     * 4601=开户
     * 4602=壹企付用户产品开通
     * 4611=绑卡
     * 4605=终端用户开用户账户
     */
    @ApiModelProperty(value = "原业务交易编码")
    private String sourceTxCode;
    @ApiModelProperty(value = "操作标识,10:绑卡,20:解绑,30:升级")
    private String operationFlag;
    @ApiModelProperty(value = "用户类型,11:个人用户,12:企业用户,13:个体工商")
    private String userType;
}
