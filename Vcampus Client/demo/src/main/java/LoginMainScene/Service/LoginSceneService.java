package LoginMainScene.Service;

import Client.ClientService;
import common.Entity.User;
import common.network.ClientThread;
import common.network.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录服务类，用于与服务器交互完成用户登录操作。
 * <p>
 * 提供静态方法 {@link #UserLoginService(String, String)} 供界面控制器调用。
 * <p>
 * 登录成功后，会将用户信息及会话信息更新到 {@link ClientThread} 的当前会话中。
 */
public class LoginSceneService {

    /** 日志对象 */
    private static final Logger logger = LoggerFactory.getLogger(LoginSceneService.class);

    /** 是否初始化（暂未使用） */
    private final static boolean initialized = false;

    /** 客户端服务单例 */
    private static final ClientService clientService = ClientService.getInstance();

    /** 登录响应解析服务单例 */
    private static final LoginResponseService loginResponseService = LoginResponseService.getInstance();

    /**
     * 调用服务器接口进行用户登录。
     * <p>
     * 登录成功后，会更新当前会话的用户信息，包括 sessionId、userId、username、email、role、realName 等。
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回 {@link User} 对象，否则返回空用户对象（字段可能为 null）
     * @throws InterruptedException 如果线程在等待响应过程中被中断
     */
    public static User UserLoginService(String username, String password) throws InterruptedException {
        Map<String, Object> params = new HashMap<>();
        ClientThread clientThread = clientService.getClientThread();
        params.put("username", username);
        params.put("password", password);
        params.put("sessionId", clientThread.getCurrentSession().getSessionId());

        Response<?> response = clientService.sendRequest("user.Login", params);
        User user = new User();

        if (response.isSuccess()) {
            try {
                Object responseData = response.getData();

                if (responseData instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> dataMap = (Map<String, Object>) responseData;

                    if (dataMap.containsKey("sessionId")) {
                        String sessionId = (String) dataMap.get("sessionId");
                        clientThread.getCurrentSession().setSessionId(sessionId);
                        logger.info("更新会话ID: {}", sessionId);
                    }

                    if (dataMap.containsKey("data")) {
                        Object userData = dataMap.get("data");
                        Response<User> userResponse = loginResponseService.parseResponse(
                                Response.success(userData), User.class);

                        if (userResponse.isSuccess()) {
                            user = userResponse.getData();

                            clientThread.getCurrentSession().setUserId(user.getId());
                            clientThread.getCurrentSession().setUsername(user.getUsername());
                            clientThread.getCurrentSession().setEmail(user.getEmail());
                            clientThread.getCurrentSession().setRole(user.getRole());
                            clientThread.getCurrentSession().setRealName(user.getRealName());
                            clientThread.getCurrentSession().setLoggedIn(true);
                            clientThread.getCurrentSession().setLoginTime(System.currentTimeMillis());
                            clientThread.getCurrentSession().setLastActivityTime(System.currentTimeMillis());
                            clientThread.getCurrentSession().setOnline(true);

                            logger.info("用户登录成功: {}", user.getUsername());
                        } else {
                            logger.error("解析用户数据失败: {}", userResponse.getMsg());
                        }
                    }
                } else {
                    Response<User> userResponse = loginResponseService.parseResponse(response, User.class);
                    if (userResponse.isSuccess()) {
                        user = userResponse.getData();
                        // 设置用户信息到会话（可参考上方逻辑）
                    }
                }
            } catch (Exception e) {
                logger.error("处理登录响应时发生异常: {}", e.getMessage(), e);
            }
        } else {
            logger.error("登录失败: {}", response.getMsg());
        }

        return user;
    }
}
