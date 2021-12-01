package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.OrderLogWithdraw;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.data.mapper.OrderLogWithdrawMapper;
import com.sunyard.woopay.exchange.dto.AcctWithdrawReqDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 提现
 * @Author : zyf
 * @Date : 2021/11/28 09:44
 * @Version : 1.0
 */
@Slf4j
@Service("acctWithdrawService")
public class AcctWithdrawServiceImpl extends AbstractCommonReqService<AcctWithdrawReqDto> {

	@Autowired(required = false)
	private AcctInfoMainMapper acctInfoMainMapper;

	@Autowired(required = false)
	private AcctInfoElecBookMapper acctInfoElecBookMapper;

	@Autowired(required = false)
	private OrderLogWithdrawMapper orderLogWithdrawMapper;

	@Override
	public void bizValidate(ApiReqDto request, AcctWithdrawReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, AcctWithdrawReqDto reqContentDto, Map<String, Object> context) {
		//查询账户信息表
		log.debug("请求查询账户信息表：【所属源类型：{},所属源编号{}】",reqContentDto.getBlngSrcTp(),reqContentDto.getBlngSrcId());
		List<AcctInfoMain> acctInfoMainList = new ArrayList<AcctInfoMain>();
		Map<String,Object> map = new HashMap<>();
		map.put("blngSrcId",reqContentDto.getBlngSrcId());
		map.put("blngSrcTp",reqContentDto.getBlngSrcTp());
		acctInfoMainList = acctInfoMainMapper.selectByMap(map);
		if(acctInfoMainList == null || acctInfoMainList.size() == 0){
			//无账户信息
			throw new OrderPayDealException(OrderPayDealError.NO_ACCT_INFO_MAIN_ERROR);
		}
		if(acctInfoMainList.size() > 1){
			//账户信息异常，一个所属源只能有一个账户
			throw new OrderPayDealException(OrderPayDealError.ACCT_INFO_MAIN_NUM_ERROR);
		}
		AcctInfoMain acctInfoMain = acctInfoMainList.get(0);
		if(acctInfoMain.getStatus() != "00"){
			//账户状态异常
			throw new OrderPayDealException(OrderPayDealError.ACCT_NO_STATUS_ERROR);
		}

		//查询电子账簿表
		AcctInfoElecBook acctInfoElecBook = acctInfoElecBookMapper.selectById(reqContentDto.getAcctNo());
		if(acctInfoElecBook == null){
			//账簿信息不存在
			throw new OrderPayDealException(OrderPayDealError.NO_ACCT_INFO_ELEC_BOOK_ERROR);
		}
		if(acctInfoElecBook.getAcctNo() != acctInfoMain.getAcctNo()){
			//该账簿不属于该所属源
			throw new OrderPayDealException(OrderPayDealError.ELEC_BOOK_AND_SOURCE_ID_ERROR);
		}
		if(acctInfoElecBook.getBookType() != "01"){
			//该账簿不是收款户
			throw new OrderPayDealException(OrderPayDealError.ELEC_BOOK_TYPE_ERROR);
		}
		if(acctInfoElecBook.getStatus() != "00"){
			//账簿状态异常
			throw new OrderPayDealException(OrderPayDealError.ACCT_NO_STATUS_ERROR);
		}
		if(acctInfoElecBook.getUsableAmt().compareTo(reqContentDto.getAmt()) == -1){
			//收款账簿可用余额小于提现金额
			throw new OrderPayDealException(OrderPayDealError.LOW_USABLED_AMT_ERROR);
		}

		//去订单中心生成提现订单
		saveAcctWithdraw(acctInfoElecBook,reqContentDto);

		//调通道前置接口去提现


		return null;
	}

	//在订单中心生成提现订单
	private void saveAcctWithdraw(AcctInfoElecBook acctInfoElecBook, AcctWithdrawReqDto reqContentDto) {
		OrderLogWithdraw orderLogWithdraw = new OrderLogWithdraw();
		orderLogWithdraw.setOrderId("");//订单编号
		orderLogWithdraw.setOutOrderId(reqContentDto.getOutWithdrawId());//外部订单编号
		orderLogWithdraw.setRequestTime(LocalDateTime.now());//请求时间
		orderLogWithdraw.setBizScenes("06");//支付场景-提现
		orderLogWithdraw.setBlngSrcTp(reqContentDto.getBlngSrcTp());//所属源类型
		orderLogWithdraw.setBlngSrcId(reqContentDto.getBlngSrcId());//所属源编号
		orderLogWithdraw.setAcctNo(reqContentDto.getAcctNo());//账簿号
		orderLogWithdraw.setAmt(reqContentDto.getAmt());//提现金额
		orderLogWithdraw.setBkAcctId(reqContentDto.getBkAcctId());//银行收款账户编号
		orderLogWithdraw.setCurrency("CNY");//币种
		orderLogWithdraw.setOrderStatus("00");//订单状态-已受理
		orderLogWithdraw.setCreatedTime(LocalDateTime.now());//创建时间
		int i = orderLogWithdrawMapper.insert(orderLogWithdraw);
		if(i != 1){
			//订单中心生成提现订单失败
			throw new OrderPayDealException(OrderPayDealError.ORDER_DATA_INSERT_ERROR);
		}
	}


}
