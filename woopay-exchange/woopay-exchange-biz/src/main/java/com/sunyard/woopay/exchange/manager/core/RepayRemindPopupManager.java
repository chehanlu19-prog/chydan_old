package com.sunyard.woopay.exchange.manager.core;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.RepayRemindPopupDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerRepayRemindPopupReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerRepayRemindPopupResDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:还款提醒弹窗提示
 * @author: ali.lv
 * @create: 2023/3/30 10:40
 **/
@Slf4j
@Service
public class RepayRemindPopupManager {

	@Autowired
	private ChydanCoreFeign chydanCoreFeign;


	public NewApiRespDto repayRemindPopup(CustomerRepayRemindPopupReqDto req){

		CustomerRepayRemindPopupResDto remindPopupResDto = new CustomerRepayRemindPopupResDto();
		remindPopupResDto.setResult("S");
		remindPopupResDto.setResultMsg("操作成功");
		RepayRemindPopupDto repayRemindPopupDto = BeanUtils.copyProperties(req,RepayRemindPopupDto.class);
		SingleResponse response = chydanCoreFeign.repayRemindPopup(repayRemindPopupDto);
		if(!response.isSuccess()){
			remindPopupResDto.setResult("F");
			remindPopupResDto.setResultMsg(response.getErrMessage());
		}
		return NewApiRespDto.success(NewResponseDto.successResp(remindPopupResDto));
	}

}
