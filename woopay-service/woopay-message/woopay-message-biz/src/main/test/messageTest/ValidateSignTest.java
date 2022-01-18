package messageTest;

import cn.hutool.json.JSONUtil;

/**
 * @author wd
 * @program: woopay
 * @description: 验签测试
 * @date 2022-01-17 14:33:51
 * @Version 1.0
 */
public class ValidateSignTest {

	public static void main(String[] args) {

		String a = "";
		String b = "aefed";
		String c = "{'a':'123454'}";
		String d = JSONUtil.toJsonStr(a);
		String e = JSONUtil.toJsonStr(b);
		String f = JSONUtil.toJsonStr(c);


		System.out.println("d:"+d);
		System.out.println("e:"+e);
		System.out.println("f:"+f);

	}
}
