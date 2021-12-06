package com.sunyard.woopay.service.channel.cpcn.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.XmlUtils;
import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import com.sunyard.woopay.service.channel.cpcn.dto.response.*;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import com.sunyard.woopay.service.channel.cpcn.tools.CpcnResultTool;
import com.sunyard.woopay.service.channel.dto.request.*;
import com.sunyard.woopay.service.channel.dto.response.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import payment.api.tx.foundationaccount.*;
import payment.api.tx.payroll.Tx4600Request;
import payment.api.tx.payroll.Tx4600Response;

import java.util.ArrayList;

/**
 * @ClassName OpenAccountManage
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.manager
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/22 19:58
 * @Version: V1.0
 */
@Service
@Slf4j
public class OpenAccountManage {

    @Autowired
    private TxnSendService txnSendService;

    @Autowired
    private WoopayConfig woopayConfig;

    /**
     * @Method: photoCopyCollect
     * @Description: 影印件采集
     * @author: guangw.dang
     * @Date: 2021/11/23 10:03
     * @param: [copyCollectDto]
     */
    public R photoCopyCollect(PhotoCopyCollectDto copyCollectDto) throws Exception {
        // 2.创建交易请求对象
        Tx4600Request tx4600Request = new Tx4600Request();
        BeanUtils.copyProperties(copyCollectDto, tx4600Request);
        ArrayList<ImageInfo> imageInfoList1 = copyCollectDto.getImageInfoList();
        ArrayList<payment.api.vo.ImageInfo> imageInfoList = new ArrayList<>();
        for (int i = 0; i < imageInfoList1.size(); i++) {
            payment.api.vo.ImageInfo imageInfo = new payment.api.vo.ImageInfo();
            ImageInfo imageInfo1 = imageInfoList1.get(i);
            BeanUtils.copyProperties(imageInfo1, imageInfo);
            imageInfoList.add(imageInfo);
            log.info("imageInfo信息:{}", JSONUtil.toJsonStr(imageInfoList));
        }
        tx4600Request.setImageInfoList(imageInfoList);
        // 3.执行报文处理
        tx4600Request.process();
        InteractionDto result = txnSendService.execute(woopayConfig.getInterface4File(), tx4600Request);
        Tx4600Response tx4600ResDto = new Tx4600Response(result.getMessage(), result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4600ResDto));
        if (CpcnResultTool.isSuccess(tx4600ResDto)) {
            PhotoCopyCollectResDto copyCollectResDto = new PhotoCopyCollectResDto();
            BeanUtils.copyProperties(tx4600ResDto, copyCollectResDto);
            return R.ok(copyCollectResDto);
        } else {
            return R.failed(tx4600ResDto.getMessage());
        }
    }

    /**
     * @Method: cardBind
     * @Description: 绑卡
     * @author: guangw.dang
     * @Date: 2021/11/23 10:04
     * @param: [cardBindDto]
     */
    public R cardBind(CardBindDto cardBindDto) throws Exception {

        // 2.创建交易请求对象
        Tx4611Request tx4611Request = new Tx4611Request();
        BeanUtils.copyProperties(cardBindDto, tx4611Request);
        // 3.执行报文处理
        tx4611Request.process();
        InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4611Request);
        Tx4611Response tx4611ResDto = new Tx4611Response(result.getMessage(), result.getSignature());
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4611ResDto));
        if (CpcnResultTool.isSuccess(tx4611ResDto)) {
            CardBindResDto cardBindResDto = new CardBindResDto();
            BeanUtils.copyProperties(tx4611ResDto, cardBindResDto);
            return R.ok(cardBindResDto);
        } else {
            return R.failed(tx4611ResDto.getMessage());
        }
    }

    /**
     * @Method: cardBindConfirm
     * @Description: 绑卡确认
     * @author: guangw.dang
     * @Date: 2021/11/23 10:04
     * @param: [cardBindConfirmDto]
     */
    /*public R cardBindConfirm(CardBindConfirmDto cardBindConfirmDto) throws Exception {

        // 2.创建交易请求对象
        Tx4613Request tx4613Request = new Tx4613Request();
        BeanUtils.copyProperties(cardBindConfirmDto, tx4613Request);
        // 3.执行报文处理
        tx4613Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4613Request);
        Tx4613ResDto tx4613ResDto = XmlUtils.toBean(execute, Tx4613ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4613ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4613ResDto.getCommonResHead());
        if (responseDto.isSuccess()) {
            CardBindConfirmResDto cardBindConfirmResDto = new CardBindConfirmResDto();
            BeanUtils.copyProperties(tx4613ResDto.getTx4613Response(), cardBindConfirmResDto);
            return R.ok(cardBindConfirmResDto);
        } else {
            return R.failed(tx4613ResDto.getCommonResHead().getMessage());
        }
    }

    *//**
     * @return java.lang.Object
     * @Method: openAccount
     * @Description: 开户
     * @author: guangw.dang
     * @Date: 2021/11/23 10:04
     * @param: [request]
     *//*
    public R openAccount(OpenAccountDto openAccountDto) throws Exception {

        // 2.创建交易请求对象
        Tx4601Request tx4601Request = new Tx4601Request();
        BeanUtils.copyProperties(openAccountDto, tx4601Request);
        ArrayList<ShareholderPart> list = openAccountDto.getShareholderPartsList();
        ArrayList<payment.api.vo.ShareholderPart> shareholderPartsList = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            payment.api.vo.ShareholderPart shareholderPart = new payment.api.vo.ShareholderPart();
            ShareholderPart shareholderPart1 = list.get(i);
            BeanUtils.copyProperties(shareholderPart1, shareholderPart);
            shareholderPartsList.add(shareholderPart);
        }
        tx4601Request.setShareholderPartsList(shareholderPartsList);
        // 3.执行报文处理
        tx4601Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4601Request);
        Tx4601ResDto tx4601ResDto = XmlUtils.toBean(execute, Tx4601ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4601ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4601ResDto.getCommonResHead());
        if (responseDto.isSuccess()) {
            OpenAccountResDto openAccountResDto = new OpenAccountResDto();
            BeanUtils.copyProperties(tx4601ResDto.getTx4601Response(), openAccountResDto);
            return R.ok(openAccountResDto);
        } else {
            return R.failed(tx4601ResDto.getCommonResHead().getMessage());
        }
    }

    *//**
     * @return java.lang.Object
     * @Method: accountOrCardQuery
     * @Description: 开户/绑卡查询
     * @author: guangw.dang
     * @Date: 2021/11/23 10:17
     * @param: [request]
     *//*
    public R accountOrCardQuery(AccountOrCardQueryDto accountOrCardQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4616Request tx4616Request = new Tx4616Request();
        BeanUtils.copyProperties(accountOrCardQueryDto, tx4616Request);
        // 3.执行报文处理
        tx4616Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4616Request);
        Tx4616ResDto tx4616ResDto = XmlUtils.toBean(execute, Tx4616ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4616ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4616ResDto.getCommonResHead());
        if (responseDto.isSuccess()) {
            AccountOrCardQueryResDto accountOrCardQueryResDto = new AccountOrCardQueryResDto();
            BeanUtils.copyProperties(tx4616ResDto.getTx4616Response(), accountOrCardQueryResDto);
            return R.ok(accountOrCardQueryResDto);
        } else {
            return R.failed(tx4616ResDto.getCommonResHead().getMessage());
        }
    }

    *//**
     * @return java.lang.Object
     * @Method: recharge
     * @Description: 充值
     * @author: guangw.dang
     * @Date: 2021/11/23 10:38
     * @param: [request]
     *//*
    public R recharge(RechargeDto rechargeDto) throws Exception {

        // 2.创建交易请求对象
        Tx4641Request tx4641Request = new Tx4641Request();
        BeanUtils.copyProperties(rechargeDto, tx4641Request);
        // 3.执行报文处理
        tx4641Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4641Request);
        Tx4641ResDto tx4641ResDto = XmlUtils.toBean(execute, Tx4641ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4641ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4641ResDto.getCommonResHead());
        if (responseDto.isSuccess()) {
            RechargeResDto rechargeResDto = new RechargeResDto();
            BeanUtils.copyProperties(tx4641ResDto.getTx4641Response(), rechargeResDto);
            return R.ok(rechargeResDto);
        } else {
            return R.failed(tx4641ResDto.getCommonResHead().getMessage());
        }
    }

    *//**
     * @return java.lang.Object
     * @Method: withDrawal
     * @Description: 提现
     * @author: guangw.dang
     * @Date: 2021/11/23 10:45
     * @param: [request]
     *//*
    public R withDrawal(WithDrawalDto withDrawalDto) throws Exception {

        // 2.创建交易请求对象
        Tx4643Request tx4643Request = new Tx4643Request();
        BeanUtils.copyProperties(withDrawalDto, tx4643Request);
        // 3.执行报文处理
        tx4643Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4643Request);
        Tx4643ResDto tx4643ResDto = XmlUtils.toBean(execute, Tx4643ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4643ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4643ResDto.getCommonResHead());
        if (responseDto.isSuccess()) {
            WithDrawalResDto withDrawalResDto = new WithDrawalResDto();
            BeanUtils.copyProperties(tx4643ResDto.getTx4643Response(), withDrawalResDto);
            return R.ok(withDrawalResDto);
        } else {
            return R.failed(tx4643ResDto.getCommonResHead().getMessage());
        }
    }

    *//**
     * @return java.lang.Object
     * @Method: rechargeOrWithDrawalQuery
     * @Description: 充值/提现查询
     * @author: guangw.dang
     * @Date: 2021/11/23 11:14
     * @param: [request]
     *//*
    public R rechargeOrWithDrawalQuery(RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4656Request tx4656Request = new Tx4656Request();
        BeanUtils.copyProperties(rechargeOrWithDrawalQueryDto, tx4656Request);
        // 3.执行报文处理
        tx4656Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4656Request);
        Tx4656ResDto tx4656ResDto = XmlUtils.toBean(execute, Tx4656ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4656ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4656ResDto.getCommonResHead());
        if (responseDto.isSuccess()) {
            RechargeOrWithDrawalQueryResDto result = new RechargeOrWithDrawalQueryResDto();
            BeanUtils.copyProperties(tx4656ResDto.getTx4656Response(), result);
            return R.ok(result);
        } else {
            return R.failed(tx4656ResDto.getCommonResHead().getMessage());
        }
    }

    *//**
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4656Request>
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻
     * @author: guangw.dang
     * @Date: 2021/11/23 11:23
     * @param: [request]
     *//*
    public R balanceFreezeOrUnfreeze(BalanceFreezeOrUnfreezeDto balanceFreezeOrUnfreezeDto) throws Exception {

        // 2.创建交易请求对象
        Tx4663Request tx4663Request = new Tx4663Request();
        BeanUtils.copyProperties(balanceFreezeOrUnfreezeDto, tx4663Request);
        // 3.执行报文处理
        tx4663Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4663Request);
        Tx4663ResDto tx4663ResDto = XmlUtils.toBean(execute, Tx4663ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4663ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4663ResDto.getCommonResHead());
        if (responseDto.isSuccess()) {
            BalanceFreezeOrUnfreezeResDto balanceFreezeResDto = new BalanceFreezeOrUnfreezeResDto();
            BeanUtils.copyProperties(tx4663ResDto.getTx4663Response(), balanceFreezeResDto);
            return R.ok(balanceFreezeResDto);
        } else {
            return R.failed(tx4663ResDto.getCommonResHead().getMessage());
        }
    }

    *//**
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4656Request>
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻查询
     * @author: guangw.dang
     * @Date: 2021/11/23 11:23
     * @param: [request]
     *//*
    public R balanceFreezeOrUnfreezeQuery(BalanceFreezeOrUnfreezeQueryDto balanceFreezeOrUnfreezeQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4664Request tx4664Request = new Tx4664Request();
        BeanUtils.copyProperties(balanceFreezeOrUnfreezeQueryDto, tx4664Request);
        // 3.执行报文处理
        tx4664Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4664Request);
        Tx4664ResDto tx4664ResDto = XmlUtils.toBean(execute, Tx4664ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4664ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4664ResDto.getCommonResHead());
        if (responseDto.isSuccess()) {
            BalanceFreezeOrUnfreezeQueryResDto balanceFreezeQueryResDto = new BalanceFreezeOrUnfreezeQueryResDto();
            BeanUtils.copyProperties(tx4664ResDto.getTx4664Response(), balanceFreezeQueryResDto);
            return R.ok(balanceFreezeQueryResDto);
        } else {
            return R.failed(tx4664ResDto.getCommonResHead().getMessage());
        }
    }*/
}
