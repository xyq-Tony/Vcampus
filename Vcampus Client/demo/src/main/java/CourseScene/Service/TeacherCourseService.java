package CourseScene.Service;

import Client.ClientService;
import common.Entity.courseEntity.Course;
import common.Entity.courseEntity.CourseSchedule;
import common.network.Response;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@code TeacherCourseService} 提供教师端课程管理相关的服务。
 * <p>
 * 包括课程申请、修改、查询以及课程表获取等功能，
 * 内部通过 {@link ClientService} 与后端交互，
 * 并借助 {@link CourseResponseService} 来解析统一响应数据。
 * <p>
 * 使用单例模式，外部通过 {@link #getInstance()} 获取唯一实例。
 */
public class TeacherCourseService {

    private static final Logger logger = LoggerFactory.getLogger(TeacherCourseService.class);

    /**
     * 与服务端通信的客户端服务。
     */
    @Setter
    @Getter
    private ClientService clientService = ClientService.getInstance();

    /**
     * 课程响应解析服务。
     */
    private final CourseResponseService courseResponseService = CourseResponseService.getINSTANCE();

    /**
     * 单例实例。
     */
    private static TeacherCourseService instance;

    /**
     * 私有构造函数，禁止外部直接实例化。
     */
    private TeacherCourseService() {}

    /**
     * 获取 {@code TeacherCourseService} 单例实例。
     *
     * @return 唯一的 {@code TeacherCourseService} 实例
     */
    public static TeacherCourseService getInstance() {
        if (instance == null) {
            synchronized (TeacherCourseService.class) {
                if (instance == null) {
                    instance = new TeacherCourseService();
                }
            }
        }
        return instance;
    }

    /**
     * 教师申请新课程。
     *
     * @param course 要申请的课程对象
     * @return 是否申请成功的响应
     */
    public Response<Boolean> applyCourse(Course course) {
        try {
            Map<String, Object> courseMap = convertCourseToMap(course);
            Response<?> response = clientService.sendRequest("course.apply", courseMap);
            return courseResponseService.parseResponse(response, Boolean.class);
        } catch (Exception e) {
            logger.error("申请课程失败: {}", e.getMessage());
            return Response.error("申请课程失败: " + e.getMessage());
        }
    }

    /**
     * 教师修改自己的课程。
     *
     * @param teacherId 教师ID
     * @param course    要修改的课程对象
     * @return 是否修改成功的响应
     */
    public Response<Boolean> updateMyCourse(Long teacherId, Course course) {
        try {
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("teacherId", teacherId);
            requestData.put("course", convertCourseToMap(course));

            Response<?> response = clientService.sendRequest("course.updateMyCourse", requestData);
            return courseResponseService.parseResponse(response, Boolean.class);
        } catch (Exception e) {
            logger.error("修改课程失败: {}", e.getMessage());
            return Response.error("修改课程失败: " + e.getMessage());
        }
    }

    /**
     * 教师查询自己的课程。
     *
     * @param teacherName 教师姓名
     * @return 包含课程列表的响应
     */
    public Response<List<Course>> findMyCourses(String teacherName) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("teacherName", teacherName);

            Response<?> response = clientService.sendRequest("course.findByTeacher", map);
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("查询我的课程失败: {}", e.getMessage());
            return Response.error("查询我的课程失败: " + e.getMessage());
        }
    }

    /**
     * 查询课程时间安排。
     *
     * @param id 课程ID
     * @return 包含课程时间安排的响应
     */
    public Response<List<CourseSchedule>> findCourseSchedule(Long id){
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("id", id);

            Response<?> response = clientService.sendRequest("course.findCourseWithSchedule",map);
            return courseResponseService.parseListResponse(response,CourseSchedule.class);
        } catch (Exception e) {
            logger.error("查询我的课程时间失败: {}", e.getMessage());
            return Response.error("查询我的课程失败: " + e.getMessage());
        }
    }

    /**
     * 根据教师姓名查找课程。
     *
     * @param teacherName 教师姓名
     * @return 包含课程列表的响应
     */
    public Response<List<Course>> findCoursesByTeacher(String teacherName) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("teacherName", teacherName);

            Response<?> response = clientService.sendRequest("course.findByTeacher", map);
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("根据教师查找课程失败: {}", e.getMessage());
            return Response.error("根据教师查找课程失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID查找课程。
     *
     * @param id 课程ID
     * @return 包含课程信息的响应
     */
    public Response<Course> findById(Long id) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("id", id);

            Response<?> response = clientService.sendRequest("course.findById", map);
            return courseResponseService.parseResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("根据ID查找课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 将 {@link Course} 对象转换为可传输的 Map。
     *
     * @param course 课程对象
     * @return 包含课程属性的键值对 Map
     */
    private Map<String, Object> convertCourseToMap(Course course) {
        Map<String, Object> courseMap = new HashMap<>();

        courseMap.put("id", course.getId());
        courseMap.put("courseCode", course.getCourseCode());
        courseMap.put("courseName", course.getCourseName());
        courseMap.put("teacherId", course.getTeacherId());
        courseMap.put("credit", course.getCredit());
        courseMap.put("maxCapacity", course.getMaxCapacity());
        courseMap.put("weekStart", course.getWeekStart());
        courseMap.put("weekEnd", course.getWeekEnd());
        courseMap.put("classPeriod", course.getClassPeriod());
        courseMap.put("currentEnrollment", course.getCurrentEnrollment());
        courseMap.put("semester", course.getSemester());
        courseMap.put("description", course.getDescription());
        courseMap.put("status", course.getStatus());
        courseMap.put("isDeleted", course.getIsDeleted());

        return courseMap;
    }
}
