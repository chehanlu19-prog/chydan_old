package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.CaclStageRuleReqDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.manager.StageRuleManager;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 分期管理
 * @author: ali.lv
 * @create: 2021/12/8 4:17 下午
 **/
@Slf4j
@RestController
@RequestMapping("/credit/stage")
public class StageRuleController {

    @Autowired
    private StageRuleManager stageRuleManager;

    /**
     * 查询分期内容
     *
     * @param req
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "查询分期内容", notes = "查询分期内容")
    @PostMapping(value = "/cacl")
    public R<CaclStageRuleRespDto> caclStageRule(@RequestBody CaclStageRuleReqDto req) {
        log.info("查询分期内容请求参数:{}", JSON.toJSON(req));
        return R.ok(stageRuleManager.caclStageRule(req));
    }

}
