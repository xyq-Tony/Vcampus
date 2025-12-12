package common.network;

import common.Entity.Session;
import common.util.JsonUtil;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

//用于在每一个client开始建立会话之后管理session
@Getter
@Setter
public class ClientThread extends Thread {
    private static final Logger logger = LoggerFactory.getLogger(ClientThread.class);

    private final String serverAddress;
    private final int serverPort;
    private volatile boolean running = true;
    private final Session currentSession;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private final RequestQueueManager queueManager = RequestQueueManager.getInstance();

    // 响应处理线程
    private Thread responseThread;
    // 请求发送线程
    private Thread requestThread;

    /**
     * -- GETTER --
     *  检查连接状态
     */
    // 连接状态

    private volatile boolean connected = false;

    // 重连间隔（毫秒）
    private static final long RECONNECT_INTERVAL = 5000;

    // 同步请求的等待超时时间（毫秒）
    private static final long SYNC_REQUEST_TIMEOUT = 10000;

    // 存储等待响应的同步请求
    private final Map<String, CompletableFuture<Response<?>>> pendingRequests = new ConcurrentHashMap<>();

    public ClientThread(String serverAddress, int serverPort) {
        super("ClientThread");
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
        this.currentSession = new Session(); // 初始为空会话
        setDaemon(true); // 设置为守护线程，随主线程退出
    }

    @Override
    public void run() {
        logger.info("ClientThread started");
        while (running) {
            try {
                // 1. 建立或重新建立连接
                if (!connected) {
                    connect();

                    // 启动请求发送和响应处理线程
                    if (connected) {
                        startRequestSender();
                        startResponseHandler();
                    }
                }

                // 2. 短暂休眠，避免CPU占用过高
                Thread.sleep(1000);

            } catch (InterruptedException e) {
                logger.info("ClientThread interrupted, shutting down");
                break;
            } catch (Exception e) {
                logger.error("Unexpected error in ClientThread: {}", e.getMessage());
                disconnect();
                waitForReconnect();
            }
        }

        // 停止所有子线程
        stopAllThreads();
        disconnect();
        logger.info("ClientThread stopped");
    }

    /**
     * 启动请求发送线程
     */
    private void startRequestSender() {
        requestThread = new Thread(() -> {
            logger.info("请求发送线程启动");

            while (running && connected) {
                try {
                    // 从队列获取请求并发送
                    //logger.info("开始从队列中获取请求并发送，队列大小{}",this.queueManager.getQueueSize());
                    processRequestQueue();
                    Thread.sleep(100); // 避免CPU占用过高
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    logger.error("处理请求队列失败: {}", e.getMessage());
                    disconnect();
                    break;
                }
            }

            logger.info("请求发送线程结束");
        }, "RequestSender");

        requestThread.setDaemon(true);
        requestThread.start();
    }

    /**
     * 启动响应处理线程
     */
    private void startResponseHandler() {
        responseThread = new Thread(() -> {
            logger.info("响应处理线程启动");

            // 重要：初始的sessionId响应已经被主线程读取了
            // ResponseHandler线程只需要处理后续的业务响应

            while (running && connected) {
                try {
                    String responseLine = in.readLine();
                    if (responseLine == null) {
                        // 读到null表示连接已关闭
                        logger.warn("连接已被服务器关闭");
                        disconnect();
                        break;
                    }

                    // 跳过空行
                    if (responseLine.trim().isEmpty()) {
                        continue;
                    }

                    processServerResponse(responseLine);

                } catch (IOException e) {
                    if (connected) { // 只有在连接状态下才记录错误
                        logger.error("读取响应失败: {}", e.getMessage());
                        disconnect();
                    }
                    break;
                } catch (Exception e) {
                    logger.error("处理响应时出错: {}", e.getMessage());
                }
            }

            logger.info("响应处理线程结束");
        }, "ResponseHandler");

        responseThread.setDaemon(true);
        responseThread.start();
    }

    /**
     * 处理请求队列
     */
    private void processRequestQueue() {
        if (out == null || !connected) {
            return;
        }

        //logger.info("At processRequestQueue");

        try {
            // 非阻塞方式获取请求
            Request request = queueManager.pollRequest();
            if (request != null) {
                sendRequest(request);
            }
        } catch (Exception e) {
            logger.error("处理请求队列失败: {}", e.getMessage());
            disconnect();
        }
    }

    /**
     * 发送请求
     */
    private void sendRequest(Request request) {
        try {
            logger.info("尝试发送请求: {} (ID: {})", request.getAction(), request.getRequestId());
            String json = JsonUtil.toJson(request);
            out.println(json);

        } catch (Exception e) {
            logger.error("发送请求失败: {}", e.getMessage());
            // 发送失败，通知等待的同步请求
            Response<?> errorResponse = Response.error("发送请求失败: " + e.getMessage());
            completePendingRequest(request.getRequestId(), errorResponse);
            disconnect();
        }
    }

    /**
     * 处理服务器响应
     */
    private void processServerResponse(String responseLine) {
        try {
            logger.info("收到服务器响应: {}", responseLine);
            // 解析完整的响应JSON
            Map<String, Object> fullResponseMap = JsonUtil.fromJson(responseLine, Map.class);

            // 提取Response部分
            Map<String, Object> responseDataMap = (Map<String, Object>) fullResponseMap.get("Response");
            String responseJson = JsonUtil.toJson(responseDataMap);
            Response<?> response = JsonUtil.fromJson(responseJson, Response.class);

            // 处理响应 - 完成等待的同步请求
            Map<String,Object> responseMap = (Map<String,Object>) response.getData();
            String requestId = responseMap.get("requestId").toString();
            completePendingRequest(requestId, response);

        } catch (Exception e) {
            logger.error("解析服务器响应失败: {}", e.getMessage());
        }
    }

    /**
     * 完成等待中的同步请求
     */
    private void completePendingRequest(String requestId, Response<?> response) {
        if (requestId != null) {
            CompletableFuture<Response<?>> future = pendingRequests.remove(requestId);
            if (future != null) {
                future.complete(response);
            } else {
                logger.warn("收到未知请求ID的响应: {}", requestId);
            }
        }
    }

    // 最开始肯定是游客状态，那么这里我们来进行
    public void connect() {
        try {
            logger.info("尝试连接到服务器: {}:{}", serverAddress, serverPort);

            // 1. 建立连接
            socket = new Socket(serverAddress, serverPort);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            // 2. 读取服务器发送的初始消息（sessionId）- 这是关键修改
            String sessionResponse = in.readLine();
            if (sessionResponse == null) {
                throw new IOException("服务器关闭了连接");
            }

            // 3. 处理初始的sessionId响应（在主线程中处理）
            Map<String,Object> responseMap = JsonUtil.fromJson(sessionResponse,Map.class);
            Map<String,Object> responseDataMap = (Map<String, Object>) responseMap.get("Response");
            String responseJson = JsonUtil.toJson(responseDataMap);
            Response<?> response = JsonUtil.fromJson(responseJson, Response.class);

            if(response.getCode()==200){
                logger.info("顺利接受sessionMessage");
                String data = (String) response.getData();
                if (data.startsWith("guest_") || data.length() >= 8) {
                    currentSession.setSessionId(data);
                    logger.info("成功获取sessionId: " + data);
                    connected = true; // 标记连接成功
                }else{
                    logger.error("返回sessionId格式不规范+{}",data);
                    throw new IOException("无效的sessionId格式");
                }
            }else{
                logger.error("未接收sessionMessage");
                throw new IOException("服务器返回错误: " + response.getMsg());
            }

        } catch (IOException e) {
            logger.error("连接服务器失败: {}", e.getMessage());
            disconnect();
        } catch (Exception e) {
            logger.error("处理初始响应失败: {}", e.getMessage());
            disconnect();
        }
    }

    /**
     * 断开连接
     */
    public void disconnect() {
        connected = false;

        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            logger.error("关闭连接时出错: {}", e.getMessage());
        }

        // 清空请求队列并通知所有待处理请求
        queueManager.clear();

        // 完成所有等待中的同步请求并返回错误
        for (String requestId : pendingRequests.keySet()) {
            CompletableFuture<Response<?>> future = pendingRequests.remove(requestId);
            if (future != null) {
                future.complete(Response.error("连接已断开"));
            }
        }

        logger.info("连接已断开");
    }

    /**
     * 等待重连
     */
    private void waitForReconnect() {
        if (!running) return;

        try {
            logger.info("等待 {} 毫秒后尝试重连...", RECONNECT_INTERVAL);
            Thread.sleep(RECONNECT_INTERVAL);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 停止所有子线程
     */
    private void stopAllThreads() {
        if (requestThread != null) {
            requestThread.interrupt();
        }

        if (responseThread != null) {
            responseThread.interrupt();
        }
    }

    /**
     * 停止客户端线程
     */
    public void shutdown() {
        running = false;
        interrupt();
        stopAllThreads();
        disconnect();
    }

    /**
     * 获取当前sessionId
     */
    public String getSessionId() {
        return currentSession != null ? currentSession.getSessionId() : null;
    }

    /**
     * 同步添加请求到队列（无回调）
     * 阻塞直到收到响应或超时
     */
    public Response<?> addRequest(Request request) {
        if (!connected) {
            return Response.error("未连接到服务器");
        }

        // 生成请求ID
        String requestId = UUID.randomUUID().toString();
        request.setRequestId(requestId);

        logger.info("正在尝试向队列中添加请求: {}", request);

        // 创建CompletableFuture用于等待响应
        CompletableFuture<Response<?>> responseFuture = new CompletableFuture<>();
        pendingRequests.put(requestId, responseFuture);

        try {
            // 将请求添加到队列
            queueManager.addRequest(request);

            // 等待响应，设置超时
            Response<?> response = responseFuture.get(SYNC_REQUEST_TIMEOUT, TimeUnit.MILLISECONDS);
            logger.info("收到请求响应: {}", response);
            return response;

        } catch (TimeoutException e) {
            logger.error("请求超时: {}", requestId);
            pendingRequests.remove(requestId);
            return Response.error("请求超时");
        } catch (Exception e) {
            logger.error("处理请求失败: {}", e.getMessage());
            pendingRequests.remove(requestId);
            return Response.error("处理请求失败: " + e.getMessage());
        }
    }
}