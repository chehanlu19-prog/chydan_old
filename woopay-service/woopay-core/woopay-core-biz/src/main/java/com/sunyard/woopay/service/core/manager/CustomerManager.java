package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.codingapi.tx.annotation.TxTransaction;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreCustomerLoginInfo;
import com.sunyard.woopay.service.core.dto.req.CustomerLoginDto;
import com.sunyard.woopay.service.core.service.CoreCustomerInfService;
import com.sunyard.woopay.service.core.service.CoreCustomerLoginInfoService;
import com.sunyard.woopay.service.order.dto.req.order.OrderLinkCustomerReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/6/13 15:01
 */

@Service
@Slf4j
public class CustomerManager {

	@Autowired
	private CoreCustomerLoginInfoService customerService;

	@Autowired
	private CoreCustomerInfService coreCustomerInfService;

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;


	/**
	 * 用户登录， 记录用户登录信息。
	 * 根据用户编号查询用户基本信息，如果为空，则插入一条记录。
	 * 如果订单号存在，就更新订单信息，主要是将customerId 更新到订单中。
	 *
	 * @param dto
	 * @return
	 */
	@TxTransaction
	@Transactional(rollbackFor = Exception.class)
	public R customerLogin(CustomerLoginDto dto) {
		try {
			CoreCustomerLoginInfo info = new CoreCustomerLoginInfo();
			BeanUtils.copyProperties(dto, info);
			info.setDevcinfo(JSONObject.toJSONString(dto.getDevcInfo()));
			info.setLoginTime(LocalDateTime.parse(dto.getLoginInfo().getLoginTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
			customerService.save(info);

			// 查询客户信息
			CoreCustomerInf customerInf = coreCustomerInfService.getById(dto.getCustomerId());
			if (customerInf == null) {
				log.info("新用户登录，保存用户的基本信息：{}", JSONUtil.toJsonStr(dto));
				customerInf = new CoreCustomerInf();
				customerInf.setCustomerId(dto.getCustomerId());
				customerInf.setCustomerName(dto.getCustomerName());
				customerInf.setPhoneNumber(dto.getPhoneNumber());
				customerInf.setUnionId(dto.getUnionId());
				customerInf.setCreatedTime(LocalDateTime.now());
				customerInf.setUpdatedTime(LocalDateTime.now());
				customerInf.setFaceRecognition("01");
				customerInf.setRealNameStatus("01");
				customerInf.setCustomerStatus("01");
				customerInf.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
				coreCustomerInfService.save(customerInf);
			}
			if (StringUtils.isNotEmpty(dto.getOutOrderId())) {
				// 如果有订单信息
				OrderLinkCustomerReqDto orderReqDto = new OrderLinkCustomerReqDto();
				orderReqDto.setOutOrderId(dto.getOutOrderId());
				orderReqDto.setCustomerId(dto.getCustomerId());
				log.info("订单设置用户id入参：{}", JSONUtil.toJsonStr(orderReqDto));
				woopayOrderFeign.customerOrder(orderReqDto, SecurityConstants.FROM);
			}
			return R.ok();
		} catch (Exception e) {
			log.error("订单用户关联关系异常：{}", e.getMessage());
			return R.failed(ResultCode.FAIL.getCode(), ResultCode.FAIL.getMsg());
		}
	}

}
