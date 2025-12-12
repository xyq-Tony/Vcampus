package common.Entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 学生实体类，继承自 {@link User}。
 * 包含学生特有的属性，如年龄、年级、班级、学院、紧急联系人、家庭人数、学号以及学期信息。
 */
@Getter
@Setter
public class Student extends User {

    /** 学生年龄 */
    private Integer Age;

    /** 学年 */
    private String School_year;

    /** 班级ID */
    private String Class_id;

    /** 学院 */
    private String College;

    /** 紧急联系电话 */
    private String Emergency_number;

    /** 家庭人数 */
    private Integer Family_number;

    /** 学生ID */
    private String Student_id;

    /** 学期信息 */
    private String Mysemester;

    /**
     * 默认构造方法，创建一个空的学生对象。
     */
    public Student() {}

    /**
     * 使用 {@link User} 对象初始化学生对象。
     *
     * @param us {@link User} 对象
     */
    public Student(User us) {
        super(us);
    }

    /**
     * 使用学生所有属性构造学生对象。
     *
     * @param age 年龄
     * @param school_year 学年
     * @param class_id 班级ID
     * @param college 学院
     * @param emergency_number 紧急联系电话
     * @param family_number 家庭人数
     * @param student_id 学生ID
     * @param semester 学期信息
     */
    public Student(Integer age, String school_year, String class_id, String college,
                   String emergency_number, Integer family_number, String student_id, String semester) {
        Age = age;
        School_year = school_year;
        Class_id = class_id;
        College = college;
        Emergency_number = emergency_number;
        Family_number = family_number;
        Student_id = student_id;
        Mysemester = semester;
    }

    /**
     * 使用 {@link User} 对象填充学生对象的通用属性。
     *
     * @param us {@link User} 对象
     */
    public void fillinfo(User us) {
        this.setId(us.getId());
        this.setUsername(us.getUsername());
        this.setPassword(us.getPassword());
        this.setRole(us.getRole());
        this.setStatus(us.getStatus());
        this.setEmail(us.getEmail());
        this.setPhone(us.getPhone());
        this.setRealName(us.getRealName());
        this.setGender(us.getGender());
        this.setAvatar(us.getAvatar());
    }
}
