package common.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 基于Fastjson的JSON工具类
 */
public class JsonUtil {
    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);

    // 配置Fastjson的序列化特性
    private static final SerializerFeature[] FEATURES = {
            SerializerFeature.WriteMapNullValue, // 输出空值字段
            SerializerFeature.WriteNullListAsEmpty, // 空List输出为[]而不是null
            SerializerFeature.WriteNullStringAsEmpty, // 空String输出为""而不是null
            SerializerFeature.WriteDateUseDateFormat, // 日期格式化
            SerializerFeature.PrettyFormat // 格式化输出，开发阶段可用，生产环境可去掉
    };

    /**
     * 将对象转换为JSON字符串
     * @param obj 要转换的对象
     * @return JSON字符串
     */
    public static String toJson(Object obj) {
        return JSON.toJSONString(obj, FEATURES);
    }

    /**
     * 将对象转换为JSON字符串（简洁版，不包含空值字段）
     * @param obj 要转换的对象
     * @return JSON字符串
     */
    public static String toJsonSimple(Object obj) {
        return JSON.toJSONString(obj);
    }

    /**
     * 将JSON字符串转换为指定类型的对象
     * @param json JSON字符串
     * @param clazz 目标类型Class
     * @param <T> 泛型类型
     * @return 转换后的对象
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        return JSON.parseObject(json, clazz);
    }

    /**
     * 将JSON字符串转换为List集合
     * @param json JSON字符串
     * @param clazz List中元素的类型Class
     * @param <T> 泛型类型
     * @return 转换后的List集合
     */
    public static <T> List<T> fromJsonArray(String json, Class<T> clazz) {
        return JSON.parseArray(json, clazz);
    }

    /**
     * 将JSON字符串转换为JSONObject（用于动态处理JSON）
     * @param json JSON字符串
     * @return JSONObject对象
     */
    public static JSONObject parseObject(String json) {
        return JSON.parseObject(json);
    }

    /**
     * 将Object转换为指定类型的对象
     * 适用于从Map或其他类型转换
     */
    public static <T> T convertValue(Object fromValue, Class<T> toValueType) {
        try {
            // 先转换为JSON字符串，再转换为目标类型
            String json = toJson(fromValue);
            return fromJson(json, toValueType);
        } catch (Exception e) {
            logger.error("对象转换失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 将Object转换为指定类型的列表
     * 这是新增的方法，用于处理响应数据
     */
    public static <T> List<T> convertToList(Object data, Class<T> elementType) {
        if (data == null) {
            return new ArrayList<>();
        }

        // 如果已经是目标类型的列表，直接返回
        if (data instanceof List) {
            List<?> list = (List<?>) data;
            // 检查列表中的元素是否已经是目标类型
            if (!list.isEmpty() && elementType.isInstance(list.get(0))) {
                @SuppressWarnings("unchecked")
                List<T> result = (List<T>) list;
                return result;
            }
        }

        try {
            // 将对象转换为JSON字符串
            String json = toJson(data);

            // 使用Fastjson的parseArray方法转换为List
            return JSON.parseArray(json, elementType);
        } catch (Exception e) {
            logger.error("转换为列表失败: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * 将JSON字符串转换为复杂类型对象（如List、Map等）
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        try {
            return JSON.parseObject(json, typeReference);
        } catch (Exception e) {
            logger.error("JSON转复杂对象失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 将对象转换为Map
     */
    public static Map<String, Object> toMap(Object object) {
        try {
            String json = toJson(object);
            return fromJson(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            logger.error("对象转Map失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 将Map转换为对象
     */
    public static <T> T fromMap(Map<String, Object> map, Class<T> clazz) {
        try {
            return convertValue(map, clazz);
        } catch (Exception e) {
            logger.error("Map转对象失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 检查字符串是否为有效JSON
     */
    public static boolean isValidJson(String json) {
        try {
            JSON.parse(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}