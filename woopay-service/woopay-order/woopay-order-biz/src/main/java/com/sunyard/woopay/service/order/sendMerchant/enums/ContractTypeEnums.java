package com.sunyard.woopay.service.order.sendMerchant.enums;

import com.sunyard.woopay.common.core.util.StringUtils;

/**
 * @Description 合同类型
 * @Author lvzhen
 * @Date 2022/3/29 14:51
 * @Version 1.0
 */
public enum ContractTypeEnums implements EnumAware {

	TS("TS", "用户合同组"),
	AP("AP", "商务合同组"),
	;
	private String code;
	private String msg;

	ContractTypeEnums(String code, String name) {
		this.code = code;
		this.msg = name;
	}

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMsg() {
		return msg;
	}

	/**
	 * 获取节点名称
	 *
	 * @param node
	 * @return
	 */
	public static String getEnumMsgByCode(String node) {
		ContractTypeEnums[] items = ContractTypeEnums.values();
		for (ContractTypeEnums item : items) {
			if (StringUtils.equals(node, item.getCode())) {
				return item.getMsg();
			}
		}
		return node;
	}

}
