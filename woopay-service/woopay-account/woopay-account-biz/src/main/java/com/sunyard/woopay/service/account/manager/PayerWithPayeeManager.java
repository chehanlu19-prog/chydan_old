package com.sunyard.woopay.service.account.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.service.account.dto.req.PayeeAndPayerReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookAndCardRespDto;
import com.sunyard.woopay.service.account.dto.resp.PayeeAndPayeeRespDto;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.BankAcctBindInfoService;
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
		List<String> bookAndCards = new ArrayList<>();

		//根据organId和通道号查账户信息表

		QueryWrapper<AcctInfoMain> acctInfoMainQueryWrapper = new QueryWrapper<>();
		acctInfoMainQueryWrapper.eq("BLNG_SRC_ID", dto.getOrganId());
		if (StringUtils.isNotEmpty(dto.getGalleryId())) {
			acctInfoMainQueryWrapper.eq("GALLERY_ID", dto.getGalleryId());
		}
		AcctInfoMain acctInfoMain = acctInfoMainService.getOne(acctInfoMainQueryWrapper);

		//根据acctInfoMain的ACCT_NO查 acct_info_elec_book表

		QueryWrapper<AcctInfoElecBook> acctInfoElecBookQueryWrapper = new QueryWrapper<>();

		acctInfoElecBookQueryWrapper.eq("ACCT_NO", acctInfoMain.getAcctNo());

		List<AcctInfoElecBook> acctInfoElecBooks = acctInfoElecBookService.list(acctInfoElecBookQueryWrapper);


		for (int i = 0; i < acctInfoElecBooks.size(); i++) {
			AcctInfoElecBook acctInfoElecBook = acctInfoElecBooks.get(i);
			if ("b".equals(dto.getType()) && acctInfoElecBook.getBookNo().equals(dto.getId())) {
				//说明该账簿已被选择
				continue;
			}
			String no = "book" + i;
			PayeeAndPayeeRespDto payeeAndPayeeRespDto = PayeeAndPayeeRespDto.build(acctInfoElecBook.getBookNo(), acctInfoElecBook.getBookName(), no, "b");
			payers.add(payeeAndPayeeRespDto);
			bookAndCards.add(acctInfoElecBook.getBookName());
		}


		//根据organId查 bank_acct_bind_info银行卡

		QueryWrapper<BankAcctBindInfo> bankAcctBindInfoQueryWrapper = new QueryWrapper<>();
		bankAcctBindInfoQueryWrapper.eq("blng_src_id", dto.getOrganId());

		List<BankAcctBindInfo> list = bankAcctBindInfoService.list(bankAcctBindInfoQueryWrapper);
		for (int i = 0; i < list.size(); i++) {

			BankAcctBindInfo bankAcctBindInfo = list.get(i);
			if ("c".equals(dto.getType()) && bankAcctBindInfo.getBankAcctNo().equals(dto.getId())) {
				continue;
			}

			String bankName = bankAcctBindInfo.getBankName();
			if (bankAcctBindInfo.getBankAcctNo().length() > 4) {

				bankName += "(" + bankAcctBindInfo.getBankAcctNo().substring(bankAcctBindInfo.getBankAcctNo().length() - 4) + ")";
			}
			String no = "card" + i;
			PayeeAndPayeeRespDto payeeAndPayeeRespDto = PayeeAndPayeeRespDto.build(bankAcctBindInfo.getBindLogId(), bankName, no, "c");
			payers.add(payeeAndPayeeRespDto);
			bookAndCards.add(bankName);
		}


		log.info("根据机构号查询收付款方信息,结果为{}", payers);

		BookAndCardRespDto bookAndCardRespDto = new BookAndCardRespDto();
		bookAndCardRespDto.setBookAndCards(bookAndCards);
		bookAndCardRespDto.setPayeeAndPayeeDto(payers);

		return Rresult.ok(bookAndCardRespDto);
	}
}
