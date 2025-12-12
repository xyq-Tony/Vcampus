package BankScene.Controller;

import BankScene.Service.BankAccountService;
import BankScene.Service.BankMainService;
import common.Entity.Account;
import common.Entity.Transaction;
import common.network.Response;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 银行系统主界面的控制器类。
 * <p>
 * 负责展示用户信息、账户卡片、最新交易记录，并支持新增账户、打开账户详情等功能。
 */
public class BankMainController {

    /** 用户名标签 */
    @FXML private Label usernameLabel;
    /** 用户ID标签 */
    @FXML private Label userIdLabel;
    /** 顶部登录时间标签 */
    @FXML private Label loginTimeTopLabel;
    /** 卡片登录时间标签 */
    @FXML private Label loginTimeCardLabel;
    /** 用户头像 */
    @FXML private ImageView userAvatar;

    /** 账户卡片容器 */
    @FXML private FlowPane accountCardContainer;
    /** 最新交易记录列表 */
    @FXML private javafx.scene.control.ListView<String> latestTransactionsList;

    /** 当前用户的账户数据集合 */
    private ObservableList<Account> accountData = FXCollections.observableArrayList();
    /** 当前用户ID */
    private Long currentUserId;
    /** 当前用户名 */
    private String currentUsername;
    /** 用户信息是否已设置 */
    private boolean userInfoSet = false;

    /**
     * 设置当前用户信息，并初始化界面数据。
     *
     * @param userId   用户ID
     * @param username 用户名
     */
    public void setUserInfo(Long userId, String username) {
        this.currentUserId = userId;
        this.currentUsername = username;
        this.userInfoSet = true;

        if (usernameLabel != null) {
            loadUserInfo();
            loadAccounts();
            loadLatestTransactions();
        }
    }

    /**
     * 初始化方法，在 FXML 加载完成后调用。
     * 如果用户信息已设置，则加载用户信息、账户和交易记录。
     */
    @FXML
    public void initialize() {
        if (userInfoSet) {
            loadUserInfo();
            loadAccounts();
            loadLatestTransactions();
        }
        userAvatar.setImage(
                new Image(Objects.requireNonNull(getClass().getResource("/Bank/image.png")).toExternalForm())
        );
    }

    /**
     * 加载用户信息并更新界面显示。
     */
    private void loadUserInfo() {
        usernameLabel.setText(currentUsername);
        userIdLabel.setText("用户ID: " + currentUserId);
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        loginTimeTopLabel.setText("登录时间：" + now);
        loginTimeCardLabel.setText(now);
    }

    /**
     * 从服务端加载账户列表并刷新账户卡片。
     */
    public void loadAccounts() {
        Response<List<Account>> response = BankMainService.getAccountsByUserId(currentUserId);

        if (response.isSuccess()) {
            List<Account> accounts = response.getData();
            accountData.setAll(accounts);
            loadAccountCards();
        } else {
            showAlert("获取账户列表失败: " + response.getMsg());
        }
    }

    /**
     * 根据账户数据生成账户卡片并显示在容器中。
     */
    private void loadAccountCards() {
        accountCardContainer.getChildren().clear();

        for (Account account : accountData) {
            VBox card = new VBox(8);
            card.getStyleClass().add("card");
            card.setPrefSize(300, 250);

            Label lblId = new Label("账户ID: " + account.getId());
            Label lblName = new Label("账户名: " + account.getAccountName());
            Label lblBalance = new Label("余额: ￥" + account.getBalance());
            Label lblLimit = new Label("最大存款限额: ￥" + account.getLimit());
            Label lblStatus = new Label("状态: " + (account.getStatus() == 1 ? "正常" : "冻结"));

            lblId.getStyleClass().add("card-label-title");
            lblName.getStyleClass().add("card-label");
            lblBalance.getStyleClass().add("card-label");
            lblLimit.getStyleClass().add("card-label");
            lblStatus.getStyleClass().add("card-label");

            card.getChildren().addAll(lblId, lblName, lblBalance, lblLimit, lblStatus);

            // 点击卡片打开账户详情
            card.setOnMouseClicked(e -> openAccountScene(account));

            accountCardContainer.getChildren().add(card);
        }
    }

    /**
     * 加载第一个账户的最新交易记录并显示在列表中。
     */
    private void loadLatestTransactions() {
        latestTransactionsList.getItems().clear();

        if (accountData.isEmpty()) {
            latestTransactionsList.getItems().add("暂无账户数据");
            return;
        }

        Account firstAccount = accountData.get(0);
        Response<List<Transaction>> response = BankAccountService.getTransactions(firstAccount.getId(), null, null, null);

        if (response.isSuccess()) {
            List<Transaction> transactions = response.getData();

            if (transactions == null || transactions.isEmpty()) {
                latestTransactionsList.getItems().add("暂无交易记录");
                return;
            }

            List<Transaction> sortedTransactions = transactions.stream()
                    .sorted((t1, t2) -> t2.getCreatedAt().compareTo(t1.getCreatedAt()))
                    .collect(Collectors.toList());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            for (Transaction transaction : sortedTransactions) {
                String type = transaction.getTransactionType() == 0 ? "收入" : "支出";
                String amount = transaction.getAmount() == null ? "0" : transaction.getAmount().toString();
                String time = transaction.getCreatedAt() == null ? "未知时间" : transaction.getCreatedAt().format(formatter);

                String formattedTransaction = String.format("%s %s元 (%s)", type, amount, time);
                latestTransactionsList.getItems().add(formattedTransaction);
            }
        } else {
            latestTransactionsList.getItems().add("获取交易记录失败: " + response.getMsg());
        }
    }

    /**
     * 打开账户详情页面。
     *
     * @param account 账户对象
     */
    private void openAccountScene(Account account) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Bank/BankAccountScene.fxml"));
            Parent root = loader.load();

            BankAccountController controller = loader.getController();
            controller.setAccountInfo(account.getId(), account.getAccountName());
            controller.setMainController(this);

            Stage stage = new Stage();
            stage.setTitle("账户详情 - " + account.getAccountName());
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("打开账户详情失败: " + e.getMessage());
        }
    }

    /**
     * 点击按钮新增账户。
     */
    @FXML
    private void onAddAccountClicked() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("新增账户");
        dialog.setHeaderText("请输入账户名");
        dialog.setContentText("账户名：");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String accountName = result.get().trim();
            if (accountName.isEmpty()) {
                showAlert("账户名不能为空");
                return;
            }

            Response<Account> response = BankMainService.createAccount(currentUserId, accountName);
            if (response.isSuccess()) {
                showAlert("账户创建成功");
                loadAccounts();
            } else {
                showAlert("账户创建失败: " + response.getMsg());
            }
        }
    }

    /**
     * 显示提示框。
     *
     * @param msg 提示信息
     */
    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("提示");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
