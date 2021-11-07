package com.sunyard.woopay.service.account.dto.issue.open;

import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 账户路由查询响应参数
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
@ApiModel(value = "账户路由查询响应参数")
public class AcctRouteQueryIssueRespDto {

    /**
     * 账户路由集合
     */
    private List<AcctRoute> acctRouteList;

}
