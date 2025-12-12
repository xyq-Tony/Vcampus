package LoginMainScene.Service;

import Client.ClientService;
import common.network.ClientThread;
import common.network.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 修改密码服务类，用于与服务器交互完成用户密码修改操作。
 * <p>
 * 提供静态方法 {@link #UserChangePasswordService(String, String, String)} 供界面控制器调用。
 */
public class ChangePasswordSceneService {

    /** 服务器主机地址 */
    private static final String SERVER_HOST = "192.168.43.72";

    /** 服务器端口 */
    private static final int SERVER_PORT = 8080;

    /** 日志对象 */
    private static final Logger logger = LoggerFactory.getLogger(LoginSceneService.class);

    /** 客户端线程对象 */
    private static ClientThread clientThread;

    /** 是否初始化标志 */
    private static boolean initialized = false;

    /** 客户端服务单例 */
    private static ClientService clientService = ClientService.getInstance();

    /**
     * 调用服务器接口修改用户密码。
     *
     * @param username    用户名
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return true 修改成功，false 修改失败
     */
    public static boolean UserChangePasswordService(String username, String oldPassword, String newPassword) {
        Map<String, Object> params = new HashMap<>();
        params.put("username", username);
        params.put("oldPassword", oldPassword);
        params.put("newPassword", newPassword);

        Response<?> response = clientService.sendRequest("user.ChangePassword", params);
        return response.isSuccess();
    }
}
