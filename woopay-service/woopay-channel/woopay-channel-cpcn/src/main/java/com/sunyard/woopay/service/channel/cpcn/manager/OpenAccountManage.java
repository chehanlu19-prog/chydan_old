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
import payment.api.tx.foundationaccount.*;
import payment.api.tx.payroll.Tx4600Request;
import payment.api.tx.payroll.Tx4600Response;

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
    public ResponseDto<Tx4600Response> photoCopyCollect(PhotoCopyCollectDto copyCollectDto) throws Exception {
        // 2.创建交易请求对象
        Tx4600Request tx4600Request = new Tx4600Request();
        BeanUtils.copyProperties(copyCollectDto, tx4600Request);
        // 3.执行报文处理
        tx4600Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterface4File(), tx4600Request);
        Tx4600ResDto tx4600ResDto = XmlUtils.toBean(execute, Tx4600ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4600ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4600ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4600ResDto.getTx4600Response());
        } else {
            return ResponseDto.failureResp(tx4600ResDto.getCommonResHead().getCode(), tx4600ResDto.getCommonResHead().getMessage());
        }
    }

    /**
     * @Method: cardBind
     * @Description: 绑卡
     * @author: guangw.dang
     * @Date: 2021/11/23 10:04
     * @param: [cardBindDto]
     */
    public ResponseDto<Tx4611Response> cardBind(CardBindDto cardBindDto) throws Exception {

        // 2.创建交易请求对象
        Tx4611Request tx4611Request = new Tx4611Request();
        BeanUtils.copyProperties(cardBindDto,tx4611Request);
        // 3.执行报文处理
        tx4611Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4611Request);
        Tx4611ResDto tx4611ResDto = XmlUtils.toBean(execute, Tx4611ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4611ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4611ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4611ResDto.getTx4611Response());
        } else {
            return ResponseDto.failureResp(tx4611ResDto.getCommonResHead().getCode(), tx4611ResDto.getCommonResHead().getMessage());
        }
    }

    /**
     * @Method: cardBindConfirm
     * @Description: 绑卡确认
     * @author: guangw.dang
     * @Date: 2021/11/23 10:04
     * @param: [cardBindConfirmDto]
     */
    public ResponseDto<Tx4613Response> cardBindConfirm(CardBindConfirmDto cardBindConfirmDto) throws Exception {

        // 2.创建交易请求对象
        Tx4613Request tx4613Request = new Tx4613Request();
        BeanUtils.copyProperties(cardBindConfirmDto, tx4613Request);
        // 3.执行报文处理
        tx4613Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4613Request);
        Tx4613ResDto tx4613ResDto = XmlUtils.toBean(execute, Tx4613ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4613ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4613ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4613ResDto.getTx4613Response());
        } else {
            return ResponseDto.failureResp(tx4613ResDto.getCommonResHead().getCode(), tx4613ResDto.getCommonResHead().getMessage());
        }
    }

    /**
     * @Method: openAccount
     * @Description: 开户
     * @author: guangw.dang
     * @Date: 2021/11/23 10:04
     * @param: [request]
     * @return java.lang.Object
     */
    public ResponseDto<Tx4601Response> openAccount(OpenAccountDto openAccountDto) throws Exception {

        // 2.创建交易请求对象
        Tx4601Request tx4601Request = new Tx4601Request();
        BeanUtils.copyProperties(openAccountDto, tx4601Request);
        // 3.执行报文处理
        tx4601Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4601Request);
        Tx4601ResDto tx4601ResDto = XmlUtils.toBean(execute, Tx4601ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4601ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4601ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4601ResDto.getTx4601Response());
        }else {
            return ResponseDto.failureResp(tx4601ResDto.getCommonResHead().getCode(), tx4601ResDto.getCommonResHead().getMessage());
        }
    }

    /**
     * @Method: accountOrCardQuery
     * @Description: 开户/绑卡查询
     * @author: guangw.dang
     * @Date: 2021/11/23 10:17
     * @param: [request]
     * @return java.lang.Object
     */
    public ResponseDto<Tx4616Response> accountOrCardQuery(AccountOrCardQueryDto accountOrCardQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4616Request tx4616Request = new Tx4616Request();
        BeanUtils.copyProperties(accountOrCardQueryDto, tx4616Request);
        // 3.执行报文处理
        tx4616Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4616Request);
        Tx4616ResDto tx4616ResDto = XmlUtils.toBean(execute, Tx4616ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4616ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4616ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4616ResDto.getTx4616Response());
        }else {
            return ResponseDto.failureResp(tx4616ResDto.getCommonResHead().getCode(), tx4616ResDto.getCommonResHead().getMessage());
        }
    }

    /**
     * @Method: recharge
     * @Description: 充值
     * @author: guangw.dang
     * @Date: 2021/11/23 10:38
     * @param: [request]
     * @return java.lang.Object
     */
    public ResponseDto<Tx4641Response> recharge(RechargeDto rechargeDto) throws Exception {

        // 2.创建交易请求对象
        Tx4641Request tx4641Request = new Tx4641Request();
        BeanUtils.copyProperties(rechargeDto, tx4641Request);
        // 3.执行报文处理
        tx4641Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4641Request);
        Tx4641ResDto tx4641ResDto = XmlUtils.toBean(execute, Tx4641ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4641ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4641ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4641ResDto.getTx4641Response());
        }else {
            return ResponseDto.failureResp(tx4641ResDto.getCommonResHead().getCode(), tx4641ResDto.getCommonResHead().getMessage());
        }
    }

    /**
     * @Method: withDrawal
     * @Description: 提现
     * @author: guangw.dang
     * @Date: 2021/11/23 10:45
     * @param: [request]
     * @return java.lang.Object
     */
    public ResponseDto<Tx4643Response> withDrawal(WithDrawalDto withDrawalDto) throws Exception {

        // 2.创建交易请求对象
        Tx4643Request tx4643Request = new Tx4643Request();
        BeanUtils.copyProperties(withDrawalDto, tx4643Request);
        // 3.执行报文处理
        tx4643Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4643Request);
        Tx4643ResDto tx4643ResDto = XmlUtils.toBean(execute, Tx4643ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4643ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4643ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4643ResDto.getTx4643Response());
        }else {
            return ResponseDto.failureResp(tx4643ResDto.getCommonResHead().getCode(), tx4643ResDto.getCommonResHead().getMessage());
        }
    }

    /**
     * @Method: rechargeOrWithDrawalQuery
     * @Description: 充值/提现查询
     * @author: guangw.dang
     * @Date: 2021/11/23 11:14
     * @param: [request]
     * @return java.lang.Object
     */
    public ResponseDto<Tx4663Response> rechargeOrWithDrawalQuery(RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4656Request tx4656Request = new Tx4656Request();
        BeanUtils.copyProperties(rechargeOrWithDrawalQueryDto, tx4656Request);
        // 3.执行报文处理
        tx4656Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4656Request);
        Tx4656ResDto tx4656ResDto = XmlUtils.toBean(execute, Tx4656ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4656ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4656ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4656ResDto.getTx4656Response());
        }else {
            return ResponseDto.failureResp(tx4656ResDto.getCommonResHead().getCode(), tx4656ResDto.getCommonResHead().getMessage());
        }
    }

    /**
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻
     * @author: guangw.dang
     * @Date: 2021/11/23 11:23
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4656Request>
     */
    public ResponseDto<Tx4663Response> balanceFreezeOrUnfreeze(BalanceFreezeOrUnfreezeDto balanceFreezeOrUnfreezeDto) throws Exception {

        // 2.创建交易请求对象
        Tx4663Request tx4663Request = new Tx4663Request();
        BeanUtils.copyProperties(balanceFreezeOrUnfreezeDto,tx4663Request);
        // 3.执行报文处理
        tx4663Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4663Request);
        Tx4663ResDto tx4663ResDto = XmlUtils.toBean(execute, Tx4663ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4663ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4663ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4663ResDto.getTx4663Response());
        }else {
            return ResponseDto.failureResp(tx4663ResDto.getCommonResHead().getCode(), tx4663ResDto.getCommonResHead().getMessage());
        }
    }

    /**
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻查询
     * @author: guangw.dang
     * @Date: 2021/11/23 11:23
     * @param: [request]
     * @return com.sunyard.woopay.common.core.dto.ResponseDto<payment.api.tx.foundationaccount.Tx4656Request>
     */
    public ResponseDto<Tx4664Response> balanceFreezeOrUnfreezeQuery(BalanceFreezeOrUnfreezeQueryDto balanceFreezeOrUnfreezeQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4664Request tx4664Request = new Tx4664Request();
        BeanUtils.copyProperties(balanceFreezeOrUnfreezeQueryDto,tx4664Request);
        // 3.执行报文处理
        tx4664Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4664Request);
        Tx4664ResDto tx4664ResDto = XmlUtils.toBean(execute, Tx4664ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4664ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4664ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            return ResponseDto.successResp(tx4664ResDto.getTx4664Response());
        }else {
            return ResponseDto.failureResp(tx4664ResDto.getCommonResHead().getCode(), tx4664ResDto.getCommonResHead().getMessage());
        }
    }
}
