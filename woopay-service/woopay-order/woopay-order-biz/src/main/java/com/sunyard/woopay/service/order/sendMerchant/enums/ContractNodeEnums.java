package com.sunyard.woopay.service.order.sendMerchant.enums;

import com.sunyard.woopay.common.core.util.StringUtils;

/**
 * 用户合同组流程
 *
 * @Author: lvzhen
 * @Date: 2022/3/29 14:51
 */
public enum ContractNodeEnums {

	// 分期合同组
	TS_NODE_101("101", "TS", "102"),
	TS_NODE_102("102", "TS", "103"),
	TS_NODE_103("103", "TS", "104"),
	TS_NODE_104("104", "TS", "105"),
	TS_NODE_105("105", "TS", "106"),
	TS_NODE_106("106", "TS", "107"),
	TS_NODE_107("107", "TS", "00"),

	// 商务合同组
	AP_NODE_201("201", "AP", "202"),
	AP_NODE_202("202", "AP", "203"),
	AP_NODE_203("203", "AP", "204"),
	AP_NODE_204("204", "AP", "205"),
	AP_NODE_205("205", "AP", "206"),
	AP_NODE_206("206", "AP", "207"),
	AP_NODE_207("207", "AP", "00"),

	END_NODE("00", "结束", "");;

	private String node;
	private String type;
	private String nextNode;

	ContractNodeEnums(String node, String type, String nextNode) {
		this.node = node;
		this.type = type;
		this.nextNode = nextNode;
	}

	public String getNode() {
		return node;
	}

	public String getType() {
		return type;
	}

	public String getNextNode() {
		return nextNode;
	}


	/**
	 * 获取枚举信息
	 *
	 * @param node
	 * @return
	 */
	public static ContractNodeEnums getEnumByCode(String node) {
		ContractNodeEnums[] items = ContractNodeEnums.values();
		for (ContractNodeEnums item : items) {
			if (StringUtils.equals(node, item.getNode())) {
				return item;
			}
		}
		return null;
	}

	/**
	 * 获取节点类型
	 *
	 * @param node
	 * @return
	 */
	public static String getTypeByCode(String node) {
		ContractNodeEnums[] items = ContractNodeEnums.values();
		for (ContractNodeEnums item : items) {
			if (StringUtils.equals(node, item.getNode())) {
				return item.getType();
			}
		}
		return null;
	}

	/**
	 * 根据当前节点获取下一个节点
	 *
	 * @param node
	 * @return
	 */
	public static String getNextNode(String node) {
		ContractNodeEnums[] items = ContractNodeEnums.values();
		for (ContractNodeEnums item : items) {
			if (StringUtils.equals(node, item.getNode())) {
				return item.getNextNode();
			}
		}
		return null;
	}

}
