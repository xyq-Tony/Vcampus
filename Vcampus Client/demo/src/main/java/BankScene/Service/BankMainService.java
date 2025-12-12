package BankScene.Service;

import Client.ClientService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import common.Entity.Account;
import common.network.ClientThread;
import common.network.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@code BankMainService} 提供银行账户的核心业务逻辑，
 * 包括账户的查询、充值、取款、转账以及新账户创建等操作。
 * <p>
 * 本类通过 {@link ClientService} 与服务端交互，
 * 并返回封装后的 {@link Response} 结果对象。
 * </p>
 */
public class BankMainService {
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(BankMainService.class);
    /** 客户端服务实例 */
    private static ClientService clientService = ClientService.getInstance();
    /** 客户端线程对象 */
    private static ClientThread clientThread;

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
     * 获取指定用户的所有账户。
     *
     * @param userId 用户ID
     * @return 包含账户列表的响应；如果失败返回错误信息
     */
    public static Response<List<Account>> getAccountsByUserId(Long userId) {
        if (userId == null) {
            logger.error("用户ID不能为空");
            return Response.error("用户ID不能为空");
        }

        if (clientThread == null || !clientThread.isConnected()) {
            logger.error("客户端未连接或未初始化");
            return Response.error("客户端未连接");
        }

        if (clientThread.getCurrentSession() == null) {
            logger.error("当前会话为空");
            return Response.error("会话已失效");
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("sessionId", clientThread.getCurrentSession().getSessionId());

            logger.info("发送请求: bank.getAccountsByUserId, 参数: {}", params);

            Response<?> rawResponse = clientService.sendRequest("bank.getAccountsByUserId", params);

            if (rawResponse == null) {
                return Response.error("服务器无响应");
            }

            if (!rawResponse.isSuccess()) {
                return Response.error(rawResponse.getMsg());
            }

            Object dataObj = rawResponse.getData();
            JSONArray accountArray;

            if (dataObj instanceof JSONObject) {
                accountArray = ((JSONObject) dataObj).getJSONArray("data");
            } else if (dataObj instanceof JSONArray) {
                accountArray = (JSONArray) dataObj;
            } else {
                return Response.error("返回数据格式错误");
            }

            List<Account> accounts = accountArray.toJavaList(Account.class);
            return Response.success(accounts);

        } catch (Exception e) {
            logger.error("获取账户列表失败", e);
            return Response.error("获取账户列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据账户ID获取账户详情。
     *
     * @param accountId 账户ID
     * @return 包含账户详情的响应
     */
    public static Response<Account> getAccountById(Long accountId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("accountId", accountId);
            params.put("sessionId", clientThread.getCurrentSession().getSessionId());

            Response<?> response = clientService.sendRequest("bank.getAccountById", params);

            if (response.isSuccess()) {
                JSONObject data = (JSONObject) response.getData();
                Account account = data.toJavaObject(Account.class);
                return Response.success(account);
            } else {
                return Response.error(response.getMsg());
            }
        } catch (Exception e) {
            logger.error("获取账户详情失败", e);
            return Response.error("获取账户详情失败: " + e.getMessage());
        }
    }

    /**
     * 账户充值操作。
     *
     * @param accountId 账户ID
     * @param amount 充值金额
     * @return 是否成功的响应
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
     * 账户取款操作。
     *
     * @param accountId 账户ID
     * @param amount 取款金额
     * @return 是否成功的响应
     */
    public static Response<Boolean> withdraw(Long accountId, BigDecimal amount) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("accountId", accountId);
            params.put("amount", amount);
            params.put("sessionId", clientThread.getCurrentSession().getSessionId());

            Response<?> response = clientService.sendRequest("bank.withdraw", params);

            if (response.isSuccess()) {
                return Response.success(true);
            } else {
                return Response.error(response.getMsg());
            }
        } catch (Exception e) {
            logger.error("账户取款失败", e);
            return Response.error("账户取款失败: " + e.getMessage());
        }
    }

    /**
     * 转账操作。
     *
     * @param fromAccountId 转出账户ID
     * @param toAccountId 转入账户ID
     * @param amount 转账金额
     * @param description 转账描述
     * @return 是否成功的响应
     */
    public static Response<Boolean> transfer(Long fromAccountId, Long toAccountId, BigDecimal amount, String description) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("fromAccountId", fromAccountId);
            params.put("toAccountId", toAccountId);
            params.put("amount", amount);
            params.put("description", description);
            params.put("sessionId", clientThread.getCurrentSession().getSessionId());

            Response<?> response = clientService.sendRequest("bank.transfer", params);

            if (response.isSuccess()) {
                return Response.success(true);
            } else {
                return Response.error(response.getMsg());
            }
        } catch (Exception e) {
            logger.error("转账操作失败", e);
            return Response.error("转账操作失败: " + e.getMessage());
        }
    }

    /**
     * 创建新账户（新版：只需账户名）。
     *
     * @param userId 用户ID
     * @param accountName 新账户名
     * @return 新建账户信息的响应
     */
    public static Response<Account> createAccount(Long userId, String accountName) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", userId);
            params.put("accountName", accountName);
            params.put("sessionId", clientThread.getCurrentSession().getSessionId());

            logger.info("发送请求: bank.createAccount, 参数: {}", params);

            Response<?> response = clientService.sendRequest("bank.createAccount", params);

            if (response.isSuccess()) {
                JSONObject data = (JSONObject) response.getData();
                Account account = data.toJavaObject(Account.class);
                return Response.success(account);
            } else {
                return Response.error(response.getMsg());
            }
        } catch (Exception e) {
            logger.error("创建账户失败", e);
            return Response.error("创建账户失败: " + e.getMessage());
        }
    }
}
