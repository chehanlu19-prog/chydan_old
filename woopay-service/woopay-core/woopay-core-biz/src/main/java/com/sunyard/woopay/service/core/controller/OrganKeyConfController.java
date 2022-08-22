package com.sunyard.woopay.service.core.controller;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.constant.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreOrganKeyConf;
import com.sunyard.woopay.service.core.service.CoreOrganKeyConfService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/4 9:49
 */
@RestController
@AllArgsConstructor
@RequestMapping("/core/organ/key/conf")
@Api(value = "机构密钥配置信息", tags = "内部接口-机构密钥配置信息")
public class OrganKeyConfController {

    @Autowired
    private CoreOrganKeyConfService confService;

    @Inner(value = false)
    @ApiOperation(value = "获取平台信息", notes = "获取平台信息")
    @PostMapping("/getOne")
    public R<String> findOneKeyConf(@RequestParam("organType") String organType, @RequestParam("organId") String organId, @RequestParam("signType") String signType) {
        CoreOrganKeyConf result = confService.getOne(Wrappers.<CoreOrganKeyConf>query().lambda()
                .eq(CoreOrganKeyConf::getOrganType, organType)
                .eq(CoreOrganKeyConf::getOrganId, organId)
                .eq(CoreOrganKeyConf::getSignType, signType)
                .eq(CoreOrganKeyConf::getDeletedFlag, "0"));
        if (result == null) {
            return R.failed("不存在指定的密钥配置信息");
        }
        return R.ok(JSONUtil.toJsonStr(result));
    }
}
