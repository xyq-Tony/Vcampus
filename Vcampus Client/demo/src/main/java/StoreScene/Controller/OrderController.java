package StoreScene.Controller;

import StoreScene.Service.StoreService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import common.Entity.StoreEntity.*;
import common.network.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.*;

/**
 * {@code OrderController} 是订单管理界面的控制器，负责：
 * <ul>
 *     <li>初始化订单表格与订单项表格</li>
 *     <li>加载并展示用户的订单及其明细</li>
 *     <li>提供订单的支付与取消操作</li>
 *     <li>动态刷新订单状态与订单总金额</li>
 * </ul>
 *
 * <p>该控制器通过 {@link StoreService} 与后端进行交互，
 * 并依赖 {@link StoreController} 提供的订单与商品缓存数据。</p>
 */
public class OrderController implements Initializable {

    /* ==================== FXML 组件 ==================== */
    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> orderNumberColumn, dateColumn, statusColumn;
    @FXML private TableColumn<Order, Number> amountColumn;
    @FXML private TableView<OrderItem> orderItemsTable;
    @FXML private TableColumn<OrderItem, String> itemNameColumn;
    @FXML private TableColumn<OrderItem, Number> itemPriceColumn, itemQuantityColumn, itemTotalColumn;
    @FXML private Label orderTotalLabel;
    @FXML private Button cancelOrderButton, payOrderButton;

    /* ==================== 控制器与日志 ==================== */
    private StoreController storeController;
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    /** 存放当前选中订单的订单项列表，供 {@link #orderItemsTable} 使用 */
    private final ObservableList<OrderItem> orderItems = FXCollections.observableArrayList();

    /**
     * 初始化订单界面。
     * <ul>
     *     <li>设置订单表和订单项表的列绑定与宽度</li>
     *     <li>绑定按钮事件（取消订单、支付订单）</li>
     *     <li>监听订单选择，动态加载订单明细</li>
     * </ul>
     *
     * @param location  FXML 文件位置
     * @param resources 国际化资源
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        /* ---------- 订单表 ---------- */
        orderNumberColumn.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getOrder_number()));
        dateColumn.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty("TODO")); // TODO: 日期格式化
        amountColumn.setCellValueFactory(d -> new javafx.beans.property.SimpleDoubleProperty(d.getValue().getTotal_amount()));
        statusColumn.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(getStatusText(d.getValue().getStatus())));

        orderNumberColumn.setPrefWidth(150);
        dateColumn.setPrefWidth(150);
        amountColumn.setPrefWidth(120);
        statusColumn.setPrefWidth(100);

        /* ---------- 订单项表 ---------- */
        itemNameColumn.setCellValueFactory(d -> {
            Product p = getProductById(d.getValue().getProduct_id());
            return new javafx.beans.property.SimpleStringProperty(p != null ? p.getProductName() : "未知商品");
        });
        itemPriceColumn.setCellValueFactory(d -> new javafx.beans.property.SimpleDoubleProperty(d.getValue().getPrice()));
        itemQuantityColumn.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getQuantity()));
        itemTotalColumn.setCellValueFactory(d -> new javafx.beans.property.SimpleDoubleProperty(d.getValue().getPrice() * d.getValue().getQuantity()));

        itemNameColumn.setPrefWidth(250);
        itemPriceColumn.setPrefWidth(100);
        itemQuantityColumn.setPrefWidth(100);
        itemTotalColumn.setPrefWidth(120);

        /* 监听订单选择事件，自动加载订单项 */
        ordersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldOrder, newOrder) -> {
            if (newOrder != null) loadOrderItems(newOrder);
        });

        cancelOrderButton.setOnAction(e -> cancelOrder());
        payOrderButton.setOnAction(e -> payOrder());
    }

    /**
     * 注入父控制器 {@link StoreController} 并绑定订单数据。
     *
     * @param controller 父控制器实例
     */
    public void setStoreController(StoreController controller) {
        this.storeController = controller;
        ordersTable.setItems(storeController.getOrders());
    }

    /**
     * 加载指定订单的所有订单项，并更新订单项表格与总金额标签。
     * <p>根据订单状态启用/禁用“支付”和“取消”按钮。</p>
     *
     * @param order 选中的订单
     */
    private void loadOrderItems(Order order) {
        new Thread(() -> {
            try {
                Response<List<OrderItem>> response = StoreService.getOrderItemsByOrderId(order.getId());
                if (response.isSuccess()) {
                    List<OrderItem> items = response.getData();
                    double total = items.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
                    Platform.runLater(() -> {
                        orderItems.setAll(items);
                        orderItemsTable.setItems(orderItems);
                        orderTotalLabel.setText(String.format("订单总金额: ¥%.2f", total));
                        int status = order.getStatus();
                        cancelOrderButton.setDisable(status != 0);
                        payOrderButton.setDisable(status != 0);
                    });
                } else {
                    logger.warn("加载订单项失败: {}", response.getMsg());
                    Platform.runLater(() -> showAlert("错误", "加载订单项失败: " + response.getMsg()));
                }
            } catch (Exception e) {
                logger.error("加载订单项时发生异常", e);
            }
        }).start();
    }

    /**
     * 取消选中的订单。
     * <p>仅当订单状态为 {@code 0}（未支付）时可用。</p>
     */
    private void cancelOrder() {
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        if (order == null) return;
        new Thread(() -> {
            try {
                Response<?> resp = StoreService.updateOrderStatus(order.getId(), 2); // 状态 2 = 已取消
                if (resp.isSuccess()) {
                    Platform.runLater(() -> {
                        showAlert("成功", "订单已取消");
                        storeController.loadOrders();
                        ordersTable.refresh();
                    });
                } else {
                    logger.warn("取消订单失败: {}", resp.getMsg());
                    Platform.runLater(() -> showAlert("失败", "取消订单失败: " + resp.getMsg()));
                }
            } catch (Exception e) {
                logger.error("取消订单时发生异常", e);
            }
        }).start();
    }

    /**
     * 支付选中的订单。
     * <p>仅当订单状态为 {@code 0}（未支付）时可用。</p>
     */
    private void payOrder() {
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        if (order == null) return;
        new Thread(() -> {
            try {
                Response<?> resp = StoreService.updateOrderStatus(order.getId(), 1); // 状态 1 = 已支付
                if (resp.isSuccess()) {
                    Platform.runLater(() -> {
                        showAlert("成功", "订单支付成功");
                        storeController.loadOrders();
                    });
                } else {
                    logger.warn("支付订单失败: {}", resp.getMsg());
                    Platform.runLater(() -> showAlert("失败", "支付订单失败: " + resp.getMsg()));
                }
            } catch (Exception e) {
                logger.error("支付订单时发生异常", e);
            }
        }).start();
    }

    /**
     * 将订单状态码转换为中文描述。
     *
     * @param status 状态码（0=未支付，1=已支付，2=已取消）
     * @return 对应的状态文本
     */
    private String getStatusText(int status) {
        switch (status) {
            case 0: return "未支付";
            case 1: return "已支付";
            case 2: return "已取消";
            default: return "未知";
        }
    }

    /**
     * 根据商品 ID 在 {@link StoreController} 的商品缓存中查找对应商品。
     *
     * @param id 商品 ID
     * @return 商品实例，若不存在返回 {@code null}
     */
    private Product getProductById(long id) {
        if (storeController == null) return null;
        return storeController.getProducts()
                .stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    /**
     * 显示一个提示框。
     *
     * @param title 弹窗标题
     * @param msg   提示信息
     */
    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
