package LoginMainScene.Service;

import Client.ClientService;
import common.network.ClientThread;
import common.network.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 找回密码服务类，用于与服务器交互完成用户找回密码操作。
 * <p>
 * 提供静态方法 {@link #CheckEmailService(String)} 和 {@link #UserChangePwByEmail(String, String)}
 * 供界面控制器调用。
 */
public class FindPasswordSceneService {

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
     * 检查指定邮箱是否存在。
     *
     * @param email 邮箱地址
     * @return true 邮箱存在，false 邮箱不存在
     * @throws InterruptedException 如果等待响应被中断
     */
    public static boolean CheckEmailService(String email) throws InterruptedException {
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicBoolean exists = new AtomicBoolean(false);

        Map<String, Object> params = new HashMap<>();
        params.put("email", email);

        Response<?> response = clientService.sendRequest("user.SendEmail", params);
        return response.isSuccess();
    }

    /**
     * 根据邮箱修改用户密码。
     *
     * @param email       用户邮箱
     * @param newPassword 新密码
     */
    public static void UserChangePwByEmail(String email, String newPassword) {
        Map<String, Object> params = new HashMap<>();
        params.put("email", email);
        params.put("newPassword", newPassword);
        Response<?> response = clientService.sendRequest("user.FindPassword", params);
        if (response.isSuccess()) {
            logger.info("密码修改成功");
        } else {
            logger.error("密码修改失败");
        }
    }
}
