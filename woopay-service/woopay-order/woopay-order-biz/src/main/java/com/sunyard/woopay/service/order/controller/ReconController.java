package com.sunyard.woopay.service.order.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.order.manager.ReconManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description:对账
 * @Auther: xin.zh
 * @create: 2021/12/22
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/ord/recon")
@Api(value = "ordrecon", tags = " 依赖实时对账完成对账动作")
public class ReconController {


    @Autowired
    private ReconManager reconManager;

    /**
     * 依赖实时对账完成对账动作
     *
     * @param reconDate
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "依赖实时对账完成对账动作， 一期专属，后续调整", notes = "执行实时对账")
    @RequestMapping(value = "/actualRecon")
    public R<Boolean> actualRecon(@RequestParam("reconDate") String reconDate) {
        return R.ok(reconManager.actualRecon(reconDate));
    }

}
