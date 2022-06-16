package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.BookQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:支付分账
 * @Auther: li.xiang
 * @create: 2021/12/6
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExecuteRefundSplit {


	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private AccountServiceFeign accountFeign;

	@Autowired
	private ExecutePaySplitDetail executePaySplitDetail;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogAdjustService orderLogAdjustService;

/*	*//**
	 * 	退款分账 总流程
	 * @return
	 *//*
	@Transactional(rollbackFor = {Exception.class} )
	public Map refundSplitDetail(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		log.info("退款分账明细开始");
		//通道余额转账参数列表
		List<OrderLogSplit> gallerySplitList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookSplitList = new ArrayList<>();
		OrderLogSplit funderRefundSplit = null;
		Map splitMap = new HashMap();

		if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
			//退支付放款分账
			refundPaySplit(orderLogPay,orderLogRefund,gallerySplitList,bookSplitList,funderRefundSplit);
			log.info("营销分账-退支付营销");
			createMktFeeSplit(orderLogRefund,gallerySplitList,bookSplitList);
		}else if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
			log.info("营销分账-退还款营销");
			createMktFeeSplit(orderLogRefund,gallerySplitList,bookSplitList);
		}
		splitMap.put("galleryList",gallerySplitList);
		splitMap.put("bookList",bookSplitList);
		splitMap.put("loanSplit",funderRefundSplit);

		return splitMap;
	}*/

/*	*//**
	 * 退支付放款分账
	 * @param orderLogPay
	 * @param orderLogRefund
	 * @param gallerySplitList
	 * @param bookSplitList
	 * @param funderRefundSplit
	 *//*
	public void refundPaySplit(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund, List<OrderLogSplit> gallerySplitList, List<OrderLogSplit> bookSplitList, OrderLogSplit funderRefundSplit){
		//查询支付的账簿信息 冻结账簿+资方账簿
		R mchResult = accountManage.queryElecBook(orderLogPay, OrderTypeEnum.REFUND.getCode());//退款
		if (mchResult.isFail()) {
			throw new OrderException("调账户中心查询账簿信息返回结果：{}",mchResult.getMsg());
		}
		List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>) mchResult.getData();
		BookBatchQueryRespDto.ElecBookRespDto freeAcctElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto funderElecBook = null;
		for (BookBatchQueryRespDto.ElecBookRespDto elecBook : mElecBookList) {
			switch (elecBook.getBookType()) {
				case "06": //商户冻结账户
					freeAcctElecBook = elecBook;
					break;
				case "05"://资方账簿
					funderElecBook = elecBook;
				default:
			}
		}
		//若已分账则需等待资方分账 退垫资金额 商户在途账户-》资金方账户
		if (funderElecBook != null ) {
			OrderLogSplit fundSplit = executePaySplitDetail.splitCreate(SplitTypeEnum.REFUND_FUN.getCode(), orderLogPay.getFunderPayAmt(), orderLogRefund.getRefundId(), freeAcctElecBook, funderElecBook);
			gallerySplitList.add(fundSplit);
			bookSplitList.add(fundSplit);
			funderRefundSplit = fundSplit;
		}
	}*/

/*
	*/
/**
	 * 营销退款分账
	 * @param orderLogRefund
	 * @param gallerySplitList
	 * @param bookSplitList
	 *//*

	public void createMktFeeSplit(OrderLogRefund orderLogRefund, List<OrderLogSplit> gallerySplitList, List<OrderLogSplit> bookSplitList){
		//根据订单号查询订单调整表
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("order_id",orderLogRefund.getRefundOriOrderId());
		List<OrderLogAdjust> list = orderLogAdjustService.list(wrapper);
		if(list == null){
			log.info("该订单号【{}】无对应的订单调整信息！",orderLogRefund.getRefundOriOrderId());
			return;
		}
		//查询营销付款账户
		BookQueryRespDto pyerElecBook  = new BookQueryRespDto();
		if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
			//查询营销付款账户
			BookQueryReqDto bookQueryReqDto = new BookQueryReqDto();
			bookQueryReqDto.setBlngSrcId(orderLogRefund.getMerchantId());
			bookQueryReqDto.setBookType(AcctBookTypeEnum.REFUND_PRE_BOOK.getCode());
			log.info("营销查询付款账户信息入参：{}",bookQueryReqDto);
			R<BookQueryRespDto> mchResult = accountFeign.findElecBook(bookQueryReqDto, SecurityConstants.FROM_IN);
			log.info("营销查询付款账户信息出参：{}",mchResult);
			if(mchResult.isFail()){
				throw new OrderException(mchResult.getMsg());
			}
			pyerElecBook = mchResult.getData();
		}
		for (OrderLogAdjust orderLogAdjust: list){
			//查询原分账流水
			QueryWrapper splitWrapper = new QueryWrapper();
			splitWrapper.eq("order_id",orderLogAdjust.getOrderId());
			splitWrapper.eq("adjust_id",orderLogAdjust.getAdjustId());
			OrderLogSplit oriOrderLogSplit = orderLogSplitService.getOne(splitWrapper);
			if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
				pyerElecBook.setBlngSrcId(oriOrderLogSplit.getPyeeId());
				pyerElecBook.setBlngSrcTp(oriOrderLogSplit.getPyeeSrcTp());
				pyerElecBook.setBookNo(oriOrderLogSplit.getPyeeBookNo());
				pyerElecBook.setAcctNo(oriOrderLogSplit.getPyeeAcctNo());
				pyerElecBook.setAcctName(oriOrderLogSplit.getPyeeName());
				pyerElecBook.setOutUserId(oriOrderLogSplit.getPyeeOutAcctNo());
			}
			OrderLogSplit mktSplit = new OrderLogSplit();
			mktSplit.setSplitId(sequence.nextNo());
			mktSplit.setOrderId(orderLogRefund.getRefundId());
			mktSplit.setAdjustId(orderLogAdjust.getAdjustId());
			mktSplit.setSplitAmt(orderLogAdjust.getAdjustAmt());
			mktSplit.setSplitType(SplitTypeEnum.REFUND_MARK.getCode());//营销放款
			mktSplit.setPyerSrcTp(pyerElecBook.getBlngSrcTp());
			mktSplit.setPyerId(pyerElecBook.getBlngSrcId());
			mktSplit.setPyerBookNo(pyerElecBook.getBookNo());
			mktSplit.setPyerAcctNo(pyerElecBook.getAcctNo());
			mktSplit.setPyerName(pyerElecBook.getAcctName());
			mktSplit.setPyerOutAcctNo(pyerElecBook.getOutUserId());
			mktSplit.setPyeeSrcTp(oriOrderLogSplit.getPyerSrcTp());
			mktSplit.setPyeeId(oriOrderLogSplit.getPyerId());
			mktSplit.setPyeeAcctNo(oriOrderLogSplit.getPyerAcctNo());
			mktSplit.setPyeeName(oriOrderLogSplit.getPyerName());
			mktSplit.setPyeeBookNo(oriOrderLogSplit.getPyerBookNo());
			mktSplit.setPyeeOutAcctNo(oriOrderLogSplit.getPyerOutAcctNo());
			if(mktSplit.getSplitAmt().compareTo(BigDecimal.ZERO)<=0){
				mktSplit.setSplitStatus(SplitStatusEnum.ACCT_SUCCESS.getCode());
			}else if(mktSplit.getPyeeSrcTp().equals(mktSplit.getPyerSrcTp())){
				mktSplit.setSplitStatus(SplitStatusEnum.SPLIT_SUCCESS.getCode());
				bookSplitList.add(mktSplit);
			}else{
				mktSplit.setSplitStatus(SplitStatusEnum.WAIT_SPLIT.getCode());
				gallerySplitList.add(mktSplit);
				bookSplitList.add(mktSplit);
			}
			log.info("登记分账信息表-营销分账实体参数：{}",mktSplit);
			if(!orderLogSplitService.saveInfo(mktSplit)){
				throw new OrderException("登记营销分账信息失败");
			}
		}
	}
*/


}
