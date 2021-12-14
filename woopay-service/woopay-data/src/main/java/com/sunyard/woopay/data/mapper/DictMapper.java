package com.sunyard.woopay.data.mapper;

import com.sunyard.woopay.data.entity.DictPo;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

public interface DictMapper {

	List<DictPo> selectProvince();

	List<DictPo> selectCity(@Param("provinceId")String provinceId);

	List<DictPo> selectAreas(@Param("cityId")String cityId);
}
