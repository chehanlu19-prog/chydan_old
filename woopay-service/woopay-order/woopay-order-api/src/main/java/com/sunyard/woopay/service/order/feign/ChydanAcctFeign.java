package com.sunyard.woopay.service.order.feign;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.data.uidto.AcctInfoMainBookDto;
import com.sunyard.woopay.service.order.dto.acct.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author ：hwx
 * @date ：Created in 2022/7/5 11:12
 * @description：账户相关feign
 * @modified By：
 * @version: 1.0
 */
@Component
@FeignClient(value = "woopay-order-biz", contextId = "chydanAcctFeign")
public interface ChydanAcctFeign {

    @PostMapping(value = "/trans/acctinfoelecbook/pageInfoBook")
    R<List<AcctInfoMainBookDto>> pageInfoBook(@RequestParam("acctNo") String acctNo);

    /**
     * 申请/追加营销池资金
     * @param mktPoolReqDto
     * @return
     */
    @PostMapping("/elec/book/applyAndAppendElecBook")
    R applyAndAppendElecBook(@RequestBody MktPoolReqDto mktPoolReqDto);

    /**
     * 释放营销资金
     * @param mktPoolReqDto
     * @return
     */
    @PostMapping("/elec/book/releaseElecBook")
    R releaseElecBook(@RequestBody MktPoolReqDto mktPoolReqDto);

    /**
     * 账簿内资金划转
     * @param transElecDto
     * @return
     */
    @PostMapping("/elec/book/transElecBook")
    R transElecBook(@RequestBody TransElecDto transElecDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 电子账簿查询
     *
     * @param acctNo
     * @param bookType
     * @return
     */
    @PostMapping("/elec/book/findOneBook")
    R<ElecBookPo> findOneBook(@RequestParam("acctNo") String acctNo, @RequestParam("bookType") String bookType, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 电子账簿批量查询接口
     *
     * @param bookBatchQueryReqDto
     * @return
     */
//    @PostMapping("/elec/book/query/batch")
//    R batchQueryElecBook(@RequestBody BookBatchQueryReqDto bookBatchQueryReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 电子账簿查询
     *
     * @param bookNo
     * @return
     */
    @PostMapping("/elec/book/query/bookNo")
    R queryElecBook(@RequestParam("bookNo") String bookNo);

    /**
     * 电子账簿查询
     *
     * @param elecBookBatchQueryReqDto
     * @return
     */
//    @PostMapping("/elec/book/query")
//    R queryElecBook(@RequestBody ElecBookBatchQueryReqDto elecBookBatchQueryReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 电子账簿创建
     *
     * @param elecBookCreateReqDto
     * @return
     */
    @PostMapping("/elec/book/create")
    R createElecBook(@RequestBody ElecBookCreateReqDto elecBookCreateReqDto);

    /**
     * 电子账户查询
     */
    @PostMapping("/elec/acct/query")
    R queryElecAcct(@RequestBody ElecAcctQueryReqDto elecAcctQueryReqDto);

    /**
     * 电子账簿查询
     *
     * @param bookQueryReqDto
     * @return
     */
    @PostMapping("/elec/book/findElecBook")
    R<BookQueryRespDto> findElecBook(@RequestBody BookQueryReqDto bookQueryReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 通过acctNo查询
     *
     * @param acctNo
     * @return
     */
    @PostMapping("/trans/acctinfomain/getByAcctNo")
    R<AcctInfoMain> getByAcctNo(@RequestParam("acctNo")String acctNo);

    /**
     * 账户分页查询
     */
    @PostMapping("/trans/acctinfomain/pageInfo")
    R<Page<AcctInfoMainBookDto>> pageAcctInfo(@RequestParam("size")long size,
                                              @RequestParam("total")long total,
                                              @RequestParam("current")long current,
                                              @RequestBody AcctInfoMainBookDto acctInfoMain);

    /**
     * 电子账户查询
     */
    @RequestMapping("/trans/acctinfomain/findOneAcct")
    R<AcctInfoMain> findOneAcct(@RequestParam("blngSrcId") String blngSrcId, @RequestParam("blngSrcTp") String blngSrcTp, @RequestParam("galleryId") String galleryId,@RequestParam("outUserId") String outUserId);

    /**
     * 电子账户新增
     */
    @PostMapping("/trans/acctinfomain/saveAcct")
    R<AcctInfoMain> saveAcct(@RequestBody AcctInfoMain acctInfoMain);

    /**
     * 电子账户修改
     */
    @PostMapping("/trans/acctinfomain/updateAcct")
    R updateAcct(@RequestBody AcctInfoMain acctInfoMain);

    /**
     * 电子账户删除
     * @param acctNo
     * @return
     */
    @PostMapping("/trans/acctinfomain/removeAcct")
    R removeAcct(@RequestParam("acctNo") String acctNo);


    /**
     * 电子账簿查询(list)
     * @param acctNo
     * @return
     */
    @PostMapping("/trans/acctinfoelecbook/listBooks")
    R<List<AcctInfoElecBook>> listBooks(@RequestParam("acctNo") String acctNo, @RequestParam("bookType") String bookType);

    /**
     * 电子账户删除
     * @param bookNo
     * @return
     */
    @DeleteMapping("/trans/acctinfoelecbook/{bookNo}")
    R removeAcctBook(@PathVariable(value = "bookNo") String bookNo);

    /**
     * 分账交易
     *
     * @param amtSplitAcctReqDto
     * @return
     */
    @PostMapping("/acct/trade/split")
    R<AmtSplitAcctRespDto> tradeAcctSplit(@RequestBody AmtSplitAcctReqDto amtSplitAcctReqDto, @RequestHeader(SecurityConstants.FROM) String from);
}
