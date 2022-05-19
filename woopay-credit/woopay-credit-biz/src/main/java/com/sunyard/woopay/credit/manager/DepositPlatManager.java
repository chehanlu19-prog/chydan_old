package com.sunyard.woopay.credit.manager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @version 1.0
 * @Description 保证金平台记录
 * @Author: lvzhen
 * @Date: 2022/5/18 16:46
 */

@Service
@Slf4j
public class DepositPlatManager {


	@Autowired
	private CrDepositFunderFlowService depositFunderFlowService;

	@Autowired
	private CrDepositFunderInfoService depositFunderInfoService;

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;


	/**
	 * 增加平台保证金变动信息
	 *
	 * @return
	 */
	public void saveDepositPlat(DepositDTO dto) {
		log.info("平台保证金变动记录：订单{}执行{}操作", dto.getOrderId(), dto.getChangeType());
		// 先查询出平台的可用余额和冻结余额。
		CrDepositFunderInfo depositFunderInfo = depositFunderInfoService.getOne(new LambdaQueryWrapper<CrDepositFunderInfo>()
				.eq(CrDepositFunderInfo::getOperator, "P").last("order by id desc limit 1"));
		if (depositFunderInfo == null) {
			// 插入一条记录。数据铺底方式,查询出资方的保证金金额。
			CrDepositFunderInfo info = depositFunderInfoService.getOne(new LambdaQueryWrapper<CrDepositFunderInfo>()
					.eq(CrDepositFunderInfo::getOperator, "F").last("order by id desc limit 1"));
			if (info != null) {
				CrDepositFunderInfo item = new CrDepositFunderInfo();


			}
		}
		PayOrderQueryReqDto orderDto = new PayOrderQueryReqDto();
		orderDto.setOrderId(dto.getOrderId());
		R r = woopayOrderFeign.payOrderQuery(orderDto);
		if (r.isFail()) {
			log.info("订单：{}不存在", dto.getOrderId());
			return;
		}
		OrderLogPay orderLogPay = ConvertUtils.convertData(r.getData(), OrderLogPay.class);
		if (orderLogPay == null) {
			log.info("订单：{}不存在", dto.getOrderId());
			return;
		}
		CrDepositFunderFlow crDepositFunderFlow = new CrDepositFunderFlow();
		crDepositFunderFlow.setFunderId(orderLogPay.getFunderId());
		crDepositFunderFlow.setFunderName(orderLogPay.getFunderName());
		crDepositFunderFlow.setChangedTime(LocalDateTime.now());
		crDepositFunderFlow.setOperator("P");
		crDepositFunderFlow.setNoticeType(dto.getChangeType());
		// type 只有冻结和解冻。如果是冻结。则可用减，解冻余额加；反着相反。
		if ("00".equals(dto.getChangeType())) {
			crDepositFunderFlow.setUsableAmt(depositFunderInfo.getUsableAmt().subtract(dto.getAmt()));
			crDepositFunderFlow.setFrozenAmt(depositFunderInfo.getFrozenAmt().add(dto.getAmt()));
			crDepositFunderFlow.setChangeUsableAmt(BigDecimal.ZERO.subtract(dto.getAmt()));
			crDepositFunderFlow.setChangeFrozenAmt(BigDecimal.ZERO.add(dto.getAmt()));
		} else {
			crDepositFunderFlow.setUsableAmt(depositFunderInfo.getUsableAmt().add(dto.getAmt()));
			crDepositFunderFlow.setFrozenAmt(depositFunderInfo.getFrozenAmt().subtract(dto.getAmt()));
			crDepositFunderFlow.setChangeUsableAmt(BigDecimal.ZERO.add(dto.getAmt()));
			crDepositFunderFlow.setChangeFrozenAmt(BigDecimal.ZERO.subtract(dto.getAmt()));
		}
		crDepositFunderFlow.setOrderId(dto.getOrderId());

		depositFunderFlowService.save(crDepositFunderFlow);

	}


}
