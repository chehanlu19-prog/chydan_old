package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitTypeEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.ElecBookQueryRespDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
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
import java.time.LocalDateTime;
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

	@Autowired
	private CpcnServiceFeign cannelFeign;

	@Autowired
	private AccountServiceFeign accountFeign;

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
		log.info("查询支付的账簿信息 收款账簿+退款备付金账簿");
		R mchResult = accountManage.queryElecBook(ordPay, OrderTypeEnum.PAY.getCode());
		if(mchResult.isFail()){
			log.info("查询商户的账簿信息失败,失败原因：{}",mchResult.getMsg());
			throw new OrderException(mchResult.getMsg());
		}
		List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>)  mchResult.getData();
		log.info("查询商户的账簿信息返回结果：{}",mchResult.getData());

		BookBatchQueryRespDto.ElecBookRespDto mchAcctElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto mchRefundElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto platElecBookList = new BookBatchQueryRespDto.ElecBookRespDto();
		for (BookBatchQueryRespDto.ElecBookRespDto elecBook : mElecBookList){
			switch (elecBook.getBookType()) {
				case "01": //收款账户
					BeanUtils.copyProperties(elecBook, mchAcctElecBook);
					break;
				case "02":
					BeanUtils.copyProperties(elecBook, mchRefundElecBook);
					break;
				case "04":
					BeanUtils.copyProperties(elecBook, platElecBookList);
					break;
				default:
			}
		}
		//通道余额转账参数列表
		List<OrderLogSplit> galleryList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookList = new ArrayList<>();
		Map splitMap = new HashMap();
		//更新订单表分账状态为：分账中
		OrderLogPay orderLogPay = new OrderLogPay();
		orderLogPay.setOrderId(ordPay.getOrderId());
		orderLogPay.setSplitStatus(SplitStatusEnum.SPLITING.getCode());
		orderLogPay.setUpdatedTime(LocalDateTime.now());
		if(!orderLogPayService.updateById(orderLogPay)){
			log.info("更新订单号：【{}】的分账状态为分账中时，更新失败",orderLogPay.getOrderId());
			throw new OrderException("更新订单分账状态失败");
		}
		log.info("分平台服务费:商户收款户->平台服务费");
		OrderLogSplit platSplit =splitCreate(SplitTypeEnum.PLATFORM.getCode(),ordPay.getPlatFeeAmt(),ordPay.getOrderId(),mchAcctElecBook,platElecBookList);
		orderLogSplitService.saveInfo(platSplit);
		if(platSplit.getSplitStatus().equals(SplitStatusEnum.WAIT_SPLIT.getCode())){
			galleryList.add(platSplit);
			bookList.add(platSplit);
		}
		if(platSplit.getSplitStatus().equals(SplitStatusEnum.SPLIT_SUCCESS.getCode())){
			bookList.add(platSplit);
		}

		log.info("分退款备付金:商户收款户->退款备付金");
		OrderLogSplit refundSplit =splitCreate(SplitTypeEnum.MCH_REFUND_COVER.getCode(),ordPay.getRefundPreAmt(),ordPay.getOrderId(),mchAcctElecBook,mchRefundElecBook);
		orderLogSplitService.saveInfo(refundSplit);
		if(!refundSplit.getSplitStatus().equals(SplitStatusEnum.ACCT_SUCCESS.getCode())){
			bookList.add(platSplit);
		}

		log.info("营销分账");
		R mktResult = createMktFeeSplit(ordPay,mchAcctElecBook);
		if(mktResult.isFail()){
			log.info("营销分账失败,失败原因：{}",mktResult.getMsg());
			throw new OrderException(mktResult.getMsg());
		}
		List<OrderLogSplit> list = (List<OrderLogSplit>)mktResult.getData();
		if(list !=null && list.size()>0){
			bookList.addAll(list);
			for (OrderLogSplit split : list){
				if(split.getSplitStatus().equals(SplitStatusEnum.WAIT_SPLIT.getCode())){//已登记
					galleryList.add(split);
				}
			}
		}
		splitMap.put("galleryList",galleryList);
		splitMap.put("bookList",bookList);
		return R.ok(splitMap);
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
		orderLogSplit.setPyerAcctNo(pyerElecBook.getBookNo());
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
		return orderLogSplit;
	}

	/**
	 * 营销分账
	 * @param ordPay
	 * @param pyeeElecBook
	 * @return
	 */
	public R createMktFeeSplit(OrderLogPay ordPay,BookBatchQueryRespDto.ElecBookRespDto pyeeElecBook){
		//根据订单号查询订单调整表
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("order_id",ordPay.getOrderId());
		List<OrderLogAdjust> list = orderLogAdjustService.list(wrapper);
		if(list.size()<=0){
			log.info("该订单号【{}】无对应的订单调整信息！",ordPay.getOrderId());
			return R.ok();
		}
		log.info("根据订单号查询订单调整表返回结果：{}",list);
		List<OrderLogSplit> mktSplitList = new ArrayList<>();
		for (OrderLogAdjust orderLogAdjust: list){
			log.info("查询营销的出账账簿信息:{}",orderLogAdjust.getOutAcctNo());
			R result = accountFeign.queryElecBook(orderLogAdjust.getOutAcctNo(),SecurityConstants.FROM_IN);
			if(result.isFail()){
				return result;
			}
			ElecBookQueryRespDto respDto = ConvertUtils.convertData(result.getData(),ElecBookQueryRespDto.class);
			OrderLogSplit mktSplit = new OrderLogSplit();
			mktSplit.setSplitId(sequence.nextNo());
			mktSplit.setOrderId(ordPay.getOrderId());
			mktSplit.setAdjustId(orderLogAdjust.getAdjustId());
			mktSplit.setSplitAmt(orderLogAdjust.getAdjustAmt());
			mktSplit.setSplitType(AcctBookTypeEnum.MKT_BOOK.getCode());//营销放款
			mktSplit.setPyerSrcTp(respDto.getBlngSrcTp());
			mktSplit.setPyerId(respDto.getBlngSrcId());
			mktSplit.setPyerBookNo(respDto.getBookNo());
			mktSplit.setPyerAcctNo(respDto.getAcctNo());
			mktSplit.setPyerName(respDto.getAcctName());
			mktSplit.setPyerOutAcctNo(respDto.getOutUserId());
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
				return R.failed("登记营销分账信息失败");
			};
			mktSplitList.add(mktSplit);
		}
		return R.ok(mktSplitList);
	}


}
