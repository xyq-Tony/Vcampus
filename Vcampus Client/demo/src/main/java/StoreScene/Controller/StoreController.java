package StoreScene.Controller;

import StoreScene.Service.StoreService;
import common.Entity.StoreEntity.*;
import Client.ClientService;
import common.network.Response;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * {@code StoreController} 是商店主界面的控制器类，负责管理：
 * <ul>
 *   <li>商品的加载、展示与分类过滤</li>
 *   <li>购物车的增删改查操作</li>
 *   <li>用户订单的加载与创建</li>
 *   <li>根据用户角色（管理员/普通用户）控制可见的功能</li>
 *   <li>协调 {@link CartController} 和 {@link OrderController} 两个子控制器</li>
 * </ul>
 *
 * <p>该类与后端的交互通过 {@link StoreService} 实现，用户会话信息由
 * {@link ClientService} 提供。</p>
 *
 * <p><b>注意：</b>管理员只能管理商品，普通用户则可以操作购物车和订单。</p>
 */
public class StoreController implements Initializable {
    private static final Logger logger = LoggerFactory.getLogger(StoreController.class);
    private final ExecutorService executorService = Executors.newCachedThreadPool();
    private final ClientService clientService = ClientService.getInstance();

    /* ==================== FXML 组件 ==================== */
    @Getter @FXML private TabPane storeTabPane;
    @Getter @FXML private Tab productsTab;
    @FXML private Tab cartTab;
    @FXML private Tab ordersTab;
    @FXML private BorderPane productsContainer, cartContainer, ordersContainer;
    @FXML private GridPane productsGrid;
    @FXML private ComboBox<String> categoryComboBox;

    /* ==================== 数据模型 ==================== */
    private final ObservableList<Product> products = FXCollections.observableArrayList();
    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private final ObservableList<Order> orders = FXCollections.observableArrayList();
    private final ObservableList<String> categories = FXCollections.observableArrayList("全部");
    private String currentCategory = "全部";

    /**
     * 初始化商店界面。
     * <ul>
     *   <li>检查用户是否已登录</li>
     *   <li>初始化分类选择框</li>
     *   <li>根据用户角色（管理员/普通用户）加载不同的功能界面</li>
     * </ul>
     *
     * @param location  FXML 文件位置
     * @param resources 国际化资源
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (clientService.getClientThread().getCurrentSession().getUserId() == null) {
            showError("请先登录");
            return;
        }
        if (!ClientService.getInstance().isConnected()) {
            ClientService.getInstance().initialize();
        }

        int userRole = getUserRole();
        initializeCategoryComboBox();
        loadCategories();
        loadProductsByCategory(currentCategory);

        if (userRole == 0) {
            storeTabPane.getTabs().removeAll(cartTab, ordersTab);
        } else {
            loadSubViews();
            storeTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
                if (newTab == productsTab) {
                    loadCategories();
                    loadProductsByCategory(currentCategory);
                } else if (newTab == cartTab) {
                    loadCart();
                } else if (newTab == ordersTab) {
                    loadOrders();
                }
            });
        }
    }

    /* ==================== 分类相关 ==================== */

    /**
     * 获取当前用户角色。
     *
     * @return 用户角色（0 表示管理员，1 表示普通用户）
     */
    private int getUserRole() {
        return clientService.getClientThread().getCurrentSession().getRole();
    }

    /**
     * 初始化商品分类下拉框。
     * <p>绑定监听器，当分类切换时重新加载商品。</p>
     */
    private void initializeCategoryComboBox() {
        categoryComboBox.setItems(categories);
        categoryComboBox.setValue("全部");
        categoryComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            currentCategory = newValue;
            loadProductsByCategory(currentCategory);
        });
    }

    /**
     * 从后端加载所有商品分类。
     * <p>如果加载失败，则回退到本地商品列表提取分类。</p>
     */
    public void loadCategories() {
        executorService.submit(() -> {
            Response<List<String>> response = StoreService.getAllCategories();
            if (response.isSuccess()) {
                Platform.runLater(() -> {
                    categories.setAll("全部");
                    categories.addAll(response.getData());
                });
            } else {
                logger.warn("加载分类失败: {}", response.getMsg());
                extractCategoriesFromProducts();
            }
        });
    }

    /**
     * 从当前商品列表提取去重后的分类。
     * <p>用于当后端分类加载失败时的降级方案。</p>
     */
    private void extractCategoriesFromProducts() {
        if (!products.isEmpty()) {
            List<String> distinctCategories = products.stream()
                    .map(Product::getCategory_Name)
                    .distinct()
                    .collect(Collectors.toList());
            Platform.runLater(() -> {
                categories.setAll("全部");
                categories.addAll(distinctCategories);
            });
        }
    }

    /* ==================== 商品相关 ==================== */

    /**
     * 根据分类加载商品列表。
     *
     * @param category 分类名称（传入 "全部" 表示加载所有商品）
     */
    public void loadProductsByCategory(String category) {
        executorService.submit(() -> {
            Response<List<Product>> response =
                    "全部".equals(category) ? StoreService.getAllProducts()
                            : StoreService.getProductsByCategoryName(category);
            if (response.isSuccess()) {
                Platform.runLater(() -> {
                    products.setAll(response.getData());
                    renderProducts();
                });
            } else {
                Platform.runLater(() -> showError("加载商品失败: " + response.getMsg()));
            }
        });
    }

    /**
     * 将商品渲染到商品网格。
     * <ul>
     *   <li>普通用户：显示商品卡片</li>
     *   <li>管理员：额外显示“添加商品”卡片</li>
     * </ul>
     */
    private void renderProducts() {
        productsGrid.setHgap(10);
        productsGrid.setVgap(10);
        productsGrid.getChildren().clear();

        int col = 0, row = 0;
        for (Product p : products) {
            productsGrid.add(createProductCard(p), col++, row);
            if (col == 6) { col = 0; row++; }
        }
        if (getUserRole() == 0) {
            if (col == 0) row++;
            productsGrid.add(createAddProductCard(), col, row);
        }
    }

    /**
     * 创建单个商品卡片。
     *
     * @param product 商品实体
     * @return 包含商品信息的卡片 UI
     */
    private VBox createProductCard(Product product) {
        return new VBox(); // TODO: 保持原有实现
    }

    /**
     * 创建“添加商品”卡片。
     * <p>仅管理员可见。</p>
     *
     * @return 添加商品的卡片 UI
     */
    private VBox createAddProductCard() {
        return new VBox(); // TODO: 保持原有实现
    }

    /**
     * 向服务器添加新商品。
     *
     * @param product 新商品对象
     */
    private void addProduct(Product product) {
        executorService.submit(() -> {
            Response<?> response = StoreService.addProduct(product);
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showSuccess("商品添加成功");
                    loadProductsByCategory(currentCategory);
                } else {
                    showError("添加商品失败: " + response.getMsg());
                }
            });
        });
    }

    /**
     * 更新已有商品的信息。
     *
     * @param product 修改后的商品对象
     */
    private void updateProduct(Product product) {
        executorService.submit(() -> {
            Response<?> response = StoreService.updateProduct(product);
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showSuccess("商品更新成功");
                    loadProductsByCategory(currentCategory);
                } else {
                    showError("更新商品失败: " + response.getMsg());
                }
            });
        });
    }

    /* ==================== 购物车相关 ==================== */

    /**
     * 将商品加入当前用户的购物车。
     *
     * @param productId 商品 ID
     * @param quantity  添加数量
     */
    public void addToCart(long productId, int quantity) {
        Long userId = clientService.getClientThread().getCurrentSession().getUserId();
        if (userId == null) {
            showError("请先登录");
            return;
        }
        executorService.submit(() -> {
            Response<?> response = StoreService.addToCart(userId, productId, quantity);
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showSuccess("已加入购物车");
                    loadCart();
                } else {
                    showError("加入购物车失败: " + response.getMsg());
                }
            });
        });
    }

    /**
     * 加载当前用户的购物车内容。
     */
    public void loadCart() {
        Long userId = clientService.getClientThread().getCurrentSession().getUserId();
        if (userId == null) return;
        executorService.submit(() -> {
            try {
                Response<Long> cartIdResp = StoreService.getOrCreateCartId(userId);
                if (!cartIdResp.isSuccess()) return;
                long cartId = cartIdResp.getData();

                Response<List<CartItem>> itemsResp = StoreService.getCartItemsByCartId(cartId);
                Platform.runLater(() -> {
                    if (itemsResp.isSuccess()) {
                        cartItems.setAll(itemsResp.getData());
                    } else {
                        cartItems.clear();
                    }
                });
            } catch (Exception e) {
                logger.error("加载购物车异常", e);
                Platform.runLater(cartItems::clear);
            }
        });
    }

    /**
     * 清空购物车。
     */
    public void clearCart() {
        Long userId = clientService.getClientThread().getCurrentSession().getUserId();
        if (userId == null) return;
        executorService.submit(() -> {
            Response<?> response = StoreService.clearCart(userId);
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    cartItems.clear();
                    showSuccess("购物车已清空");
                } else {
                    showError("清空购物车失败: " + response.getMsg());
                }
            });
        });
    }

    /**
     * 更新购物车中某个商品项的数量。
     * <p>如果数量小于等于 0，则移除该项。</p>
     *
     * @param cartItemId 购物车项 ID
     * @param quantity   新数量
     */
    public void updateCartItemQuantity(long cartItemId, int quantity) {
        if (quantity <= 0) {
            removeFromCart(cartItemId);
            return;
        }
        executorService.submit(() -> {
            Response<?> response = StoreService.updateQuantity(cartItemId, quantity);
            if (response.isSuccess()) loadCart();
        });
    }

    /**
     * 从购物车中移除指定商品项。
     *
     * @param cartItemId 购物车项 ID
     */
    public void removeFromCart(long cartItemId) {
        executorService.submit(() -> {
            Response<?> response = StoreService.removeFromCart(cartItemId);
            if (response.isSuccess()) Platform.runLater(this::loadCart);
        });
    }

    /* ==================== 订单相关 ==================== */

    /**
     * 加载当前用户的订单列表。
     */
    public void loadOrders() {
        Long userId = clientService.getClientThread().getCurrentSession().getUserId();
        if (userId == null) return;
        executorService.submit(() -> {
            Response<List<Order>> response = StoreService.getOrdersByUser(userId);
            if (response.isSuccess()) {
                Platform.runLater(() -> orders.setAll(response.getData()));
            }
        });
    }

    /**
     * 基于购物车创建新订单。
     * <p>TODO: 保持原有 createOrder 实现。</p>
     */
    public void createOrder() {
        // 保持原有 createOrder 实现（购物车 -> 订单）
        // ...
    }

    /* ==================== 子视图加载 ==================== */

    /**
     * 加载购物车与订单的子界面（仅普通用户可见）。
     */
    private void loadSubViews() {
        try {
            FXMLLoader cartLoader = new FXMLLoader(getClass().getResource("/Store/cart.fxml"));
            VBox cartView = cartLoader.load();
            cartLoader.<CartController>getController().setStoreController(this);
            cartContainer.setCenter(cartView);

            FXMLLoader ordersLoader = new FXMLLoader(getClass().getResource("/Store/orders.fxml"));
            VBox ordersView = ordersLoader.load();
            ordersLoader.<OrderController>getController().setStoreController(this);
            ordersContainer.setCenter(ordersView);
        } catch (IOException e) {
            showError("加载界面失败，请重启应用");
        }
    }

    /* ==================== Getter ==================== */

    /** @return 当前购物车项列表 */
    public ObservableList<CartItem> getCartItems() { return cartItems; }

    /** @return 当前订单列表 */
    public ObservableList<Order> getOrders() { return orders; }

    /** @return 当前商品列表 */
    public ObservableList<Product> getProducts() { return products; }

    /**
     * 关闭后台线程池，释放资源。
     */
    public void shutdown() { executorService.shutdown(); }

    /* ==================== 提示工具 ==================== */

    /**
     * 显示错误提示弹窗。
     *
     * @param msg 错误信息
     */
    private void showError(String msg) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
            alert.setTitle("错误");
            alert.setHeaderText(null);
            alert.showAndWait();
        });
    }

    /**
     * 显示成功提示弹窗。
     *
     * @param msg 成功信息
     */
    private void showSuccess(String msg) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
            alert.setTitle("成功");
            alert.setHeaderText(null);
            alert.showAndWait();
        });
    }
}
