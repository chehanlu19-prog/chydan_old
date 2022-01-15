package com.sunyard.woopay.service.core.controller;

import com.sunyard.woopay.service.core.dto.req.StatCodeSaveDto;
import com.sunyard.woopay.service.core.manager.CoreCodeInfoManager;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j
public class CoreCodeInfoControllerTest {

	@Autowired
	private CoreCodeInfoManager coreCodeInfoManager;

	@Test
	public void generaterMultiStoreStatCode() {
		log.info("生成所有门店静态码");

		StatCodeSaveDto statCodeSaveDto = new StatCodeSaveDto();
		statCodeSaveDto.setOrganId("523578740114980864");
		coreCodeInfoManager.saveStatCodeInfo(statCodeSaveDto);

		log.info("完成所有门店静态码生成");
	}

	@Test
	public void generateSingleStoreStatCode() {
		log.info("生成单个门店静态码");

		StatCodeSaveDto statCodeSaveDto = new StatCodeSaveDto();
		statCodeSaveDto.setOrganId("523578740114980864");
		statCodeSaveDto.setStoreId("111113");
		coreCodeInfoManager.saveStatCodeInfo(statCodeSaveDto);

		log.info("生成完成单个门店静态码");
	}
}
