package network;
import common.network.ClientThread;
import common.network.Request;
import common.network.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class ClientTestTool {
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 8080;
    private static final Logger logger = LoggerFactory.getLogger(ClientTestTool.class);
    
    private static ClientThread clientThread;
    private static boolean initialized = false;

    /**
     * 初始化客户端连接
     */
    public static void initialize() {
        if (!initialized) {
            clientThread = new ClientThread(SERVER_HOST, SERVER_PORT);
            clientThread.start();
            initialized = true;
            
            // 等待连接建立
            waitForConnection();
        }
    }

    /**
     * 等待连接建立
     */
    private static void waitForConnection() {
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
            logger.error("连接服务器超时");
        } else {
            logger.info("成功连接到服务器");
        }
    }

    /**
     * 关闭客户端连接
     */
    public static void shutdown() {
        if (clientThread != null) {
            clientThread.shutdown();
        }
        initialized = false;
    }

    /**
     * 发送请求到服务器（异步回调方式）
     */
    public static Response<?> sendRequest(String action, Map<String, Object> params) {
        if (!initialized) {
            initialize();
        }
        
        Request request = new Request(action, params);
        return clientThread.addRequest(request);
    }

    /**
     * 测试用户注册功能
     */
    public static void testUserRegister() {
        System.out.println("=== 测试用户注册 ===");

        Map<String, Object> params = new HashMap<>();
        params.put("username", "yyh");
        params.put("password", "test_pass123");
        params.put("role", 1);
        params.put("Email", "test@example.com");
        params.put("Phone", "13800138000");
        params.put("realName", "测试用户");
        params.put("Gender", true);
        params.put("Avatar", "default_avatar.jpg");

        // 使用同步方式测试
        Response<?> response = sendRequest("user.Register", params);

        System.out.println("注册响应 - 状态码: " + response.getCode() + ", 消息: " + response.getMsg());
        if (response.isSuccess()) {
            System.out.println("注册成功!");
            if (response.getData() != null) {
                System.out.println("返回数据: " + response.getData());
            }
        } else {
            System.out.println("注册失败!");
        }

    }

    /**
     * 测试用户登录功能（异步回调方式）
     */
    public static void testUserLoginAsync() {
        System.out.println("=== 测试用户登录（异步回调） ===");

        Map<String, Object> params = new HashMap<>();
        params.put("username", "yyh");
        params.put("password", "test_pass123");
        params.put("sessionId" ,  clientThread.getCurrentSession().getSessionId());
        Response<?> response = sendRequest("user.Login", params);
        if (response.isSuccess()) {
            System.out.println("登录成功!");
            if (response.getData() != null) {
                System.out.println("返回数据: " + response.getData());
            }
        } else {
            System.out.println("登录失败!");
        }
    }

    /**
     * 测试用户登录功能（Future方式）
     */
//    public static void testUserLoginFuture() {
//        System.out.println("=== 测试用户登录（Future方式） ===");
//
//        Map<String, Object> params = new HashMap<>();
//        params.put("username", "yyh");
//        params.put("password", "test_pass123");
//
//        CompletableFuture<Response<?>> future = sendRequestAsync("user.Login", params);
//
//        future.thenAccept(response -> {
//            System.out.println("登录响应 - 状态码: " + response.getCode() + ", 消息: " + response.getMsg());
//
//            if (response.isSuccess()) {
//                System.out.println("登录成功!");
//                if (response.getData() != null) {
//                    System.out.println("用户信息: " + response.getData());
//                }
//            } else {
//                System.out.println("登录失败!");
//            }
//        }).exceptionally(e -> {
//            System.out.println("登录请求异常: " + e.getMessage());
//            return null;
//        });
//    }

    /**
     * 测试修改密码功能
     */
    public static void testChangePassword() {
        System.out.println("=== 测试修改密码（回调方式） ===");

        Map<String, Object> params = new HashMap<>();
        params.put("username", "yyh");
        params.put("oldPassword", "test_pass123");
        params.put("newPassword", "test_new_password123");

        // 使用回调方式发送请求
//        sendRequest("user.ChangePassword", params, response -> {
//            System.out.println("修改密码响应 - 状态码: " + response.getCode() + ", 消息: " + response.getMsg());
//
//            if (response.isSuccess()) {
//                System.out.println("密码修改成功!");
//                // 可以在这里添加后续操作
//            } else {
//                System.out.println("密码修改失败!");
//                // 可以在这里添加错误处理逻辑
//            }
//        });
        Response<?> response = sendRequest("user.ChangePassword", params);
        if (response.isSuccess()) {
            System.out.println("修该改成功!");
            if (response.getData() != null) {
                System.out.println("返回数据: " + response.getData());
            }
        } else {
            System.out.println("修改失败!");
        }

        try {
            Thread.sleep(30000); // 等待3秒
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 测试并发请求
     */
//    public static void testConcurrentRequests() {
//        System.out.println("=== 测试并发请求 ===");
//
//        for (int i = 1; i <= 5; i++) {
//            final int requestId = i;
//            Map<String, Object> params = new HashMap<>();
//            params.put("username", "yyh");
//            params.put("message", "测试消息 " + requestId);
//
//            sendRequest("user.Login", params, response -> {
//                System.out.println("请求 " + requestId + " 响应 - 状态码: " + response.getCode());
//
//                if (response.isSuccess()) {
//                    System.out.println("请求 " + requestId + " 成功!");
//                } else {
//                    System.out.println("请求 " + requestId + " 失败: " + response.getMsg());
//                }
//            });
//        }
//    }

    /**
     * 测试所有功能
     */
    public static void testAllFunctions() {
        System.out.println("开始测试所有功能...\n");

        try {
            initialize();



//             测试异步回调
            //testUserLoginAsync();
            //Thread.sleep(5000); // 等待异步回调完成

            // 测试Future方式
            //testUserLoginFuture();
            //Thread.sleep(1000); // 等待Future完成

            // 测试修改密码
            testChangePassword();
            Thread.sleep(500);

            // 测试同步请求
            testUserRegister();
            Thread.sleep(500);

            testUserLoginAsync();
            Thread.sleep(500); // 等待异步回调完成


            // 测试并发请求
            //testConcurrentRequests();
            //Thread.sleep(2000); // 等待所有并发请求完成

            System.out.println("\n所有功能测试完成!");

        } catch (InterruptedException e) {
            logger.error("测试被中断: {}", e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            shutdown();
        }
    }


    public static void main(String[] args) {
        try {
            // 等待服务器启动
            System.out.println("等待服务器启动...");
            Thread.sleep(2000);

            // 测试所有功能
            testAllFunctions();

            // 性能测试（可选）
            // testPerformance();

        } catch (InterruptedException e) {
            logger.error("主程序被中断: {}", e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            shutdown();
        }
    }
}