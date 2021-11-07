package com.sunyard.woopay.service.account.dto.issue.open;

import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 验证码获取请求参数
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
@ApiModel(value = "验证码获取请求参数")
public class BalanceSmsCodeIssueReqDto implements BaseReqDto {

    /**
     * 用户ID
     */
    @ApiModelProperty(value="用户ID")
    private String bizUserId;

    /**
     * 电子账簿ID
     */
    @ApiModelProperty(value="电子账簿ID")
    private String balanceAcctId;

    @Override
    public void validateParam() {
        // 校验
    }
}
