package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.service.order.dto.req.QueryTsContractReqDto;
import com.sunyard.woopay.service.order.dto.req.TsContractReqDto;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractTypeEnums;
import com.sunyard.woopay.service.order.service.OrderContractInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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

	@Autowired
	private ContractDownLoadManager contractDownLoadManager;

	/**
	 * 查询分期合同
	 * 只返回需要的字段
	 *
	 * @param queryTsContractReqDto
	 * @return
	 */
	public R<List<OrderContractInfo>> queryTsContractByCustomer(QueryTsContractReqDto queryTsContractReqDto) {

		Page<OrderContractInfo> page = new Page<>();
		page.setSize(Long.parseLong(queryTsContractReqDto.getPageSize()));
		page.setCurrent(Long.parseLong(queryTsContractReqDto.getPageNo()));

		Page<OrderContractInfo> pageInfo = orderContractInfoService.pageInfo(page, queryTsContractReqDto.getCustomerId());
		if (page.getRecords().size() > 0) {
			return R.ok(pageInfo.getRecords());
		}
		return R.failed();
	}

	/**
	 * 根据合同id查询订单合同信息
	 *
	 * @param tsContractReqDto
	 * @return
	 */

	public R<String> tsContractDownload(TsContractReqDto tsContractReqDto) {

		OrderContractInfo contractInfo = orderContractInfoService.queryContractInfoByContractId(tsContractReqDto.getContractId(), ContractTypeEnums.TS.getCode());
		if (contractInfo != null) {
			String fileName = contractInfo.getTsContractFileName();
			if (StringUtils.isEmpty(fileName) || StringUtils.isEmpty(contractInfo.getApContractFileName())){
				//文件名为空，说明文件没有下载成功，异步下载
				contractDownLoadManager.downContractAgain(contractInfo);
			}
			return R.ok(fileName);
		}
		return R.failed();
	}
}
