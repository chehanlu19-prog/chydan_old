package com.sunyard.woopay.common.core.util.serialService;

/**
 * @Description 根据系统时间生成序列号服务
 * @Author : diao.w
 * @Date : 2021/1/27 11:20
 * @Version : 1.0
 */
public interface SnTimeService {

	/**
	 * 自动生成序列号
	 *
	 * @return
	 */
	String getSn();

	/**
	 * 自动生成指定序列号
	 *
	 * @return
	 */
	String getSn(int length);

	/**
	 * 拼接自定义值
	 *
	 * @param prefix
	 * @return
	 */
	String getPrefixSn(String prefix);

	/**
	 * 获取限定长度的有前缀序号
	 *
	 * @param prefix
	 * @param length
	 * @return
	 */
	String getPrefixSn(String prefix, int length);
}
