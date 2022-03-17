import com.sunyard.woopay.common.core.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2022-03-16 19:03:34
 * @Version 1.0
 */
public class Test {
	public static void main(String[] args) {
		String s = "【正常通知】$year$年$month$月$day$日Chydan平台对账完成 ";
		Map<String,String> map = new HashMap<>();
		map.put("year","2022");
		map.put("month","03");
		map.put("day","16");
//		if(StringUtils.isEmpty(s) || StringUtils.getStrCount(s,"[$]([^$]*?)[$]")<2){
//			System.out.println("s 中$符少于两个");
//		}
		String t = s.replaceAll("[$]","");
		System.out.println("s:"+s.length());
		System.out.println("t:"+t.length());
        String result = StringUtils.dealTemplate(s,map);
		System.out.println(result);
	}
}
