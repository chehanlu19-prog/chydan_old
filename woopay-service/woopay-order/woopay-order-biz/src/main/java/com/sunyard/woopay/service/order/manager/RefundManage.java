package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.req.UpdatePaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.resp.ElecBookBatchQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.ElecBookQueryRespDto;
import com.sunyard.woopay.service.channel.dto.request.RefundDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.order.dto.req.InvokeRefundReqDto;
import com.sunyard.woopay.service.order.dto.req.OrderRefundQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PollingRefundStatusReqDto;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.dto.resp.InvokeRefundRespDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRefundQueryRespDto;
import com.sunyard.woopay.service.order.service.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @description: 订单退款
 * @author: ali.lv
 * @create: 2021/11/30 9:44 上午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RefundManage {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired(required = false)
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired(required = false)
	private CoreFeign coreFeign;

	@Autowired(required = false)
	private AccountServiceFeign accountFeign;

	@Autowired
	private AccountManage accountManage;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogAdjustService orderLogAdjustService;
	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogGalleryService orderLogGalleryService;
	/**
	 * 订单退款
	 * 1 判断订单是否符合退款条件
	 * 2 生成退款订单
	 * 3 返回退款订单信息
	 * @param reqDto
	 * @return
	 */
	public R invokeRefund(InvokeRefundReqDto reqDto) {
		try {
			//1.入参校验
			reqDto.validateParam();
			//2.根据源支付订单号，源外部订单号查询支付订单流水号
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(reqDto.getOrderId(),reqDto.getOutOrderId());
			if(orderLogPay==null){
				return R.failed("未查询到订单信息！");
			}
			if(!orderLogPay.getOrderStatus().equals("3")){ //3 已完成
				return R.failed("原支付订单未完成支付，不能发起退款！");
			}
			//判重 根据源订单号查询退款订单表，
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("refund_ori_order_id",orderLogPay.getOrderId());
			queryWrapper.eq("out_refund_id",reqDto.getOutRefundId());
			queryWrapper.isNull("prnt_refund_id");
			OrderLogRefund  refunded =orderLogRefundService.getOne(queryWrapper);
			if(refunded != null){
				return R.failed("重复的外部退款订单号！");
			}
			//判重 根据源订单号查询退款订单表，
			QueryWrapper queryWrapper1 = new QueryWrapper();
			queryWrapper1.eq("refund_ori_order_id",orderLogPay.getOrderId());
			queryWrapper1.isNull("prnt_refund_id");
			OrderLogRefund  refunded1 =orderLogRefundService.getOne(queryWrapper1);
			if(refunded1 != null){
				if(refunded1.getRefundStatus().equals("1")
						|| refunded1.getRefundStatus().equals("2")
						|| refunded1.getRefundStatus().equals("4")){
					return R.failed("原支付订单号："+orderLogPay.getOrderId()+"的退款已受理，请等待后台处理！");
				}else if(refunded1.getRefundStatus().equals("3")){
					return R.failed("原支付订单已退款完成，不能重复发起退款！");
				}
			}
			//创建退款订单，及退款子订单
			R result = subOrderRefundCreate(reqDto,orderLogPay);
			if(result.isFail()){
				return result;
			}
			//订单退款返回参数
			InvokeRefundRespDto invokeRefundRespDto = new InvokeRefundRespDto();
			OrderLogRefund orderLogRefund = (OrderLogRefund)result.getData();
			BeanUtils.copyProperties(orderLogRefund,invokeRefundRespDto);
			invokeRefundRespDto.setOrderId(orderLogRefund.getRefundOriOrderId());
			return R.ok(invokeRefundRespDto);
		} catch (Exception e) {
			log.error("订单退款，发送请求失败！！！", e);
			return  R.failed("订单退款，发送请求失败！！！");
		}
	}

	/**
	 * 执行退款
	 */
	public void executeRefund(){
		QueryWrapper queryWrapper = new QueryWrapper();
		List<OrderLogRefund> orderLogRefundList = orderLogRefundService.list(queryWrapper);

		for(OrderLogRefund orderLogRefund : orderLogRefundList){
			//2.根据源支付订单号，源外部订单号查询支付订单流水号
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),"");
			//生成分账流水
			R splitRefundAcct = splitRefundAcct(orderLogPay,orderLogRefund);
			if(splitRefundAcct.isFail()){
				log.info("登记退款分账失败！原因：{}",splitRefundAcct.getMsg());
				return;
			}
			//调余额转账进行分账

			//分账结果后去账户中心记账

			//分账完成后进行退款流水表更新-退款中
			updateRefundInfo(orderLogRefund);

			//TODO 调营销中心 核销营销

			//TODO 退款
			refund(orderLogRefund);
		}
	}

	public OrderLogRefund createRefund(InvokeRefundReqDto reqDto, OrderLogPay ordPay,String prntRefundId){
		//生成退款主订单
		OrderLogRefund refund = new OrderLogRefund();
		refund.setRefundId(sequence.nextNo());
		BeanUtils.copyProperties(ordPay,refund);
		BeanUtils.copyProperties(reqDto,refund);
		refund.setRefundOriOrderId(ordPay.getOrderId());
		if(StringUtils.isNotEmpty(prntRefundId)){
			refund.setPrntRefundId(prntRefundId);
		}
		//订单应退总金额 = 订单实付金额
		refund.setOrderShRefundAmt(ordPay.getPayAmt());
		return refund;
	}

	/**
	 * 创建子退款订单流水
	 * 首付退款子单 资方退款子单 营销退款子单
	 */
	@Transactional
	 public R subOrderRefundCreate(InvokeRefundReqDto reqDto, OrderLogPay ordPay){
		 try {
			 //生成退款主订单 订单应退总金额 = 订单实付金额
			 OrderLogRefund mainRefund = createRefund(reqDto,ordPay,"");
			 orderLogRefundService.saveInfo(mainRefund);

			 // 生成退款子订单-支付单退款
			 OrderLogRefund payRefund = createRefund(reqDto,ordPay,mainRefund.getRefundId());
			 payRefund.setRefundType("00");
			 orderLogRefundService.saveInfo(payRefund);

			 //生成退款子订单-营销退款

			 //如果是 00 全款付 则不查还款订单信息
			 if("00".equals(ordPay.getBizType())){
				 return R.ok(mainRefund);
			 }
			 //查询客户是否有还款订单
			 RepaymentPlanReqDto reqDto1 = new RepaymentPlanReqDto();
			 reqDto1.setCustomerId(ordPay.getCustomerId());
			 reqDto1.setOrderId(ordPay.getOrderId());
			 reqDto1.setRepayStatus("2");//查询已还款的状态
			 ResponseDto result = intoFeign.repaymentPlanQueryInner(reqDto1);
			 if(result.isFail()){
				 return R.failed("查询还款计划失败，失败原因：{}",result.getMsg());
			 }
			 PaymentPlanRespDto respDtos = ConvertUtils.convertData(result.getBizContent(),PaymentPlanRespDto.class);
			 List<RepayPlanListRespDto> repayList = respDtos.getRepayPlanList();
			 if (repayList ==null || repayList.size()<=0){
				return R.ok(mainRefund);
			 }

			 //计算还款总金额
			 BigDecimal repayAmt = new BigDecimal(0.00);
			 for(RepayPlanListRespDto repayDto:repayList){
			 	//根据还款订单号查询支付订单表
				 OrderLogPay repayLogPay =orderLogPayService.queryByOrderId(repayDto.getPayOrderId(),"");
				 if(repayLogPay==null){
					 return R.failed("未查询到还款订单信息！");
				 }
				 if(repayLogPay.getOrderStatus().equals("3")){
					 return R.failed("原还款订单未支付完成！");
				 }
				 // 生成退款子订单-还款单退款
				 OrderLogRefund repayRefund = createRefund(reqDto,repayLogPay,mainRefund.getRefundId());
				 payRefund.setRefundType("01");
				 orderLogRefundService.saveInfo(repayRefund);
				 repayAmt = repayAmt.add(repayDto.getActualRepayAmt()) ;
			 }

			 if(repayAmt.compareTo(new BigDecimal(0.00))>0){
				//更新退款订单主表的应退总金额
				 mainRefund.setOrderShRefundAmt(mainRefund.getOrderShRefundAmt().add(repayAmt));
				 orderLogRefundService.updateById(mainRefund);
			 }
			 return R.ok(mainRefund);
		 } catch (Exception e) {
			 log.error("创建子退款流水订单失败", e);
			 return R.failed(RespCode.FAIL.value(), e.getMessage());
		 }
	 }


	/**
	 * 退款分账
	 * 退款备付金->商户收款账户 商户营销账户 资方收款账户 平台营销账户
	 * @return
	 */
	@Transactional
	public R splitRefundAcct(OrderLogPay orderLogPay,OrderLogRefund orderLogRefund){
		try {
			log.info("退款分账开始");
			//通道余额转账参数列表
			List<OrderLogSplit> galleryList = new ArrayList<>();
			//账户中心记账列表
			List<OrderLogSplit> bookList = new ArrayList<>();

			if(orderLogRefund.getRefundType().equals("00")){ //退支付单
				//查询商户的账簿信息 收款账簿+退款备付金账簿+营销账簿
				R mchResult = accountManage.queryElecBook("M",orderLogRefund.getMerchantId(),orderLogRefund.getGalleryId(),"");
				if(mchResult.isFail()){
					return mchResult;
				}
				List<ElecBookBatchQueryRespDto.ElecBook> mElecBookList = (List<ElecBookBatchQueryRespDto.ElecBook>)  mchResult.getData();
				ElecBookBatchQueryRespDto.ElecBook mchAcctElecBook = new ElecBookBatchQueryRespDto.ElecBook();
				ElecBookBatchQueryRespDto.ElecBook mchRefundElecBook = new ElecBookBatchQueryRespDto.ElecBook();
				ElecBookBatchQueryRespDto.ElecBook mchMarketElecBook = new ElecBookBatchQueryRespDto.ElecBook();
				for (ElecBookBatchQueryRespDto.ElecBook elecBook:mElecBookList){
					if(elecBook.getBookType().equals("01")){//收款账户
						BeanUtils.copyProperties(elecBook,mchAcctElecBook);
					}else if(elecBook.getBookType().equals("02")){//备付金账簿
						//TODO 退款备付金余额不足
						if(orderLogRefund.getOrderSumAmt().compareTo(elecBook.getUsableAmt()) > 1){
							return R.failed("退款备付金余额不足");
						}
						BeanUtils.copyProperties(elecBook,mchRefundElecBook);
					}else if(elecBook.getBookType().equals("03")){//营销账簿
						BeanUtils.copyProperties(elecBook,mchMarketElecBook);
					}
				}

				//查询资方收款账户
				R funderResult = accountManage.queryElecBook("F",orderLogRefund.getFunderId(),orderLogRefund.getGalleryId(),"05");
				if(funderResult.isFail()){
					return funderResult;
				}
				List<ElecBookBatchQueryRespDto.ElecBook> fElecBookList = (List<ElecBookBatchQueryRespDto.ElecBook>)  funderResult.getData();
				ElecBookBatchQueryRespDto.ElecBook funderAcctElecBook = new ElecBookBatchQueryRespDto.ElecBook();
				for (ElecBookBatchQueryRespDto.ElecBook elecBook:fElecBookList){
					if(elecBook.getBookType().equals("01")){//收款账户
						BeanUtils.copyProperties(elecBook,funderAcctElecBook);
					}
				}
				//商户收款户分账 生成分账流水 退首次支付金额 退款备付金-》商户收款户
				R mchRefundResult = mchAcctSplit(orderLogPay,orderLogRefund,mchRefundElecBook,mchAcctElecBook);
				if(mchRefundResult.isFail()){
					return mchRefundResult;
				}
				bookList.add((OrderLogSplit) mchRefundResult.getData());

				//资方分账 退垫资金额 退款备付金-》资金方账户
				if(orderLogPay.getFunderPayStatus().equals("3")){ //1 待分账 2 分账中 3 已记账
					R funderRefundResult = funderRefundSplit(orderLogPay,orderLogRefund,mchRefundElecBook,funderAcctElecBook);
					if(funderRefundResult.isFail()){
						return funderRefundResult;
					}
					OrderLogSplit funderSplit = (OrderLogSplit) funderRefundResult.getData();
					galleryList.add(funderSplit);
					bookList.add(funderSplit);
				}
			}
			//TODO 退营销分账 根据订单号查询营销

			return R.ok();
		} catch (Exception e) {
			log.info("退款分账失败");
			return R.failed(e.getMessage());
		}
	}

	/**
	 * 商户收款户分账
	 * @param pyerElecBook
	 * @param pyeeElecBook
	 * @return
	 */
	public R mchAcctSplit(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund, ElecBookBatchQueryRespDto.ElecBook pyerElecBook, ElecBookBatchQueryRespDto.ElecBook pyeeElecBook){
		//登记分账信息表-商户收款户
		OrderLogSplit mchSplit = new OrderLogSplit();
		mchSplit.setSplitId(sequence.nextNo());
		mchSplit.setOrderId(orderLogRefund.getRefundId());//订单号
		mchSplit.setSplitType("04");//04 退商户
		//商户收款金额= 订单实付金额
		mchSplit.setSplitAmt(orderLogPay.getPayAmt());//分账金额
		mchSplit.setPyerSrcTp("M");
		mchSplit.setPyerId(orderLogRefund.getMerchantId());
		mchSplit.setPyerAcctNo(pyerElecBook.getBookNo());
		mchSplit.setPyerName(orderLogRefund.getMerchantName());
		mchSplit.setPyerBookNo(pyerElecBook.getBookNo());
		mchSplit.setPyerOutAcctNo(pyerElecBook.getOutAcctNo());
		mchSplit.setPyeeSrcTp("M");
		mchSplit.setPyeeId(orderLogRefund.getMerchantId());//商户编号
		mchSplit.setPyeeAcctNo(pyeeElecBook.getAcctNo());
		mchSplit.setPyeeName(orderLogRefund.getMerchantName());//商户名称
		mchSplit.setPyeeOutAcctNo(pyeeElecBook.getOutAcctNo());
		mchSplit.setPyerBookNo(pyerElecBook.getBookNo());
		mchSplit.setSplitStatus("1");//1-已登记、2-分账中、3-已分账、4-分账失败 5-已记账
		if(!orderLogSplitService.saveInfo(mchSplit)){
			return R.failed("登记失败");
		}
		return R.ok(mchSplit);
	}

	/**
	 * 资方分账
	 * @param pyerElecBook
	 * @param pyeeElecBook
	 * @return
	 */
	public R funderRefundSplit(OrderLogPay orderLogPay,OrderLogRefund orderLogRefund,ElecBookBatchQueryRespDto.ElecBook pyerElecBook,ElecBookBatchQueryRespDto.ElecBook pyeeElecBook){
		//登记分账信息表-资方
		OrderLogSplit funderSplit = new OrderLogSplit();
		funderSplit.setSplitId(sequence.nextNo());
		funderSplit.setOrderId(orderLogRefund.getRefundId());//订单号
		funderSplit.setSplitType("05");//05 退资方
		//分账金额 = 资方垫资金额
		funderSplit.setSplitAmt(orderLogPay.getFunderPayAmt());
		funderSplit.setPyerSrcTp("M");
		funderSplit.setPyerId(orderLogRefund.getMerchantId());
		funderSplit.setPyerAcctNo(pyerElecBook.getBookNo());
		funderSplit.setPyerName(orderLogRefund.getMerchantName());
		funderSplit.setPyerBookNo(pyerElecBook.getBookNo());
		funderSplit.setPyerOutAcctNo(pyerElecBook.getOutAcctNo());
		funderSplit.setPyeeSrcTp("F");
		funderSplit.setPyeeId(orderLogRefund.getFunderId());//资方编号
		funderSplit.setPyeeAcctNo(pyeeElecBook.getAcctNo());
		funderSplit.setPyeeName(orderLogRefund.getFunderName());//商户名称
		funderSplit.setPyerOutAcctNo(pyeeElecBook.getOutAcctNo());
		funderSplit.setPyerBookNo(pyeeElecBook.getBookNo());
		funderSplit.setSplitStatus("1");//1-已登记、2-分账中、3-已分账、4-分账失败 5-已记账
		boolean flag = orderLogSplitService.saveInfo(funderSplit);
		if(!flag){
			return R.failed("登记失败");
		}
		return R.ok(funderSplit);
	}

	/**
	 * 平台营销分账 TODO
	 * @return
	 */
	public R platMarketSplit(OrderLogAdjust orderLogAdjust,OrderLogRefund orderLogRefund,ElecBookBatchQueryRespDto.ElecBook pyerElecBook,ElecBookQueryRespDto elecBookQueryRespDto ){
		//登记分账信息表-平台营销费
		OrderLogSplit platSplit = new OrderLogSplit();
		platSplit.setSplitId(sequence.nextNo());
		platSplit.setOrderId(orderLogRefund.getRefundId());//订单号
		platSplit.setSplitType("06");//00 分平台营销费
		platSplit.setSplitAmt(orderLogAdjust.getAdjustAmt());//分账金额
		platSplit.setPyerSrcTp("M");
		platSplit.setPyerId(orderLogRefund.getMerchantId());
		platSplit.setPyerName(orderLogRefund.getMerchantName());
		platSplit.setPyerAcctNo(pyerElecBook.getAcctNo());//主体账簿号
		platSplit.setPyerBookNo(pyerElecBook.getBookNo());
		platSplit.setPyeeSrcTp("P");
		platSplit.setPyeeId(elecBookQueryRespDto.getBlngSrcId());//平台编号
		platSplit.setPyeeName(elecBookQueryRespDto.getAcctName());//平台名称
		platSplit.setPyeeAcctNo(elecBookQueryRespDto.getAcctNo());
		platSplit.setPyerBookNo(elecBookQueryRespDto.getBookNo());
		platSplit.setSplitStatus("0");//0-已登记、1-已分账、2-已记账
		boolean flag = orderLogSplitService.saveInfo(platSplit);
		if(!flag){
			return R.failed("登记失败");
		}
		return R.ok(platSplit);
	}

	/**
	 * 商户营销分账 TODO
	 * @return
	 */
	public R mchMarketSplit(OrderLogAdjust orderLogAdjust,OrderLogRefund orderLogRefund,ElecBookBatchQueryRespDto.ElecBook pyerElecBook,ElecBookQueryRespDto elecBookQueryRespDto ){
		//登记分账信息表-商户营销费
		OrderLogSplit mchMarketSplit = new OrderLogSplit();
		mchMarketSplit.setSplitId(sequence.nextNo());
		mchMarketSplit.setOrderId(orderLogRefund.getRefundId());//订单号
		mchMarketSplit.setSplitType("07");//07 分商户营销费
		mchMarketSplit.setSplitAmt(orderLogAdjust.getAdjustAmt());//分账金额
		mchMarketSplit.setPyerSrcTp("M");
		mchMarketSplit.setPyerId(orderLogRefund.getMerchantId());
		mchMarketSplit.setPyerName(orderLogRefund.getMerchantName());
		mchMarketSplit.setPyerAcctNo(pyerElecBook.getAcctNo());//主体账簿号
		mchMarketSplit.setPyerBookNo(pyerElecBook.getBookNo());
		mchMarketSplit.setPyeeSrcTp("M");
		mchMarketSplit.setPyeeId(orderLogRefund.getMerchantId());//商户编号
		mchMarketSplit.setPyeeName(orderLogRefund.getMerchantName());//商户名称
		mchMarketSplit.setPyeeAcctNo(elecBookQueryRespDto.getAcctNo());
		mchMarketSplit.setPyerBookNo(elecBookQueryRespDto.getBookNo());
		mchMarketSplit.setSplitStatus("0");//0-已登记、1-已分账、2-已记账
		boolean flag = orderLogSplitService.saveInfo(mchMarketSplit);
		if(!flag){
			return R.failed("登记失败");
		}
		return R.ok(mchMarketSplit);
	}

	/**
	 * TODO 统一退款
	 * @return
	 */
	public R refund(OrderLogRefund orderLogRefund){
		try {
			//TODO 1.商户退回客户首付金额 2.查询借据表已经还款金额 商户退回客户已经还款金额（逾期金额也退）（支付通道流水表创建）
			RefundDto refundDto = new RefundDto();
			refundDto.setNoticeURL(orderLogRefund.getNotifyUrl());
			refundDto.setTxSN("");//退款交易流水号
			refundDto.setPaymentTxSN("");//原支付交易流水号
			refundDto.setSourceTxTime("");//原支付交易时间,格式：yyyyMMdd
			refundDto.setAmount("");//退款金额，单位：分，不能大于可退款金额
			refundDto.setCancelAmount("");//撤销金额
//			refundDto.setSplitItemsList("");//分账结算域
			R fefundResult = cpcnServiceFeign.refund(refundDto);
			if(fefundResult.isFail()){
				return R.failed("调退款失败！");
			}

			return R.ok();
		} catch (Exception e) {
			e.printStackTrace();
			return R.failed();
		}
	}

	/**
	 * 退款订单创建通道支付流水表
	 * @return
	 */
	public R orderLogGalleryCreate(){
		try {
			OrderLogGallery orderLogGallery = new OrderLogGallery();
			orderLogGallery.setGalleryOrderId(sequence.nextNo());
			orderLogGallery.setOrderId("");//所属订单编号
			orderLogGallery.setOrderType("01");//订单类别 -退款
			orderLogGallery.setPyerNo("");//付款方编号
			orderLogGallery.setPyerId("");//付款方账号
			orderLogGallery.setPyerName("");//付款方名称
			orderLogGallery.setPyeeNo("");//收款方编号 商户退款备付金账户
			orderLogGallery.setPyeeId("");//收款方账号
			orderLogGallery.setPyeeName("");//收款方名称
			orderLogGallery.setAmt(BigDecimal.valueOf(2.00));//交易金额
			orderLogGallery.setGalleryFeeAmt(BigDecimal.valueOf(3.00));//渠道手续费
			orderLogGallery.setActualAmt(BigDecimal.valueOf(3.01));//实际到账金额
			orderLogGallery.setTrxStatus("");//交易状态
			orderLogGallery.setCreatedTime(LocalDateTime.now());//创建时间
			orderLogGallery.setDeletedFlag("N");//删除标记
			orderLogGalleryService.saveInfo(orderLogGallery);
			return R.ok();
		} catch (Exception e) {
			log.error("退款订单创建通道支付流水表失败！！", e);
			return R.failed();
		}
	}

	/**
	 * 更新退款订单状态
	 * @param orderLogRefund
	 * @return
	 */
	public Boolean updateRefundInfo(OrderLogRefund orderLogRefund){
		orderLogRefund.setRefundStatus("2");//1 未退款、2 退款中、3 已退款 4 退款失败
		orderLogRefund.setUpdatedTime(LocalDateTime.now());
		return orderLogRefundService.updateById(orderLogRefund);
	}

	/**
	 * 根据所属源订单号查询订单调整记录
	 * @param orderId
	 * @return
	 */
	public List<OrderLogAdjust> queryAdjustInfoByOrderId(String orderId){
        //根据订单号查询营销
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("order_id",orderId);
		List<OrderLogAdjust> orderLogAdjustList = orderLogAdjustService.list(wrapper);
		return orderLogAdjustList;
	}


	/**
	 * TODO 当状态为受理中 轮询备付金账户金额，当备付金金额充足，发起退款
	 * @return
	 */
	public R pollingRefundStatus(PollingRefundStatusReqDto reqDto){
		try {
			OrderLogRefund orderLogRefund = new OrderLogRefund();
			orderLogRefund.setRefundStatus("1");//退款状态 1 未退款、2 退款中、3 已退款 4 退款失败

			return R.ok();
		} catch (Exception e) {
			log.error("轮询备付金账户金额异常！！", e);
			return R.failed();
		}
	}

	/**
	 * 退款结果通知
	 * 1.入参校验
	 * 2.更新退款订单流水表和退款支付通道流水表的订单状态
	 * 4.如果退款成功，则调信贷中心，额度恢复   TODO 退款失败接着退款直至成功
	 * 5.调信贷中心，更新还款计划
	 * 6.更新分账信息表 资方 营销 商户账户
	 * 7.调营销系统，营销退款回滚
	 * @param reqDto
	 * @return
	 */
	public R refundResultNotify(RefundResultNotifyReqDto reqDto){
		try {
			//TODO 1.根据退款查询接口返回参数
			//2.更新退款订单流水表状态
			OrderLogRefund orderLogRefund = new OrderLogRefund();
			List<JSON> rfndDetailList = reqDto.getRfndDetailList();

			BeanUtils.copyProperties(reqDto, orderLogRefund);

			//更新借据还款计划
			UpdatePaymentPlanReqDto updatePaymentPlanReqDto = new UpdatePaymentPlanReqDto();
			updatePaymentPlanReqDto.setOrderType("2");//订单类型 -还款
			updatePaymentPlanReqDto.setOrderId(reqDto.getRfndOrdId());//还款/退款订单编号
			updatePaymentPlanReqDto.setRepayDate(new Date());//日期
			R updateRepaymentPlan = intoFeign.repaymentPlanUpdate(updatePaymentPlanReqDto);
			if(updateRepaymentPlan.isFail()){
				return R.failed(RespCode.FAIL.value(), "更新借据还款计划失败");
			}

			//TODO 恢复额度


			//更新分账信息表
			OrderLogSplit orderLogSplit = new OrderLogSplit();
			orderLogSplit.setOrderId("");
			orderLogSplit.setSplitStatus("");//分账状态 -已记账
			//TODO 调营销系统 营销回退

			return R.ok();
		} catch (Exception e) {
			e.printStackTrace();
			return R.failed();
		}
	}

	/**
	 * 退款成功后恢复额度
	 * @return
	 */
	public void recoverQuota(OrderLogRefund orderLogRefund){
		QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
		//根据源支付订单号查询信息
		quotaChangeReqDto.setMerchantId("");//商户编号
		quotaChangeReqDto.setCustomerId("");//客户编号
		quotaChangeReqDto.setChangeType("03");//变更类型 -恢复额度
		quotaChangeReqDto.setChangeAmout(BigDecimal.valueOf(2.00));//变更金额
		R recoverQuota = intoFeign.quotaChange(quotaChangeReqDto);
		if(recoverQuota.isFail()){
			log.info("调信贷中心恢复额度服务失败，失败原因：【{}】",recoverQuota.getMsg());
		}
	}

	/**
	 * 退款订单查询
	 * @param reqDto
	 * @return
	 */
	public R queryOrderRefund(OrderRefundQueryReqDto reqDto){
		try {
			//参数校验
			reqDto.validateParam();
			//根据退款订单号，或外部退款订单号查询退款订单表
			QueryWrapper wrapper = new QueryWrapper();
			if(StringUtils.isNotEmpty(reqDto.getOutRefundId())){
				wrapper.eq("out_refund_id",reqDto.getOutRefundId());
			}
			if(StringUtils.isNotEmpty(reqDto.getRefundId())){
				wrapper.eq("refund_id",reqDto.getRefundId());
			}
			List<OrderLogRefund> list = orderLogRefundService.list(wrapper);
			if(list.isEmpty()){
				return R.failed("未查询到退款订单信息！");
			}
			//组返回参数
			OrderRefundQueryRespDto orderRefundQueryRespDto =new OrderRefundQueryRespDto();
			List<OrderRefundQueryRespDto.RefundDetail> refundDetailList = new ArrayList<>();
			for(OrderLogRefund logRefund:list){
				//获取父退款订单记录
				if(StringUtils.isEmpty(logRefund.getPrntRefundId())){
					BeanUtils.copyProperties(logRefund, orderRefundQueryRespDto);
					orderRefundQueryRespDto.setCreatedTime(logRefund.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
					continue;
				}
				//获取子退款订单记录
				OrderRefundQueryRespDto.RefundDetail refundDetail = new OrderRefundQueryRespDto.RefundDetail();
				BeanUtils.copyProperties(logRefund, refundDetail);
				refundDetail.setSubRefundId(logRefund.getRefundId());
				refundDetail.setCreatedTime(logRefund.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
				refundDetail.setUpdatedTime(logRefund.getUpdatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
				refundDetail.setReqTime(logRefund.getReqTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
				refundDetailList.add(refundDetail);
			}
			orderRefundQueryRespDto.setRfndDetailList(refundDetailList);
			return R.ok(orderRefundQueryRespDto);
		} catch (Exception e) {
			log.error("查询退款订单信息，处理异常失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

}