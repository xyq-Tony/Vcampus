package common.network;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.UUID;

/**
 * 网络请求对象类，用于客户端向服务器发送请求。
 * <p>
 * 每个请求具有唯一 ID、对应的业务操作标识以及可选的参数列表。
 */
@Getter
@Setter
public class Request {

    /** 请求唯一标识，用于区分不同请求 */
    private String requestId;

    /** 业务操作标识，例如 "course.findByTeacher" */
    private String action;

    /** 携带的参数，采用 key-value 形式 */
    private Map<String, Object> params;

    /**
     * 无参构造器，用于反序列化时自动生成请求 ID。
     */
    public Request() {
        this.requestId = UUID.randomUUID().toString();
    }

    /**
     * 带参数构造器。
     *
     * @param action 请求的业务操作标识
     * @param params 携带的参数，key-value 形式
     */
    public Request(String action, Map<String, Object> params) {
        this.requestId = UUID.randomUUID().toString();
        this.action = action;
        this.params = params;
    }
}
