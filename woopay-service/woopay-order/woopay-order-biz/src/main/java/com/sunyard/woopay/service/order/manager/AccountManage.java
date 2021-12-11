package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.BookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.order.service.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description:账户中心记账
 * @Auther: li.xiang
 * @create: 2021/12/7
 */
@Slf4j
@Service
@AllArgsConstructor
public class AccountManage {
	@Autowired
	private AccountServiceFeign accountFeign;

	@Autowired
	private CoreFeign coreFeign;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;
	private final OrderLogGalleryService orderLogGalleryService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogAdjustService orderLogAdjustService;
	/**
	 * 支付分账 账户中心记账
	 * @return
	 */
	public void splitBookKeeping(List<OrderLogSplit> bookList,String orderId){
		//todo 通知账户中心分账结果

		//批量更新分账信息 1-已登记、2-分账中、3-已分账、4-分账失败 5-已记账
		orderLogSplitService.updateBatchSplitInfo(bookList,"5");

		//更新支付订单表的订单状态为：1 待分账2 分账中 3 已记账
		OrderLogPay orderLogPay = new OrderLogPay();
		orderLogPay.setSplitStatus("3");
		orderLogPay.setOrderId(orderId);
		orderLogPay.setUpdatedTime(LocalDateTime.now());
		orderLogPayService.updateById(orderLogPay);
	}
	/**
	 * 退款分账 账户中心记账
	 * @return
	 */
	public void refundSplitBookKeeping(List<OrderLogSplit> bookList,String refundId){
		//todo 通知账户中心分账结果

		//批量更新分账信息 1-已登记、2-分账中、3-已分账、4-分账失败 5-已记账
		orderLogSplitService.updateBatchSplitInfo(bookList,"5");

		//更新退款订单表的落账处理状态为：1 待分账 2 分账中 3 已记账
		OrderLogRefund orderLogRefund = new OrderLogRefund();
		orderLogRefund.setChargeOffStatus("3");
		orderLogRefund.setUpdatedTime(LocalDateTime.now());
		orderLogRefundService.updateById(orderLogRefund);
	}
	/**
	 * 放款 账户中心记账
	 * @return
	 */
	public void loanBookKeeping(OrderLogGallery orderLogGallery){
		//todo 通知账户中心分账结果

		//更新放款信息 1 待放款 2 放款中3 已放款4 放款失败 5 已记账
		orderLogGallery.setTrxStatus("5");
		orderLogGallery.setUpdatedTime(LocalDateTime.now());
		orderLogGalleryService.updateById(orderLogGallery);

		//更新支付订单表的订单状态为：1 待垫资、2 垫资中  3 已垫资
		OrderLogPay orderLogPay = new OrderLogPay();
		orderLogPay.setFunderPayStatus("3");
		orderLogPay.setOrderId(orderLogGallery.getOrderId());
		orderLogPay.setUpdatedTime(LocalDateTime.now());
		orderLogPayService.updateById(orderLogPay);
	}

	/**
	 * 调账户中心查询账簿信息
	 * @return
	 */
	public R queryElecBook(OrderLogPay orderLogPay,String orderType){
		BookBatchQueryReqDto reqDto = new BookBatchQueryReqDto();
		List<BookBatchQueryReqDto.ElecBookReqDto> elecBookList = new ArrayList<>();
		//商户账簿信息 01-收款账簿，02-退款备付金账簿，03-营销账簿，04-服务费账簿，05-资金账簿
		elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(ParamResolver.getStr("MCH_TYPE"),orderLogPay.getMerchantId(),orderLogPay.getGalleryId(),"01"));
		elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(ParamResolver.getStr("MCH_TYPE"),orderLogPay.getMerchantId(),orderLogPay.getGalleryId(),"02"));

		if(orderType.equals("00")){ //00-支付 平台
			log.info("查平台信息!");
			R coreResult = coreFeign.getPTDetail();
			if(coreResult.isFail() || coreResult.getData() == null){
				return R.failed("查平台信息失败");
			}
			Map coreOrganInfo = (Map) coreResult.getData();
			//CoreOrganInfo coreOrganInfo =ConvertUtils.convertData(coreResult.getData(),CoreOrganInfo.class);
			log.info("查平台信息出参{}",coreOrganInfo);
			elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(ParamResolver.getStr("CORE_ORGAN_TYPE_P"),coreOrganInfo.get("organId").toString(),orderLogPay.getGalleryId(),"04"));
		}else if(orderType.equals("01")){ //01-退款 资方
			if(orderLogPay.getFunderPayStatus().equals("2")){
				return R.failed("资方放款中，等待资方放款完成后，再进行退款分账！");
			}else if(orderLogPay.getFunderPayStatus().equals("3")){
				elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto("F",orderLogPay.getFunderId(),orderLogPay.getGalleryId(),"05"));
			}
		}

		reqDto.setElecBookReqDtos(elecBookList);
		log.info("调账户中心查询账簿信息入参：{}",reqDto);
		R acctResult = accountFeign.batchQueryElecBook(reqDto);
		if(acctResult.isFail()){
			return acctResult;
		}
		BookBatchQueryRespDto mElecBookDto = ConvertUtils.convertData(acctResult.getData(),BookBatchQueryRespDto.class);
		List<BookBatchQueryRespDto.ElecBookRespDto>  mElecBookList = mElecBookDto.getElecBookRespDtos();
		if(mElecBookList.size()<=0){
			return R.failed("查询商户账簿信息为空！");
		}
		log.info("调账户中心查询账簿信息出参：{}",mElecBookDto);
		return R.ok(mElecBookList);

	}

	/**
	 * 放款 调账户中心查询账簿信息
	 * @return
	 */
	public R queryElecBook(OrderLogPay orderLogPay){
		BookBatchQueryReqDto reqDto = new BookBatchQueryReqDto();
		List<BookBatchQueryReqDto.ElecBookReqDto> elecBookList = new ArrayList<>();
		//商户账簿信息 01-收款账簿
		elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(ParamResolver.getStr("MCH_TYPE"),orderLogPay.getMerchantId(),orderLogPay.getGalleryId(),"01"));
		//商户的资金方 05 资金账簿
		elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto("F",orderLogPay.getFunderId(),orderLogPay.getGalleryId(),"05"));

		reqDto.setElecBookReqDtos(elecBookList);
		log.info("调账户中心查询账簿信息入参：{}",reqDto);
		R acctResult = accountFeign.batchQueryElecBook(reqDto);
		if(acctResult.isFail()){
			return acctResult;
		}
		BookBatchQueryRespDto mElecBookDto = ConvertUtils.convertData(acctResult.getData(),BookBatchQueryRespDto.class);
		List<BookBatchQueryRespDto.ElecBookRespDto>  mElecBookList = mElecBookDto.getElecBookRespDtos();
		if(mElecBookList.size()<=0){
			return R.failed("查询商户账簿信息为空！");
		}
		log.info("调账户中心查询账簿信息出参：{}",mElecBookDto);
		return R.ok(mElecBookList);

	}

}
