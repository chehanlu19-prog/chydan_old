package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitTypeEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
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
	private ExecutePaySplitDetail executePaySplitDetail;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogAdjustService orderLogAdjustService;
	/**
	 * 	退款分账 总流程
	 * 	退款备付金->商户收款账户
	 * 	退款备付金->资方收款账户
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public Map refundSplitDetail(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		log.info("退款分账明细开始");
		//通道余额转账参数列表
		List<OrderLogSplit> galleryList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookList = new ArrayList<>();
		Map splitMap = new HashMap();
		//查询支付的账簿信息 冻结账簿+退款备付金账簿+营销账簿+平台收款账户
		R mchResult = accountManage.queryElecBook(orderLogPay, OrderTypeEnum.REFUND.getCode());//退款
		if (mchResult.isFail()) {
			throw new OrderException("调账户中心查询账簿信息返回结果：{}",mchResult.getMsg());
		}
		List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>) mchResult.getData();
		BookBatchQueryRespDto.ElecBookRespDto freAcctElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto mchRefundElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto funderElecBook = null;
		for (BookBatchQueryRespDto.ElecBookRespDto elecBook : mElecBookList) {
			switch (elecBook.getBookType()) {
				case "06": //商户冻结账户
					freAcctElecBook = elecBook;
					break;
				case "02":
					mchRefundElecBook = elecBook;
					break;
				case "05":
					funderElecBook = elecBook;
				default:
			}
		}

		//更新退款订单表分账状态为：分账中
		OrderLogRefund ordRefund = new OrderLogRefund();
		ordRefund.setSplitStatus(SplitStatusEnum.SPLITING.getCode());
		ordRefund.setUpdatedTime(LocalDateTime.now());
		ordRefund.setRefundId(orderLogRefund.getRefundId());
		if(!orderLogRefundService.updateById(ordRefund)){
			log.info("更新退款订单号：【{}】的分账状态为分账中时，更新失败",ordRefund.getRefundId());
			throw new OrderException("更新退款订单分账状态失败");
		}
		//商户收款户分账 生成分账流水 退款备付金-》商户冻结收款户
		BigDecimal refundAmt = orderLogPay.getPayAmt().subtract(orderLogPay.getGalleryFeeAmt());
		OrderLogSplit mchRefund = executePaySplitDetail.splitCreate(SplitTypeEnum.REFUND_MCH.getCode(), refundAmt, orderLogRefund.getRefundId(), mchRefundElecBook, freAcctElecBook);
		orderLogSplitService.saveInfo(mchRefund);
		bookList.add(mchRefund);

		OrderLogSplit funderRefundSplit = null;
		//若已分账则需等待资方分账 退垫资金额 退款备付金-》资金方账户
		if (funderElecBook != null ) {
			funderRefundSplit = executePaySplitDetail.splitCreate(SplitTypeEnum.REFUND_FUN.getCode(), orderLogPay.getFunderPayAmt(), orderLogRefund.getRefundId(), mchRefundElecBook, funderElecBook);
			orderLogSplitService.saveInfo(funderRefundSplit);
			galleryList.add(funderRefundSplit);
			bookList.add(funderRefundSplit);
		}

		log.info("营销退款分账");
		R mktResult = createMktFeeSplit(orderLogRefund,mchRefundElecBook);
		if(mktResult.isFail()){
			log.info("营销分账失败,失败原因：{}",mktResult.getMsg());
			throw new OrderException(mktResult.getMsg());
		}
		List<OrderLogSplit> list = (List<OrderLogSplit>)mktResult.getData();
		if(list !=null && list.size()>0){
			for (OrderLogSplit split : list){
				if(split.getSplitStatus().equals(SplitStatusEnum.WAIT_SPLIT.getCode())){//已登记
					galleryList.add(split);
					bookList.add(split);
				}
				if(split.getSplitStatus().equals(SplitStatusEnum.SPLIT_SUCCESS.getCode())){
					bookList.add(split);
				}
			}
		}
		splitMap.put("galleryList",galleryList);
		splitMap.put("bookList",bookList);
		splitMap.put("loanSplit",funderRefundSplit);

		return splitMap;
	}

	/**
	 * 营销分账
	 * @param orderLogRefund
	 * @param pyerElecBook
	 * @return
	 */
	public R createMktFeeSplit(OrderLogRefund orderLogRefund,BookBatchQueryRespDto.ElecBookRespDto pyerElecBook){
		List<OrderLogSplit> mktSplitList = new ArrayList<>();
		//根据订单号查询订单调整表
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("order_id",orderLogRefund.getRefundOriOrderId());
		List<OrderLogAdjust> list = orderLogAdjustService.list(wrapper);
		if(list == null){
			log.info("该订单号【{}】无对应的订单调整信息！",orderLogRefund.getRefundOriOrderId());
			return R.ok(mktSplitList);
		}
		for (OrderLogAdjust orderLogAdjust: list){
			//查询原分账流水
			QueryWrapper splitWrapper = new QueryWrapper();
			splitWrapper.eq("order_id",orderLogAdjust.getOrderId());
			splitWrapper.eq("adjust_id",orderLogAdjust.getAdjustId());
			OrderLogSplit oriOrderLogSplit = orderLogSplitService.getOne(splitWrapper);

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
			}
			mktSplitList.add(mktSplit);
		}
		return R.ok(mktSplitList);
	}

}
