package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryRespDto;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardFinanceReqDto;
import com.sunyard.woopay.service.order.service.DataboardFinanceControlService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @version 1.0
 * @Description 查询金融监控看板
 * @Author: lvzhen
 * @Date: 2022/5/9 11:21
 */

@Slf4j
@Service
public class DataboardFinanceControlManager {


	@Autowired
	private DataboardFinanceControlService financeControlService;


	public List<FinanceControlQueryRespDto> queryFinanceControl(QueryDataBoardFinanceReqDto reqDto) {
		return financeControlService.queryFinanceControl(reqDto);
	}

}
