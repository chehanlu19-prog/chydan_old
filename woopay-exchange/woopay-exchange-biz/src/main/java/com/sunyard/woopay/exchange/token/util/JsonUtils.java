package com.sunyard.woopay.exchange.token.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.StringUtils;

import java.io.Serializable;
import java.util.*;

/**
 * @Description Json处理相关工具类
 * @Author zhangxin
 * @Date 2018/6/26 16:41
 * @Version 1.0
 */
public class JsonUtils {

	private static final ObjectMapper MAPPER =
			new ObjectMapper( );

	/**
	 * @return java.lang.String
	 * @author zhangxin
	 * @description 对象转JSONString
	 * @date 2018/6/26 17:29
	 * @params [bean]
	 **/
	public static final String beanToJsonAsStr( Object bean ) {
		try {
			return MAPPER.writeValueAsString( bean );
		}
		catch ( JsonProcessingException e ) {
			throw new RuntimeException( "bean to jsonStr error:" , e );
		}
	}

	/**
	 * @return T
	 * @author zhangxin
	 * @description JSONString转换为对象
	 * @date 2018/6/27 9:09
	 * @params [jsonStr , clazz]
	 **/
	public static final < T > T jsonStrToBean( String jsonStr , Class < T > clazz ) {
		try {
			return MAPPER.readValue( jsonStr , clazz );
		}
		catch ( Exception e ) {
			throw new RuntimeException( "jsonStr to bean error:" , e );
		}
	}

	/**
	 * @return com.alibaba.fastjson.JSONObject
	 * @author zhangxin
	 * @description JSONString转换为JSON对象
	 * @date 2018/6/27 8:42
	 * @params [jsonData]
	 **/
	public static JSONObject toJson(String jsonData ) {
		return JSON.parseObject( jsonData );
	}

	/**
	 * @return T
	 * @author zhangxin
	 * @description 将JSON字符串转化为Bean
	 * @date 2018/6/27 8:51
	 * @params [jsonData , clazz]
	 **/
	public static < T > T toBean( String jsonData , Class < T > clazz ) {
		return JSON.parseObject( jsonData , clazz );
	}

	/**
	 * @return com.alibaba.fastjson.JSONArray
	 * @author zhangxin
	 * @description JSONString转换为JSONArray
	 * @date 2018/6/27 8:43
	 * @params [jsonData]
	 **/
	public static JSONArray toJsonArray(String jsonData ) {
		return JSON.parseArray( jsonData );
	}

	/**
	 * @return java.util.List<T>
	 * @author zhangxin
	 * @description JSONString转换为List<T>
	 * @date 2018/6/27 8:48
	 * @params [jsonData , clazz]
	 **/
	public static < T > List< T > toList(String jsonData , Class < T > clazz ) {
		return JSON.parseArray( jsonData , clazz );
	}

	/**
	 * @return JSONObject
	 * @author zhangxin
	 * @description map对象转换为JSON对象
	 * @date 2018/6/27 8:56
	 * @params [map]
	 **/
	@SuppressWarnings( "rawtypes" )
	public static JSONObject toJson( Map map ) {
		return (JSONObject )JSON.toJSON( map );
	}

	/**
	 * @return JSONArray
	 * @author zhangxin
	 * @description 集合转JSONArray
	 * @date 2018/6/27 9:00
	 * @params [collection]
	 **/
	@SuppressWarnings( "rawtypes" )
	public static JSONArray toJsonArray( Collection collection ) {
		return ( JSONArray ) JSON.toJSON( collection );
	}

	/**
	 * @return T
	 * @author zhangxin
	 * @description JSON转换为bean
	 * @date 2018/6/27 9:03
	 * @params [json , clazz]
	 **/
	public static < T > T toBean( JSON json , Class < T > clazz ) {
		return JSON.toJavaObject( json , clazz );
	}

	/**
	 * @return java.lang.String
	 * @author zhangxin
	 * @description bean转JSONString
	 * @date 2018/6/27 9:05
	 * @params [object]
	 **/
	public static String toJsonString( Object object ) {
		return JSON.toJSONString( object );
	}

	/**
	 * 将JSON对象中的属性排序后转换字符串
	 * 排序方式首字母增序排列
	 *
	 * @param jsonObject 需要排序的JSON对象
	 * @return java.lang.String
	 * @author zhangxin
	 * @date 2018/8/26 15:18
	 */
	@SuppressWarnings( { "unchecked" , "rawtypes" } )
	public static String sort( JSONObject jsonObject ) {
		Map < String, Object > sortMap = new TreeMap( new MapKeyComparator( ) );
		sortMap.putAll( jsonObject );
		return toJsonString( sortMap );
	}

	/**
	 * JSONArray字符串排序
	 *
	 * @param jsonArrayStr 需要排序的JSONArray字符串
	 * @return java.lang.String
	 * @author zhangxin
	 * @date 2018/8/28 9:55
	 */
	public static String sort( String jsonArrayStr ) {
		// 转换为List<JSONObject>
		List < JSONObject > jsonObjectList = toList(
				jsonArrayStr ,
				JSONObject.class
		);
		// 转换为List<String>
		List < String > stringList = getSortStrList( jsonObjectList );
		// 集合排序
		Collections.sort( stringList );
		// 排序后拼接字符串
		return CollectionUtils.splitJoint( stringList );
	}

	/**
	 * list<jsonobject>转换list<String> jsonobject属性按首字母排序
	 *
	 * @param jsonObjectList
	 * @return java.util.List<java.lang.String>
	 * @author zhangxin
	 * @date 2018/8/28 9:43
	 */
	private static List < String > getSortStrList( List < JSONObject > jsonObjectList ) {
		List < String > stringList = new ArrayList < String >( );
		for ( JSONObject jsonObject : jsonObjectList ) {
			stringList.add( sort( jsonObject ) );
		}
		return stringList;
	}

	/**
	 * bean转json对象
	 *
	 * @param object bean
	 * @return com.alibaba.fastjson.JSONObject
	 * @author zhangxin
	 * @date 2018/9/9 17:13
	 */
	public static JSONObject beanToJson( Object object ) {
		return ( JSONObject )JSON.toJSON( object );
	}

	/**
	 * 去空值
	 *
	 * @param jsonObject
	 * @return
	 */
	public static JSONObject trimEmpty( JSONObject jsonObject ) {
		for (Map.Entry < String, Object > entry : jsonObject.entrySet( ) ) {
			if ( entry.getValue( ) == null ) {
				jsonObject.remove( entry.getKey( ) );
				continue;
			}
			if ( entry.getValue( ) instanceof String ) {
				String value = ( String ) entry.getValue( );
				if ( StringUtils.isEmpty( value ) ) {
					jsonObject.remove( entry.getKey( ) );
				}
			}
		}
		return jsonObject;
	}
}

class MapKeyComparator implements Comparator < String > , Serializable {
    @Override
    public int compare( String str1 , String str2 ) {
        return str1.compareTo( str2 );
    }
}
