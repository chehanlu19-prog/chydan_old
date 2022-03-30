package com.sunyard.woopay.service.order.sendMerchant.enums;

import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.order.sendMerchant.util.StringUtil;

/**
 * 用户合同组流程
 *
 * @Author: lvzhen
 * @Date: 2022/3/29 14:51
 */
public enum ContractNodeEnums {

	// 分期合同组
	TS_NODE_101("101", "TS_获取卖方信息", "102"),
	TS_NODE_102("102", "TS_获取用户信息", "103"),
	TS_NODE_103("103", "TS_生成合同文件", "104"),
	TS_NODE_104("104", "TS_获取合同编号", "105"),
	TS_NODE_105("105", "TS_加盖卖家签章", "106"),
	TS_NODE_106("106", "TS_加盖用户签章", "107"),
	TS_NODE_107("107", "TS_锁定合同", "00"),

	// 商务合同组
	AP_NODE_201("201", "AP_获取卖方信息", "202"),
	AP_NODE_202("202", "AP_获取资方信息", "203"),
	AP_NODE_203("203", "AP_生成合同文件", "204"),
	AP_NODE_204("204", "AP_获取合同编号", "205"),
	AP_NODE_205("205", "AP_加盖卖家印章", "206"),
	AP_NODE_206("206", "AP_加盖资方印章", "207"),
	AP_NODE_207("207", "AP_锁定合同", "00"),

	END_NODE("00", "结束", "");;

	private String node;
	private String msg;
	private String nextNode;

	ContractNodeEnums(String node, String msg, String nextNode) {
		this.node = node;
		this.msg = msg;
		this.nextNode = nextNode;
	}

	public String getNode() {
		return node;
	}

	public String getMsg() {
		return msg;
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
	 * 获取节点名称
	 *
	 * @param node
	 * @return
	 */
	public static String getEnumMsgByCode(String node) {
		ContractNodeEnums[] items = ContractNodeEnums.values();
		for (ContractNodeEnums item : items) {
			if (StringUtils.equals(node, item.getNode())) {
				return item.getMsg();
			}
		}
		return node;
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
				return item.getMsg();
			}
		}
		return null;
	}

}
