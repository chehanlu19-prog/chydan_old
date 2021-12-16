package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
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
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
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
 * @Description:支付分账
 * @Auther: li.xiang
 * @create: 2021/12/6
 */
@Slf4j
@Service
@AllArgsConstructor
public class PaySplitAcctManage {


	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private CpcnServiceFeign cannelFeign;

	@Autowired
	private AccountServiceFeign accountFeign;

	@Autowired
	private CoreFeign coreFeign;

	@Autowired
	private AccountManage accountManage;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;
	private final OrderLogAdjustService orderLogAdjustService;
	/**
	 * 分账总流程
	 * @return
	 */
	public void splitAcct(){
		//查询订单表中状态为支付中的流水 条件：订单状态为待分账，查询日期为当天的订单
		log.info("分账服务开始：");
		List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(),"","1");
		if(orderList ==null || orderList.size()<=0){
			log.info("未查询到可分账的订单列表！");
			return;
		}
		for(OrderLogPay ordPay :orderList){
			ordPay.setSplitStatus(SplitStatusEnum.SPLITING.getCode());
			if(!orderLogPayService.updateById(ordPay)){
				log.info("更新订单号：【{}】的分账状态为分账中时，更新失败",ordPay.getOrderId());
				continue;
			}
			//登记分账流水表
			R result = splitAcctDetail(ordPay);
			if(result.isFail()){
				log.info("登记分账流水表失败,失败原因：{}",result.getMsg());
				continue;
			}
			List<OrderLogSplit> galleryList = (List<OrderLogSplit>)((Map)result.getData()).get("galleryList");
			List<OrderLogSplit> bookList = (List<OrderLogSplit>)((Map)result.getData()).get("bookList");
			//如果都成功，则调账户中心记账
			if (gallerySplit(galleryList)){
				accountManage.splitBookKeeping(bookList,ordPay.getOrderId());
			}
		}
		log.info("分账服务结束：");
	}

	/**
	 * 通道分账
	 * @param galleryList
	 * @return
	 */
	public boolean gallerySplit(List<OrderLogSplit> galleryList){
		log.info("调通道前置 进行余额转账");
		boolean successFlag = true;
		for(OrderLogSplit orderLogSplit : galleryList){
			//更新分账状态为分账中
			if(!orderLogSplitService.updateSplitStatus(orderLogSplit,SplitStatusEnum.SPLITING.getCode())){
				log.info("分账编号【{}】，更新分账状态为分账中时失败",orderLogSplit.getSplitId());
				successFlag =false;
				continue;
			}
			//余额转账
			/*	R fResult = cannelFeign.payApi(payApiDto(ordPay,orderLogSplit));
				if(fResult.isFail()){
					log.info("调支付通道延迟分账失败！");
					successFlag =false;
					continue;
				}*/
			//todo 模拟返回 通道转账结果
			PayApiResDto resDto = new PayApiResDto();
			resDto.setAmount("100");
			resDto.setStatus("30");//分账状态:10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭

			//更新分账状态
			if(resDto.getStatus().equals("40")){
				orderLogSplit.setSplitStatus("4");//1-已登记、2-分账中、3-已分账、4-分账失败 5-已记账
			}else if(resDto.getStatus().equals("30")){
				orderLogSplit.setSplitStatus("3");//1-已登记、2-分账中、3-已分账、4-分账失败 5-已记账
			}
			orderLogSplitService.updateById(orderLogSplit);
			//如果不是转账成功的状态，则账户中心的分账标识置为否
			if (!resDto.getStatus().equals("30")){
				successFlag =false;
			}
		}

		return successFlag;
	}
	public PayApiDto payApiDto(OrderLogPay ordPay,OrderLogSplit orderLogSplit){
		PayApiDto payApiDto = new PayApiDto();
		payApiDto.setTxSN(sequence.nextNo());//交易流水号
		payApiDto.setPayerUserID(orderLogSplit.getPyerOutAcctNo());//付款用户id
		payApiDto.setPayeeUserID(orderLogSplit.getPyeeOutAcctNo());//收款用户id
		payApiDto.setPayeeAccountNumber("");//收款用户账号
		payApiDto.setPaymentWay("00");//00=余额支付
		payApiDto.setNoticeURL("");//后台通知地址
		payApiDto.setDeductionSettlementFlag("");//实时扣收手续费挂账的结算标识
		payApiDto.setAmount(orderLogSplit.getSplitAmt().toString());//分账金额
		return payApiDto;
	}

	/**
	 * 分账详细流程
	 * @param ordPay
	 * @return
	 */
	@Transactional
	public R splitAcctDetail(OrderLogPay ordPay){
		log.info("查询支付的账簿信息 收款账簿+退款备付金账簿");
		R mchResult = accountManage.queryElecBook(ordPay, OrderTypeEnum.PAY.getCode());
		if(mchResult.isFail()){
			log.info("查询商户的账簿信息失败,失败原因：{}",mchResult.getMsg());
			return mchResult;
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

		log.info("平台服务费分账");
		//商户收款户分账 生成分账流水 退首次支付金额 退款备付金-》商户收款户
		//计算平台服务费
		BigDecimal platFeeAmt = ordPay.getOrderSumAmt().multiply(new BigDecimal(0.8)).multiply(new BigDecimal(100));
		OrderLogSplit platSplit =splitCreate("00",platFeeAmt,ordPay.getOrderId(),mchAcctElecBook,platElecBookList);
		orderLogSplitService.saveInfo(platSplit);
		galleryList.add(platSplit);
		bookList.add(platSplit);

		log.info("退款备付金分账");
		//计算退款备付金金额
		BigDecimal amt = ordPay.getPayAmt().multiply(new BigDecimal(0.5)).multiply(new BigDecimal(100));
		OrderLogSplit refundSplit =splitCreate("01",amt,ordPay.getOrderId(),mchAcctElecBook,platElecBookList);
		orderLogSplitService.saveInfo(refundSplit);
		bookList.add(refundSplit);

		log.info("营销分账");
		R mktResult = createMktFeeSplit(ordPay,mchAcctElecBook);
		if(mktResult.isFail()){
			return mktResult;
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
			orderLogSplit.setSplitStatus(SplitStatusEnum.SPLIT_SUCCESS.getCode());//0-已登记、1-已分账、2-已记账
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
			R result = accountFeign.queryElecBook(orderLogAdjust.getOutAcctNo());
			if(result.isFail()){
				return result;
			}
			ElecBookQueryRespDto respDto = ConvertUtils.convertData(result.getData(),ElecBookQueryRespDto.class);
			OrderLogSplit mktSplit = new OrderLogSplit();
			mktSplit.setSplitId(sequence.nextNo());
			mktSplit.setOrderId(ordPay.getOrderId());
			mktSplit.setAdjustId(orderLogAdjust.getAdjustId());
			mktSplit.setSplitAmt(orderLogAdjust.getAdjustAmt());
			mktSplit.setSplitType("03");//营销放款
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
			log.info("登记分账信息表-营销分账实体参数：{}",mktSplit);
			if(!orderLogSplitService.saveInfo(mktSplit)){
				return R.failed("登记营销分账信息失败");
			};
			mktSplitList.add(mktSplit);
		}
		return R.ok(mktSplitList);
	}

}
