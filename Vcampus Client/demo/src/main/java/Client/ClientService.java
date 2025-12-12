package Client;

import common.network.ClientThread;
import common.network.Request;
import common.network.Response;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * {@code ClientService} 是一个单例类，用于管理客户端与服务器之间的连接，
 * 提供初始化、关闭、请求发送以及连接状态管理等功能。
 * <p>
 * 内部使用 {@link ClientThread} 负责底层的网络通信。
 * </p>
 */
@Getter
@Setter
@Slf4j
public class ClientService {
    /**
     * 单例实例（使用双重检查锁实现线程安全的懒加载）。
     */
    private static volatile ClientService instance;

    /**
     * 客户端线程，用于与服务器保持通信。
     */
    @Getter
    private ClientThread clientThread;

    /**
     * 标记客户端是否已经初始化。
     */
    private boolean initialized = false;

    /**
     * 服务器主机地址。
     */
    private String serverHost = "192.168.43.72";

    /**
     * 服务器端口号。
     */
    private int serverPort = 8080;

    /**
     * 私有构造函数，防止外部直接实例化。
     */
    private ClientService() {
        // 私有构造函数
    }

    /**
     * 获取单例实例。
     *
     * @return {@link ClientService} 实例
     */
    public static ClientService getInstance() {
        if (instance == null) {
            synchronized (ClientService.class) {
                if (instance == null) {
                    instance = new ClientService();
                }
            }
        }
        return instance;
    }

    /**
     * 初始化客户端连接，创建并启动 {@link ClientThread}，
     * 并等待与服务器的连接建立。
     */
    public void initialize() {
        if (!initialized) {
            clientThread = new ClientThread(serverHost, serverPort);
            clientThread.start();
            initialized = true;

            // 等待连接建立
            waitForConnection();
        }
    }

    /**
     * 等待客户端与服务器建立连接。
     * <p>
     * 最长等待 10 秒，每次检查间隔 100 毫秒。
     * </p>
     */
    private void waitForConnection() {
        int maxWaitTime = 10000; // 10秒
        int waitInterval = 100; // 100毫秒
        int waited = 0;

        while (!clientThread.isConnected() && waited < maxWaitTime) {
            try {
                Thread.sleep(waitInterval);
                waited += waitInterval;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        if (!clientThread.isConnected()) {
            log.error("连接服务器超时");
        } else {
            log.info("成功连接到服务器");
        }
    }

    /**
     * 关闭客户端连接。
     */
    public void shutdown() {
        if (clientThread != null) {
            clientThread.shutdown();
        }
        initialized = false;
    }

    /**
     * 向服务器发送请求。
     *
     * @param action 请求的操作名称，例如 {@code bank.getAccountsByUserId}
     * @param params 请求参数，键值对形式
     * @return 服务器返回的 {@link Response} 对象
     * @throws IllegalStateException 如果客户端未初始化
     */
    public Response<?> sendRequest(String action, Map<String, Object> params) {
        if (!initialized) {
            throw new IllegalStateException("ClientService未初始化");
        }

        Request request = new Request(action, params);
        return clientThread.addRequest(request);
    }

    /**
     * 获取当前会话的 Session ID。
     *
     * @return 会话 ID，如果未连接则返回 {@code null}
     */
    public String getSessionId() {
        if (clientThread != null) {
            return clientThread.getSessionId();
        }
        return null;
    }

    /**
     * 检查客户端是否已连接到服务器。
     *
     * @return 如果已连接则返回 {@code true}，否则返回 {@code false}
     */
    public boolean isConnected() {
        return clientThread != null && clientThread.isConnected();
    }

    /**
     * 设置服务器配置（主机与端口）。
     *
     * @param host 服务器主机地址
     * @param port 服务器端口号
     */
    public void setServerConfig(String host, int port) {
        this.serverHost = host;
        this.serverPort = port;
    }
}
