package com.sunyard.woopay.service.core.controller;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.service.core.dto.CustomerSyncDto;
import com.sunyard.woopay.service.core.manager.CoreInnerInvokeManager;
import com.sunyard.woopay.service.core.service.CoreCustomerInfService;
import com.sunyard.woopay.service.core.service.CustomerService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class CoreCustomerInfoControllerTest {

	@Autowired
	private CustomerService customerService;

	@BeforeEach
	void setUp() {
		log.info("核心客户信息查询测试开始");
	}

	@AfterEach
	void tearDown() {
		log.info("核心客户信息查询测试结束");
	}

	@Test
	void sync() {
		ApiReqDto<CustomerSyncDto> apiReqDto = new ApiReqDto<>();
		apiReqDto.setVersion("1.0.0");
		apiReqDto.setSignType("NA");
		apiReqDto.setReqDate("20211211");
		apiReqDto.setReqTime("130901");
		apiReqDto.setSourceId("1001");
		apiReqDto.setSourceType("M");
		apiReqDto.setTransCode("1101");

		CustomerSyncDto customerSyncDto = new CustomerSyncDto();
		customerSyncDto.setCustomerId("20090808");
		customerSyncDto.setCustomerName("lisi");
		customerSyncDto.setPhoneNumber("13587650987");
		customerSyncDto.setUnionId("20211207");

		apiReqDto.setContent(customerSyncDto);

		ApiRespDto<ApiRespContentDto> sync = customerService.sync(apiReqDto);

		Assertions.assertNotNull(sync);

		Assertions.assertNotNull(sync.getContent());
	}

	@Test
	void auth() {
	}

	@Test
	void face() {
	}

	@Test
	void query() {
	}
}