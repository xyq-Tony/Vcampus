package StuStatusScene.Service;

import Client.ClientService;
import LoginMainScene.Service.LoginSceneService;
import common.network.ClientThread;
import common.network.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 学生学籍查询服务类
 * <p>
 * 提供查询所有学生学籍信息的功能，通过客户端发送请求到服务器。
 */
public class ShowAllStuStatusService {

    /** 服务器主机地址 */
    private static final String SERVER_HOST = "192.168.43.72";

    /** 服务器端口 */
    private static final int SERVER_PORT = 8080;

    /** 日志对象 */
    private static final Logger logger = LoggerFactory.getLogger(LoginSceneService.class);

    /** 客户端线程 */
    private static ClientThread clientThread;

    /** 初始化标记 */
    private static boolean initialized = false;

    /** 客户端服务单例 */
    private static ClientService clientService = ClientService.getInstance();

    /**
     * 查询所有学生学籍信息
     *
     * @return {@link Response} 包含学生列表或操作状态信息
     */
    public static Response<?> ShowAllStuStatus() {
        Map<String, Object> params = new HashMap<>();
        Response<?> response = clientService.sendRequest("student.SearchAllStuStatus", params);
        return response;
    }
}
