package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.AmtSplitAcctReqDto;
import com.sunyard.woopay.service.account.dto.req.BookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.order.exception.OrderException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description:账户中心记账类服务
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

	/**
	 * 账户中心-资金分账
	 * @param bookList
	 * @return
	 */
	 public  boolean tradeAcctSplit(List<OrderLogSplit> bookList){
		 log.info("调账户中心-资金记账开始");
		 if(bookList.size()<=0){
			 log.info("该订单没有需要记账的分账流水！");
		 	return true;
		 }
		 AmtSplitAcctReqDto reqDto = new AmtSplitAcctReqDto();
		 List<AmtSplitAcctReqDto.SplitInfo> splitInfos = new ArrayList<>();
		 for(OrderLogSplit orderLogSplit : bookList){
			 AmtSplitAcctReqDto.SplitInfo splitInfo = new AmtSplitAcctReqDto.SplitInfo();
			 splitInfo.setSplitId(orderLogSplit.getSplitId());
			 splitInfo.setPayBookNo(orderLogSplit.getPyerBookNo());
			 splitInfo.setRecvBookNo(orderLogSplit.getPyeeBookNo());
			 splitInfo.setSplitAmount(orderLogSplit.getSplitAmt().toString());
			 switch (SplitTypeEnum.get(orderLogSplit.getSplitType())) {
				 case PLATFORM:
					 splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_PAY.getCode());
					 break;
				 case MCH_REFUND_COVER:
					 splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_PAY.getCode());
					 break;
				 case FUN_LEND:
					 splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_PAY.getCode());
					 break;
				 case MARK_LEND:
					 splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_MKT.getCode());
					 break;
				 case REFUND_FUN:
					 splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_REFUND.getCode());
					 break;
				 case REFUND_MCH:
					 splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_REFUND.getCode());
					 break;
				 case REFUND_MARK:
					 splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_MKT_REFUND.getCode());
					 break;
				 default:
					 log.info("暂不支持该分账类型记账！");
				 	return false;
			 }
			/* if(orderLogSplit.getSplitType().equals(SplitTypeEnum.PLATFORM.getCode())
			 || orderLogSplit.getSplitType().equals(SplitTypeEnum.MCH_REFUND_COVER.getCode())
			 ||orderLogSplit.getSplitType().equals(SplitTypeEnum.FUN_LEND.getCode())
			 || orderLogSplit.getSplitType().equals(SplitTypeEnum.MARK_LEND.getCode())){
				 splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_PAY.getCode());
			 }else if(SplitTypeEnum.REFUND_FUN.getCode().equals(orderLogSplit.getSplitType())
		 	|| SplitTypeEnum.REFUND_MCH.getCode().equals(orderLogSplit.getSplitType())){
				 splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_REFUND.getCode());
			 }else if(SplitTypeEnum.REFUND_MARK.getCode().equals(orderLogSplit.getSplitType())){
				 splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_MKT_REFUND.getCode());
			 }*/
			 splitInfos.add(splitInfo);
		 }
		 reqDto.setSplitInfos(splitInfos);
		 log.info("调账户中心接口，进行资金分账入参：{}",reqDto);
		 R result = accountFeign.tradeAcctSplit(reqDto,SecurityConstants.FROM_IN);
		 if(result.isFail()){
			 log.info("调账户中心接口，进行资金分账失败！失败原因：{}",result.getMsg());
			 return false;
		 }
		 log.info("调账户中心接口，进行资金分账出参：{}",result.getData());
	 	return true;
	}

	/**
	 * 调账户中心查询账簿信息
	 * @param orderLogPay
	 * @param orderType
	 * @return
	 */
	public R queryElecBook(OrderLogPay orderLogPay,String orderType){
		BookBatchQueryReqDto reqDto = new BookBatchQueryReqDto();
		List<BookBatchQueryReqDto.ElecBookReqDto> elecBookList = new ArrayList<>();
		if(orderType.equals(OrderTypeEnum.PAY.getCode())
				&& BizTypeEnum.STAGE.getCode().equals(orderLogPay.getBizType())){ //00-支付 平台
			log.info("查平台信息!");
			R coreResult = coreFeign.getPTDetail(SecurityConstants.FROM_IN);
			log.info("查平台信息出参{}",coreResult);
			if(coreResult.isFail() || coreResult.getData() == null){
				return R.failed("查平台信息失败");
			}
			Map coreOrganInfo = (Map) coreResult.getData();
			//商户账簿信息 01-收款账簿，02-退款备付金账簿，03-营销账簿，04-服务费账簿，05-资金账簿 06 冻结账簿 07 在途账簿
			elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(BlngSrcTpEnum.MERCHANT.getCode(),orderLogPay.getMerchantId(),orderLogPay.getGalleryId(),AcctBookTypeEnum.REFUND_PRE_BOOK.getCode()));
			elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(BlngSrcTpEnum.PLATFORM.getCode(),coreOrganInfo.get("organId").toString(),orderLogPay.getGalleryId(),AcctBookTypeEnum.PLAT_BOOK.getCode()));
			elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(BlngSrcTpEnum.MERCHANT.getCode(),orderLogPay.getMerchantId(),orderLogPay.getGalleryId(), AcctBookTypeEnum.PEND_BOOK.getCode()));
		}else if(orderType.equals(OrderTypeEnum.REFUND.getCode())){ //01-退款 资方
			elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(BlngSrcTpEnum.MERCHANT.getCode(),orderLogPay.getMerchantId(),orderLogPay.getGalleryId(),AcctBookTypeEnum.REFUND_PRE_BOOK.getCode()));
			elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(BlngSrcTpEnum.MERCHANT.getCode(),orderLogPay.getMerchantId(),orderLogPay.getGalleryId(), AcctBookTypeEnum.FREE_BOOK.getCode()));
			//资方已放款完成
			if (BizTypeEnum.STAGE.getCode().equals(orderLogPay.getBizType())
					&& orderLogPay.getFunderPayStatus().equals(FunderPayStatusEnum.NOTIFY_SUCCESS.getCode())) {
				elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(BlngSrcTpEnum.FUNDER.getCode(),orderLogPay.getFunderId(),orderLogPay.getGalleryId(),AcctBookTypeEnum.FUNDER_BOOK.getCode()));
				//资方放款中，则等待资方放款完成后再分账
			}else if(BizTypeEnum.STAGE.getCode().equals(orderLogPay.getBizType()) &&
					(!orderLogPay.getFunderPayStatus().equals(FunderPayStatusEnum.WAIT_FUNDER_PAY.getCode()))){
				log.info("需等待资方垫支完成才可进行退款分账操作！");
				throw new OrderException("需等待资方垫支完成才可进行退款分账操作");
			}
		}
		reqDto.setElecBookReqDtos(elecBookList);
		log.info("调账户中心查询账簿信息入参：{}",reqDto);
		R acctResult = accountFeign.batchQueryElecBook(reqDto, SecurityConstants.FROM_IN);
		if(acctResult.isFail()){
			return acctResult;
		}
		BookBatchQueryRespDto mElecBookDto = ConvertUtils.convertData(acctResult.getData(),BookBatchQueryRespDto.class);
		List<BookBatchQueryRespDto.ElecBookRespDto>  mElecBookList = mElecBookDto.getElecBookRespDtos();
		if(mElecBookList.isEmpty()){
			return R.failed("查询商户账簿信息为空！");
		}
		log.info("调账户中心查询账簿信息出参：{}",mElecBookDto);
		return R.ok(mElecBookList);
	}
	/**
	 * 放款 调账户中心查询账簿信息
	 * @return
	 */
	public R queryLoanElecBook(OrderLogPay orderLogPay){
		BookBatchQueryReqDto reqDto = new BookBatchQueryReqDto();
		List<BookBatchQueryReqDto.ElecBookReqDto> elecBookList = new ArrayList<>();
		//商户账簿信息 01-收款账簿
		elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(BlngSrcTpEnum.MERCHANT.getCode(),orderLogPay.getMerchantId(),orderLogPay.getGalleryId(),AcctBookTypeEnum.PEND_BOOK.getCode()));
		//商户对应的资金方 05 资金账簿
		elecBookList.add(new BookBatchQueryReqDto.ElecBookReqDto(BlngSrcTpEnum.FUNDER.getCode(),orderLogPay.getFunderId(),orderLogPay.getGalleryId(),AcctBookTypeEnum.FUNDER_BOOK.getCode()));
		reqDto.setElecBookReqDtos(elecBookList);
		log.info("调账户中心查询账簿信息入参：{}",reqDto);
		R acctResult = accountFeign.batchQueryElecBook(reqDto, SecurityConstants.FROM_IN);
		if(acctResult.isFail()){
			return acctResult;
		}
		BookBatchQueryRespDto mElecBookDto = ConvertUtils.convertData(acctResult.getData(),BookBatchQueryRespDto.class);
		List<BookBatchQueryRespDto.ElecBookRespDto>  mElecBookList = mElecBookDto.getElecBookRespDtos();
		if(mElecBookList.isEmpty()){
			return R.failed("查询商户账簿信息为空！");
		}
		log.info("调账户中心查询账簿信息出参：{}",mElecBookDto);
		return R.ok(mElecBookList);
	}

}
