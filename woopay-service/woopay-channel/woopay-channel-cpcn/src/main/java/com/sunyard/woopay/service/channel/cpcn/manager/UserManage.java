package com.sunyard.woopay.service.channel.cpcn.manager;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.XmlUtils;
import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.response.*;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import com.sunyard.woopay.service.channel.dto.request.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import payment.api.tx.enrollment.Tx7703Request;
import payment.api.tx.enrollment.Tx7703Response;
import payment.api.tx.enrollment.Tx7704Request;
import payment.api.tx.enrollment.Tx7704Response;
import payment.api.tx.foundationaccount.*;
import payment.api.tx.gatheringaccredit.*;

/**
 * @ClassName UserManage
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.manager
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/23 16:43
 * @Version: V1.0
 */
@Service
@Slf4j
public class UserManage {

    @Autowired
    private TxnSendService txnSendService;

    @Autowired
    private WoopayConfig woopayConfig;


    public ResponseDto<Tx7703Response> signApply(SignApplyDto signApplyDto) throws Exception {

        // 创建交易请求对象
        Tx7703Request tx7703Request = new Tx7703Request();
        BeanUtils.copyProperties(signApplyDto, tx7703Request);
        // 3.执行报文处理
        tx7703Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx7703Request);
        Tx7703ResDto tx7703ResDto = XmlUtils.toBean(execute, Tx7703ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx7703ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx7703ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx7703ResDto.getTx7703Response());
        } else {
            return ResponseDto.failureResp(tx7703ResDto.getCommonResHead().getCode(), tx7703ResDto.getCommonResHead().getMessage());
        }
    }

    public ResponseDto<Tx7704Response> signStatusQuery(SignStatusQuerySto signStatusQuerySto) throws Exception {

        // 创建交易请求对象
        Tx7704Request tx7704Request = new Tx7704Request();
        BeanUtils.copyProperties(signStatusQuerySto,tx7704Request);
        // 3.执行报文处理
        tx7704Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx7704Request);
        Tx7704ResDto tx7704ResDto = XmlUtils.toBean(execute, Tx7704ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx7704ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx7704ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx7704ResDto.getTx7704Response());
        } else {
            return ResponseDto.failureResp(tx7704ResDto.getCommonResHead().getCode(), tx7704ResDto.getCommonResHead().getMessage());
        }
    }

    public ResponseDto<Tx2734Response> merchantIntoPiece(MerchantIntoPieceDto merchantIntoPieceDto) throws Exception {

        // 2.创建交易请求对象
        Tx2734Request tx2734Request = new Tx2734Request();
        BeanUtils.copyProperties(merchantIntoPieceDto, tx2734Request);
        // 3.执行报文处理
        tx2734Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx2734Request);
        Tx2734ResDto tx2734ResDto = XmlUtils.toBean(execute, Tx2734ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx2734ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx2734ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx2734ResDto.getTx2734Response());
        } else {
            return ResponseDto.failureResp(tx2734ResDto.getCommonResHead().getCode(), tx2734ResDto.getCommonResHead().getMessage());
        }
    }

    public ResponseDto<Tx2735Response> merchantIntoPieceQuery(MerchantIntoPieceQueryDto merchantIntoPieceQueryDto) throws Exception {
        // 2.创建交易请求对象
        Tx2735Request tx2735Request = new Tx2735Request();
        BeanUtils.copyProperties(merchantIntoPieceQueryDto, tx2735Request);
        // 3.执行报文处理
        tx2735Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx2735Request);
        Tx2735ResDto tx2735ResDto = XmlUtils.toBean(execute, Tx2735ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx2735ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx2735ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx2735ResDto.getTx2735Response());
        } else {
            return ResponseDto.failureResp(tx2735ResDto.getCommonResHead().getCode(), tx2735ResDto.getCommonResHead().getMessage());
        }
    }

    public ResponseDto<Tx2751Response> cardBinQuery(CardBinQueryDto cardBinQueryDto) throws Exception {
        // 2.创建交易请求对象
        Tx2751Request tx2751Request = new Tx2751Request();
        BeanUtils.copyProperties(cardBinQueryDto,tx2751Request);
        // 3.执行报文处理
        tx2751Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx2751Request);
        Tx2751ResDto tx2751ResDto = XmlUtils.toBean(execute, Tx2751ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx2751ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx2751ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx2751ResDto.getTx2751Response());
        } else {
            return ResponseDto.failureResp(tx2751ResDto.getCommonResHead().getCode(), tx2751ResDto.getCommonResHead().getMessage());
        }
    }

    public ResponseDto<Tx4691Response> userInfoQuery(UserInfoQueryDto userInfoQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4691Request tx4691Request = new Tx4691Request();
        BeanUtils.copyProperties(userInfoQueryDto, tx4691Request);
        // 3.执行报文处理
        tx4691Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4691Request);
        Tx4691ResDto tx4691ResDto = XmlUtils.toBean(execute, Tx4691ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4691ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4691ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4691ResDto.getTx4691Response());
        } else {
            return ResponseDto.failureResp(tx4691ResDto.getCommonResHead().getCode(), tx4691ResDto.getCommonResHead().getMessage());
        }
    }

    public ResponseDto<Tx4692Response> userAccountQuery(UserAccountQueryDto userAccountQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4692Request tx4692Request = new Tx4692Request();
        BeanUtils.copyProperties(userAccountQueryDto, tx4692Request);
        // 3.执行报文处理
        tx4692Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4692Request);
        Tx4692ResDto tx4692ResDto = XmlUtils.toBean(execute, Tx4692ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4692ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4692ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4692ResDto.getTx4692Response());
        } else {
            return ResponseDto.failureResp(tx4692ResDto.getCommonResHead().getCode(), tx4692ResDto.getCommonResHead().getMessage());
        }
    }

    public ResponseDto<Tx4693Response> bankAccountBindQuery(BankAccountBindQueryDto bankAccountBindQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4693Request tx4693Request = new Tx4693Request();
        BeanUtils.copyProperties(bankAccountBindQueryDto, tx4693Request);
        // 3.执行报文处理
        tx4693Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4693Request);
        Tx4693ResDto tx4693ResDto = XmlUtils.toBean(execute, Tx4693ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4693ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4693ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4693ResDto.getTx4693Response());
        } else {
            return ResponseDto.failureResp(tx4693ResDto.getCommonResHead().getCode(), tx4693ResDto.getCommonResHead().getMessage());
        }
    }

    public ResponseDto<Tx4698Response> elecReceiptDownload(EelecReceiptDownloadDto eelecReceiptDownloadDto) throws Exception {

        // 2.创建交易请求对象
        Tx4698Request tx4698Request = new Tx4698Request();
        BeanUtils.copyProperties(eelecReceiptDownloadDto, tx4698Request);
        // 3.执行报文处理
        tx4698Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterface4File(), tx4698Request);
        Tx4698ResDto tx4698ResDto = XmlUtils.toBean(execute, Tx4698ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4698ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4698ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4698ResDto.getTx4698Response());
        } else {
            return ResponseDto.failureResp(tx4698ResDto.getCommonResHead().getCode(), tx4698ResDto.getCommonResHead().getMessage());
        }
    }
}
