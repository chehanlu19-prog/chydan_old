package com.sunyard.woopay.service.message.constant.enums;

import com.sunyard.woopay.common.core.constant.enums.EnumAware;
import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 任务执行结果枚举
 * @date 2022-01-16 10:05:14
 * @Version 1.0
 */
public enum TaskDealResultEnum implements EnumAware {

	UNEXECUTETED("A","未执行"),
	EXECUTETING("B","执行中"),
	NOTIFY_FAIL("C","通知失败"),
	NOTIFY_SUCCESS("D","通知成功"),
	RETURN_FAIL("E","回写业务系统失败"),
	TASK_FINISH("F","任务完成"),
	WAIT_NEXT_NOTIFY("G","等待下次通知"),
	;

	private String code;

	private String msg;

	private static Map<String, TaskDealResultEnum> map;

	TaskDealResultEnum (String code,String msg){
		this.code = code;
		this.msg = msg;
		put(code,this);
	}

	public static void put(String code, TaskDealResultEnum taskDealResultEnum){
		if(MapUtils.isEmpty(map)){
			map = new HashMap<>();
		}
		map.put(code,taskDealResultEnum);
	}

	public TaskDealResultEnum get(String code){
		return map.get(code);
	}

	@Override
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	@Override
	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}
}
