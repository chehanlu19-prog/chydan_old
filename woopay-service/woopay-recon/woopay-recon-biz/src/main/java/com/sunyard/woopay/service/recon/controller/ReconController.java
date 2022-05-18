package com.sunyard.woopay.service.recon.controller;

import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.recon.schedule.*;
import com.sunyard.woopay.service.recon.service.ReOrderPlatDataService;
import com.sunyard.woopay.service.recon.service.ReconFileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * 对账服务
 *
 * @author daoq.c
 * @date 2021-12-18 11:54:19
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/recon" )
@Api(value = "recon", tags = "对账服务")
public class ReconController {

    private final ReconFileService reconFileService;

    @Autowired
	private GalleryReconSchedule galleryReconSchedule;

    @Autowired
	private DataSynchronizationSchedule dataSynchronizationSchedule;

	@Autowired
    private StatisticsSchedule statisticsSchedule;

	@Autowired
	private AgencyStatementSchedule agencyStatementSchedule;

	@Autowired
	private MonthStatementSchedule monthStatementSchedule;

	@Autowired
	private TravelToBalanceSchedule travelToBalanceSchedule;

	/**
     * 获取文件
     * @param bucket 桶名称
     * @param fileName 文件空间/名称
     * @param response
     * @return
     */
    @Inner(false)
    @GetMapping("/recon-file/{bucket}/{fileName}")
    public void file(@PathVariable String bucket, @PathVariable String fileName, HttpServletResponse response) {
        reconFileService.getFile(bucket, fileName, response);
    }

    @Autowired
    private ReOrderPlatDataService reOrderPlatDataService;

	/**
	 * 通道对账
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "通道对账", notes = "通道对账")
	@RequestMapping("/galleryRecon")
	public void galleryRecon() {
		//List<ReOrderPlatDataPo> orderPlatDataList = reOrderPlatDataService.page(500, 0, "554663144857796608");
		galleryReconSchedule.galleryReconTask();
		//System.out.println(JSONUtil.toJsonStr(orderPlatDataList));
	}

	/**
	 * 数据同步
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "数据同步", notes = "数据同步")
	@RequestMapping("/dataSynchronization")
	public void dataSynchronization() {
		dataSynchronizationSchedule.dataSynchronization();
	}

	/**
	 * 账务统计
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "账务统计", notes = "账务统计")
	@RequestMapping("/accountStatistics")
	public void accountStatistics() {
		statisticsSchedule.accountStatistics();
	}

	/**
	 * 对账单生成
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "对账单生成", notes = "对账单生成")
	@RequestMapping("/agencyStatement")
	public void agencyStatement() {
		agencyStatementSchedule.agencyStatement();
	}


	@Autowired
	private OrderReconSchedule orderReconSchedule;

	/**
	 * 订单对账
	 */
	@Inner(value = false)
	@ApiOperation(value = "订单对账", notes = "订单对账")
	@RequestMapping("/orderReconSchedule")
	public void orderReconSchedule() {
		orderReconSchedule.orderReconTaskHandler();
	}

	/**
	 * 商户资金结算
	 */
	@Inner(value = false)
	@ApiOperation(value = "商户资金结算", notes = "商户资金结算")
	@RequestMapping("/travelToBalanceSchedule")
	public void travelToBalanceSchedule() {
		travelToBalanceSchedule.travelToBalanceHandler();
	}

	/**
	 * 月度对账单生成
	 */
	@Inner(value = false)
	@ApiOperation(value = "月度对账单生成", notes = "月度对账单生成")
	@RequestMapping("/monthStatementHandler")
	public void monthStatementHandler() {
		monthStatementSchedule.monthStatementHandler();
	}
}
