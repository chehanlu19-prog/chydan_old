package com.sunyard.woopay.service.account.dto.issue.open;

import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 账户路由查询请求参数
 *
 * @author daoq.c
 * @date 2021-07-19 19:57:58
 */
@Getter
@Setter
@ApiModel(value = "账户路由查询请求参数")
public class AcctRouteQueryIssueReqDto implements BaseReqDto {

    /**
     * 业务系统ID
     */
    @ApiModelProperty(value="业务系统ID")
    private String bizSysId;

    @Override
    public void validateParam() {
        // 校验
    }
}
