package com.sunyard.woopay.service.order.dto.order;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.data.entity.OrderLogPay;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 合同工作流相关信息
 *
 * @Author: lvzhen
 * @Date: 2022/3/29 15:27
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContractFlowDto {

	private ResultInfoDto resultInfo;
	private String node;
	private String retryNode; // 重试节点
	private String orderId;
	private Long contractInfoId; //合同主键
	private String contractType;
	private String tid;
	private String templateToken;
	private Integer exptId;
	private OrderLogPay orderLogPay;
	private String contractId;//
	private String cStatus; //用户签章的状态
	private String fStatus;//
	private String mStatus;

	// 存放用户合同组信息
	private JSONObject tsJson;

	// 存放商务合同组
	private JSONObject apJson;

	public void setSucc() {
		ResultInfoDto resultInfoDto = new ResultInfoDto();
		resultInfoDto.setResultCode(Boolean.TRUE);
		this.setResultInfo(resultInfoDto);
	}

	public void setFail() {

		this.setFail(null, null);
	}

	public void setFail(String code, String msg) {
		ResultInfoDto resultInfoDto = new ResultInfoDto();
		resultInfoDto.setResultCode(false);
		resultInfoDto.setErrno(code);
		resultInfoDto.setResultMsg(msg);
		this.setResultInfo(resultInfoDto);
	}

}
