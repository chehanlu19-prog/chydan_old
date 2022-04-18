package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.CertDownloadStatusEnum;
import com.sunyard.woopay.data.entity.AcctEsealEntInfo;
import com.sunyard.woopay.data.entity.OrderEsealCustInfo;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.order.dto.order.ContractFlowDto;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractTypeEnums;
import com.sunyard.woopay.service.order.service.OrderEsealCustInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/3/31 19:38
 */
@Slf4j
@Service
public class ContractAsyncManager {

	@Autowired
	private AccountServiceFeign accountServiceFeign;

	@Autowired
	private OrderEsealCustInfoService custInfoService;

	@Autowired
	private ContractDownLoadManager contractDownLoadManager;

	/**
	 * 签署合同完成更新签章信息
	 */
	@Async()
	public void aSync(ContractFlowDto dto) {
		try {
			Thread.sleep(500);
			// 更新企业
			if (dto.getMStatus() != null && CertDownloadStatusEnum.UNDOWNLOAD.getCode().equals(dto.getMStatus())) {
				log.info("开始更新企业{}证书状态", dto.getOrderLogPay().getMerchantId());
				AcctEsealEntInfo reqDto = new AcctEsealEntInfo();
				reqDto.setUserType("M");
				reqDto.setUserId(dto.getOrderLogPay().getMerchantId());
				reqDto.setDownloadStatus(CertDownloadStatusEnum.SIDNED.getCode());
				accountServiceFeign.updateEntEseal(reqDto, SecurityConstants.FROM_IN);
			}
			// 更新资方
			if (dto.getFStatus() != null && CertDownloadStatusEnum.UNDOWNLOAD.getCode().equals(dto.getFStatus())) {
				log.info("开始更新资方{}证书状态", dto.getOrderLogPay().getFunderId());

				AcctEsealEntInfo reqDto = new AcctEsealEntInfo();
				reqDto.setUserType("P");
				reqDto.setUserId(dto.getOrderLogPay().getMerchantId());
				reqDto.setDownloadStatus(CertDownloadStatusEnum.SIDNED.getCode());
				accountServiceFeign.updateEntEseal(reqDto, SecurityConstants.FROM_IN);
			}
			// 更新用户
			if (dto.getCStatus() != null && CertDownloadStatusEnum.UNDOWNLOAD.getCode().equals(dto.getCStatus())) {
				log.info("开始更新用户{}证书状态", dto.getOrderLogPay().getCustomerId());
				LambdaUpdateWrapper<OrderEsealCustInfo> updateWrapper = Wrappers.lambdaUpdate();
				custInfoService.update(updateWrapper
						.set(OrderEsealCustInfo::getDownloadStatus, CertDownloadStatusEnum.SIDNED.getCode())
						.eq(OrderEsealCustInfo::getCustomerId, dto.getOrderLogPay().getCustomerId()));
			}

			if (ContractTypeEnums.TS.getCode().equals(dto.getContractType())) {
				log.info("开始执行用户合同:{}下载...", dto.getContractId());
				contractDownLoadManager.downloadTsPdf(dto.getContractId());
			} else {
				log.info("开始执行商务合同:{}下载...", dto.getContractId());
				contractDownLoadManager.downloadApPdf(dto.getContractId());
			}

		} catch (InterruptedException e) {
			log.error("更新用户证书和下载合同文件异常：{}", e.getMessage());
			Thread.currentThread().interrupt();
		} catch (Exception e) {
			log.error("更新用户证书和下载合同文件异常：{}", e.getMessage());
		}
	}

}
