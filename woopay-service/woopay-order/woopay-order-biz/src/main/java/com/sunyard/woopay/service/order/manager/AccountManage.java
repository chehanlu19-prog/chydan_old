package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.ElecBookBatchQueryRespDto;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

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

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;
	private final OrderLogGalleryService orderLogGalleryService;
	/**
	 * 分账账户中心记账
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
	 * @param blngSrcTp
	 * @param blngSrcId
	 * @param galleryId
	 * @param bookType
	 * @return
	 */
	public R queryElecBook(String blngSrcTp, String blngSrcId, String galleryId, String bookType){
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
}
