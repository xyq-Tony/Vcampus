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
 * {@code StudentCourseService} 提供学生端课程相关操作的服务。
 * <p>
 * 封装了课程查询、选课、退课等功能，内部通过 {@link ClientService} 与后端交互，
 * 并借助 {@link CourseResponseService} 来统一解析响应数据。
 * <p>
 * 使用单例模式，外部通过 {@link #getInstance()} 获取唯一实例。
 */
public class StudentCourseService {

    private static final Logger logger = LoggerFactory.getLogger(StudentCourseService.class);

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
    private static volatile StudentCourseService instance;

    /**
     * 私有构造函数，禁止外部直接实例化。
     */
    private StudentCourseService() {}

    /**
     * 获取 {@code StudentCourseService} 单例实例。
     *
     * @return 唯一的 {@code StudentCourseService} 实例
     */
    public static StudentCourseService getInstance() {
        if (instance == null) {
            synchronized (StudentCourseService.class) {
                if (instance == null) {
                    instance = new StudentCourseService();
                }
            }
        }
        return instance;
    }

    /**
     * 根据课程ID查找课程。
     *
     * @param id 课程ID
     * @return 包含课程信息的响应
     */
    public Response<Course> findById(Long id) {
        try {
            Map<String,Object> map = new HashMap<>();
            map.put("id",id);
            Response<?> response = clientService.sendRequest("course.findById",map);
            return courseResponseService.parseResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("根据ID查找课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 查找所有可选课程。
     *
     * @return 包含课程列表的响应
     */
    public Response<List<Course>> findAll() {
        try {
            Response<?> response = clientService.sendRequest("course.findStatusTrue",new HashMap<>());
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("查找所有可选课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 根据课程名称查找课程。
     *
     * @param name 课程名称
     * @return 包含匹配课程的响应
     */
    public Response<List<Course>> findByName(String name) {
        try {
            Map<String,Object> map = new HashMap<>();
            map.put("name",name);
            Response<?> response = clientService.sendRequest("course.findByName",map);
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("根据名称查找课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 根据教师ID列表批量获取教师姓名。
     *
     * @param teacherIds 教师ID列表
     * @return ID-姓名映射的响应
     */
    public Response<Map<Long, String>> findTeacherNamesByTeacherId(List<Long> teacherIds) {
        try {
            Map<Long,String> ans = new HashMap<>();
            for(Long id: teacherIds){
                Map<String, Object> map = new HashMap<>();
                map.put("id", id);

                Response<?> response = clientService.sendRequest("course.findTeacherNameByTeacherId", map);
                ans.put(id,courseResponseService.parseResponse(response,String.class).getData());
                Thread.sleep(100);// 避免过度调用server
            }
            return Response.success(ans);
        } catch (Exception e) {
            logger.error("批量获取教师姓名失败: {}", e.getMessage());
            return Response.error("批量获取教师姓名失败: " + e.getMessage());
        }
    }

    /**
     * 根据课程代码查找课程。
     *
     * @param code 课程代码
     * @return 包含匹配课程的响应
     */
    public Response<List<Course>> findByCode(String code) {
        try {
            Map<String,Object> map = new HashMap<>();
            map.put("courseCode",code);
            Response<?> response = clientService.sendRequest("course.findByCourseCode",map);
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("根据代码查找课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 学生选课。
     *
     * @param courseId 课程ID
     * @param studentId 学生ID
     * @return 是否选课成功的响应
     */
    public Response<Boolean> enrollStudent(Long courseId, Long studentId) {
        try {
            Map<String,Object> map = new HashMap<>();
            map.put("courseId",courseId);
            map.put("studentId",studentId);
            Response<?> response = clientService.sendRequest("course.enrollStudent",map);
            return courseResponseService.parseResponse(response, Boolean.class);
        } catch (Exception e) {
            logger.error("选课失败: {}", e.getMessage());
            return Response.error("选课失败: " + e.getMessage());
        }
    }

    /**
     * 学生退课。
     *
     * @param courseId 课程ID
     * @param studentId 学生ID
     * @return 是否退课成功的响应
     */
    public Response<Boolean> dropStudent(Long courseId, Long studentId) {
        try {
            Map<String,Object> map = new HashMap<>();
            map.put("courseId",courseId);
            map.put("studentId",studentId);
            Response<?> response = clientService.sendRequest("course.dropStudent",map);
            return courseResponseService.parseResponse(response, Boolean.class);
        } catch (Exception e) {
            logger.error("退课失败: {}", e.getMessage());
            return Response.error("退课失败: " + e.getMessage());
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
            Map<String,Object> map = new HashMap<>();
            map.put("teacherName",teacherName);
            Response<?> response = clientService.sendRequest("course.findByTeacher",map);
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("根据教师查找课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 查找学生已选课程。
     *
     * @param studentId 学生ID
     * @return 包含已选课程列表的响应
     */
    public Response<List<Course>> findSelectedCourses(Long studentId) {
        try {
            Map<String,Object> map = new HashMap<>();
            map.put("studentId",studentId);
            Response<?> response = clientService.sendRequest("course.findSelectedCourseByStudentId",map);
            return courseResponseService.parseListResponse(response,Course.class);
        } catch (Exception e) {
            logger.error("查找已选课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 根据课程ID查找课程及其时间安排。
     *
     * @param courseId 课程ID
     * @return 包含课程时间安排的响应
     */
    public Response<List<CourseSchedule>> findCourseWithSchedules(Long courseId){
        try {
            Map<String,Object> map = new HashMap<>();
            map.put("id",courseId);
            Response<?> response = clientService.sendRequest("course.findCourseWithSchedule",map);
            return courseResponseService.parseListResponse(response,CourseSchedule.class);
        } catch (Exception e) {
            logger.error("查找已选课程时间失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }
}
