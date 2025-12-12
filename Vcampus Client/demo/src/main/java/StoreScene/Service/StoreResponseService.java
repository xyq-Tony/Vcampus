package StoreScene.Service;

import common.network.Response;
import common.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * {@code StoreResponseService} 是一个响应解析工具类，
 * 用于从服务端返回的 {@link Response} 对象中提取并转换数据。
 * <p>
 * 主要功能包括：
 * <ul>
 *   <li>处理被 RequestDispatcher 包装过的响应数据（包含 {@code requestId} 和 {@code data} 字段）。</li>
 *   <li>将响应数据转换为指定的 Java 对象。</li>
 *   <li>将响应数据转换为指定类型的对象列表。</li>
 * </ul>
 * <p>
 * 本类采用单例模式，提供全局唯一的实例 {@link #INSTANCE}。
 */
public class StoreResponseService {
    private static final Logger logger = LoggerFactory.getLogger(StoreResponseService.class);

    /**
     * 单例模式下的全局唯一实例。
     */
    public static final StoreResponseService INSTANCE = new StoreResponseService();

    /**
     * 私有构造函数，确保单例模式。
     */
    private StoreResponseService() {
        // 私有构造函数确保单例模式
    }

    /**
     * 获取 {@link StoreResponseService} 的单例实例。
     *
     * @return 单例实例
     */
    public static StoreResponseService getInstance() {
        return INSTANCE;
    }

    /**
     * 解析响应数据并将其转换为指定类型的对象。
     * <p>
     * 特殊处理情况：
     * <ul>
     *   <li>如果响应对象为 {@code null}，返回错误响应。</li>
     *   <li>如果响应标记为失败，返回错误响应。</li>
     *   <li>如果响应数据被 RequestDispatcher 包装（含 {@code requestId} 与 {@code data}），
     *       将提取最内层的 {@code data} 字段。</li>
     *   <li>如果响应数据不是 Map，则直接转换。</li>
     * </ul>
     *
     * @param response 服务端返回的响应对象
     * @param clazz    目标类型的 {@link Class} 对象
     * @param <T>      目标类型
     * @return 转换后的 {@link Response}，其中包含指定类型的结果数据
     */
    public <T> Response<T> parseResponse(Response<?> response, Class<T> clazz) {
        if (response == null) {
            return Response.error("响应对象为空");
        }

        if (!response.isSuccess()) {
            return Response.error(response.getMsg());
        }

        try {
            Object responseData = response.getData();
            if (responseData == null) {
                return Response.success(null);
            }

            T result;

            // 检查数据是否被 RequestDispatcher 包装过
            if (responseData instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> dataMap = (Map<String, Object>) responseData;

                // 如果包含 requestId 和 data 字段，说明被包装过
                if (dataMap.containsKey("requestId") && dataMap.containsKey("data")) {
                    // 提取实际的数据部分
                    Object innerData = dataMap.get("data");

                    // 检查内部数据是否又是一个Map（包含data字段）
                    if (innerData instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> innerMap = (Map<String, Object>) innerData;
                        if (innerMap.containsKey("data")) {
                            // 提取最内层的data字段
                            result = JsonUtil.convertValue(innerMap.get("data"), clazz);
                        } else {
                            result = JsonUtil.convertValue(innerData, clazz);
                        }
                    } else {
                        result = JsonUtil.convertValue(innerData, clazz);
                    }
                } else {
                    // 直接转换整个 Map
                    result = JsonUtil.convertValue(dataMap, clazz);
                }
            } else {
                // 直接转换非 Map 类型的数据
                result = JsonUtil.convertValue(responseData, clazz);
            }

            return Response.success(result);
        } catch (Exception e) {
            logger.error("解析响应数据失败: {}", e.getMessage(), e);
            return Response.error("解析响应数据失败: " + e.getMessage());
        }
    }

    /**
     * 解析列表对象的响应，并将其转换为指定类型的对象列表。
     * <p>
     * 改进版处理逻辑：
     * <ul>
     *   <li>支持 RequestDispatcher 包装的响应数据结构。</li>
     *   <li>如果响应数据为 {@code null}，返回空列表。</li>
     *   <li>如果响应数据为 Map 且不包含标准包装字段，会尝试直接转换为列表。</li>
     *   <li>支持直接转换 List 类型的数据。</li>
     * </ul>
     *
     * @param response 服务端返回的响应对象
     * @param clazz    列表元素类型的 {@link Class} 对象
     * @param <T>      列表元素的类型
     * @return 转换后的 {@link Response}，其中包含指定类型的对象列表
     */
    public <T> Response<List<T>> parseListResponse(Response<?> response, Class<T> clazz) {
        if (response == null) {
            return Response.error("响应对象为空");
        }

        if (!response.isSuccess()) {
            return Response.error(response.getMsg());
        }

        try {
            Object responseData = response.getData();
            if (responseData == null) {
                return Response.success(java.util.Collections.emptyList());
            }

            List<T> result;

            logger.debug("原始响应数据: {}", responseData);
            if (responseData instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> dataMap = (Map<String, Object>) responseData;
                logger.debug("响应数据Map结构: {}", dataMap.keySet());
                if (dataMap.containsKey("requestId") && dataMap.containsKey("data")) {
                    Object innerData = dataMap.get("data");
                    logger.debug("内部数据: {}", innerData);
                    if (innerData instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> innerMap = (Map<String, Object>) innerData;
                        logger.debug("内部Map结构: {}", innerMap.keySet());
                    }
                }
            }

            // 检查数据是否被 RequestDispatcher 包装过
            if (responseData instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> dataMap = (Map<String, Object>) responseData;

                // 如果包含 requestId 和 data 字段，说明被包装过
                if (dataMap.containsKey("requestId") && dataMap.containsKey("data")) {
                    // 提取实际的数据部分
                    Object innerData = dataMap.get("data");

                    // 检查内部数据是否又是一个Map（包含data字段）
                    if (innerData instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> innerMap = (Map<String, Object>) innerData;
                        if (innerMap.containsKey("data")) {
                            // 提取最内层的data字段
                            result = JsonUtil.convertToList(innerMap.get("data"), clazz);
                        } else {
                            result = JsonUtil.convertToList(innerData, clazz);
                        }
                    } else {
                        result = JsonUtil.convertToList(innerData, clazz);
                    }
                } else {
                    // 尝试将整个 Map 转换为列表
                    logger.warn("响应数据是 Map 但不包含标准包装字段，尝试直接转换");
                    result = JsonUtil.convertToList(dataMap, clazz);
                }
            } else if (responseData instanceof List) {
                // 直接转换列表类型的数据
                result = JsonUtil.convertToList(responseData, clazz);
            } else {
                // 尝试转换其他类型
                result = JsonUtil.convertToList(responseData, clazz);
            }

            return Response.success(result);
        } catch (Exception e) {
            logger.error("解析响应数据失败: {}", e.getMessage(), e);
            return Response.error("解析响应数据失败: " + e.getMessage());
        }
    }

    /**
     * 辅助方法：尝试从响应数据中提取实际业务数据。
     * <p>
     * 如果数据结构包含 {@code requestId} 和 {@code data} 字段，
     * 将返回其中的 {@code data} 值；否则返回原始数据。
     *
     * @param responseData 原始响应数据
     * @return 提取后的数据对象，如果没有包装则返回原始数据
     */
    private Object extractDataFromResponse(Object responseData) {
        if (responseData instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> dataMap = (Map<String, Object>) responseData;

            // 如果包含 requestId 和 data 字段，说明被包装过
            if (dataMap.containsKey("requestId") && dataMap.containsKey("data")) {
                return dataMap.get("data");
            }
        }
        return responseData;
    }
}
