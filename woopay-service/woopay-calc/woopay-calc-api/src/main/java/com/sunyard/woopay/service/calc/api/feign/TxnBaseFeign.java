/*
package com.sunyard.woopay.service.calc.api.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.calc.dto.CalcuFeeReqDto;
import com.sunyard.woopay.service.calc.dto.QueryFeeReqDto;
import com.sunyard.woopay.service.calc.dto.QueryFeeRespDto;
import com.sunyard.woopay.service.calc.entity.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

*/
/**
 * @Description 网关路由服务
 * @Author : daoq.c
 * @Date : 2021/2/2 14:25
 * @Version : 1.0
 *//*

@Component
@FeignClient(value = "woopay-calc-biz", contextId = "2")
public interface TxnBaseFeign {

    */
/**
     * 根据系统编号查询业务系统信息
     *
     * @param bizSysId
     * @return
     *//*

    //未使用
    @GetMapping("/bizsysinfo/findOne/{biz_sys_id}")
    R findOne(@PathVariable("biz_sys_id") String bizSysId);


    */
/**
     * 根据系统编号查询业务系统信息
     *
     * @param bizSysId
     * @return
     *//*

    //未使用
    @GetMapping("/bizsysinfo/findOne/{biz_sys_id}")
    R findOneBizSys(@PathVariable("biz_sys_id") String bizSysId, @RequestHeader(SecurityConstants.FROM) String from);


    */
/**
     * 根据系统编号查询业务系统信息
     *
     * @param bizSysId
     * @return
     *//*

    //未使用
    @GetMapping("/bizsysinfo/findSecretKey/{bizSysId}/{signType}")
    R<BizSysSecretKeyConf> findSecretKey(@PathVariable("bizSysId") String bizSysId, @PathVariable("signType") String signType);

	*/
/**
	 * 根据对账事件类型，查询业务系统（默认查询所有）
	 * @param bizSysId
	 * @param eventType
	 * @return
	 *//*

	//未使用
	@PostMapping("/bizsysinfo/findBizSysByEvent")
	R findBizSysByEvent(@RequestParam(value="bizSysId", required=false) String bizSysId, @RequestParam("eventType") String eventType);

	*/
/**
	 * 根据系统编号查询单个业务系统信息
	 * @param bizSysId
	 * @return
	 *//*

	//未使用
	@PostMapping("/bizsysinfo/searchBizSysInfo")
	R searchBizSysInfo(@RequestParam("bizSysId") String bizSysId);

    */
/**
     * 记录文件上传
     *
     * @param sysFile
     * @return
     *//*

    //credit模块IntoManager引入了该方法，但是并未真正使用，而且该方法没有对应的controller方法，没有真正实现
    @PostMapping("/sysfileinfo")
    R filerecordSave(@RequestBody SysFile sysFile);

	*/
/**
	 * 记录文件查询
	 * @param id
	 * @return
	 *//*

	//未使用
	@PostMapping("/sysfileinfo/getById")
	R<SysFile> filerecordGetById(@RequestBody String id);

	*/
/**
	 * 根据系统编号查询业务系统信息
	 * @param bizSysId
	 * @param notifyType
	 * @return
	 *//*

	//未使用
    @GetMapping("/sysnotify/findOne/{biz_sys_id}/{notify_type}")
	R<SysNotify> findNotifyOne(@PathVariable("biz_sys_id" ) String bizSysId, @PathVariable("notify_type" ) String notifyType);

	*/
/**
	 * 根据桶名和文件名查询文件
	 * @param bucketName
	 * @param fileName
	 * @return
	 *//*

	//未使用
	@PostMapping("/sysfileinfo/findFileByBucketAndFileName")
	R<SysFile> findFileByBucketAndFileName(@RequestParam("bucketName") String bucketName, @RequestParam("fileName")String fileName);

	*/
/**
	 * 记录文件查询
	 * @param id
	 * @return
	 *//*

	//未使用
	@PostMapping("/sysfileinfo/findById")
	R<SysFile> findById(@RequestParam("id") String id, @RequestHeader(SecurityConstants.FROM_IN) String from);

	*/
/**
	 * 根据唯一索引查询其通知地址
	 * @param bizSysId
	 * @param notifyType
	 * @param from
	 * @return
	 *//*

	//未使用
	@PostMapping("/sysnotify/notifyinfo/selectNotifyUrlByBizAndType")
	ResponseDto<String> selectNotifyUrlByBizAndType(@RequestParam (value = "bizSysId") String bizSysId, @RequestParam (value = "notifyType") String notifyType, @RequestHeader(SecurityConstants.FROM) String from);

	*/
/**
	 * 新增重要事件日志接口
	 * @param majorEventLog
	 * @return
	 *//*

	//未使用
	@PostMapping("/majoreventlog")
	R saveMajorEventLog(@RequestBody MajorEventLog majorEventLog, @RequestHeader(SecurityConstants.FROM_IN) String from);

	*/
/**
	 * 新增风控日志记录
	 * @param riskManageErrorLog
	 * @param from
	 * @return
	 *//*

	//未使用
	@PostMapping("/riskmanageerrorlog")
	R saveRiskManageErrorLog(@RequestBody RiskManageErrorLog riskManageErrorLog, @RequestHeader(SecurityConstants.FROM_IN) String from);


	*/
/**
	 * 通过系统编号和用户编号查询黑名单信息
	 * @param bizSysId
	 * @param bizUsrId
	 * @return
	 *//*

	//exchange模块的LogAspect，但是该方法没有对应controller
	@GetMapping("/bizblacklist/selectBlacklistByBizSysIdAndBizUsrId" )
	R selectBlacklistByBizSysIdAndBizUsrId(@RequestParam("bizSysId" ) String bizSysId,@RequestParam("bizUsrId" ) String bizUsrId);

	*/
/**
	 * 查询业务系统及开放支付通道配置
	 * @param bizSysId
	 * @return
	 *//*

	//未使用
	@RequestMapping("/bizsysinfo/findBizSysAndChannel")
	R findBizSysAndChannel(@RequestParam(value="bizSysId", required=false) String bizSysId);

	*/
/**
	 * 新增队列异常日志信息
	 * @param queueErrorLog
	 * @param from
	 * @return
	 *//*

	//未使用
	@PostMapping("/queueerrorlog")
	R saveQueueErrorLog(@RequestBody QueueErrorLog queueErrorLog, @RequestHeader(SecurityConstants.FROM_IN) String from);

	*/
/**
	 * 计费计算接口
	 * @param calcuFeeReqDto
	 * @return
	 *//*

	//GalleryOrderManager
	@PostMapping(value = "/corecalculate/calcfee")
	R calclateFee(@RequestBody CalcuFeeReqDto calcuFeeReqDto);

	*/
/**
	 * 计费计算接口
	 * @param
	 * @return
	 *//*

	//未使用，建议保留
	@PostMapping(value = "/corecalculate/query/calcfeeinfo")
	R<QueryFeeRespDto> feeQuery(@RequestBody QueryFeeReqDto queryFeeReqDto, @RequestHeader(SecurityConstants.FROM_IN) String from);
}
*/
