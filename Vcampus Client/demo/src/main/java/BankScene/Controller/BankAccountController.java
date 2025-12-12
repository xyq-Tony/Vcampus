package BankScene.Controller;

import BankScene.Service.BankAccountService;
import BankScene.Scene.BankMainScene;
import Client.ClientService;
import common.Entity.Account;
import common.Entity.Transaction;
import common.network.ClientThread;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import common.network.Response;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * 控制银行账户详情页面的控制器类。
 * <p>
 * 负责展示账户信息、交易记录，并提供充值、查询、导出、修改账户名和删除账户等功能。
 */
public class BankAccountController {

    /** 用户名标签 */
    @FXML private Label usernameLabel;
    /** 最后访问时间标签 */
    @FXML private Label lastAccessLabel;
    /** 用户头像 */
    @FXML private ImageView userAvatar;
    /** 导航栏显示的用户标签 */
    @FXML private Label navbarUserLabel;

    /** 余额显示 */
    @FXML private Label balanceLabel;
    /** 最大充值额度显示 */
    @FXML private Label maxRechargeLabel;
    /** 最大存款额度显示 */
    @FXML private Label maxDepositLabel;
    /** 充值输入框 */
    @FXML private TextField rechargeField;

    /** 交易记录表格 */
    @FXML private TableView<Transaction> transactionsTable;
    /** 交易时间列 */
    @FXML private TableColumn<Transaction, String> timeColumn;
    /** 交易类型列 */
    @FXML private TableColumn<Transaction, String> typeColumn;
    /** 交易金额列 */
    @FXML private TableColumn<Transaction, String> amountColumn;

    /** 起始日期选择器 */
    @FXML private DatePicker startDatePicker;
    /** 截止日期选择器 */
    @FXML private DatePicker endDatePicker;
    /** 交易类型选择框 */
    @FXML private ComboBox<String> typeComboBox;

    /** 当前账户ID */
    private Long currentAccountId;
    /** 当前账户名 */
    private String currentUsername;
    /** 当前用户ID */
    private Long currentUserId;
    /** 交易数据集合 */
    private ObservableList<Transaction> transactionData = FXCollections.observableArrayList();
    /** 客户端服务实例 */
    private ClientService clientService = ClientService.getInstance();
    /** 银行主界面控制器，用于刷新账户卡片 */
    private BankMainController mainController;

    /**
     * 设置主控制器，用于删除账户后刷新账户卡片。
     * @param controller BankMainController 实例
     */
    public void setMainController(BankMainController controller) {
        this.mainController = controller;
    }

    /**
     * 初始化方法，在 FXML 加载完成后自动调用。
     * 设置表格列绑定、交易类型下拉框初始化、默认头像等。
     */
    @FXML
    public void initialize() {
        timeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                )
        );

        typeColumn.setCellValueFactory(cell -> {
            Transaction t = cell.getValue();
            Integer typeVal = t.getTransactionType();
            String text = (typeVal == null) ? "未知" : (typeVal == 0 ? "收入" : "支出");
            return new SimpleStringProperty(text);
        });

        amountColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getAmount() == null ? "0" : cell.getValue().getAmount().toString())
        );

        transactionsTable.setItems(transactionData);
        typeComboBox.setItems(FXCollections.observableArrayList("全部", "收入", "支出"));
        typeComboBox.setValue("全部");

        userAvatar.setImage(
                new Image(Objects.requireNonNull(getClass().getResource("/Bank/image.png")).toExternalForm())
        );
    }

    /**
     * 设置账户信息并加载账户详情和交易记录。
     * @param accountId 账户ID
     * @param accountName 账户名
     */
    public void setAccountInfo(Long accountId, String accountName) {
        this.currentAccountId = accountId;
        this.currentUsername = accountName;

        usernameLabel.setText(accountName);
        lastAccessLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        navbarUserLabel.setText("当前账户: " + accountName);

        loadAccountDetails();
        loadTransactions();
    }

    /**
     * 加载账户详情并更新余额、额度显示。
     */
    private void loadAccountDetails() {
        Response<Account> response = BankAccountService.getAccountDetails(currentAccountId);

        if (response.isSuccess()) {
            Account account = response.getData();
            balanceLabel.setText(account.getBalance() == null ? "0" : account.getBalance().toString());
            maxRechargeLabel.setText(account.getLimit() == null ? "0" : account.getLimit().toString());
            maxDepositLabel.setText(account.getLimit() == null ? "0" : account.getLimit().toString());
        } else {
            showAlert("获取账户详情失败: " + response.getMsg());
        }
    }

    /**
     * 加载交易记录并填充到表格中。
     */
    private void loadTransactions() {
        Response<List<Transaction>> response = BankAccountService.getTransactions(currentAccountId, null, null, null);

        if (response.isSuccess()) {
            List<Transaction> transactions = response.getData();
            transactionData.setAll(transactions);
        } else {
            showAlert("获取交易记录失败: " + response.getMsg());
        }
    }

    /**
     * 处理充值逻辑：读取金额，调用服务进行充值并刷新页面。
     */
    @FXML
    private void handleRecharge() {
        try {
            BigDecimal amount = new BigDecimal(rechargeField.getText());
            Response<Boolean> response = BankAccountService.recharge(currentAccountId, amount);

            if (response.isSuccess()) {
                showAlert("充值成功");
                loadAccountDetails();
                loadTransactions();
            } else {
                showAlert("充值失败: " + response.getMsg());
            }
        } catch (NumberFormatException e) {
            showAlert("请输入正确的数字！");
        }
    }

    /**
     * 导出当前账户的交易记录到 CSV 文件。
     */
    @FXML
    private void handleExport() {
        Response<List<Transaction>> response = BankAccountService.getTransactions(currentAccountId, null, null, null);

        if (!response.isSuccess() || response.getData() == null || response.getData().isEmpty()) {
            showAlert("暂无交易记录可导出");
            return;
        }

        List<Transaction> transactions = response.getData();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("保存交易记录");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV文件", "*.csv"));
        fileChooser.setInitialFileName("account_" + currentAccountId + "_transactions.csv");
        File file = fileChooser.showSaveDialog(userAvatar.getScene().getWindow());

        if (file == null) return;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("交易ID,类型,金额,时间");
            writer.newLine();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            for (Transaction t : transactions) {
                String type = (t.getTransactionType() == 0) ? "收入" : "支出";
                String amount = (t.getAmount() == null ? "0" : t.getAmount().toString());
                String time = (t.getCreatedAt() == null ? "未知" : t.getCreatedAt().format(formatter));

                writer.write(t.getId() + "," + type + "," + amount + "," + time);
                writer.newLine();
            }
            writer.flush();
            showAlert("交易记录已成功导出到: " + file.getAbsolutePath());
        } catch (IOException e) {
            showAlert("导出失败: " + e.getMessage());
        }
    }

    /**
     * 按条件查询交易记录（时间区间、交易类型）。
     */
    @FXML
    private void handleSearch() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String typeFilter = typeComboBox.getValue();

        Integer type = null;
        if ("收入".equals(typeFilter)) type = 0;
        else if ("支出".equals(typeFilter)) type = 1;

        LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endDateTime = endDate != null ? endDate.atTime(23, 59, 59) : null;

        Response<List<Transaction>> response = BankAccountService.getTransactions(currentAccountId, startDateTime, endDateTime, type);

        if (response.isSuccess()) {
            transactionData.setAll(response.getData());
        } else {
            showAlert("查询交易记录失败: " + response.getMsg());
        }
    }

    /**
     * 修改当前账户的账户名。
     */
    @FXML
    private void handleRename() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("修改账户名");
        dialog.setHeaderText("请输入新的账户名");
        dialog.setContentText("新账户名：");

        dialog.showAndWait().ifPresent(newName -> {
            if (newName.trim().isEmpty()) {
                showAlert("账户名不能为空！");
                return;
            }
            Response<Account> response = BankAccountService.updateAccountName(currentAccountId, newName);
            if (response.isSuccess()) {
                showAlert("账户名修改成功！");
                usernameLabel.setText(newName);
                navbarUserLabel.setText("当前账户: " + newName);
            } else {
                showAlert("修改失败: " + response.getMsg());
            }
        });
    }

    /**
     * 删除当前账户并关闭页面。
     */
    @FXML
    private void handleDelete() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "确定要删除该账户吗？删除后无法恢复！",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("删除账户确认");
        confirm.showAndWait().ifPresent(button -> {
            if (button == ButtonType.YES) {
                Response<Boolean> response = BankAccountService.deleteAccount(currentAccountId);
                if (response.isSuccess() && Boolean.TRUE.equals(response.getData())) {
                    showAlert("账户删除成功！");
                    if (mainController != null) {
                        mainController.loadAccounts();
                    }
                    Stage stage = (Stage) balanceLabel.getScene().getWindow();
                    stage.close();
                } else {
                    showAlert("删除失败: " + response.getMsg());
                }
            }
        });
    }

    /**
     * 退出登录，返回银行主界面。
     * @param actionEvent 事件对象
     */
    @FXML
    public void handleLogout(ActionEvent actionEvent) {
        try {
            Stage currentStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            currentStage.close();

            BankMainScene mainScene = new BankMainScene();
            mainScene.showBankMainScene();
        } catch (Exception e) {
            showAlert("退出登录失败: " + e.getMessage());
        }
    }

    /**
     * 显示提示框。
     * @param msg 提示信息
     */
    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        alert.showAndWait();
    }
}
