package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.data.dto.resp.order.board.QueryMchAssetsRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchDetailRespDto;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardMchDetailReqDto;
import com.sunyard.woopay.service.order.service.DataboardMchDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @version 1.0
 * @Description 商户看板查询
 * @Author: lvzhen
 * @Date: 2022/5/9 16:01
 */
@Slf4j
@Service
public class DataboardMchDetailManager {

	@Autowired
	private DataboardMchDetailService databoardMchDetailService;

	/**
	 * 查询商户明细看板
	 *
	 * @param reqDto
	 * @return
	 */
	public List<QueryMchDetailRespDto> queryMchDetail(QueryDataBoardMchDetailReqDto reqDto) {
		return databoardMchDetailService.queryMchDetail(reqDto);
	}

	/**
	 * 查询商户资产看板
	 *
	 * @param reqDto
	 * @return
	 */
	public List<QueryMchAssetsRespDto> queryMchAssets(QueryDataBoardMchDetailReqDto reqDto) {
		return databoardMchDetailService.queryMchAssets(reqDto);
	}


}
