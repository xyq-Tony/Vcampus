package common.network;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;

/**
 * 请求队列管理器
 * 负责管理所有待发送的请求
 */
public class RequestQueueManager {
    private static final Logger logger = LoggerFactory.getLogger(RequestQueueManager.class);

    // 请求队列
    private final BlockingQueue<Request> requestQueue = new LinkedBlockingQueue<>();

    // 单例实例
    private static volatile RequestQueueManager instance;

    private RequestQueueManager() {
        // 不再需要超时检查线程，因为同步请求在ClientThread中处理超时
    }

    public static RequestQueueManager getInstance() {
        if (instance == null) {
            synchronized (RequestQueueManager.class) {
                if (instance == null) {
                    instance = new RequestQueueManager();
                }
            }
        }
        return instance;
    }

    /**
     * 添加请求到队列（同步模式）
     */
    public void addRequest(Request request) {
        requestQueue.offer(request);
        logger.info("请求已添加到队列: {} (ID: {})", request.getAction(), request.getRequestId());
    }

    /**
     * 获取下一个请求（阻塞）
     */
    public Request takeRequest() throws InterruptedException {
        return requestQueue.take();
    }

    /**
     * 获取下一个请求（非阻塞）
     */
    public Request pollRequest() {
        return requestQueue.poll();
    }

    /**
     * 获取队列大小
     */
    public int getQueueSize() {
        return requestQueue.size();
    }

    /**
     * 清空队列（用于连接断开时）
     */
    public void clear() {
        requestQueue.clear();
        logger.info("请求队列已清空");
    }
}