package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.ElecBookBatchQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.ElecBookQueryRespDto;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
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
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/6
 */
@Slf4j
@Service
@AllArgsConstructor
public class SplitAcctManage {


	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private CpcnServiceFeign cannelFeign;

	@Autowired
	private AccountServiceFeign accountFeign;

	@Autowired
	private CoreFeign coreFeign;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;
	private final OrderLogAdjustService orderLogAdjustService;
	private final OrderLogGalleryService orderLogGalleryService;

	/**
	 * 分账总流程
	 * @param ordPay
	 * @return
	 */
	@Transactional
	public R splitAcct(OrderLogPay ordPay){
		//查询订单表中状态为待分账状态的

		log.info("查平台信息");
		R coreResult = coreFeign.getPTDetail();
		if(coreResult.isFail()){
			return coreResult;
		}
		if(coreResult.getData() == null){
			log.info("查询平台信息为空！");
			return R.failed("查询平台信息为空！");
		}
		Map coreOrganInfo = (Map) coreResult.getData();
		//CoreOrganInfo coreOrganInfo =ConvertUtils.convertData(coreResult.getData(),CoreOrganInfo.class);
		log.info("查平台信息出参{}",coreOrganInfo);

		log.info("查询商户的账簿信息 收款账簿+退款备付金账簿");
		R mchResult = queryElecBook("M",ordPay.getMerchantId(),ordPay.getGalleryId(),"");
		if(mchResult.isFail()){
			return mchResult;
		}
		if(mchResult.getData() ==null){
			return R.failed("查询商户的账簿信息失败！");
		}
		List<ElecBookBatchQueryRespDto.ElecBook> mElecBookList = (List<ElecBookBatchQueryRespDto.ElecBook>)  mchResult.getData();
		log.info("查询商户的账簿信息返回结果：{}",mchResult.getData());

		ElecBookBatchQueryRespDto.ElecBook mchAcctElecBook = new ElecBookBatchQueryRespDto.ElecBook();
		ElecBookBatchQueryRespDto.ElecBook mchRefundElecBook = new ElecBookBatchQueryRespDto.ElecBook();
		for (ElecBookBatchQueryRespDto.ElecBook elecBook:mElecBookList){
			if(elecBook.getBookType().equals("00")){
				BeanUtils.copyProperties(elecBook,mchAcctElecBook);
			}else if(elecBook.getBookType().equals("02")){
				BeanUtils.copyProperties(elecBook,mchRefundElecBook);
			}
		}
		//通道余额转账参数列表
		List<OrderLogSplit> galleryList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookList = new ArrayList<>();

		log.info("平台服务费分账");
		R platResult =platFepeSplit(ordPay,mchAcctElecBook,coreOrganInfo);
		if(platResult.isFail()){
			return platResult;
		}
		OrderLogSplit platSplit = (OrderLogSplit) platResult.getData();
		galleryList.add(platSplit);
		bookList.add(platSplit);

		log.info("退款备付金分账");
		R refundResult =refuntFeeSplit(ordPay,mchAcctElecBook,mchRefundElecBook);
		if(refundResult.isFail()){
			return refundResult;
		}
		bookList.add((OrderLogSplit) refundResult.getData());

		log.info("营销分账");
		R mktResult = createMktFeeSplit(ordPay,mchAcctElecBook);
		if(mktResult.isFail()){
			return mktResult;
		}
		List<OrderLogSplit> list = (List<OrderLogSplit>)mktResult.getData();
		if(list !=null && list.size()>0){
			bookList.addAll(list);
			for (OrderLogSplit split : list){
				if(split.getSplitStatus().equals("0")){//已登记
					galleryList.add(split);
				}

			}
		}
		log.info("调通道前置 进行余额转账");
		for(OrderLogSplit orderLogSplit : galleryList){
			PayApiDto payApiDto = new PayApiDto();
			payApiDto.setTxSN(sequence.nextNo());//交易流水号
			payApiDto.setOrderNo(ordPay.getOrderId());
			payApiDto.setPayerUserID(orderLogSplit.getPyerId());//付款用户id
			payApiDto.setPayeeUserID(orderLogSplit.getPyeeId());//收款用户id
			payApiDto.setPayeeAccountNumber(orderLogSplit.getPyeeOutAcctNo());//收款用户账号
			payApiDto.setPaymentWay("00");//00=余额支付
			payApiDto.setNoticeURL("");//后台通知地址
			payApiDto.setDeductionSettlementFlag("");//实时扣收手续费挂账的结算标识
			payApiDto.setAmount(orderLogSplit.getSplitAmt().toString());//分账金额
		/*	R fResult = cannelFeign.payApi(payApiDto);
			if(fResult.isFail()){
				return R.failed("调支付通道延迟分账失败！");
			}*/
		}

		//todo 模拟返回 通道转账结果
		PayApiResDto resDto = new PayApiResDto();
		resDto.setAmount("100");
		resDto.setStatus("30");//分账状态:10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭

		if(resDto.getStatus().equals("20")){
			//批量更新分账信息 1-已分账
			if(!updateBatchSplitInfo(galleryList,"1")){
				return R.failed("批量更新分账信息失败！");
			}
			//todo 通知账户中心分账结果

			//批量更新分账信息 2-已记账
			if(!updateBatchSplitInfo(bookList,"2")){
				return R.failed("批量更新分账信息失败！");
			}
		}
		return R.ok();
	}


	/**
	 * 调账户中心查询账簿信息
	 * @return
	 */
	public R queryElecBook(String blngSrcTp,String blngSrcId,String galleryId,String bookType){
		ElecBookBatchQueryReqDto elecReqDto = new ElecBookBatchQueryReqDto();
		elecReqDto.setBlngSrcTp(blngSrcTp);
		elecReqDto.setBlngSrcId(blngSrcId);
		elecReqDto.setGalleryId(galleryId);
		elecReqDto.setBookType(bookType);
		log.info("调账户中心查询账簿信息入参：{}",elecReqDto);
		R acctResult = accountFeign.queryElecBook(elecReqDto);
		if(acctResult.isFail()){
			return acctResult;
		}
		ElecBookBatchQueryRespDto mElecBookDto = ConvertUtils.convertData(acctResult.getData(),ElecBookBatchQueryRespDto.class);
		List<ElecBookBatchQueryRespDto.ElecBook>  mElecBookList = mElecBookDto.getElecBooks();
		if(mElecBookList.size()<=0){
			return R.failed("查询商户账簿信息为空！");
		}
		log.info("调账户中心查询账簿信息出参：{}",mElecBookDto);
		return R.ok(mElecBookList);

	}


	/**
	 * 平台手续费分账
	 * @param ordPay
	 * @param pyerElecBook
	 * @param coreOrganInfo
	 * @return
	 */
	public R platFepeSplit(OrderLogPay ordPay,ElecBookBatchQueryRespDto.ElecBook pyerElecBook,Map coreOrganInfo){
		log.info("查平台手续费收款账簿信息");
		R platResult = queryElecBook(coreOrganInfo.get("type").toString(),coreOrganInfo.get("organId").toString(),ordPay.getGalleryId(),"04");
		if(platResult.isFail()){
			return platResult;
		}
		List<ElecBookBatchQueryRespDto.ElecBook> pyeeElecBookList = (List<ElecBookBatchQueryRespDto.ElecBook>)  platResult.getData();
		ElecBookBatchQueryRespDto.ElecBook pyeeElecBook = pyeeElecBookList.get(0);
		OrderLogSplit platSplit = new OrderLogSplit();
		platSplit.setSplitId(sequence.nextNo());
		platSplit.setOrderId(ordPay.getOrderId());//订单号
		platSplit.setSplitType("00");//00 分平台服务费
		platSplit.setSplitAmt(ordPay.getPlatFeeAmt());//分账金额
		platSplit.setPyerSrcTp("M");
		platSplit.setPyerId(ordPay.getMerchantId());
		platSplit.setPyerAcctNo(pyerElecBook.getAcctNo());
		platSplit.setPyerName(ordPay.getMerchantName());
		platSplit.setPyerBookNo(pyerElecBook.getBookNo());
		platSplit.setPyerOutAcctNo("");// todo 出账账簿号
		platSplit.setPyeeSrcTp("P");
		platSplit.setPyeeId(coreOrganInfo.get("organId").toString());//平台编号
		platSplit.setPyeeAcctNo(pyeeElecBook.getAcctNo());
		platSplit.setPyeeBookNo(pyeeElecBook.getBookNo());
		platSplit.setPyeeName(coreOrganInfo.get("name").toString());//平台名称
		platSplit.setPyeeOutAcctNo("");// todo 出账账簿号
		platSplit.setSplitStatus("0");//0-已登记、1-已分账、2-已记账
		//
		log.info("登记分账信息表-平台服务费入参：{}",platSplit);
		boolean flag = orderLogSplitService.saveInfo(platSplit);
		if(!flag){
			return R.failed("登记分账信息表失败");
		}
		return R.ok(platSplit);
	}

	/**
	 * 退款备付金分账
	 * @param ordPay
	 * @param pyerElecBook
	 * @param pyeeElecBook
	 * @return
	 */
	public R refuntFeeSplit(OrderLogPay ordPay,ElecBookBatchQueryRespDto.ElecBook pyerElecBook,ElecBookBatchQueryRespDto.ElecBook pyeeElecBook){
		OrderLogSplit platSplit = new OrderLogSplit();
		platSplit.setSplitId(sequence.nextNo());
		platSplit.setOrderId(ordPay.getOrderId());//订单号
		platSplit.setSplitType("01");//01 退款备付金
		//计算退款备付金金额
		BigDecimal amt = ordPay.getPayAmt().multiply(new BigDecimal(0.5)).multiply(new BigDecimal(100));
		platSplit.setSplitAmt(amt);//分账金额
		platSplit.setPyerSrcTp("M");
		platSplit.setPyerId(ordPay.getMerchantId());//商户编号
		platSplit.setPyerAcctNo(pyerElecBook.getAcctNo());
		platSplit.setPyerName(ordPay.getMerchantName());
		platSplit.setPyerBookNo(pyerElecBook.getBookNo());
		platSplit.setPyerOutAcctNo("");//todo 出账账簿号
		platSplit.setPyeeSrcTp("M");
		platSplit.setPyeeAcctNo(pyeeElecBook.getAcctNo());
		platSplit.setPyeeName(ordPay.getMerchantName());//商户名称
		platSplit.setPyeeId(ordPay.getMerchantId());//商户编号
		platSplit.setPyeeBookNo(pyeeElecBook.getBookNo());
		platSplit.setPyeeOutAcctNo("");//todo 出账账簿号
		platSplit.setSplitStatus("01");//0-已登记、1-已分账、2-已记账
		log.info("登记分账信息表-退款备付金入参：{}",platSplit);
		boolean flag = orderLogSplitService.saveInfo(platSplit);
		if(!flag){
			return R.failed("登记失败");
		}
		return R.ok(platSplit);
	}

	/**
	 * 营销分账
	 * @param ordPay
	 * @param pyeeElecBook
	 * @return
	 */
	public R createMktFeeSplit(OrderLogPay ordPay,ElecBookBatchQueryRespDto.ElecBook pyeeElecBook){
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
			mktSplit.setPyerOutAcctNo(respDto.getOutAcctNo());
			mktSplit.setPyeeSrcTp("M");
			mktSplit.setPyeeId(ordPay.getMerchantId());
			mktSplit.setPyeeAcctNo(pyeeElecBook.getAcctNo());
			mktSplit.setPyeeName("");//todo 账户名称
			mktSplit.setPyeeBookNo(pyeeElecBook.getBookNo());
			mktSplit.setPyeeOutAcctNo("");//todo 出账账簿号
			mktSplit.setSplitStatus("0");
			if(mktSplit.getPyeeSrcTp().equals(mktSplit.getPyerSrcTp())){
				mktSplit.setSplitStatus("1");//0-已登记、1-已分账、2-已记账
			}
			log.info("登记分账信息表-营销分账实体参数：{}",mktSplit);
			if(!orderLogSplitService.saveInfo(mktSplit)){
				return R.failed("登记营销分账信息失败");
			};
			mktSplitList.add(mktSplit);
		}
		return R.ok(mktSplitList);
	}

	/**
	 * 批量更新分账信息状态
	 * 0-已登记、1-已分账、2-已记账
	 * @param spList
	 * @param status
	 * @return
	 */
	public Boolean updateBatchSplitInfo(List<OrderLogSplit> spList,String status){
		//更新分账结果- 1-已分账
		List<OrderLogSplit> finallySplit = new ArrayList<>();
		for (OrderLogSplit orderLogSplit : spList){
			orderLogSplit.setSplitStatus(status);
			orderLogSplit.setUpdatedTime(LocalDateTime.now());
			finallySplit.add(orderLogSplit);
		}
		return orderLogSplitService.updateBatchById(finallySplit);
	}


}
