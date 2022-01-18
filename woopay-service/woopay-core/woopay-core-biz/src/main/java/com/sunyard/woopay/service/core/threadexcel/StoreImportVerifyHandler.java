package com.sunyard.woopay.service.core.threadexcel;

import cn.afterturn.easypoi.excel.entity.result.ExcelVerifyHandlerResult;
import cn.afterturn.easypoi.handler.inter.IExcelVerifyHandler;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * @description:
 * @author: hwx
 * @create: 2022/1/18-01-18 14:17:24
 * @version: 1.0.0
 */
@Component
public class StoreImportVerifyHandler implements IExcelVerifyHandler<StoreInputPo> {

	private final ThreadLocal<List<StoreInputPo>> threadLocal = new ThreadLocal<>();

	@Override
	public ExcelVerifyHandlerResult verifyHandler(StoreInputPo storeInputPo) {
		StringJoiner joiner = new StringJoiner(",");
		// 根据门店编号与门店名称判断数据是否重复
		List<StoreInputPo> threadLocalVal = threadLocal.get();
		if (threadLocalVal == null) {
			threadLocalVal = new ArrayList<>();
		}

		threadLocalVal.forEach(e -> {
			if (e.equals(storeInputPo)) {
				joiner.add("门店编号["+storeInputPo.getStoreId()+"]或名称["+storeInputPo.getStoreName()+"]重复");
			}
		});
		// 添加本行数据对象到ThreadLocal中
		threadLocalVal.add(storeInputPo);
		threadLocal.set(threadLocalVal);
		if (joiner.length() != 0) {
			return new ExcelVerifyHandlerResult(false, joiner.toString());
		}
		return new ExcelVerifyHandlerResult(true);

	}
	public ThreadLocal<List<StoreInputPo>> getThreadLocal() {
		return threadLocal;
	}
}
