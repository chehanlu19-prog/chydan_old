//package com.sunyard.woopay.common.log.aspect;
//
//import lombok.RequiredArgsConstructor;
//import lombok.SneakyThrows;
//import lombok.extern.slf4j.Slf4j;
//import org.aspectj.lang.ProceedingJoinPoint;
//import org.aspectj.lang.annotation.Around;
//import org.aspectj.lang.annotation.Aspect;
//
//@Slf4j
//@Aspect
//@RequiredArgsConstructor
//public class EsSystemLogAspect {
//
//
//
//	/**
//	 * 根据方法和传入的参数获取请求参数
//	 */
//	private Object getParameter(Method method, Object[] args) {
//		List<Object> argList = new ArrayList<>();
//		Parameter[] parameters = method.getParameters();
//		for (int i = 0; i < parameters.length; i++) {
//			//将RequestBody注解修饰的参数作为请求参数
//			RequestBody requestBody = parameters[i].getAnnotation(RequestBody.class);
//			if (requestBody != null) {
//				argList.add(args[i]);
//			}
//			//将RequestParam注解修饰的参数作为请求参数
//			RequestParam requestParam = parameters[i].getAnnotation(RequestParam.class);
//			if (requestParam != null) {
//				Map<String, Object> map = new HashMap<>();
//				String key = parameters[i].getName();
//				if (!StringUtils.isEmpty(requestParam.value())) {
//					key = requestParam.value();
//				}
//				map.put(key, args[i]);
//				argList.add(map);
//			}
//		}
//		if (argList.size() == 0) {
//			return null;
//		} else if (argList.size() == 1) {
//			return argList.get(0);
//		} else {
//			return argList;
//		}
//	}
//}
