package com.sunyard.woopay.service.account.api.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.AcctEsealEntInfo;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.service.account.dto.req.*;
import com.sunyard.woopay.service.account.dto.resp.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 账户服务
 *
 * @author daoq.c
 * @date 2021-11-23 21:23:16
 */
@FeignClient(value = "woopay-account-biz", contextId = "123")
public interface AccountServiceFeign {

    /**
     * 影印件采集上传
     *
     * @param imageFileCollectReqDto
     * @return
     */
    @PostMapping("/open/account/imageFile/upload")
    R imageFileCollect(@RequestBody ImageFileCollectReqDto imageFileCollectReqDto);

    /**
     * 补发影印件采集上传
     * @param imageFileCollectReqDto
     * @return
     */
    @ApiOperation(value = "补发影印件采集上传", notes = "补发影印件采集上传")
    @PostMapping("/open/account/imageFile/upload/retry" )
    R retryImageFileCollect(@RequestBody ImageFileCollectReqDto imageFileCollectReqDto);

    /**
     * 绑定银行卡
     *
     * @param bindBankCardReqDto
     * @return
     */
    @PostMapping("/open/account/bindBankCard")
    R bindBankCard(@RequestBody BindBankCardReqDto bindBankCardReqDto);

    /**
     * 开户申请
     *
     * @param openAccountReqDto
     * @return
     */
    @PostMapping("/open/account/apply")
    R openApply(@RequestBody OpenAccountReqDto openAccountReqDto);

    /**
     * 绑定银行卡确认
     *
     * @param bindBankCardConfirmReqDto
     * @return
     */
    @PostMapping("/open/account/bindBankCard/confirm")
    R bindBankCardConfirm(@RequestBody BindBankCardConfirmReqDto bindBankCardConfirmReqDto);

    /**
     * 签约申请
     *
     * @param userSignApplyReqDto
     * @return
     */
    @PostMapping("/open/sign/apply")
    R signApply(@RequestBody UserSignApplyReqDto userSignApplyReqDto);

    /**
     * 进件申请
     *
     * @param userIncomeApplyReqDto
     * @return
     */
    @PostMapping("/open/income/apply")
    R incomeApply(@RequestBody UserIncomeApplyReqDto userIncomeApplyReqDto);

    /**
     * 电子账簿批量查询接口
     *
     * @param bookBatchQueryReqDto
     * @return
     */
    @PostMapping("/elec/book/query/batch")
    R batchQueryElecBook(@RequestBody BookBatchQueryReqDto bookBatchQueryReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 电子账簿查询
     *
     * @param bookNo
     * @return
     */
    @RequestMapping("/elec/book/query/bookNo")
    R queryElecBook(@RequestParam("bookNo") String bookNo);

    /**
     * 电子账簿查询
     *
     * @param elecBookBatchQueryReqDto
     * @return
     */
    @PostMapping("/elec/book/query")
    R queryElecBook(@RequestBody ElecBookBatchQueryReqDto elecBookBatchQueryReqDto, @RequestHeader(SecurityConstants.FROM) String from);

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
     *
     * @param elecAcctQueryReqDto
     * @return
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
     * 记账交易
     *
     * @param amtTradeAcctReqDto
     * @return
     */
    @PostMapping("/acct/trade/record")
    R<AmtTradeAcctRespDto> tradeAcctRecord(@RequestBody AmtTradeAcctReqDto amtTradeAcctReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 分账交易
     *
     * @param amtSplitAcctReqDto
     * @return
     */
    @PostMapping("/acct/trade/split")
    R<AmtSplitAcctRespDto> tradeAcctSplit(@RequestBody AmtSplitAcctReqDto amtSplitAcctReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 批量查询申请流水
     *
     * @param applyLogQueryReqDto
     * @return
     */
    @PostMapping("/acctlogapply/batch/query/apply")
    R<List<ApplyLogQueryRespDto>> queryApplyLog(@RequestBody ApplyLogQueryReqDto applyLogQueryReqDto);

//    /**
//     * 电子账簿查询
//     *
//     * @param acctNo
//     * @param bookType
//     * @return
//     */
//    @RequestMapping("/elec/book/findOne")
//    R<ElecBookPo> findOne(@RequestParam("acctNo") String acctNo, @RequestParam("bookType") String bookType, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 统计商户在途账簿记账日内退款出金总额
     *
     * @param blngSrcId
     * @param blngSrcTp
     * @param acctDate
     * @param from
     * @return
     */
    @RequestMapping("/acctlogtrade/count/out/pendAmt")
    R<CollectionPo> countOutPendAmt(@RequestParam("blngSrcId") String blngSrcId, @RequestParam("blngSrcTp") String blngSrcTp, @RequestParam("galleryId") String galleryId, @RequestParam("acctDate") String acctDate, @RequestHeader(SecurityConstants.FROM) String from);

    @PostMapping("/bankacctbindinfo/queryById")
    R<BankAcctBindInfo> queryById(@RequestParam("bindLogId") String bindLogId, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     *
     * @param amtTradeAcctBatchReqDto
     * @return
     */
    @ApiOperation(value = "批量记账交易", notes = "批量记账交易")
    @PostMapping("/acct/trade/record/batch" )
    R<AmtTradeAcctBatchRespDto> tradeRecordBatch(@RequestBody AmtTradeAcctBatchReqDto amtTradeAcctBatchReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 资金结算
     * @param settleBalanceReqDto
     * @param from
     * @return
     */
    @PostMapping("/acct/trade/settle")
    R<SettleBalanceRespDto> tradeAcctSettle(@RequestBody SettleBalanceReqDto settleBalanceReqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询企业签章信息
	 * @return
	 */
	@PostMapping("/acctesealentinfo/query")
	R<EntEsealQueryRespDto> entEsealQuery(@RequestBody EntEsealQueryReqDto reqDto,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询所有未下载签章图片的企业信息
	 * @return
	 */
	@PostMapping("/acctesealentinfo/query/undownload")
	R<List<AcctEsealEntInfo>> unDownloadEnt(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 批量更新企业签章信息
	 * @return
	 */
	@PostMapping("/acctesealentinfo/update/batch")
	R updateBatch(@RequestBody List<AcctEsealEntInfo> list, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 更新企业签章信息
	 * @return
	 */
	@PostMapping("/acctesealentinfo/update")
	R updateEntEseal(@RequestBody AcctEsealEntInfo reqDto,@RequestHeader(SecurityConstants.FROM) String from);

//    /**
//     * 申请/追加营销池资金
//     * @param mktPoolReqDto
//     * @return
//     */
//    @PostMapping("/elec/book/applyAndAppendElecBook")
//    R applyAndAppendElecBook(@RequestBody MktPoolReqDto mktPoolReqDto);
//
//    /**
//     * 释放营销资金
//     * @param mktPoolReqDto
//     * @return
//     */
//    @PostMapping("/elec/book/releaseElecBook")
//    R releaseElecBook(@RequestBody MktPoolReqDto mktPoolReqDto);
//
//    /**
//     * 释放营销资金
//     * @param transElecDto
//     * @return
//     */
//    @PostMapping("/elec/book/transElecBook")
//    R transElecBook(@RequestBody TransElecDto transElecDto,@RequestHeader(SecurityConstants.FROM) String from);

}
