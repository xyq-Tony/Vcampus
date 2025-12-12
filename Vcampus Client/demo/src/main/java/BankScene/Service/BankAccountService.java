package BankScene.Service;

import Client.ClientService;
import LoginMainScene.Service.LoginResponseService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import common.Entity.Account;
import common.Entity.Transaction;
import common.network.ClientThread;
import common.network.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@code BankAccountService} 提供银行账户相关的服务操作，
 * 包括账户查询、修改、删除、充值和交易记录获取等功能。
 * <p>
 * 本类通过 {@link ClientService} 与服务端通信，
 * 并返回封装好的 {@link Response} 对象。
 * </p>
 */
public class BankAccountService {
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(BankAccountService.class);
    /** 客户端服务实例 */
    private static ClientService clientService = ClientService.getInstance();
    /** 客户端线程对象 */
    private static ClientThread clientThread;
    /** 登录响应解析服务 */
    private static final LoginResponseService loginResponseService = LoginResponseService.getInstance();

    // 静态初始化块
    static {
        try {
            clientService.initialize();
            clientThread = clientService.getClientThread();
        } catch (Exception e) {
            logger.error("初始化 ClientService 失败", e);
        }
    }

    /**
     * 获取账户详情。
     *
     * @param accountId 账户ID
     * @return 包含账户详情的响应
     */
    public static Response<Account> getAccountDetails(Long accountId) {
        try {
            // 参数组装
            Map<String, Object> params = new HashMap<>();
            params.put("accountId", accountId);
            params.put("sessionId", clientThread.getCurrentSession().getSessionId());

            // 发送请求
            Response<?> response = clientService.sendRequest("bank.getAccountById", params);

            if (!response.isSuccess()) {
                return Response.error(response.getMsg());
            }

            Object dataObj = response.getData();

            if (!(dataObj instanceof JSONObject)) {
                return Response.error("返回数据格式错误");
            }

            JSONObject json = (JSONObject) dataObj;

            // 获取 data 对象
            JSONObject accountJson = json.getJSONObject("data");

            // 转成 Account 实体
            Account account = accountJson.toJavaObject(Account.class);

            return Response.success(account);

        } catch (Exception e) {
            logger.error("获取账户详情失败", e);
            return Response.error("获取账户详情失败: " + e.getMessage());
        }
    }

    /**
     * 修改账户名。
     *
     * @param accountId 账户ID
     * @param newName 新的账户名
     * @return 包含修改后账户信息的响应
     */
    public static Response<Account> updateAccountName(Long accountId, String newName) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("accountId", accountId);
            params.put("newName", newName);
            params.put("sessionId", clientThread.getCurrentSession().getSessionId());

            Response<?> response = clientService.sendRequest("bank.updateAccountName", params);

            if (response.isSuccess()) {
                JSONObject data = (JSONObject) response.getData();
                Account account = data.toJavaObject(Account.class);
                return Response.success(account);
            } else {
                return Response.error(response.getMsg());
            }
        } catch (Exception e) {
            logger.error("修改账户名失败", e);
            return Response.error("修改账户名失败: " + e.getMessage());
        }
    }

    /**
     * 删除账户。
     *
     * @param accountId 账户ID
     * @return 是否删除成功的响应
     */
    public static Response<Boolean> deleteAccount(Long accountId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("accountId", accountId);
            params.put("sessionId", clientThread.getCurrentSession().getSessionId());

            Response<?> response = clientService.sendRequest("bank.deleteAccount", params);

            if (response.isSuccess()) {
                return Response.success(true);
            } else {
                return Response.error(response.getMsg());
            }
        } catch (Exception e) {
            logger.error("删除账户失败", e);
            return Response.error("删除账户失败: " + e.getMessage());
        }
    }

    /**
     * 账户充值。
     *
     * @param accountId 账户ID
     * @param amount 充值金额
     * @return 操作结果响应
     */
    public static Response<Boolean> recharge(Long accountId, BigDecimal amount) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("accountId", accountId);
            params.put("amount", amount);
            params.put("sessionId", clientThread.getCurrentSession().getSessionId());

            Response<?> response = clientService.sendRequest("bank.recharge", params);

            if (response.isSuccess()) {
                return Response.success(true);
            } else {
                return Response.error(response.getMsg());
            }
        } catch (Exception e) {
            logger.error("账户充值失败", e);
            return Response.error("账户充值失败: " + e.getMessage());
        }
    }

    /**
     * 获取交易记录。
     *
     * @param accountId 账户ID
     * @param startTime 开始时间，可为 null
     * @param endTime 结束时间，可为 null
     * @param transactionType 交易类型，可为 null
     * @return 包含交易记录列表的响应
     */
    public static Response<List<Transaction>> getTransactions(Long accountId, LocalDateTime startTime,
                                                              LocalDateTime endTime, Integer transactionType) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("accountId", accountId);
            params.put("sessionId", clientThread.getCurrentSession().getSessionId());

            // 可选参数
            if (startTime != null) {
                params.put("startTime", startTime.toString());
            }
            if (endTime != null) {
                params.put("endTime", endTime.toString());
            }
            if (transactionType != null) {
                params.put("transactionType", transactionType);
            }

            Response<?> response = clientService.sendRequest("bank.getTransactions", params);
            Response<List<Transaction>> transactionResponse = loginResponseService.parseListResponse(response, Transaction.class);

            List<Transaction> transactions = transactionResponse.getData();
            return Response.success(transactions);

        } catch (Exception e) {
            logger.error("获取交易记录失败", e);
            return Response.error("获取交易记录失败: " + e.getMessage());
        }
    }
}
