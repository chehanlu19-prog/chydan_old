package com.sunyard.woopay.service.core.controller;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.data.po.PayMethResultDto;
import com.sunyard.woopay.service.core.dto.PayMethQueryDto;
import com.sunyard.woopay.service.core.service.PayMethodService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 支付方式相关Controller
 * @author: jiaB.Jin
 * @create: 2021-11-22 14:33
 **/
@RestController
@RequestMapping(value = "/core/organ")
@Api(value = "支付方式模块", tags = "开放接口")
@Slf4j
public class CorePayMethodController {

    @Autowired
    private PayMethodService payMethodService;

    @SysLog("支付方式查询")
    @ApiOperation(value = "1105-支付方式查询")
    @PostMapping(value = "/pay/meth")
    @Inner(value = false)
    @ApiSign
    public ApiRespDto<PayMethResultDto> queryPayMethods(@RequestBody ApiReqDto<PayMethQueryDto> apiReqDto) {
		log.info("支付方式查询 请求参数{}", JSONUtil.toJsonStr(apiReqDto));
		ApiRespDto<PayMethResultDto> result = payMethodService.queryPayMethods(apiReqDto);
		log.info("支付方式查询 返回参数{}", JSONUtil.toJsonStr(result));
		return result;
    }
}
