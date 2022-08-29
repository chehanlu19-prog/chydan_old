package com.sunyard.woopay.service.core.controller;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.service.channel.dto.request.AcctInfoRespDto;
import com.kuye.chydan.service.core.dto.req.QueryFunderReqDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.service.core.manager.FunderAcctQueryManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ：hwx
 * @date ：Created in 2022/8/29 17:23
 * @description：
 * @modified By：
 * @version:
 */
@RestController
@Slf4j
@RequestMapping("/funder")
public class FunderController {

    @Autowired
    private FunderAcctQueryManager queryFunderAccountManager;

    /**
     * 资金方查询账户信息
     *
     * @param reqDto
     * @return
     */
    @Inner(value = false)
    @ApiSign
    @PostMapping(value = "acct/query")
    public AcctInfoRespDto queryFunderAccount(@RequestBody QueryFunderReqDto reqDto) throws Exception {
        log.info("资金方查询账户信息请求参数:{}", JSON.toJSON(reqDto));
        return queryFunderAccountManager.queryFunderAccount(reqDto);
    }
}
