package com.sunyard.woopay.service.core.listen;

import cn.hutool.core.convert.Converter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
public class SetConverter implements Converter<Set> {


	@Override
	public Set convert(Object o, Set set) throws IllegalArgumentException {
		return null;
	}
}
