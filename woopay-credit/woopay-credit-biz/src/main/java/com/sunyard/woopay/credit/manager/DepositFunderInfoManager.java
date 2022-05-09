package com.sunyard.woopay.credit.manager;

import com.sunyard.woopay.credit.dto.req.DepositPageReqDto;
import com.sunyard.woopay.credit.dto.resp.DepostTotalRespDto;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金资方
 * @date 2022/5/9 14:41
 */
@Service
@Slf4j
public class DepositFunderInfoManager {

	@Autowired
	private CrDepositFunderInfoService crDepositFunderInfoService;

	public DepostTotalRespDto queryTotalDeposit() {
		DepostTotalRespDto depostTotalRespDto = new DepostTotalRespDto();

		List<CrDepositFunderInfo> infos = crDepositFunderInfoService.queryAll();
		BigDecimal totalAmount = new BigDecimal(0);
		BigDecimal usableAmount = new BigDecimal(0);
		BigDecimal frozenAmount = new BigDecimal(0);
		for (CrDepositFunderInfo info : infos) {
			totalAmount = totalAmount.add(info.getTotalAmt());
			usableAmount = usableAmount.add(info.getUsableAmt());
			frozenAmount = frozenAmount.add(info.getFrozenAmt());
		}
		depostTotalRespDto.setTotalAmt(totalAmount);
		depostTotalRespDto.setUsableAmt(usableAmount);
		depostTotalRespDto.setFrozenAmt(frozenAmount);
		log.info("保证金看板汇总查询结果,{}", depostTotalRespDto);
		return depostTotalRespDto;
	}


	public List<CrDepositFunderFlow> downloadExcel(DepositPageReqDto dto){
		return null;
	}
}
