package com.sunyard.woopay.exchange.manager;


import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.exchange.dto.UserContractQueryReqDto;
import com.sunyard.woopay.exchange.dto.UserContractQueryRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:
 * @author: taoye
 * @create: 2022/3/31 11:30
 **/
@Slf4j
@Service
public class UserContractManager {

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;


	/**
	 * 查询用户合同列表分页
	 *
	 * @param
	 */
	private UserContractQueryRespDto validateDuplicate(UserContractQueryReqDto userContractQueryReqDto) {

		//todo
		return  null;
	}
}
