package com.sunyard.woopay.service.recon;

/**
 * Created by Administrator on 2021/10/8 0008.
 */
public class ProcessTest {

    //		BufferedOutputStream bos = null;
//		OutputStream fos = null;
//		try {
//
//			try {
//
//				RepositoryService repositoryService = ProcessEngines.getDefaultProcessEngine().getRepositoryService();
//				Model model = repositoryService.createModelQuery().modelId("280010").singleResult();
//
//				//数据库保存的是模型的元数据，不是XMl格式--需要将元数据转换为XML格式，再进行部署
//				ObjectNode modelNode = (ObjectNode) new ObjectMapper().readTree(repositoryService.getModelEditorSource(model.getId()));
//
//				BpmnModel bpmnModel = new BpmnJsonConverter().convertToBpmnModel(modelNode);
//
//				byte[] bytes = new BpmnXMLConverter().convertToXML(bpmnModel,"UTF-8");
//
//
//					File file = new File("C:\\1.xml");
//					File parent = file.getParentFile();
//					fos = new FileOutputStream(file);
//					fos.write(bytes);
//
//
//
//			} finally {
//
////				fos.flush();
////				fos.close();
//			}
//
//		} catch (Exception e) {
//			System.out.println("导出文件失败");
//			e.printStackTrace();
//		}

}
