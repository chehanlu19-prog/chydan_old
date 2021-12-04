package com.sunyard.woopay.service.account.api.feign;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.account.dto.req.ElecAcctQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
     * @param bookNo
     * @return
     */
    @RequestMapping("/acctinfoelecbook/query/bookNo" )
    R queryElecBook(@RequestParam("bookNo") String bookNo);

    /**
     * 电子账簿查询
     * @param elecBookBatchQueryReqDto
     * @return
     */
    @PostMapping("/acctinfoelecbook/query" )
    R queryElecBook(@RequestBody ElecBookBatchQueryReqDto elecBookBatchQueryReqDto);

    /**
     * 电子账户查询
     * @param elecAcctQueryReqDto
     * @return
     */
    @PostMapping("/acctinfomain/query" )
    R queryElecBook(@RequestBody ElecAcctQueryReqDto elecAcctQueryReqDto);

}
