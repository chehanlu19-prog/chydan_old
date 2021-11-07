package com.sunyard.woopay.service.account.controller.apply;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplySmsCodeIssueReqDto;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户进件
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/account")
@Api(value = "account", tags = "account管理")
public class UserApplyController {

    @Autowired
    @Qualifier(value="userApplyCreateService")
    private AbstractCommonReqService userApplyCreateService;

    @Autowired
    @Qualifier(value="userApplyQueryService")
    private AbstractCommonReqService userApplyQueryService;

    @Autowired
    @Qualifier(value="userApplySmsCodeService")
    private AbstractCommonReqService userApplySmsCodeService;

    /**
     * 用户进件申请
     * @param userApplyIssueReqDto
     * @return
     */
    @ApiOperation(value = "用户进件申请", notes = "用户进件申请")
    @Inner(false)
    @PostMapping("/apply/create")
    public ResponseDto userApplication(@RequestBody UserApplyIssueReqDto userApplyIssueReqDto){
        log.info("请求数据：{}", JSONObject.toJSON(userApplyIssueReqDto));
        return userApplyCreateService.service(userApplyIssueReqDto);
    }

    /**
     * 查询用户进件结果
     * @param userApplyQueryIssueReqDto
     * @return
     */
    @ApiOperation(value = "查询用户进件结果", notes = "查询用户进件结果")
    @Inner(false)
    @PostMapping("/apply/query")
    public ResponseDto queryUserApplication(@RequestBody UserApplyQueryIssueReqDto userApplyQueryIssueReqDto){
        log.info("请求数据：{}", JSONObject.toJSON(userApplyQueryIssueReqDto));
        return userApplyQueryService.service(userApplyQueryIssueReqDto);
    }

    /**
     * 个人手机号验证
     * @param userApplySmsCodeIssueReqDto
     * @return
     */
    @ApiOperation(value = "个人手机号验证", notes = "个人用户进件验证")
    @Inner(false)
    @PostMapping("/apply/smscode")
    public ResponseDto userApplySmsCode(@RequestBody UserApplySmsCodeIssueReqDto userApplySmsCodeIssueReqDto){
        log.info("请求数据：{}", JSONObject.toJSON(userApplySmsCodeIssueReqDto));
        return userApplySmsCodeService.service(userApplySmsCodeIssueReqDto);
    }
}
