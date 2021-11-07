package com.sunyard.woopay.credit;

import com.sunyard.woopay.credit.dto.FileRecordReqDto;
import com.sunyard.woopay.credit.manager.IntoManager;
import org.apache.commons.io.IOUtils;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayCreditApplication.class)
public class upload {
	@Autowired
	private IntoManager intoManager;
	public void load()  {
		try {
			File file = new File("src/test/resources/input.txt");
			FileInputStream input = new FileInputStream(file);
			MultipartFile multipartFile =new MockMultipartFile("file", file.getName(), "text/plain", IOUtils.toByteArray(input));

			FileRecordReqDto FileRecordReqDto = new FileRecordReqDto();
				FileRecordReqDto.setFileName("");
				FileRecordReqDto.setCreatedUserId("");
//				FileRecordReqDto.setFile(multipartFile);
				intoManager.uploadFiles(FileRecordReqDto);
		}catch (Exception e){

		}

	}
}
