package com.sunyard.woopay.service.core.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.service.core.dto.req.PayeeAndPayerReqDto;
import com.sunyard.woopay.service.core.dto.resp.PayeeAndPayeeRespDto;
import com.sunyard.woopay.service.core.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/5/24 15:31
 */
@Service
@Slf4j
public class PayerWithPayeeManager {


	@Autowired(required = false)
	private AcctInfoMainService acctInfoMainService;

	@Autowired(required = false)
	private AcctInfoElecBookService acctInfoElecBookService;

	@Autowired
	private BankAcctBindInfoService bankAcctBindInfoService;

	@Autowired(required = false)
	private ChydanOrderFeign orderFeign;

	/**
	 * 平台提现，根据organId和通道号获取收付款人信息
	 * 通道号非必填，没有就默认取中金
	 *
	 * @param dto
	 * @return
	 */
	public Rresult getPayee(PayeeAndPayerReqDto dto) {

		//定义返回的data格式
		List<PayeeAndPayeeRespDto> payers = new ArrayList<>();

		//根据organId和通道号查账户信息表

		QueryWrapper<AcctInfoMain> acctInfoMainQueryWrapper = new QueryWrapper<>();
		acctInfoMainQueryWrapper.eq("BLNG_SRC_ID", dto.getOrganId());
		acctInfoMainQueryWrapper.eq("DELETED_FLAG", "0");
		AcctInfoMain acctInfoMain = new AcctInfoMain();
		if (StringUtils.isNotEmpty(dto.getGalleryId())) {
			acctInfoMainQueryWrapper.eq("GALLERY_ID", dto.getGalleryId());
		}
//		AcctInfoMain acctInfoMain = acctInfoMainService.getOne(acctInfoMainQueryWrapper);
		if (StringUtils.isNotEmpty(dto.getGalleryId())) {
			com.kuye.chydan.common.core.constant.R<AcctInfoMainDto> r = orderFeign.findOneAcct(dto.getOrganId(), "", dto.getGalleryId(), "");
			acctInfoMain = BeanUtils.copyProperties(r.getData(),AcctInfoMain.class);
		} else {
			com.kuye.chydan.common.core.constant.R<AcctInfoMainDto> r = orderFeign.findOneAcct(dto.getOrganId(), "", "", "");
			acctInfoMain = BeanUtils.copyProperties(r.getData(),AcctInfoMain.class);
		}

		//根据acctInfoMain的ACCT_NO查 acct_info_elec_book表

//		QueryWrapper<AcctInfoElecBook> acctInfoElecBookQueryWrapper = new QueryWrapper<>();
//
//		acctInfoElecBookQueryWrapper.eq("ACCT_NO", acctInfoMain.getAcctNo());

//		List<AcctInfoElecBook> acctInfoElecBooks = acctInfoElecBookService.list(acctInfoElecBookQueryWrapper);
		R<List<com.kuye.chydan.service.order.dto.req.account.AcctInfoElecBook>> resultBooks = orderFeign.listBooks(acctInfoMain.getAcctNo(), "");
//		List<AcctInfoElecBook> acctInfoElecBooks = resultBooks.getData();
		List<com.kuye.chydan.service.order.dto.req.account.AcctInfoElecBook> acctInfoElecBooks = resultBooks.getData();
		for (com.kuye.chydan.service.order.dto.req.account.AcctInfoElecBook acctInfoElecBook : acctInfoElecBooks) {

			PayeeAndPayeeRespDto payeeAndPayeeRespDto = PayeeAndPayeeRespDto.build(acctInfoElecBook.getBookNo(), acctInfoElecBook.getBookName());
			payers.add(payeeAndPayeeRespDto);
		}

		//根据organId查 bank_acct_bind_info银行卡

		QueryWrapper<BankAcctBindInfo> bankAcctBindInfoQueryWrapper = new QueryWrapper<>();
		bankAcctBindInfoQueryWrapper.eq("blng_src_id", dto.getOrganId());

		List<BankAcctBindInfo> list = bankAcctBindInfoService.list(bankAcctBindInfoQueryWrapper);
		for (BankAcctBindInfo bankAcctBindInfo : list) {
			String bankName = bankAcctBindInfo.getBankName();
			if (bankAcctBindInfo.getBankAcctNo().length() > 4) {

				bankName += "(" + bankAcctBindInfo.getBankAcctNo().substring(bankAcctBindInfo.getBankAcctNo().length() - 4) + ")";
			}
			PayeeAndPayeeRespDto payeeAndPayeeRespDto = PayeeAndPayeeRespDto.build(bankAcctBindInfo.getBindLogId(), bankName);
			payers.add(payeeAndPayeeRespDto);
		}

		log.info("根据机构号查询收付款方信息,结果为{}", payers);


		return Rresult.ok(payers);
	}
}