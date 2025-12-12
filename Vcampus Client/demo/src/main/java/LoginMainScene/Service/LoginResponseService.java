package LoginMainScene.Service;

import common.network.Response;
import common.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * 登录响应解析服务类，用于将服务器返回的 {@link Response} 对象解析为具体的实体或列表对象。
 * <p>
 * 提供单例访问 {@link #getInstance()}，并提供泛型方法：
 * <ul>
 *     <li>{@link #parseResponse(Response, Class)} - 解析单个对象响应</li>
 *     <li>{@link #parseListResponse(Response, Class)} - 解析列表对象响应</li>
 * </ul>
 * <p>
 * 可处理服务器端可能通过 RequestDispatcher 包装过的数据。
 */
public class LoginResponseService {

    /** 日志对象 */
    private static final Logger logger = LoggerFactory.getLogger(LoginResponseService.class);

    /** 单例实例 */
    public static final LoginResponseService INSTANCE = new LoginResponseService();

    /**
     * 获取单例实例
     *
     * @return LoginResponseService 实例
     */
    public static LoginResponseService getInstance() {
        return INSTANCE;
    }

    /**
     * 将 {@link Response} 中的数据解析为指定类型对象。
     * <p>
     * 如果服务器数据被 RequestDispatcher 包装，则会提取真实数据部分。
     *
     * @param response 响应对象
     * @param clazz    目标类类型
     * @param <T>      泛型类型
     * @return 解析后的 {@link Response} 对象
     */
    public <T> Response<T> parseResponse(Response<?> response, Class<T> clazz) {
        if (!response.isSuccess()) {
            return Response.error(response.getMsg());
        }
        try {
            Object responseData = response.getData();
            T result;

            if (responseData instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> dataMap = (Map<String, Object>) responseData;

                if (dataMap.containsKey("requestId") && dataMap.containsKey("data")) {
                    Object innerData = dataMap.get("data");
                    result = JsonUtil.convertValue(innerData, clazz);
                } else {
                    result = JsonUtil.convertValue(dataMap, clazz);
                }
            } else {
                result = JsonUtil.convertValue(responseData, clazz);
            }

            return Response.success(result);
        } catch (Exception e) {
            logger.error("解析响应数据失败: {}", e.getMessage());
            return Response.error("解析响应数据失败: " + e.getMessage());
        }
    }

    /**
     * 将 {@link Response} 中的数据解析为指定类型对象列表。
     * <p>
     * 处理服务器可能通过 RequestDispatcher 包装的数据。
     *
     * @param response 响应对象
     * @param clazz    列表元素类型
     * @param <T>      泛型类型
     * @return 解析后的 {@link Response} 对象，包含对象列表
     */
    public <T> Response<List<T>> parseListResponse(Response<?> response, Class<T> clazz) {
        if (!response.isSuccess()) {
            return Response.error(response.getMsg());
        }

        try {
            Object responseData = response.getData();
            List<T> result;

            if (responseData instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> dataMap = (Map<String, Object>) responseData;

                if (dataMap.containsKey("requestId") && dataMap.containsKey("data")) {
                    Object innerData = dataMap.get("data");
                    result = JsonUtil.convertToList(innerData, clazz);
                } else {
                    logger.warn("响应数据是 Map 但不包含标准包装字段，尝试直接转换");
                    result = JsonUtil.convertToList(dataMap, clazz);
                }
            } else if (responseData instanceof List) {
                result = JsonUtil.convertToList(responseData, clazz);
            } else {
                result = JsonUtil.convertToList(responseData, clazz);
            }

            return Response.success(result);
        } catch (Exception e) {
            logger.error("解析响应数据失败: {}", e.getMessage());
            return Response.error("解析响应数据失败: " + e.getMessage());
        }
    }

    /**
     * 提取可能被 RequestDispatcher 包装的数据。
     *
     * @param responseData 响应原始数据
     * @return 解包后的数据
     */
    private Object extractDataFromResponse(Object responseData) {
        if (responseData instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> dataMap = (Map<String, Object>) responseData;

            if (dataMap.containsKey("requestId") && dataMap.containsKey("data")) {
                return dataMap.get("data");
            }
        }
        return responseData;
    }
}
