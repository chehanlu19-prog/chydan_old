package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.enums.FunderPayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.RefundStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.MchRefundNotifyReqDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.schedule.PaySplitSchedule;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description:支付分账
 * @Auther: li.xiang
 * @create: 2021/12/6
 */
@Slf4j
@Service
@AllArgsConstructor
public class RefundSplitManage {


	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired(required = false)
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private PaySplitSchedule paySplitSchedule;

	@Autowired
	private ExecutePaySplitDetail executePaySplitDetail;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogGalleryService orderLogGalleryService;
	/**
	 * 分账总流程
	 * 	退款分账 总流程
	 * 	退款备付金->商户收款账户
	 * 	退款备付金->资方收款账户
	 * 	退款备付金->商户营销账户
	 * 	平台营销账户->商户收款账户
	 * @return
	 */
	@Transactional
	public R refundDetail(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund) {
		try {
			//更新子退款流水状态-退款中
			orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), RefundStatusEnum.REFUNDING.getCode(), "");
			//退款分账
			refundSplitDetail(orderLogPay,orderLogRefund);
			//通道转账
			return R.ok();
		} catch (Exception e) {
			log.info("退款分账失败");
			return R.failed(e.getMessage());
		}
	}

	public R refundSplitDetail(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		log.info("退款分账开始");
		//通道余额转账参数列表
		List<OrderLogSplit> galleryList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookList = new ArrayList<>();
		if (orderLogRefund.getRefundType().equals("01")) {// 00 退支付单 01 退还款单
			log.info("还款订单无需分账！");
			return R.ok();
		}
		if (orderLogRefund.getRefundType().equals("00")) { //退支付单
			//查询支付的账簿信息 收款账簿+退款备付金账簿+营销账簿+平台收款账户
			R mchResult = accountManage.queryElecBook(orderLogPay, OrderTypeEnum.REFUND.getCode());//退款
			if (mchResult.isFail()) {
				return mchResult;
			}
			List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>) mchResult.getData();
			BookBatchQueryRespDto.ElecBookRespDto mchAcctElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
			BookBatchQueryRespDto.ElecBookRespDto mchRefundElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
			BookBatchQueryRespDto.ElecBookRespDto funderElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
			for (BookBatchQueryRespDto.ElecBookRespDto elecBook : mElecBookList) {
				switch (elecBook.getBookType()) {
					case "01": //收款账户
						BeanUtils.copyProperties(elecBook, mchAcctElecBook);
						break;
					case "02":
						//订单总金额>退款备付金金额时，提示退款备付金余额不足
						if (orderLogRefund.getOrderSumAmt().compareTo(elecBook.getUsableAmt()) > 1) {
							return R.failed("退款备付金余额不足");
						}
						BeanUtils.copyProperties(elecBook, mchRefundElecBook);
						break;
					case "05":
						BeanUtils.copyProperties(elecBook, funderElecBook);
					default:
				}
			}
			//商户收款户分账 生成分账流水 退首次支付金额 退款备付金-》商户收款户
			OrderLogSplit mchRefund = executePaySplitDetail.splitCreate("04", orderLogPay.getPayAmt(), orderLogRefund.getRefundId(), mchRefundElecBook, mchAcctElecBook);
			orderLogSplitService.saveInfo(mchRefund);
			bookList.add(mchRefund);

			OrderLogSplit funderRefundSplit = new OrderLogSplit();
			//资方分账 退垫资金额 退款备付金-》资金方账户
			if (orderLogPay.getFunderPayStatus().equals(FunderPayStatusEnum.FUNDER_PAY_SUCCESS.getCode())) { //已记账
				funderRefundSplit = executePaySplitDetail.splitCreate("05", orderLogPay.getFunderPayAmt(), orderLogRefund.getRefundId(), mchRefundElecBook, funderElecBook);
				orderLogSplitService.saveInfo(funderRefundSplit);
				galleryList.add(funderRefundSplit);
				bookList.add(funderRefundSplit);
			}
			//通道分账-》余额转账
			if (!paySplitSchedule.gallerySplit(galleryList)) {
				return R.failed("通道的余额转账失败！");
			}
			if(!accountManage.tradeAcctSplit(bookList)){
				return R.failed("调账户中心-资金分账失败！");
			}
			//批量更新分账信息 已记账
			orderLogSplitService.updateBatchSplitInfo(bookList, SplitStatusEnum.ACCT_SUCCESS.getCode());

			//更新退款订单表的落账处理状态为：已记账
			orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.ACCT_SUCCESS.getCode());

			//退还款的分账完成时，需要通知信贷中心，商户退款成功
			if(orderLogPay.getFunderPayStatus().equals(FunderPayStatusEnum.FUNDER_PAY_SUCCESS.getCode())){
				//调信贷中心.商户退款通知接口
				R refundNotify = intoFeign.mchRefundNotify(mchRefundNotifyReqDto(orderLogRefund,orderLogPay.getOrderId(),funderRefundSplit.getSplitId()));
				if(refundNotify.isFail()){
					return R.failed(RespCode.FAIL.value(), "调信贷中心：【商户退款通知失败】");
				}
			}
		}
		//TODO 退营销分账 根据订单号查询营销

		// TODO 调营销中心 核销营销
		return R.ok();
	}

	/**
	 * 商户退款通知
	 * @return
	 */
	public MchRefundNotifyReqDto mchRefundNotifyReqDto(OrderLogRefund orderLogRefund,String orderId, String galleryOrderId){
		MchRefundNotifyReqDto mchRefundNotifyReqDto = new MchRefundNotifyReqDto();
		mchRefundNotifyReqDto.setGalleryOrderId(galleryOrderId);
		mchRefundNotifyReqDto.setOrderId(orderId);
		mchRefundNotifyReqDto.setRefundAmt(orderLogRefund.getOrderShRefundAmt().toString());
		return mchRefundNotifyReqDto;
	}
}
