package StoreScene.Controller;

import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import common.Entity.StoreEntity.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * {@code CartController} 是购物车界面的控制器，负责：
 * <ul>
 *     <li>初始化购物车表格及操作列</li>
 *     <li>绑定购物车数据并监听变化</li>
 *     <li>提供更新数量、移除商品、清空购物车、结算等功能</li>
 *     <li>根据购物车内容动态更新总金额和商品数量标签</li>
 * </ul>
 *
 * <p>该控制器与 {@link StoreController} 协作，所有购物车数据均来自
 * {@link StoreController#getCartItems()}，并通过其方法进行操作。</p>
 */
public class CartController implements Initializable {

    /** 购物车表格组件 */
    @FXML private TableView<CartItem> cartTable;
    /** 商品列（显示商品名） */
    @FXML private TableColumn<CartItem, String> productColumn;
    /** 价格列（单价） */
    @FXML private TableColumn<CartItem, Number> priceColumn;
    /** 数量列 */
    @FXML private TableColumn<CartItem, Number> quantityColumn;
    /** 总价列（单价 * 数量） */
    @FXML private TableColumn<CartItem, Number> totalColumn;
    /** 显示总金额的标签 */
    @FXML private Label totalAmountLabel;
    /** 显示商品数量的标签 */
    @FXML private Label itemCountLabel;
    /** 清空购物车按钮 */
    @FXML private Button clearCartButton;
    /** 结算按钮 */
    @FXML private Button checkoutButton;
    /** 继续购物按钮 */
    @FXML private Button continueShoppingButton;

    /** 外部传入的 {@link StoreController} 实例，用于操作购物车数据 */
    private StoreController storeController;

    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(CartController.class);

    /**
     * 初始化购物车表格。
     * <ul>
     *     <li>绑定商品名、价格、数量、总价列的数据</li>
     *     <li>添加操作列（数量调整、更新、移除按钮）</li>
     *     <li>设置表格行高</li>
     * </ul>
     *
     * @param location  FXML 文件的位置
     * @param resources 国际化资源
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // 商品列绑定
        productColumn.setCellValueFactory(data -> {
            Product p = getProductById(data.getValue().getProduct_id());
            return new javafx.beans.property.SimpleStringProperty(p != null ? p.getProductName() : "未知商品");
        });
        // 单价列绑定
        priceColumn.setCellValueFactory(data -> {
            Product p = getProductById(data.getValue().getProduct_id());
            return new javafx.beans.property.SimpleDoubleProperty(p != null ? p.getPrice() : 0);
        });
        // 数量列绑定
        quantityColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(data.getValue().getQuantity()));
        // 总价列绑定
        totalColumn.setCellValueFactory(data -> {
            CartItem item = data.getValue();
            Product p = getProductById(item.getProduct_id());
            double price = p != null ? p.getPrice() : 0;
            return new javafx.beans.property.SimpleDoubleProperty(price * item.getQuantity());
        });

        // 添加操作列（数量调整、更新、移除）
        TableColumn<CartItem, Void> actionColumn = new TableColumn<>("操作");
        actionColumn.setPrefWidth(450);
        actionColumn.setCellFactory(param -> new TableCell<CartItem, Void>() {
            /** 数量调整控件 */
            private final Spinner<Integer> spinner = new Spinner<>(1, 100, 1);
            /** 更新数量按钮 */
            private final Button updateBtn = new Button("更新");
            /** 移除商品按钮 */
            private final Button removeBtn = new Button("移除");
            /** 按钮与控件容器 */
            private final HBox box = new HBox(5, spinner, updateBtn, removeBtn);

            {
                spinner.setMaxWidth(80);
                updateBtn.setMaxWidth(50);
                removeBtn.setMaxWidth(50);

                updateBtn.setStyle("-fx-font-size: 15px; -fx-padding: 2;");
                removeBtn.setStyle("-fx-font-size: 15px; -fx-padding: 2;");

                // 更新数量事件
                updateBtn.setOnAction(ev -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    storeController.updateCartItemQuantity(item.getId(), spinner.getValue());
                });
                // 移除商品事件
                removeBtn.setOnAction(ev -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    storeController.removeFromCart(item.getId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    spinner.getValueFactory().setValue(getTableView().getItems().get(getIndex()).getQuantity());
                    setGraphic(box);
                }
            }
        });
        cartTable.getColumns().add(actionColumn);

        // 设置表格行高
        cartTable.setRowFactory(tv -> {
            TableRow<CartItem> row = new TableRow<>();
            row.setPrefHeight(50);
            return row;
        });
    }

    /**
     * 注入 {@link StoreController} 并完成购物车表格与控件绑定：
     * <ul>
     *     <li>绑定购物车数据到表格</li>
     *     <li>监听购物车数据变化以动态更新总金额与商品数量</li>
     *     <li>设置清空购物车、结算、继续购物按钮的事件</li>
     * </ul>
     *
     * @param controller 外部传入的 {@link StoreController} 实例
     */
    public void setStoreController(StoreController controller) {
        this.storeController = controller;
        cartTable.setItems(storeController.getCartItems());

        // 监听购物车数据变化
        storeController.getCartItems().addListener((ListChangeListener<CartItem>) c -> updateTotal());
        updateTotal();

        // 按钮事件绑定
        clearCartButton.setOnAction(e -> storeController.clearCart());
        checkoutButton.setOnAction(e -> storeController.createOrder());
        continueShoppingButton.setOnAction(e -> storeController.getStoreTabPane()
                .getSelectionModel().select(storeController.getProductsTab()));
    }

    /**
     * 更新购物车的总金额和商品数量标签。
     * <p>会遍历购物车中所有商品，计算其总价并刷新 UI。</p>
     */
    private void updateTotal() {
        double total = storeController.getCartItems().stream()
                .mapToDouble(item -> {
                    Product p = getProductById(item.getProduct_id());
                    return p != null ? p.getPrice() * item.getQuantity() : 0;
                }).sum();

        totalAmountLabel.setText(String.format("总金额: ¥%.2f", total));
        itemCountLabel.setText("(" + storeController.getCartItems().size() + "件商品)");
    }

    /**
     * 根据商品 ID 在 {@link StoreController} 的商品缓存中查找商品。
     * <p>若未找到，会打印警告日志提示可能需要从服务器获取。</p>
     *
     * @param id 商品 ID
     * @return 对应的 {@link Product}，若未找到返回 {@code null}
     */
    private Product getProductById(long id) {
        Product product = storeController.getProducts().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);

        if (product == null) {
            logger.warn("需要从服务器获取: {}", id);
        }
        return product;
    }
}
