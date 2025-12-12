package CourseScene.Service;

import Client.ClientService;
import common.Entity.Administrator;
import common.Entity.courseEntity.Course;
import common.Entity.courseEntity.CourseLocation;
import common.Entity.courseEntity.CourseSchedule;
import common.network.Response;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员课程服务类
 * <p>
 * 该类提供管理员端课程管理、教室管理、排课等相关业务功能。
 * 内部通过 {@link ClientService} 与后端交互，
 * 并借助 {@link CourseResponseService} 将响应解析为对应的对象。
 * </p>
 *
 * <ul>
 *   <li>课程管理：查询、删除、按名称/代码/教师查找等</li>
 *   <li>教室管理：增删改查教室信息</li>
 *   <li>排课管理：执行自动排课</li>
 * </ul>
 *
 * @author
 */
public class AdministratorCourseService {
    private static final Logger logger = LoggerFactory.getLogger(AdministratorCourseService.class);

    @Setter
    private ClientService clientService = ClientService.getInstance();

    private final CourseResponseService courseResponseService = CourseResponseService.getINSTANCE();

    private static volatile AdministratorCourseService instance;

    private AdministratorCourseService() {}

    /**
     * 获取单例实例
     *
     * @return {@link AdministratorCourseService} 实例
     */
    public static AdministratorCourseService getInstance() {
        if (instance == null) {
            synchronized (AdministratorCourseService.class) {
                if (instance == null) {
                    instance = new AdministratorCourseService();
                }
            }
        }
        return instance;
    }

    // ==================== 课程管理相关方法 ====================

    /**
     * 查找所有课程（包括未审核的）
     *
     * @return 包含所有课程的响应
     */
    public Response<List<Course>> findAllCourses() {
        try {
            Response<?> response = clientService.sendRequest("course.findAll", new HashMap<>());
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("查找所有课程失败: {}", e.getMessage());
            return Response.error("查找所有课程失败: " + e.getMessage());
        }
    }

    /**
     * 根据课程ID查找课程
     *
     * @param id 课程ID
     * @return 对应课程的响应
     */
    public Response<Course> findCourseById(Long id) {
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
     * 查找所有可选课程（已审核通过的）
     *
     * @return 可选课程列表响应
     */
    public Response<List<Course>> findAll() {
        try {
            Response<?> response = clientService.sendRequest("course.findStatusTrue", new HashMap<>());
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("查找所有可选课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 根据课程名称查找课程
     *
     * @param name 课程名称
     * @return 匹配课程列表响应
     */
    public Response<List<Course>> findByName(String name) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("name", name);

            Response<?> response = clientService.sendRequest("course.findByName", map);
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("根据名称查找课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 根据教师姓名查找课程
     *
     * @param name 教师姓名
     * @return 匹配课程列表响应
     */
    public Response<List<Course>> findByTeacher(String name) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("teacherName", name);

            Response<?> response = clientService.sendRequest("course.findByTeacher", map);
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("根据教师查找课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 批量获取教师姓名
     *
     * @param teacherIds 教师ID列表
     * @return 教师ID与姓名映射响应
     */
    public Response<Map<Long, String>> findTeacherNamesByTeacherId(List<Long> teacherIds) {
        try {
            Map<Long, String> ans = new HashMap<>();
            for (Long id : teacherIds) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", id);

                Response<?> response = clientService.sendRequest("course.findTeacherNameByTeacherId", map);
                ans.put(id, courseResponseService.parseResponse(response, String.class).getData());
                Thread.sleep(100);// 避免过度调用server
            }
            return Response.success(ans);
        } catch (Exception e) {
            logger.error("批量获取教师姓名失败: {}", e.getMessage());
            return Response.error("批量获取教师姓名失败: " + e.getMessage());
        }
    }

    /**
     * 批量获取课程排课信息
     *
     * @param courseIds 课程ID列表
     * @return 课程ID与对应排课列表的映射响应
     */
    public Response<Map<Long, List<CourseSchedule>>> findCourseLocations(List<Long> courseIds) {
        try {
            Map<Long, List<CourseSchedule>> ans = new HashMap<>();
            for (Long courseId : courseIds) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", courseId);

                Response<?> response = clientService.sendRequest("course.findCourseWithSchedule", map);
                ans.put(courseId, courseResponseService.parseListResponse(response, CourseSchedule.class).getData());
                Thread.sleep(100);
            }
            return Response.success(ans);
        } catch (Exception e) {
            logger.error("批量获取课程位置信息失败: {}", e.getMessage());
            return Response.error("批量获取课程位置信息失败: " + e.getMessage());
        }
    }

    /**
     * 根据课程ID获取排课地点信息
     *
     * @param id 课程ID
     * @return 第一条排课记录的教室位置
     */
    public Response<String> findCourseWithSchedule(Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);

        Response<?> response = clientService.sendRequest("course.findCourseWithSchedule", map);
        List<CourseSchedule> courseScheduleList = courseResponseService.parseListResponse(response, CourseSchedule.class).getData();
        CourseSchedule firstSchedule = courseScheduleList.getFirst();
        return Response.success(firstSchedule.getLocation());
    }

    /**
     * 根据课程代码查找课程
     *
     * @param code 课程代码
     * @return 匹配课程列表响应
     */
    public Response<List<Course>> findByCode(String code) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("courseCode", code);

            Response<?> response = clientService.sendRequest("course.findByCourseCode", map);
            return courseResponseService.parseListResponse(response, Course.class);
        } catch (Exception e) {
            logger.error("根据代码查找课程失败: {}", e.getMessage());
            return Response.error("请求失败: " + e.getMessage());
        }
    }

    /**
     * 删除课程
     *
     * @param courseId 课程ID
     * @return 删除结果响应
     */
    public Response<Boolean> deleteCourse(Long courseId) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("id", courseId);
            Response<?> response = clientService.sendRequest("course.deleteCourse", map);
            return courseResponseService.parseResponse(response, Boolean.class);
        } catch (Exception e) {
            logger.error("删除课程失败: {}", e.getMessage());
            return Response.error("删除课程失败: " + e.getMessage());
        }
    }

    // ========== 教室位置相关方法 ==========

    /**
     * 插入新的教室
     *
     * @param location 教室对象
     * @return 插入结果响应
     */
    public Response<Boolean> insertLocation(CourseLocation location) {
        try {
            Response<?> response = clientService.sendRequest("location.insertLocation",
                    convertLocationToMap(location));
            return courseResponseService.parseResponse(response, Boolean.class);
        } catch (Exception e) {
            logger.error("插入教室失败: {}", e.getMessage());
            return Response.error("插入教室失败: " + e.getMessage());
        }
    }

    /**
     * 查找所有教室
     *
     * @return 教室列表响应
     */
    public Response<List<CourseLocation>> findAllLocations() {
        try {
            Response<?> response = clientService.sendRequest("location.findAllLocation", new HashMap<>());
            return courseResponseService.parseListResponse(response, CourseLocation.class);
        } catch (Exception e) {
            logger.error("查找所有教室失败: {}", e.getMessage());
            return Response.error("查找所有教室失败: " + e.getMessage());
        }
    }

    /**
     * 根据教学楼查找教室
     *
     * @param building 教学楼
     * @return 匹配的教室列表响应
     */
    public Response<List<CourseLocation>> findLocationsByBuilding(String building) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("building", building);
            Response<?> response = clientService.sendRequest("location.findLocationByBuilding", map);
            return courseResponseService.parseListResponse(response, CourseLocation.class);
        } catch (Exception e) {
            logger.error("根据教学楼查找所有教室失败: {}", e.getMessage());
            return Response.error("查找所有教室失败: " + e.getMessage());
        }
    }

    /**
     * 根据房间号查找教室
     *
     * @param roomNumber 房间号
     * @return 匹配的教室列表响应
     */
    public Response<List<CourseLocation>> findLocationsByRoomNumber(String roomNumber) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("roomNumber", roomNumber);
            Response<?> response = clientService.sendRequest("location.findLocationByRoomNumber", map);
            return courseResponseService.parseListResponse(response, CourseLocation.class);
        } catch (Exception e) {
            logger.error("根据教室查找所有教室失败: {}", e.getMessage());
            return Response.error("查找所有教室失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID查找教室
     *
     * @param id 教室ID
     * @return 教室对象响应
     */
    public Response<CourseLocation> findLocationById(Long id) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("id", id);

            Response<?> response = clientService.sendRequest("location.findLocationById", map);
            return courseResponseService.parseResponse(response, CourseLocation.class);
        } catch (Exception e) {
            logger.error("根据ID查找教室失败: {}", e.getMessage());
            return Response.error("根据ID查找教室失败: " + e.getMessage());
        }
    }

    /**
     * 更新教室信息
     *
     * @param originLocation 原教室信息
     * @param newLocation    新教室信息
     * @return 更新结果响应
     */
    public Response<Boolean> updateLocation(CourseLocation originLocation, CourseLocation newLocation) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("originLocation", convertLocationToMap(originLocation));
            map.put("newLocation", convertLocationToMap(newLocation));

            Response<?> response = clientService.sendRequest("location.updateLocation", map);
            return courseResponseService.parseResponse(response, Boolean.class);
        } catch (Exception e) {
            logger.error("更新教室失败: {}", e.getMessage());
            return Response.error("更新教室失败: " + e.getMessage());
        }
    }

    /**
     * 删除教室
     *
     * @param location 教室对象
     * @return 删除结果响应
     */
    public Response<Boolean> deleteLocation(CourseLocation location) {
        try {
            Response<?> response = clientService.sendRequest("location.deleteLocation",
                    convertLocationToMap(location));
            return courseResponseService.parseResponse(response, Boolean.class);
        } catch (Exception e) {
            logger.error("删除教室失败: {}", e.getMessage());
            return Response.error("删除教室失败: " + e.getMessage());
        }
    }

    // ==================== 排课相关方法 ====================

    /**
     * 执行自动排课
     *
     * @return 排课结果响应
     */
    public Response<Boolean> scheduleCourses() {
        try {
            Response<?> response = clientService.sendRequest("course.schedule", new HashMap<>());
            return courseResponseService.parseResponse(response, Boolean.class);
        } catch (Exception e) {
            logger.error("执行自动排课失败: {}", e.getMessage());
            return Response.error("执行自动排课失败: " + e.getMessage());
        }
    }

    /**
     * 将 {@link CourseLocation} 转换为 Map 形式，便于传输
     *
     * @param location 教室对象
     * @return 映射后的数据
     */
    private Map<String, Object> convertLocationToMap(CourseLocation location) {
        Map<String, Object> locationMap = new HashMap<>();
        locationMap.put("id", location.getId());
        locationMap.put("building", location.getBuilding());
        locationMap.put("roomNumber", location.getRoomNumber());
        return locationMap;
    }
}
