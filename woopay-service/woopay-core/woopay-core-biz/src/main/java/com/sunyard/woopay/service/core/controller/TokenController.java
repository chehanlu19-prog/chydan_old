package com.sunyard.woopay.service.core.controller;


import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.service.core.dto.req.TokenApplyReqContent;
import com.sunyard.woopay.service.core.dto.resp.TokenApplyRespContent;
import com.sunyard.woopay.service.core.manager.TokenManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/5 10:49
 */

@RestController
@AllArgsConstructor
@RequestMapping("/core/organ/")
@Api(value = "token相关", tags = "开放接口")
public class TokenController {


    @Autowired
    private TokenManager tokenManager;

    @ApiOperation("申请token")
    @PostMapping(value = "/token/apply")
    @Inner(value = false)
    @ApiSign
    public ApiRespDto<TokenApplyRespContent> face(@RequestBody ApiReqDto<TokenApplyReqContent> apiReqDto) {
        return ApiRespDto.success().build(tokenManager.createToken(apiReqDto));
    }
}
