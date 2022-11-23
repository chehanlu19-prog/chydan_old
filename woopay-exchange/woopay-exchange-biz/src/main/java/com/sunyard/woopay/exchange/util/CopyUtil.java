package com.sunyard.woopay.exchange.util;

import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * @author hanlu.che
 * @date 2022/8/22 17:10
 */
public class CopyUtil {

	public static <S, T> List<T> copyList(List<S> sources, Supplier<T> target) {
		List<T> list = new ArrayList<>(sources.size());
		for (S source : sources) {
			T t = target.get();
			BeanUtils.copyProperties(source, t);
			list.add(t);
		}
		return list;
	}

}
