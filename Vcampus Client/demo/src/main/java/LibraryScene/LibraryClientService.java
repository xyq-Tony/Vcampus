package LibraryScene;

import Client.ClientService;
//import LibraryScene.Model.Book;

import common.Entity.Session;
import common.Entity.libraryEntity.Book;
import common.Entity.libraryEntity.BookItem;
import common.network.Response;
import common.util.JsonUtil;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * 图书馆客户端服务门面。
 *
 * <p>封装所有与图书馆相关的网络请求，为 UI 层提供统一、类型安全的调用接口。</p>
 */
public class LibraryClientService {
    private static final Logger logger = LoggerFactory.getLogger(LibraryClientService.class);
    @Getter
    @Setter
    private final ClientService clientService;

    // 单例模式
    private static LibraryClientService instance;


    private LibraryClientService() {
        this.clientService = ClientService.getInstance();
    }

    /**
     * 双重检查单例。
     *
     * @return 唯一实例
     */
    public static synchronized LibraryClientService getInstance() {
        if (instance == null) {
            instance = new LibraryClientService();
        }
        return instance;
    }

    /**
     * 添加新书。
     *
     * @param bookInfo 图书元数据（title、author ...）
     * @return 服务端执行结果
     */
    public Response<String> addNewBook(Map<String, Object> bookInfo) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("bookInfo", bookInfo);
            params.put("action", "addNewBook");
            Response<?> response = clientService.sendRequest("book.manage", params);
            return parseResponse(response, String.class);
        } catch (Exception e) {
            logger.error("添加新书失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 按字段检索图书。
     *
     * @param keyword    搜索关键字
     * @param searchType 搜索类型（title、author ...）
     * @return 图书列表
     */
    public Response<?> searchBooksByField(String keyword, String searchType) {
        try{
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", keyword);
            params.put("searchType", searchType);  // 传给后端
            params.put("action", "searchBooks");
            Response<?> response = clientService.sendRequest("book.query", params);
            return parseListResponse(response, Book.class);       // 返回的结果是Book类型的列表 需要解列表
        }catch (Exception e){
            logger.error("查询失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 删除整本书（含所有副本）。
     *
     * @param bookIsbn 图书 ISBN
     * @return 服务端执行结果
     */
    public Response<?> deleteBook(String bookIsbn) {
        Map<String, Object> params = new HashMap<>();
        params.put("isbn", bookIsbn);
        params.put("action", "deleteBook");
        return clientService.sendRequest("book.manage", params);
    }

    /**
     * 调整库存（增量）。
     *
     * @param bookIsbn 图书 ISBN
     * @param delta    库存变化量（正数增加，负数减少）
     * @return 服务端执行结果
     */
    public Response<?> manageStock(String bookIsbn, int delta) {
        Map<String, Object> params = new HashMap<>();
        params.put("isbn", bookIsbn);
        params.put("delta", delta);
        params.put("action", "manageStock");
        return clientService.sendRequest("book.manage", params);
    }

    /**
     * 获取单本图书详情。
     *
     * @param isbn 图书 ISBN
     * @return 图书实体
     */
    public Response<Book> getBookDetails(String isbn) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("action", "getBookDetails");
            params.put("isbn", isbn);
            Response<?> response = clientService.sendRequest("book.query", params);
            return parseResponse(response, Book.class);
        } catch (Exception e) {
            logger.error("获取图书详情失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 获取指定图书的所有副本。
     *
     * @param isbn 图书 ISBN
     * @return 副本列表
     */
    public Response<List<BookItem>> getBookItems(String isbn) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("action", "getBookItems");
            params.put("isbn", isbn);
            Response<?> response = clientService.sendRequest("book.query", params);
            return parseListResponse(response, BookItem.class);
        } catch (Exception e) {
            logger.error("获取馆藏信息失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }
    /**
     * 借阅图书。
     *
     * @param bookItemId 副本主键
     * @param userId     用户主键
     * @return 借阅结果
     */
    public Response<?> borrowBook(Long bookItemId, Long userId) {
        Map<String, Object> params = new HashMap<>();
        params.put("action", "borrow");
        params.put("bookItemId", bookItemId);
        params.put("userId", userId);
        return clientService.sendRequest("book.borrow", params);
    }

    /**
     * 归还图书。
     *
     * @param bookItemId 副本主键
     * @param userId     用户主键
     * @return 归还结果
     */
    public Response<?> returnBook(Long bookItemId, Long userId) {
        Map<String, Object> params = new HashMap<>();
        params.put("action", "return");
        params.put("bookItemId", bookItemId);
        params.put("userId", userId);
        return clientService.sendRequest("book.borrow", params);
    }

    /**
     * 获取用户在借记录。
     *
     * @param userId 用户主键
     * @return 借阅记录列表
     */
    public Response<?> getBorrowRecords(Long userId) {
        Map<String, Object> params = new HashMap<>();
        params.put("action", "userBorrowRecord");
        params.put("userId", userId);
        return clientService.sendRequest("book.borrow", params);
    }
    /**
     * 获取用户历史归还记录。
     *
     * @param userId 用户主键
     * @return 归还记录列表
     */
    public Response<?> getReturnRecords(Long userId) {
        Map<String, Object> params = new HashMap<>();
        params.put("action", "getReturnRecords");
        params.put("userId", userId);
        return clientService.sendRequest("book.return", params);
    }

    /**
     * 判断响应是否成功。
     *
     * @param response 原始响应
     * @return 成功标志
     */
    public static boolean isResponseSuccessful(Response<?> response) {
        return response != null && response.isSuccess();
    }
    /**
     * 提取响应错误信息。
     *
     * @param response 原始响应
     * @return 错误描述
     */
    public static String getResponseErrorMessage(Response<?> response) {
        if (response == null) return "响应为空";
        return response.getMsg();
    }

    /**
     * 解析单个对象响应。
     *
     * @param response 原始响应
     * @param clazz    目标类型
     * @param <T>      类型参数
     * @return 类型安全响应
     */
    private <T> Response<T> parseResponse(Response<?> response, Class<T> clazz) {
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
     * 解析列表对象响应。
     *
     * @param response 原始响应
     * @param clazz    元素类型
     * @param <T>      类型参数
     * @return 类型安全列表响应
     */
    private <T> Response<List<T>> parseListResponse(Response<?> response, Class<T> clazz) {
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
}
