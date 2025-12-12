package StoreScene.Service;

import Client.ClientService;
import common.Entity.StoreEntity.*;
import common.network.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;
import java.util.Map;

import java.time.format.DateTimeFormatter;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * {@code StoreService} 提供与商店业务相关的服务接口，
 * 封装了与后端交互的逻辑，包括商品管理、购物车管理和订单管理。
 * <p>
 * 主要功能：
 * <ul>
 *     <li>商品：查询、添加、更新、分类筛选。</li>
 *     <li>购物车：查询、添加、移除、清空、更新数量。</li>
 *     <li>订单：创建订单、获取订单及订单项、更新订单状态。</li>
 *     <li>分类：获取所有分类、按分类查询商品。</li>
 * </ul>
 * <p>
 * 内部调用 {@link ClientService} 发送请求，
 * 并通过 {@link StoreResponseService} 对响应进行解析。
 */
public class StoreService {
    private static final Logger logger = LoggerFactory.getLogger(StoreService.class);
    private static final ClientService clientService = ClientService.getInstance();
    private static final StoreResponseService storeResponseService = StoreResponseService.getInstance();

    /* ---------- 毫秒自增 ---------- */
    private static final AtomicInteger SEQ = new AtomicInteger(0);
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    /**
     * 生成唯一的订单号。
     * 格式：时间戳（yyMMddHHmmss） + 用户ID后四位 + 三位随机数。
     *
     * @param userId 用户ID
     * @return 生成的订单号字符串
     */
    public static String generateOrderNumber(Long userId) {
        return new java.text.SimpleDateFormat("yyMMddHHmmss").format(new Date()) +
                String.format("%04d", userId % 10000) +
                String.format("%03d", (int)(Math.random() * 1000));
    }

    /**
     * 获取所有商品。
     *
     * @return {@link Response} 包含商品列表
     */
    public static Response<List<Product>> getAllProducts() {
        try {
            Response<?> response = clientService.sendRequest("store.getAllProducts", Map.of());
            return storeResponseService.parseListResponse(response, Product.class);
        } catch (Exception e) {
            logger.error("获取商品列表失败: {}", e.getMessage());
            return Response.error("获取商品列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据用户ID获取购物车。
     *
     * @param userId 用户ID
     * @return {@link Response} 包含购物车对象
     */
    public static Response<Cart> getCartByUserId(Long userId) {
        try {
            Response<?> response = clientService.sendRequest("store.getCartByUserId",
                    Map.of("userId", userId));
            return storeResponseService.parseResponse(response, Cart.class);
        } catch (Exception e) {
            logger.error("获取购物车失败: {}", e.getMessage());
            return Response.error("获取购物车失败: " + e.getMessage());
        }
    }

    /**
     * 添加商品。
     *
     * @param product 待添加的商品对象
     * @return {@link Response} 操作结果
     */
    public static Response<?> addProduct(Product product) {
        try {
            Map<String, Object> params = Map.of(
                    "productName",  product.getProductName(),
                    "description",  product.getDescription() == null ? "" : product.getDescription(),
                    "price",        product.getPrice(),
                    "stock",        product.getStock(),
                    "categoryName", product.getCategory_Name(),
                    "imageUrl",     product.getImageUrl() == null ? "" : product.getImageUrl()
            );

            Response<?> resp = clientService.sendRequest("store.createProduct", params);
            return storeResponseService.parseResponse(resp, Void.class);
        } catch (Exception e) {
            logger.error("添加商品失败", e);
            return Response.error("添加商品失败: " + e.getMessage());
        }
    }

    /**
     * 更新商品信息。
     * <p>注意：不包含 {@code categoryName} 参数，分类不会被修改。</p>
     *
     * @param product 待更新的商品对象
     * @return {@link Response} 操作结果
     */
    public static Response<?> updateProduct(Product product) {
        try {
            Map<String, Object> params = Map.of(
                    "id", product.getId(),
                    "productName", product.getProductName(),
                    "description", product.getDescription() == null ? "" : product.getDescription(),
                    "price", product.getPrice(),
                    "stock", product.getStock(),
                    "imageUrl", product.getImageUrl() == null ? "" : product.getImageUrl()
            );

            Response<?> resp = clientService.sendRequest("store.updateProduct", params);
            return storeResponseService.parseResponse(resp, Void.class);
        } catch (Exception e) {
            logger.error("更新商品失败", e);
            return Response.error("更新商品失败: " + e.getMessage());
        }
    }

    /**
     * 将商品添加到购物车。
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @param quantity  数量
     * @return {@link Response} 操作结果
     */
    public static Response<?> addToCart(Long userId, Long productId, int quantity) {
        try {
            Response<Long> cartResp = getOrCreateCartId(userId);
            if (!cartResp.isSuccess()) {
                return Response.error("获取购物车ID失败: " + cartResp.getMsg());
            }

            long cartId = cartResp.getData();

            Response<?> response = clientService.sendRequest("store.addToCart", Map.of(
                    "cartId", cartId,
                    "userId", userId,
                    "productId", productId,
                    "quantity", quantity
            ));

            return storeResponseService.parseResponse(response, Void.class);
        } catch (Exception e) {
            logger.error("添加购物车失败: {}", e.getMessage());
            return Response.error("添加购物车失败: " + e.getMessage());
        }
    }

    /**
     * 清空购物车。
     *
     * @param userId 用户ID
     * @return {@link Response} 操作结果
     */
    public static Response<?> clearCart(Long userId) {
        try {
            return clientService.sendRequest("store.clearCart",
                    Map.of("userId", userId));
        } catch (Exception e) {
            logger.error("清空购物车失败: {}", e.getMessage());
            return Response.error("清空购物车失败: " + e.getMessage());
        }
    }

    /**
     * 获取或创建购物车ID。
     *
     * @param userId 用户ID
     * @return {@link Response} 包含购物车ID
     */
    public static Response<Long> getOrCreateCartId(Long userId) {
        try {
            Response<?> response = clientService.sendRequest("store.getOrCreateCartId",
                    Map.of("userId", userId));
            return storeResponseService.parseResponse(response, Long.class);
        } catch (Exception e) {
            logger.error("获取购物车ID失败: {}", e.getMessage());
            return Response.error("获取购物车ID失败: " + e.getMessage());
        }
    }

    /**
     * 计算购物车总金额。
     *
     * @param cartId 购物车ID
     * @return {@link Response} 包含总金额
     */
    public static Response<Double> getTotalAmount(Long cartId) {
        try {
            Response<?> response = clientService.sendRequest("store.getTotalAmount",
                    Map.of("cartId", cartId));
            return storeResponseService.parseResponse(response, Double.class);
        } catch (Exception e) {
            logger.error("计算总金额失败: {}", e.getMessage());
            return Response.error("计算总金额失败: " + e.getMessage());
        }
    }

    /**
     * 创建订单。
     *
     * @param userId      用户ID
     * @param totalAmount 总金额
     * @param status      订单状态
     * @return {@link Response} 包含订单ID的Map，例如 {@code {orderId=14}}
     */
    public static Response<?> createOrder(Long userId,
                                          Double totalAmount,
                                          Integer status) {
        try {
            String orderNumber = generateOrderNumber(userId);

            Response<?> resp = clientService.sendRequest("store.createOrder", Map.of(
                    "userId", userId,
                    "orderNumber", orderNumber,
                    "totalAmount", totalAmount,
                    "status", status
            ));

            Response<Map> parsed = storeResponseService.parseResponse(resp, Map.class);
            if (!parsed.isSuccess()) {
                return Response.error("创建订单失败: " + parsed.getMsg());
            }

            Map<String, Object> data = parsed.getData();
            Long orderId = Long.valueOf(data.get("orderId").toString());

            return Response.success(Map.of("orderId", orderId));
        } catch (Exception e) {
            logger.error("创建订单失败", e);
            return Response.error("创建订单失败: " + e.getMessage());
        }
    }

    /**
     * 根据用户ID获取订单列表。
     *
     * @param userId 用户ID
     * @return {@link Response} 包含订单列表
     */
    public static Response<List<Order>> getOrdersByUser(Long userId) {
        try {
            Response<?> response = clientService.sendRequest("store.getOrdersByUser",
                    Map.of("userId", userId));
            return storeResponseService.parseListResponse(response, Order.class);
        } catch (Exception e) {
            logger.error("获取订单失败: {}", e.getMessage());
            return Response.error("获取订单失败: " + e.getMessage());
        }
    }

    /**
     * 更新购物车中某项商品的数量。
     *
     * @param cartItemId 购物车项ID
     * @param quantity   新数量
     * @return {@link Response} 操作结果
     */
    public static Response<?> updateQuantity(Long cartItemId, Integer quantity) {
        try {
            return clientService.sendRequest("store.updateQuantity", Map.of(
                    "cartItemId", cartItemId,
                    "quantity", quantity
            ));
        } catch (Exception e) {
            logger.error("更新数量失败: {}", e.getMessage());
            return Response.error("更新数量失败: " + e.getMessage());
        }
    }

    /**
     * 从购物车移除某项商品。
     *
     * @param cartItemId 购物车项ID
     * @return {@link Response} 操作结果
     */
    public static Response<?> removeFromCart(Long cartItemId) {
        try {
            return clientService.sendRequest("store.removeFromCart",
                    Map.of("cartItemId", cartItemId));
        } catch (Exception e) {
            logger.error("移除购物车项失败: {}", e.getMessage());
            return Response.error("移除购物车项失败: " + e.getMessage());
        }
    }

    /**
     * 根据订单ID获取订单项。
     *
     * @param orderId 订单ID
     * @return {@link Response} 包含订单项列表
     */
    public static Response<List<OrderItem>> getOrderItemsByOrderId(Long orderId) {
        try {
            Response<?> response = clientService.sendRequest("store.getOrderItemsByOrderId",
                    Map.of("orderId", orderId));
            return storeResponseService.parseListResponse(response, OrderItem.class);
        } catch (Exception e) {
            logger.error("获取订单项失败: {}", e.getMessage());
            return Response.error("获取订单项失败: " + e.getMessage());
        }
    }

    /**
     * 更新订单状态。
     *
     * @param orderId 订单ID
     * @param status  新订单状态
     * @return {@link Response} 操作结果
     */
    public static Response<?> updateOrderStatus(Long orderId, Integer status) {
        try {
            return clientService.sendRequest("store.updateOrderStatus",
                    Map.of("orderId", orderId, "status", status));
        } catch (Exception e) {
            logger.error("更新订单状态失败: {}", e.getMessage());
            return Response.error("更新订单状态失败: " + e.getMessage());
        }
    }

    /**
     * 根据购物车ID获取购物车项。
     *
     * @param cartId 购物车ID
     * @return {@link Response} 包含购物车项列表
     */
    public static Response<List<CartItem>> getCartItemsByCartId(Long cartId) {
        try {
            Response<?> response = clientService.sendRequest("store.getCartItems",
                    Map.of("cartId", cartId));
            return storeResponseService.parseListResponse(response, CartItem.class);
        } catch (Exception e) {
            logger.error("获取购物车项失败: {}", e.getMessage());
            return Response.error("获取购物车项失败: " + e.getMessage());
        }
    }

    /**
     * 批量添加订单项。
     *
     * @param orderId   订单ID
     * @param cartItems 购物车项列表，将转换为订单项
     * @return {@link Response} 操作结果
     */
    public static Response<?> addOrderItems(Long orderId, List<CartItem> cartItems) {
        try {
            List<Map<String, Object>> orderItems = cartItems.stream()
                    .map(cartItem -> Map.<String, Object>of(
                            "orderId", orderId,
                            "productId", cartItem.getProduct_id(),
                            "quantity", cartItem.getQuantity(),
                            "price", cartItem.getPrice()
                    ))
                    .collect(Collectors.toList());

            Response<?> response = clientService.sendRequest("store.createOrderItems",
                    Map.of("orderItems", orderItems));

            return storeResponseService.parseResponse(response, Void.class);
        } catch (Exception e) {
            logger.error("批量添加订单项失败: {}", e.getMessage());
            return Response.error("批量添加订单项失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有商品分类名称。
     *
     * @return {@link Response} 包含分类名称列表
     */
    public static Response<List<String>> getAllCategories() {
        try {
            Response<?> response = clientService.sendRequest("store.getAllCategories", Map.of());
            if (response == null) {
                logger.error("获取商品分类失败: 响应为空");
                return Response.error("获取商品分类失败: 响应为空");
            }

            Response<List<Category>> parsedResponse = storeResponseService.parseListResponse(response, Category.class);
            if (!parsedResponse.isSuccess()) {
                return Response.error("解析分类数据失败: " + parsedResponse.getMsg());
            }

            List<String> categoryNames = parsedResponse.getData().stream()
                    .map(Category::getName)
                    .collect(Collectors.toList());

            return Response.success(categoryNames);
        } catch (Exception e) {
            logger.error("获取商品分类失败: {}", e.getMessage(), e);
            return Response.error("获取商品分类失败: " + e.getMessage());
        }
    }

    /**
     * 根据分类名称获取商品。
     * <p>如果分类名称为空或空白字符串，将返回所有商品。</p>
     *
     * @param categoryName 分类名称
     * @return {@link Response} 包含商品列表
     */
    public static Response<List<Product>> getProductsByCategoryName(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            logger.warn("分类名称为空，返回全部商品");
            return getAllProducts();
        }
        try {
            logger.info("请求分类商品: {}", categoryName);
            Response<?> response = clientService.sendRequest(
                    "store.getProductsByCategoryName",
                    Map.of("categoryName", categoryName)
            );
            if (response == null) {
                logger.error("获取分类商品失败: 响应为空");
                return Response.error("获取分类商品失败: 响应为空");
            }
            return storeResponseService.parseListResponse(response, Product.class);
        } catch (Exception e) {
            logger.error("获取分类商品失败", e);
            return Response.error("获取分类商品失败: " + e.getMessage());
        }
    }

}
