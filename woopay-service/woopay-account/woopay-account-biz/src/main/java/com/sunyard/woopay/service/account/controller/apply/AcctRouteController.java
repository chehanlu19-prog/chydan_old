package com.sunyard.woopay.service.account.controller.apply;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.ApiSign;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.service.account.dto.issue.open.AcctRouteQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.AcctRouteUpdateIssueReqDto;
import com.sunyard.woopay.service.account.manager.AcctRouteManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账户路由管理
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/account")
@Api(value = "account", tags = " 账户路由管理")
public class AcctRouteController {

    @Autowired
    private AcctRouteManager acctRouteManager;

    /**
     * 账户路由查询
     * @param issueReqDto
     * @return
     */
    @ApiSign
    @ParamVerify
    @Inner(value = false)
    @ApiOperation(value = "账户路由查询", notes = "账户路由查询")
    @PostMapping( value = "/route/query" )
    public ResponseDto accountRouteQuery(@RequestBody AcctRouteQueryIssueReqDto issueReqDto) {
        log.info("账户路由查询，请求参数:{}", JSON.toJSON(issueReqDto));
        return acctRouteManager.queryAccountRoute(issueReqDto);
    }

    /**
     * 修改商户默认账户路由
     * @param issueReqDto
     * @return
     */
    @ApiSign
    @ParamVerify
    @Inner(value = false)
    @ApiOperation(value = "修改商户默认账户路由", notes = "修改商户默认账户路由")
    @PostMapping( value = "/route/update" )
    public ResponseDto accountRouteUpdate(@RequestBody AcctRouteUpdateIssueReqDto issueReqDto) {
        log.info("修改商户默认账户路由，请求参数:{}", JSON.toJSON(issueReqDto));
        return acctRouteManager.updateAccountRoute(issueReqDto);
    }
}
