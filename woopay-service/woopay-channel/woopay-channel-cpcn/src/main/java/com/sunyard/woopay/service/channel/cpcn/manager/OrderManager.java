package com.sunyard.woopay.service.channel.cpcn.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import com.sunyard.woopay.service.channel.cpcn.service.TxnSendService;
import com.sunyard.woopay.service.channel.cpcn.tools.CpcnResultTool;
import com.sunyard.woopay.service.channel.dto.request.*;
import com.sunyard.woopay.service.channel.dto.response.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import payment.api.tx.aggregate.*;
import payment.api.tx.foundationaccount.Tx4695Request;
import payment.api.tx.foundationaccount.Tx4695Response;
import payment.api.tx.statement.Tx1850Request;
import payment.api.tx.statement.Tx1850Response;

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


    public R<PayApiResDto> payApi(PayApiDto payApiDto) throws Exception {
        // 2.创建交易请求对象
        Tx5011Request tx5011Request = new Tx5011Request();
        BeanUtils.copyProperties(payApiDto,tx5011Request);
        if(payApiDto.getSplitItemsList()!= null && payApiDto.getSplitItemsList().size() > 0) {
			ArrayList<SplitItem> list = payApiDto.getSplitItemsList();
			ArrayList<payment.api.vo.SplitItem> imageInfoList = new ArrayList<>();
			for (int i = 0; i < list.size(); i++) {
				payment.api.vo.SplitItem splitItem = new payment.api.vo.SplitItem();
				SplitItem splitItem1 = list.get(i);
				BeanUtils.copyProperties(splitItem1, splitItem);
				imageInfoList.add(splitItem);
				log.info("imageInfo信息:{}", JSONUtil.toJsonStr(imageInfoList));
			}
			tx5011Request.setSplitItemsList(imageInfoList);
		}
		tx5011Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx5011Request);
        Tx5011Response tx5011ResDto = new Tx5011Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx5011ResDto.getCode(),tx5011ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx5011ResDto)) {
            PayApiResDto payApiResDto = new PayApiResDto();
            BeanUtils.copyProperties(tx5011ResDto,payApiResDto);
            return R.ok(payApiResDto);
        } else {
            return R.failed(tx5011ResDto.getMessage());
        }
    }

    public R<OrderColseResDto> orderColse(OrderColseDto orderColseDto) throws Exception {

        // 2.创建交易请求对象
        Tx5014Request tx5014Request = new Tx5014Request();
        BeanUtils.copyProperties(orderColseDto, tx5014Request);
		tx5014Request.setInstitutionID(woopayConfig.getInstitutionID());
		//发送报文并获取响应信息
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx5014Request);
        Tx5014Response tx5014ResDto = new Tx5014Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx5014ResDto.getCode(),tx5014ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx5014ResDto)) {
            OrderColseResDto orderColseResDto = new OrderColseResDto();
            BeanUtils.copyProperties(tx5014ResDto,orderColseResDto);
            return R.ok(orderColseResDto);
        } else {
            return R.failed(tx5014ResDto.getMessage());
        }
    }

    public R<QuickPaymentConfResDto> quickPaymentConf(QuickPaymentConfDto quickPaymentConfDto) throws Exception {

        // 2.创建交易请求对象
        Tx5015Request tx5015Request = new Tx5015Request();
        BeanUtils.copyProperties(quickPaymentConfDto, tx5015Request);
		tx5015Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx5015Request);
        Tx5015Response tx5015ResDto = new Tx5015Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx5015ResDto.getCode(),tx5015ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx5015ResDto)) {
            QuickPaymentConfResDto quickPaymentConfResDto = new QuickPaymentConfResDto();
            BeanUtils.copyProperties(tx5015ResDto,quickPaymentConfResDto);
            return R.ok(quickPaymentConfResDto);
        } else {
            return R.failed(tx5015ResDto.getMessage());
        }
    }

    public R<PayQueryResDto> payQuery(PayQueryDto payQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx5016Request tx5016Request = new Tx5016Request();
        BeanUtils.copyProperties(payQueryDto, tx5016Request);
		tx5016Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx5016Request);
        Tx5016Response tx5016ResDto = new Tx5016Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx5016ResDto.getCode(),tx5016ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx5016ResDto)) {
            PayQueryResDto payQueryResDto = new PayQueryResDto();
            BeanUtils.copyProperties(tx5016ResDto,payQueryResDto);
            return R.ok(payQueryResDto);
        } else {
            return R.failed(tx5016ResDto.getMessage());
        }
    }

    public R<RefundResDto> refund(RefundDto refundDto) throws Exception {

        // 2.创建交易请求对象
        Tx5021Request tx5021Request = new Tx5021Request();
        BeanUtils.copyProperties(refundDto, tx5021Request);
        if(refundDto.getSplitItemsList() != null && refundDto.getSplitItemsList().size()>0) {
			ArrayList<SplitItem> list = refundDto.getSplitItemsList();
			ArrayList<payment.api.vo.SplitItem> imageInfoList = new ArrayList<>();
			for (int i = 0; i < list.size(); i++) {
				payment.api.vo.SplitItem splitItem = new payment.api.vo.SplitItem();
				SplitItem splitItem1 = list.get(i);
				BeanUtils.copyProperties(splitItem1, splitItem);
				imageInfoList.add(splitItem);
				log.info("imageInfo信息:{}", JSONUtil.toJsonStr(imageInfoList));
			}
			tx5021Request.setSplitItemsList(imageInfoList);
		}
		tx5021Request.setInstitutionID(woopayConfig.getInstitutionID());
		//设置退款方式为原路返回,20=原路退款
		tx5021Request.setRefundWay("20");
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx5021Request);
        Tx5021Response tx5021ResDto = new Tx5021Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx5021ResDto.getCode(),tx5021ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx5021ResDto)) {
            RefundResDto refundResDto = new RefundResDto();
            BeanUtils.copyProperties(tx5021ResDto, refundResDto);
            return R.ok(refundResDto);
        } else {
            return R.failed(tx5021ResDto.getMessage());
        }
    }

    public R<RefundQueryResDto> refundQuery(RefundQueryDto refundQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx5026Request tx5026Request = new Tx5026Request();
        BeanUtils.copyProperties(refundQueryDto, tx5026Request);
		tx5026Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx5026Request);
        Tx5026Response tx5026ResDto = new Tx5026Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx5026ResDto.getCode(),tx5026ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx5026ResDto)) {
            RefundQueryResDto refundQueryResDto = new RefundQueryResDto();
            BeanUtils.copyProperties(tx5026ResDto,refundQueryResDto);
            return R.ok(refundQueryResDto);
        } else {
            return R.failed(tx5026ResDto.getMessage());
        }
    }

    public R<DelayAccountResDto> delayAccount(DelayAccountDto delayAccountDto) throws Exception {

        // 2.创建交易请求对象
        Tx5031Request tx5031Request = new Tx5031Request();
        BeanUtils.copyProperties(delayAccountDto, tx5031Request);
		if(delayAccountDto.getSplitItemsList() != null && delayAccountDto.getSplitItemsList().size()>0) {
			ArrayList<SplitItem> list = delayAccountDto.getSplitItemsList();
			ArrayList<payment.api.vo.SplitItem> imageInfoList = new ArrayList<>();
			for (int i = 0; i < list.size(); i++) {
				payment.api.vo.SplitItem splitItem = new payment.api.vo.SplitItem();
				SplitItem splitItem1 = list.get(i);
				BeanUtils.copyProperties(splitItem1, splitItem);
				imageInfoList.add(splitItem);
				log.info("imageInfo信息:{}", JSONUtil.toJsonStr(imageInfoList));
			}
			tx5031Request.setSplitItemsList(imageInfoList);
		}
		tx5031Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx5031Request);
        Tx5031Response tx5031ResDto = new Tx5031Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx5031ResDto.getCode(),tx5031ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx5031ResDto)) {
            DelayAccountResDto delayAccountResDto = new DelayAccountResDto();
            BeanUtils.copyProperties(tx5031ResDto,delayAccountResDto);
            return R.ok(delayAccountResDto);
        } else {
            return R.failed(tx5031ResDto.getMessage());
        }
    }

    public R<DelayAccountQueryResDto> delayAccountQuery(DelayAccountQueryDto delayAccountQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx5036Request tx5036Request = new Tx5036Request();
        BeanUtils.copyProperties(delayAccountQueryDto, tx5036Request);
		tx5036Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx5036Request);
        Tx5036Response tx5036ResDto = new Tx5036Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx5036ResDto.getCode(),tx5036ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx5036ResDto)) {
            DelayAccountQueryResDto delayAccountQueryResDto = new DelayAccountQueryResDto();
            BeanUtils.copyProperties(tx5036ResDto,delayAccountQueryResDto);
			if(tx5036ResDto.getSourceSplitItems() != null && tx5036ResDto.getSourceSplitItems().size()>0) {
				ArrayList<SplitItem> sourceSplitItems = new ArrayList<>();
				ArrayList<payment.api.vo.SplitItem> list = tx5036ResDto.getSourceSplitItems();
				for (int i = 0; i < list.size(); i++) {
					SplitItem splitItem = new SplitItem();
					payment.api.vo.SplitItem splitItem1 = list.get(i);
					BeanUtils.copyProperties(splitItem1, splitItem);
					sourceSplitItems.add(splitItem);
				}
				delayAccountQueryResDto.setSourceSplitItems(sourceSplitItems);
			}
			return R.ok(delayAccountQueryResDto);
        } else {
            return R.failed(tx5036ResDto.getMessage());
        }
    }

    public R<UserTradePermQueryResDto> userTradePermQuery(UserTradePermQueryDto userTradePermQueryDto) throws Exception {

        // 2.创建交易请求对象
        Tx4695Request tx4695Request = new Tx4695Request();
        BeanUtils.copyProperties(userTradePermQueryDto, tx4695Request);
		tx4695Request.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterfaceII(), tx4695Request);
        Tx4695Response tx4695ResDto = new Tx4695Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx4695ResDto.getCode(),tx4695ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx4695ResDto)) {
            UserTradePermQueryResDto userTradePermQueryResDto = new UserTradePermQueryResDto();
            BeanUtils.copyProperties(tx4695ResDto,userTradePermQueryResDto);
			if(tx4695ResDto.getAuthTypeItemList() != null && tx4695ResDto.getAuthTypeItemList().size()>0) {
				ArrayList<AuthTypeItem> authTypeItemList = new ArrayList<>();
				ArrayList<payment.api.vo.AuthTypeItem> list = tx4695ResDto.getAuthTypeItemList();
				for (int i = 0; i < list.size(); i++) {
					AuthTypeItem authTypeItem = new AuthTypeItem();
					payment.api.vo.AuthTypeItem authTypeItem1 = list.get(i);
					BeanUtils.copyProperties(authTypeItem1, authTypeItem);
					authTypeItemList.add(authTypeItem);
				}
				userTradePermQueryResDto.setAuthTypeItemList(authTypeItemList);
			}
			return R.ok(userTradePermQueryResDto);
        } else {
            return R.failed(tx4695ResDto.getMessage());
        }
    }

    public R<StatementDownloadResDto> statementDownload(StatementDownloadDto statementDownloadDto) throws Exception {

        // 2.创建交易请求对象
        Tx1850Request txRequest = new Tx1850Request();
        BeanUtils.copyProperties(statementDownloadDto, txRequest);
		txRequest.setInstitutionID(woopayConfig.getInstitutionID());
		InteractionDto result = txnSendService.execute(woopayConfig.getInterface4File(), txRequest);
        Tx1850Response tx1850ResDto = new Tx1850Response(result.getMessage(),result.getSignature());
		log.info("解析应答数据:Code={}, plaintext={}",tx1850ResDto.getCode(),tx1850ResDto.getResponsePlainText());
		if (CpcnResultTool.isSuccess(tx1850ResDto)) {
            StatementDownloadResDto statementDownloadResDto = new StatementDownloadResDto();
            BeanUtils.copyProperties(tx1850ResDto,statementDownloadResDto);
            return R.ok(statementDownloadResDto);
        } else {
            return R.failed(tx1850ResDto.getMessage());
        }
    }
}
