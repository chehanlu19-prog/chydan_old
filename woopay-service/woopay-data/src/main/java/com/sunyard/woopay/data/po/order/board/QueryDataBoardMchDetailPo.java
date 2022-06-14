package com.sunyard.woopay.data.po.order.board;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/5/9 16:09
 */

@Data
public class QueryDataBoardMchDetailPo {

	private String merchantId;
	private String merchantName;
	private String mchDetailStartDate;
	private String mchDetailEndDate;

}
