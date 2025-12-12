package CourseScene.Service;

import common.Entity.courseEntity.Course;
import common.network.Response;
import common.util.JsonUtil;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * 课程响应解析服务类
 * <p>
 * 用于统一解析服务端返回的 {@link Response} 数据，将其转换为指定的对象或对象列表。
 * 该类主要解决后端 {@code RequestDispatcher} 可能对响应数据进行包装的问题。
 * </p>
 *
 * <ul>
 *     <li>支持单个对象解析 {@link #parseResponse(Response, Class)}</li>
 *     <li>支持列表对象解析 {@link #parseListResponse(Response, Class)}</li>
 *     <li>提供数据包装提取工具 {@link #extractDataFromResponse(Object)}</li>
 * </ul>
 *
 * <p>
 * 内部通过 {@link JsonUtil} 进行对象和列表的转换。
 * </p>
 *
 * @author
 */
@Getter
@Setter
public class CourseResponseService {
    private static final Logger logger = LoggerFactory.getLogger(CourseResponseService.class);

    /**
     * 单例实例
     */
    @Getter
    public static final CourseResponseService INSTANCE = new CourseResponseService();

    public CourseResponseService() {}

    /**
     * 解析单个对象类型的响应
     *
     * @param response 后端返回的响应
     * @param clazz    目标对象的类型
     * @param <T>      泛型，目标对象类型
     * @return 包含解析后数据的 {@link Response}，
     *         如果失败则返回错误信息
     */
    public <T> Response<T> parseResponse(Response<?> response, Class<T> clazz) {
        if (!response.isSuccess()) {
            return Response.error(response.getMsg());
        }

        try {
            Object responseData = response.getData();
            T result;

            // 检查数据是否被 RequestDispatcher 包装过
            if (responseData instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> dataMap = (Map<String, Object>) responseData;

                // 包装格式：包含 requestId 和 data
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
     * 解析列表对象类型的响应（改进版）
     * <p>
     * 兼容 RequestDispatcher 的包装格式，
     * 支持 Map、List、其他类型的数据解析。
     * </p>
     *
     * @param response 后端返回的响应
     * @param clazz    列表元素的类型
     * @param <T>      泛型，列表元素类型
     * @return 包含解析后数据列表的 {@link Response}，
     *         如果失败则返回错误信息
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
     * 提取响应数据中的实际内容
     * <p>
     * 如果数据被 {@code RequestDispatcher} 包装，
     * 则返回其中的 {@code data} 部分。
     * 否则直接返回原始数据。
     * </p>
     *
     * @param responseData 响应数据
     * @return 提取后的实际数据
     */
    public Object extractDataFromResponse(Object responseData) {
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
