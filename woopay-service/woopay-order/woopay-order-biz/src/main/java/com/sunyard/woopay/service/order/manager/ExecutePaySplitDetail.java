package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.service.order.account.mananger.OpenElecBookManager;
import com.sunyard.woopay.service.order.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.order.dto.acct.BookBatchQueryRespDto;
import com.sunyard.woopay.service.order.dto.acct.BookQueryReqDto;
import com.sunyard.woopay.service.order.dto.acct.BookQueryRespDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/18
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExecutePaySplitDetail {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

//	@Autowired
//	private AccountServiceFeign accountFeign;
	@Autowired
	private OpenElecBookManager openElecBookManager;

	@Autowired
	private AccountManage accountManage;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;
	private final OrderLogAdjustService orderLogAdjustService;

	/**
	 * 分账详细流程
	 * @param ordPay
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public R splitAcctDetail(OrderLogPay ordPay){
		//通道余额转账参数列表
		List<OrderLogSplit> galleryList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookList = new ArrayList<>();
		List<OrderLogSplit> splitList = new ArrayList<>();
		Map splitMap = new HashMap();
		//更新订单表分账状态为：分账中
		if(!orderLogPayService.updateSplitStatus(ordPay.getOrderId(),SplitStatusEnum.SPLITING.getCode())){
			log.info("更新订单号：【{}】的分账状态为分账中时，更新失败",ordPay.getOrderId());
			throw new OrderException("更新订单分账状态失败");
		}
		//分期付时：需分平台服务费和退款备付金
		if(BizTypeEnum.STAGE.getCode().equals(ordPay.getBizType())) {
			splitList = stagePaySplit(ordPay);
		}
		log.info("营销分账-支持支付和还款营销");
		List<OrderLogSplit> list = createMktFeeSplit(ordPay);
		list.addAll(splitList);
		//遍历分账流水表，判断那些需要通道转账，那些需要账户中心记账
		if(list !=null && list.size()>0){
			for(OrderLogSplit orderLogSplit : list){
				if (SplitStatusEnum.WAIT_SPLIT.getCode().equals(orderLogSplit.getSplitStatus())) {
					galleryList.add(orderLogSplit);
					bookList.add(orderLogSplit);
				}else if(SplitStatusEnum.SPLIT_SUCCESS.getCode().equals(orderLogSplit.getSplitStatus())){
					bookList.add(orderLogSplit);
				}
			}
		}
		splitMap.put("galleryList",galleryList);
		splitMap.put("bookList",bookList);
		return R.ok(splitMap);
	}

	/**
	 * 分期付分账
	 * @param ordPay
	 * @return
	 */
	public List<OrderLogSplit> stagePaySplit(OrderLogPay ordPay){
		List<OrderLogSplit> splitList = new ArrayList<>();
		log.info("查询支付的账簿信息 收款账簿，平台服务费账簿");
		R mchResult = accountManage.queryElecBook(ordPay, OrderTypeEnum.PAY.getCode());
		if(mchResult.isFail()){
			log.info("查询商户的账簿信息失败,失败原因：{}",mchResult.getMsg());
			throw new OrderException(mchResult.getMsg());
		}
		List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>) mchResult.getData();
		log.info("查询商户的账簿信息返回结果：{}",mchResult.getData());

		BookBatchQueryRespDto.ElecBookRespDto mchAcctElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		//BookBatchQueryRespDto.ElecBookRespDto mchRefundElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto platElecBookList = new BookBatchQueryRespDto.ElecBookRespDto();
		for (BookBatchQueryRespDto.ElecBookRespDto elecBook : mElecBookList){
			switch (elecBook.getBookType()) {
				case "07": //商户在途账户
					mchAcctElecBook = elecBook;
					break;
			/*	case "02"://商户退款备付金
					mchRefundElecBook = elecBook;
					break;*/
				case "04"://平台服务费账簿
					platElecBookList = elecBook;
					break;
				default:
			}
		}
		log.info("分平台服务费:商户收款户->平台服务费");
		OrderLogSplit platSplit = splitCreate(SplitTypeEnum.PLATFORM.getCode(), ordPay.getPlatFeeAmt(), ordPay.getOrderId(), mchAcctElecBook, platElecBookList);
		splitList.add(platSplit);

/*		log.info("分退款备付金:商户收款户->退款备付金");
		OrderLogSplit refundSplit = splitCreate(SplitTypeEnum.MCH_REFUND_COVER.getCode(), ordPay.getRefundPreAmt(), ordPay.getOrderId(), mchAcctElecBook, mchRefundElecBook);
		splitList.add(refundSplit);*/
		return splitList;
	}

	/**
	 * 分账登记
	 * @param pyerElecBook
	 * @param pyeeElecBook
	 * @return
	 */
	public OrderLogSplit splitCreate(String splitType, BigDecimal splitAmt, String orderId, BookBatchQueryRespDto.ElecBookRespDto pyerElecBook, BookBatchQueryRespDto.ElecBookRespDto pyeeElecBook){
		//登记分账信息表
		OrderLogSplit orderLogSplit = new OrderLogSplit();
		orderLogSplit.setSplitId(sequence.nextNo());
		orderLogSplit.setOrderId(orderId);//订单号
		orderLogSplit.setSplitType(splitType);
		orderLogSplit.setSplitAmt(splitAmt);//分账金额
		orderLogSplit.setPyerSrcTp(pyerElecBook.getBlngSrcTp());
		orderLogSplit.setPyerId(pyerElecBook.getBlngSrcId());
		orderLogSplit.setPyerAcctNo(pyerElecBook.getAcctNo());
		orderLogSplit.setPyerName(pyerElecBook.getAcctName());
		orderLogSplit.setPyerBookNo(pyerElecBook.getBookNo());
		orderLogSplit.setPyerOutAcctNo(pyerElecBook.getOutUserId());
		orderLogSplit.setPyeeSrcTp(pyeeElecBook.getBlngSrcTp());
		orderLogSplit.setPyeeId(pyeeElecBook.getBlngSrcId());
		orderLogSplit.setPyeeAcctNo(pyeeElecBook.getAcctNo());
		orderLogSplit.setPyeeName(pyeeElecBook.getAcctName());
		orderLogSplit.setPyeeOutAcctNo(pyeeElecBook.getOutUserId());
		orderLogSplit.setPyeeBookNo(pyeeElecBook.getBookNo());
		orderLogSplit.setSplitStatus(SplitStatusEnum.WAIT_SPLIT.getCode());
		if(orderLogSplit.getPyeeSrcTp().equals(orderLogSplit.getPyerSrcTp())){
			orderLogSplit.setSplitStatus(SplitStatusEnum.SPLIT_SUCCESS.getCode());
		}
		if(orderLogSplit.getSplitAmt().compareTo(BigDecimal.ZERO)<=0){
			orderLogSplit.setSplitStatus(SplitStatusEnum.ACCT_SUCCESS.getCode());
		}
		boolean flag = orderLogSplitService.saveInfo(orderLogSplit);
		if(!flag){
			log.info("登记分账流水信息失败！");
			throw new OrderException("登记分账流水信息失败");
		}
		return orderLogSplit;
	}

	/**
	 * 营销支付分账
	 * @param ordPay
	 * @return
	 */
	public List<OrderLogSplit> createMktFeeSplit(OrderLogPay ordPay){
		List<OrderLogSplit> mktSplitList = new ArrayList<>();
		//根据订单号查询订单调整表
		List<OrderLogAdjust> list = orderLogAdjustService.getByOrderIdAndStatus(ordPay.getOrderId(),AdjustAcctStatusEnum.ADJUSTED.getCode());
		//List<OrderLogAdjust> list = orderLogAdjustService.list(wrapper);
		if(list == null){
			log.info("该订单号【{}】无对应的订单调整信息！",ordPay.getOrderId());
			return null;
		}
		log.info("根据订单号查询订单调整表返回结果：{}",list);
		//查询营销收款账户
		BookQueryReqDto bookQueryReqDto = new BookQueryReqDto();
		if(BizTypeEnum.REPAY.getCode().equals(ordPay.getBizType())){
			bookQueryReqDto.setBlngSrcId(ordPay.getFunderId());
			bookQueryReqDto.setBookType(AcctBookTypeEnum.FUNDER_BOOK.getCode());
		}else{
			bookQueryReqDto.setBlngSrcId(ordPay.getMerchantId());
			bookQueryReqDto.setBookType(AcctBookTypeEnum.PEND_BOOK.getCode());
		}
		log.info("营销查询付款账户信息入参：{}",bookQueryReqDto);
//		R<BookQueryRespDto> mchResult = accountFeign.findElecBook(bookQueryReqDto, SecurityConstants.FROM_IN);
		R<BookQueryRespDto> mchResult= openElecBookManager.findElecBook(bookQueryReqDto);
		log.info("营销查询付款账户信息出参：{}",mchResult);
		if(mchResult.isFail()){
			throw new OrderException(mchResult.getMsg());
		}
		BookQueryRespDto pyeeElecBook = mchResult.getData();

		for (OrderLogAdjust orderLogAdjust: list){
			log.info("查询营销的出账账簿信息入参:{}",orderLogAdjust.getOutAcctNo());
			ElecBookPo elecBookPo = openElecBookManager.queryElecBook(orderLogAdjust.getOutAcctNo(),"03");
			log.info("查询营销的出账账簿信息出参:{}",elecBookPo);
//			if(result.isFail()){
//				throw new OrderException(result.getMsg());
//			}
//			ElecBookPo respDto = result.getData();
			OrderLogSplit mktSplit = new OrderLogSplit();
			mktSplit.setSplitId(sequence.nextNo());
			mktSplit.setOrderId(ordPay.getOrderId());
			mktSplit.setAdjustId(orderLogAdjust.getAdjustId());
			mktSplit.setSplitAmt(orderLogAdjust.getAdjustAmt());
			mktSplit.setSplitType(AcctBookTypeEnum.MKT_BOOK.getCode());//营销放款
			mktSplit.setPyerSrcTp(elecBookPo.getBlngSrcTp());
			mktSplit.setPyerId(elecBookPo.getBlngSrcId());
			mktSplit.setPyerBookNo(elecBookPo.getBookNo());
			mktSplit.setPyerAcctNo(elecBookPo.getAcctNo());
			mktSplit.setPyerName(elecBookPo.getAcctName());
			mktSplit.setPyerOutAcctNo(elecBookPo.getOutUserId());
			mktSplit.setPyeeSrcTp(pyeeElecBook.getBlngSrcTp());
			mktSplit.setPyeeId(pyeeElecBook.getBlngSrcId());
			mktSplit.setPyeeAcctNo(pyeeElecBook.getAcctNo());
			mktSplit.setPyeeName(pyeeElecBook.getAcctName());
			mktSplit.setPyeeBookNo(pyeeElecBook.getBookNo());
			mktSplit.setPyeeOutAcctNo(pyeeElecBook.getOutUserId());
			mktSplit.setSplitStatus(SplitStatusEnum.WAIT_SPLIT.getCode());
			if(mktSplit.getPyeeSrcTp().equals(mktSplit.getPyerSrcTp())){
				mktSplit.setSplitStatus(SplitStatusEnum.SPLIT_SUCCESS.getCode());//0-已登记、1-已分账、2-已记账
			}
			if(mktSplit.getSplitAmt().compareTo(BigDecimal.ZERO)<=0){
				mktSplit.setSplitStatus(SplitStatusEnum.ACCT_SUCCESS.getCode());
			}
			log.info("登记分账信息表-营销分账实体参数：{}",mktSplit);
			if(!orderLogSplitService.saveInfo(mktSplit)){
				throw new OrderException("登记营销分账信息失败");
			}
			mktSplitList.add(mktSplit);
		}
		return mktSplitList;
	}


}
