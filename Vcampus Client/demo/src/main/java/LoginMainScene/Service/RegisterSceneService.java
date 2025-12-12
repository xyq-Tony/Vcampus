package LoginMainScene.Service;

import Client.ClientService;
import common.network.ClientThread;
import common.network.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户注册服务类，用于与服务器交互完成用户注册操作。
 * <p>
 * 提供静态方法 {@link #UserRegisterService(String, String, int, String, String, String, boolean, String)}
 * 供界面控制器调用。
 * <p>
 * 调用服务器接口注册用户，并返回注册是否成功。
 */
public class RegisterSceneService {

    /** 服务器主机地址（未使用，可用于未来扩展） */
    private static final String SERVER_HOST = "localhost";

    /** 服务器端口（未使用，可用于未来扩展） */
    private static final int SERVER_PORT = 8080;

    /** 日志对象 */
    private static final Logger logger = LoggerFactory.getLogger(LoginSceneService.class);

    /** 客户端线程 */
    private static ClientThread clientThread;

    /** 是否初始化（暂未使用） */
    private static boolean initialized = false;

    /** 客户端服务单例 */
    private static ClientService clientService = ClientService.getInstance();

    /**
     * 调用服务器接口注册用户。
     * <p>
     * 将用户信息发送到服务器注册表单接口。
     *
     * @param username 用户名
     * @param password 密码
     * @param role     用户角色（1 教师，2 学生）
     * @param Email    邮箱
     * @param Phone    电话
     * @param realName 真实姓名
     * @param gender   性别（true 男，false 女）
     * @param avatar   用户头像路径
     * @return 注册成功返回 {@code true}，否则返回 {@code false}
     */
    public static boolean UserRegisterService(String username, String password, int role, String Email,
                                              String Phone, String realName, boolean gender, String avatar) {
        Map<String, Object> params = new HashMap<>();
        params.put("username", username);
        params.put("password", password);
        params.put("role", role);
        params.put("Email", Email);
        params.put("Phone", Phone);
        params.put("realName", realName);
        params.put("Gender", gender);
        params.put("Avatar", avatar);

        Response<?> response = clientService.sendRequest("user.Register", params);

        return response.isSuccess();
    }
}
