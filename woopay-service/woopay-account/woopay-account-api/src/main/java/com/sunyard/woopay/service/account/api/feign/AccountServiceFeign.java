package com.sunyard.woopay.service.account.api.feign;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.account.dto.req.AcctInfoMainQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecBookQueryReqDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 账户服务
 *
 * @author daoq.c
 * @date 2021-11-23 21:23:16
 */
@FeignClient(value = "woopay-account-biz", contextId = "123")
public interface AccountServiceFeign {

    /**
     * 电子账簿查询
     * @param elecBookQueryReqDto
     * @return
     */
    @PostMapping("/acctinfoelecbook/query" )
    R queryElecBook(@RequestBody ElecBookQueryReqDto elecBookQueryReqDto);

    /**
     * 电子账户查询
     * @param acctInfoMainQueryReqDto
     * @return
     */
    @PostMapping("/acctinfomain/query" )
    R queryElecBook(@RequestBody AcctInfoMainQueryReqDto acctInfoMainQueryReqDto);

}
