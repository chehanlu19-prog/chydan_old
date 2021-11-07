package com.sunyard.woopay.common.core.util.serialService.Impl;

import com.sunyard.woopay.common.core.util.serialService.SnTimeService;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description 雪花算法生成序列号
 * 优点: 高性能高可用(生成不依赖于数据库, 完全内存中生成)
 * 容量大(每秒中能生成数百万的自增ID)
 * ID自增(存入数据库中, 索引效率高)
 * 缺点: 依赖与系统时间的一致性, 如果系统时间被回调或改变, 会生成重复的id
 * @Author : diao.w
 * @Date : 2021/1/27 11:24
 * @Version : 1.0
 */
@Slf4j
@Service(value = "snTimeServiceSnowFlake")
public class SnTimeServiceSnowFlakeImpl implements SnTimeService {

	/**
	 * 起始的时间戳
	 */
	private final static long START_STAMP = -250187400000L;

	/**
	 * 机器标识
	 */
	@Setter
	private long machineId = 1L;

	/**
	 * 机房标识
	 */
	@Setter
	private long dataCenterId = 1L;

	/**
	 * 并发控制
	 */
	private long sequence = 0L;

	/**
	 * 上次生成ID时间戳
	 */
	private long lastStamp = -1L;

	/**
	 * 机器标识占用的位数
	 */
	private final static long MACHINE_BIT = 5;

	/**
	 * 机房标识占用的位数
	 */
	private final static long DATA_CENTER_BIT = 5;

	/**
	 * 毫秒内自增位数
	 */
	private final static long SEQUENCE_BIT = 12;

	/**
	 * 机器标识最大值
	 */
	private final static long MAX_MACHINE_NUM = -1L ^ (-1L << MACHINE_BIT);

	/**
	 * 机房标识最大值
	 */
	private final static long MAX_DATA_CENTER_NUM = -1L ^ (-1L << DATA_CENTER_BIT);

	/**
	 * 毫秒内自增位数最大值
	 */
	private final static long MAX_SEQUENCE = -1L ^ (-1L << SEQUENCE_BIT);

	/**
	 * 机器标识偏左移位数
	 */
	private final static long MACHINE_LEFT = SEQUENCE_BIT;

	/**
	 * 机房标识偏左移位数
	 */
	private final static long DATA_CENTER_LEFT = SEQUENCE_BIT + MACHINE_BIT;

	/**
	 * 时间毫秒数偏左移位数
	 */
	private final static long TIMESTAMP_LEFT = DATA_CENTER_LEFT + DATA_CENTER_BIT;

	@PostConstruct
	private void init() {
		if (this.dataCenterId > MAX_DATA_CENTER_NUM || dataCenterId < 0) {
			throw new IllegalArgumentException("dataCenterId can't be greater than MAX_DATA_CENTER_NUM or less than 0");
		}
		if (this.machineId > MAX_MACHINE_NUM || machineId < 0) {
			throw new IllegalArgumentException("machineId can't be greater than MAX_MACHINE_NUM or less than 0");
		}
	}

	/**
	 * 获得序列号
	 *
	 * @return
	 */
	public synchronized long nextId() {
		long currStamp = getNewStamp();
		if (currStamp < lastStamp) {
			throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
		}

		if (currStamp == lastStamp) {
			//相同毫秒内，序列号自增
			sequence = (sequence + 1) & MAX_SEQUENCE;
			//同一毫秒的序列数已经达到最大
			if (sequence == 0L) {
				currStamp = getNextMill();
			}
		} else {
			//不同毫秒内，序列号置为0
			sequence = 0L;
		}
		// 更新最后生成ID时间
		lastStamp = currStamp;
		// 移位并通过或运算拼接组成64位ID
		return (currStamp - START_STAMP) << TIMESTAMP_LEFT
				| dataCenterId << DATA_CENTER_LEFT
				| machineId << MACHINE_LEFT
				| sequence;
	}

	private long getNextMill() {
		long mill = getNewStamp();
		while (mill <= lastStamp) {
			mill = getNewStamp();
		}
		return mill;
	}

	private long getNewStamp() {
		return System.currentTimeMillis();
	}

	public static void main(String[] args) {
		SnTimeServiceSnowFlakeImpl snowFlake = new SnTimeServiceSnowFlakeImpl();
		snowFlake.setMachineId(31);
		snowFlake.setDataCenterId(31);
		snowFlake.init();
		int count = 0;
		long t = System.currentTimeMillis();
		Map<String, String> map = new HashMap<>();
		while (true) {
			count++;
			String abc = String.valueOf(snowFlake.getSn());
			System.out.println(abc);
			long t2 = System.currentTimeMillis();
			if ((t2 - t) >= 1000) {
				break;
			}
		}
		long t2 = System.currentTimeMillis();
		System.out.println("耗时-->" + (t2 - t));
		System.out.println("数量-->" + count);

		Long now = System.currentTimeMillis();
		System.out.println("当前时间戳-->" + now);


		try {
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss:SSS");
			Date date2 = simpleDateFormat.parse("1962-01-27 15:30:00:000");
			System.out.println("60年前的时间戳-->" + date2.getTime());
			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.YEAR, -70);
			long time = calendar.getTimeInMillis();
			System.out.println("ssss:" + time);
		} catch (Exception e) {
			log.error("测试异常:", e);
		}
	}

	@Override
	public String getSn() {
		return String.valueOf(this.nextId());
	}

	@Override
	public String getSn(int length) {
		String sn = String.valueOf(this.nextId());
		if (sn.length() > length) {
			// 从后截取
			sn = sn.substring(sn.length() - length, sn.length());
		}
		return sn;
	}

	@Override
	public String getPrefixSn(String prefix) {
		String sn = this.getSn();
		return prefix + sn;
	}

	@Override
	public String getPrefixSn(String prefix, int length) {
		// 获取除前缀外的序号最大长度
		int snLength = length - prefix.length();
		String sn = this.getSn(snLength);
		return prefix + sn;
	}

}
