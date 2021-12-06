package com.sunyard.woopay.service.channel.cpcn.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.XmlUtils;
import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.response.*;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import com.sunyard.woopay.service.channel.dto.request.*;
import com.sunyard.woopay.service.channel.dto.response.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import payment.api.tx.aggregate.*;
import payment.api.tx.foundationaccount.Tx4695Request;
import payment.api.tx.statement.Tx1850Request;

import java.util.ArrayList;

/**
 * @ClassName OrderManager
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.manager
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/23 20:08
 * @Version: V1.0
 */
@Service
@Slf4j
public class OrderManager {

    @Autowired
    private TxnSendService txnSendService;

    @Autowired
    private WoopayConfig woopayConfig;


    /*public R payApi(PayApiDto payApiDto) throws Exception {
        // 2.创建交易请求对象
        Tx5011Request tx5011Request = new Tx5011Request();
        BeanUtils.copyProperties(payApiDto,tx5011Request);
		ArrayList<SplitItem> list = payApiDto.getSplitItemsList();
		ArrayList<payment.api.vo.SplitItem> imageInfoList = new ArrayList<>();
		for (int i = 0; i <list.size() ; i++) {
			payment.api.vo.SplitItem splitItem = new payment.api.vo.SplitItem();
			SplitItem splitItem1 = list.get(i);
			BeanUtils.copyProperties(splitItem1,splitItem);
			imageInfoList.add(splitItem);
			log.info("imageInfo信息:{}", JSONUtil.toJsonStr(imageInfoList));
		}
		tx5011Request.setSplitItemsList(imageInfoList);
        // 3.执行报文处理
        tx5011Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx5011Request);
        Tx5011ResDto tx5011ResDto = XmlUtils.toBean(execute, Tx5011ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx5011ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx5011ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            PayApiResDto payApiResDto = new PayApiResDto();
            BeanUtils.copyProperties(tx5011ResDto.getTx5011Response(),payApiResDto);
            return R.ok(payApiResDto);
        } else {
            return R.failed(tx5011ResDto.getCommonResHead().getMessage());
        }
    }

    public R orderColse(OrderColseDto orderColseDto) throws Exception {

        // 2.创建交易请求对象
        Tx5014Request tx5014Request = new Tx5014Request();
        BeanUtils.copyProperties(orderColseDto, tx5014Request);
        // 3.执行报文处理
        tx5014Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx5014Request);
        Tx5014ResDto tx5014ResDto = XmlUtils.toBean(execute, Tx5014ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx5014ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx5014ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            OrderColseResDto orderColseResDto = new OrderColseResDto();
            BeanUtils.copyProperties(tx5014ResDto.getTx5014Response(),orderColseResDto);
            return R.ok(orderColseResDto);
        } else {
            return R.failed(tx5014ResDto.getCommonResHead().getMessage());
        }
    }

    public R quickPaymentConf(QuickPaymentConfDto quickPaymentConfDto) throws Exception {

        // 2.创建交易请求对象
        Tx5015Request tx5015Request = new Tx5015Request();
        BeanUtils.copyProperties(quickPaymentConfDto, tx5015Request);
        // 3.执行报文处理
        tx5015Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx5015Request);
        Tx5015ResDto tx5015ResDto = XmlUtils.toBean(execute, Tx5015ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx5015ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx5015ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            QuickPaymentConfResDto quickPaymentConfResDto = new QuickPaymentConfResDto();
            BeanUtils.copyProperties(tx5015ResDto.getTx5015Response(),quickPaymentConfResDto);
            return R.ok(quickPaymentConfResDto);
        } else {
            return R.failed(tx5015ResDto.getCommonResHead().getMessage());
        }
    }

    public R payQuery(PayQueryDto payQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx5016Request tx5016Request = new Tx5016Request();
        BeanUtils.copyProperties(payQueryDto, tx5016Request);
        // 3.执行报文处理
        tx5016Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx5016Request);
        Tx5016ResDto tx5016ResDto = XmlUtils.toBean(execute, Tx5016ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx5016ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx5016ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            PayQueryResDto payQueryResDto = new PayQueryResDto();
            BeanUtils.copyProperties(tx5016ResDto.getTx5016Response(),payQueryResDto);
            return R.ok(payQueryResDto);
        } else {
            return R.failed(tx5016ResDto.getCommonResHead().getMessage());
        }
    }

    public R refund(RefundDto refundDto) throws Exception {

        // 2.创建交易请求对象
        Tx5021Request tx5021Request = new Tx5021Request();
        BeanUtils.copyProperties(refundDto, tx5021Request);
		ArrayList<SplitItem> list = refundDto.getSplitItemsList();
		ArrayList<payment.api.vo.SplitItem> imageInfoList = new ArrayList<>();
		for (int i = 0; i <list.size() ; i++) {
			payment.api.vo.SplitItem splitItem = new payment.api.vo.SplitItem();
			SplitItem splitItem1 = list.get(i);
			BeanUtils.copyProperties(splitItem1,splitItem);
			imageInfoList.add(splitItem);
			log.info("imageInfo信息:{}", JSONUtil.toJsonStr(imageInfoList));
		}
		tx5021Request.setSplitItemsList(imageInfoList);
        // 3.执行报文处理
        tx5021Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx5021Request);
        Tx5021ResDto tx5021ResDto = XmlUtils.toBean(execute, Tx5021ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx5021ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx5021ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            RefundResDto refundResDto = new RefundResDto();
            BeanUtils.copyProperties(tx5021ResDto.getTx5021Response(), refundResDto);
            return R.ok(refundResDto);
        } else {
            return R.failed(tx5021ResDto.getCommonResHead().getMessage());
        }
    }

    public R refundQuery(RefundQueryDto refundQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx5026Request tx5026Request = new Tx5026Request();
        BeanUtils.copyProperties(refundQueryDto, tx5026Request);
        // 3.执行报文处理
        tx5026Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx5026Request);
        Tx5026ResDto tx5026ResDto = XmlUtils.toBean(execute, Tx5026ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx5026ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx5026ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            RefundQueryResDto refundQueryResDto = new RefundQueryResDto();
            BeanUtils.copyProperties(tx5026ResDto.getTx5026Response(),refundQueryResDto);
            return R.ok(refundQueryResDto);
        } else {
            return R.failed(tx5026ResDto.getCommonResHead().getMessage());
        }
    }

    public R delayAccount(DelayAccountDto delayAccountDto) throws Exception {

        // 2.创建交易请求对象
        Tx5031Request tx5031Request = new Tx5031Request();
        BeanUtils.copyProperties(delayAccountDto, tx5031Request);
		ArrayList<SplitItem> list = delayAccountDto.getSplitItemsList();
		ArrayList<payment.api.vo.SplitItem> imageInfoList = new ArrayList<>();
		for (int i = 0; i <list.size() ; i++) {
			payment.api.vo.SplitItem splitItem = new payment.api.vo.SplitItem();
			SplitItem splitItem1 = list.get(i);
			BeanUtils.copyProperties(splitItem1,splitItem);
			imageInfoList.add(splitItem);
			log.info("imageInfo信息:{}", JSONUtil.toJsonStr(imageInfoList));
		}
		tx5031Request.setSplitItemsList(imageInfoList);
        // 3.执行报文处理
        tx5031Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx5031Request);
        Tx5031ResDto tx5031ResDto = XmlUtils.toBean(execute, Tx5031ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx5031ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx5031ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            DelayAccountResDto delayAccountResDto = new DelayAccountResDto();
            BeanUtils.copyProperties(tx5031ResDto.getTx5031Response(),delayAccountResDto);
            return R.ok(delayAccountResDto);
        } else {
            return R.failed(tx5031ResDto.getCommonResHead().getMessage());
        }
    }

    public R delayAccountQuery(DelayAccountQueryDto delayAccountQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx5036Request tx5036Request = new Tx5036Request();
        BeanUtils.copyProperties(delayAccountQueryDto, tx5036Request);
        // 3.执行报文处理
        tx5036Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx5036Request);
        Tx5036ResDto tx5036ResDto = XmlUtils.toBean(execute, Tx5036ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx5036ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx5036ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            DelayAccountQueryResDto delayAccountQueryResDto = new DelayAccountQueryResDto();
            BeanUtils.copyProperties(tx5036ResDto.getTx5036Response(),delayAccountQueryResDto);
			ArrayList<SplitItem> sourceSplitItems = new ArrayList<>();
			ArrayList<payment.api.vo.SplitItem> list = tx5036ResDto.getTx5036Response().getSourceSplitItems();
			for (int i = 0; i <list.size(); i++) {
				SplitItem splitItem = new SplitItem();
				payment.api.vo.SplitItem splitItem1 = list.get(i);
				BeanUtils.copyProperties(splitItem1, splitItem);
				sourceSplitItems.add(splitItem);
			}
			delayAccountQueryResDto.setSourceSplitItems(sourceSplitItems);
			return R.ok(delayAccountQueryResDto);
        } else {
            return R.failed(tx5036ResDto.getCommonResHead().getMessage());
        }
    }

    public R userTradePermQuery(UserTradePermQueryDto userTradePermQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4695Request tx4695Request = new Tx4695Request();
        BeanUtils.copyProperties(userTradePermQueryDto, tx4695Request);
        // 3.执行报文处理
        tx4695Request.process();
        String execute = txnSendService.execute(woopayConfig.getInterfaceII(), tx4695Request);
        Tx4695ResDto tx4695ResDto = XmlUtils.toBean(execute, Tx4695ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx4695ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx4695ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            UserTradePermQueryResDto userTradePermQueryResDto = new UserTradePermQueryResDto();
            BeanUtils.copyProperties(tx4695ResDto.getTx4695Response(),userTradePermQueryResDto);
			ArrayList<AuthTypeItem> authTypeItemList = new ArrayList<>();
			ArrayList<payment.api.vo.AuthTypeItem> list = tx4695ResDto.getTx4695Response().getAuthTypeItemList();
			for (int i = 0; i < list.size(); i++) {
				AuthTypeItem authTypeItem = new AuthTypeItem();
				payment.api.vo.AuthTypeItem authTypeItem1 = list.get(i);
				BeanUtils.copyProperties(authTypeItem1, authTypeItem);
				authTypeItemList.add(authTypeItem);
			}
			userTradePermQueryResDto.setAuthTypeItemList(authTypeItemList);
			return R.ok(userTradePermQueryResDto);
        } else {
            return R.failed(tx4695ResDto.getCommonResHead().getMessage());
        }
    }

    public R statementDownload(StatementDownloadDto statementDownloadDto) throws Exception {

        // 2.创建交易请求对象
        Tx1850Request txRequest = new Tx1850Request();
        BeanUtils.copyProperties(statementDownloadDto, txRequest);
        // 3.执行报文处理
        txRequest.process();
        String execute = txnSendService.execute(woopayConfig.getInterface4File(), txRequest);
        Tx1850ResDto tx1850ResDto = XmlUtils.toBean(execute, Tx1850ResDto.class);
        log.info("解析应答数据：{}", JSONObject.toJSON(tx1850ResDto));
        ResponseDto responseDto = ComDeal.resDeal(tx1850ResDto.getCommonResHead());
        if(responseDto.isSuccess()){
            StatementDownloadResDto statementDownloadResDto = new StatementDownloadResDto();
            BeanUtils.copyProperties(tx1850ResDto.getTx1850Response(),statementDownloadResDto);
            return R.ok(statementDownloadResDto);
        } else {
            return R.failed(tx1850ResDto.getCommonResHead().getMessage());
        }
    }*/
}
