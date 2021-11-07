package com.sunyard.woopay.service.account.dto.issue.open;

import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 修改商户默认账户路由请求参数
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
@ApiModel(value = "修改商户默认账户路由请求参数")
public class AcctRouteUpdateIssueReqDto implements BaseReqDto {

    /**
     * 用户ID
     */
    @ApiModelProperty(value="用户ID")
    private String bizUserId;

    /**
     * 账户路由ID
     */
    @ApiModelProperty(value="账户路由ID")
    private String acctRouteId;

    @Override
    public void validateParam() {
        // 校验
    }
}
