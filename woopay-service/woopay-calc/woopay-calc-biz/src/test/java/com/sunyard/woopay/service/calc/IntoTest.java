package com.sunyard.woopay.service.calc;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.NotifyTypeEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.SysFile;
import com.sunyard.woopay.service.calc.entity.SysNotify;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.time.LocalDateTime;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayCalcApplication.class)
public class IntoTest {


	@Autowired
	private TxnBaseFeign txnBaseFeign;


    @Test
    public void filerecordGetById() {
		R<SysFile> rc = txnBaseFeign.filerecordGetById("777666");
		SysFile fileRecordC = rc.getData();
        System.out.println("应答数据："+JSONUtil.toJsonStr(fileRecordC));
    }

	@Test
	public void filerecordSave() {
		SysFile sysFile = new SysFile();
			sysFile.setId("777666");
			sysFile.setFileName("777998299997");
			sysFile.setOriginal("4666");
			sysFile.setBucketName("766");
			sysFile.setType("A");
			sysFile.setFileSize(444L);
			sysFile.setCreateUser("sssssssss");
			sysFile.setCreateTime(LocalDateTime.now());
			sysFile.setUpdateUser("sssssss");
			sysFile.setUpdateTime(LocalDateTime.now());
			sysFile.setDelFlag("0");

		R rc = txnBaseFeign.filerecordSave(sysFile);
		System.out.println("应答数据："+rc.toString());
	}

	@Test
	public void findNotifyOne() {
		R<SysNotify> rc = txnBaseFeign.findNotifyOne("0001", NotifyTypeEnum.APPLY_RESULT.getCode());
		SysNotify fileRecordC = rc.getData();
		System.out.println("应答数据："+JSONUtil.toJsonStr(fileRecordC));
	}

}
