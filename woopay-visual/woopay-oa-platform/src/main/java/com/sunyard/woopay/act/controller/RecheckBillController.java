package com.sunyard.woopay.act.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.act.dto.RecheckBillDto;
import com.sunyard.woopay.act.entity.RecheckBill;
import com.sunyard.woopay.act.service.ProcessService;
import com.sunyard.woopay.act.service.RecheckBillService;
import com.sunyard.woopay.common.core.constant.enums.TaskStatusEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.xss.core.XssCleanIgnore;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/5/7 16:54
 */
@RestController
@AllArgsConstructor
@RequestMapping("/recheck-bill")
public class RecheckBillController {
	private final RecheckBillService recheckBillService;
	private final ProcessService processService;

	/**
	 * 复核审批单简单分页查询
	 * @param page 分页对象
	 * @param recheckBill 复核审批单
	 * @return
	 */
	@GetMapping("/page")
	public R getLeaveBillPage(Page page, RecheckBill recheckBill) {
		recheckBill.setUsername(SecurityUtils.getUser().getUsername());
		recheckBill.setState(TaskStatusEnum.UNSUBMIT.getStatus());
		return R.ok(recheckBillService.page(page, Wrappers.query(recheckBill)));
	}

	/**
	 * 信息
	 * @param recheckId
	 * @return R
	 */
	@GetMapping("/{recheckId}")
	public R getById(@PathVariable("recheckId") Integer recheckId) {
		return R.ok(recheckBillService.getById(recheckId));
	}

	/**
	 * 保存
	 * @param recheckBill
	 * @return R
	 */
	@PostMapping
	@XssCleanIgnore
	public R save(@RequestBody RecheckBill recheckBill) {
		recheckBill.setUsername(SecurityUtils.getUser().getUsername());
		recheckBill.setState(TaskStatusEnum.UNSUBMIT.getStatus());
		return R.ok(recheckBillService.save(recheckBill));
	}

	/**
	 * 修改
	 * @param recheckBill
	 * @return R
	 */
	@PutMapping
	@XssCleanIgnore
	public R updateById(@RequestBody RecheckBill recheckBill) {
		return R.ok(recheckBillService.updateById(recheckBill));
	}

	/**
	 * 删除
	 * @param recheckId
	 * @return R
	 */
	@DeleteMapping("/delete/{recheckId}")
	public R removeById(@PathVariable Integer recheckId) {
		return R.ok(recheckBillService.removeById(recheckId));
	}


	/**
	 * 提交待办
	 * @param recheckId
	 * @return R
	 */
	@GetMapping("/submit/{recheckId}")
	public R submit(@PathVariable("recheckId") Integer recheckId) {
		return R.ok(recheckBillService.saveStartProcess(recheckId));
	}

	/**
	 * 通过任务ID查询业务详情
	 * @param id
	 * @return R
	 */
	@GetMapping("/query/{id}")
	public R getTaskById(@PathVariable String id) {
		return R.ok(recheckBillService.getTaskById(id));
	}

	/**
	 * 提交审批
	 * @param recheckBillDto
	 * @return R
	 */
	@PostMapping("/submitExamine")
	@XssCleanIgnore
	public R submitTask(@RequestBody RecheckBillDto recheckBillDto) {
		return R.ok(recheckBillService.submitTask(recheckBillDto));
	}

}
