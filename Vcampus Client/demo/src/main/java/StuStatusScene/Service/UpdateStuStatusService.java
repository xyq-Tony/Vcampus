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
 * 学生学籍更新服务类
 * <p>
 * 提供更新学生学籍信息的功能，通过客户端向服务器发送请求。
 */
public class UpdateStuStatusService {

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
    private static final ClientService clientService = ClientService.getInstance();

    /**
     * 更新指定学生的学籍信息
     *
     * @param stuid 学生 ID
     * @param age 学生年龄
     * @param schoolYear 学年
     * @param semester 学期
     * @param classId 班级 ID
     * @param college 学院
     * @param emergencyNumber 紧急联系人电话
     * @param familyNumber 家庭人数
     * @return {@link Response} 包含更新操作的结果状态
     */
    public static Response<?> UpdateStuStatus(String stuid, Integer age, String schoolYear, String semester,
                                              String classId, String college, String emergencyNumber, Integer familyNumber) {
        Map<String, Object> params = new HashMap<>();
        params.put("stu_id", stuid);
        params.put("age", age);
        params.put("school_year", schoolYear);
        params.put("semester", semester);
        params.put("class_id", classId);
        params.put("college", college);
        params.put("emergency_num", emergencyNumber);
        params.put("family_num", familyNumber);
        Response<?> response = clientService.sendRequest("student.UpdateStuStatusA", params);
        return response;
    }
}
