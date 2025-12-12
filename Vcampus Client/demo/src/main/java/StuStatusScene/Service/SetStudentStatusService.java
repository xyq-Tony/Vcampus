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
 * 学生学籍设置服务类
 * <p>
 * 提供对学生学籍信息的设置功能，通过客户端发送请求到服务器。
 */
public class SetStudentStatusService {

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
     * 设置学生学籍信息
     *
     * @param stuid 学生学号
     * @param age 年龄
     * @param schoolYear 学年
     * @param semester 学期
     * @param classId 班级
     * @param college 学院
     * @param emergencyNumber 紧急联系方式
     * @param familyNumber 家庭人数
     * @return {@code true} 如果设置成功，{@code false} 否则
     */
    public static boolean SetStudentStatusService(String stuid, Integer age, String schoolYear, String semester,
                                                  String classId, String college, String emergencyNumber, Integer familyNumber)  {
        Map<String, Object> params = new HashMap<>();
        params.put("stu_id", stuid);
        params.put("age", age);
        params.put("school_year", schoolYear);
        params.put("semester", semester);
        params.put("class_id", classId);
        params.put("college", college);
        params.put("emergency_num", emergencyNumber);
        params.put("family_num", familyNumber);

        Response<?> response = clientService.sendRequest("student.SetStuStatusA", params);
        return response.isSuccess();
    }
}
