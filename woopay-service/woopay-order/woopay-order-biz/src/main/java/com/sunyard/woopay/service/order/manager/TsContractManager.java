package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.order.dto.req.QueryTsContractReqDto;
import com.sunyard.woopay.service.order.service.OrderContractInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName: TsContractManager
 * @Deescription: 分期合同-用户
 * @Author: taoye
 * @Date: 2022/3/31 12:47
 * @Version: V1.0
 **/
@Slf4j
@Service
@AllArgsConstructor
public class TsContractManager {

	@Autowired
	private OrderContractInfoService orderContractInfoService;

	/**
	 * 查询分期合同
	 * 只返回需要的字段
	 * @param queryTsContractReqDto
	 * @return
	 */
	public R refundResultNotify( QueryTsContractReqDto queryTsContractReqDto){

		//todo
		return  null;
	}
}
