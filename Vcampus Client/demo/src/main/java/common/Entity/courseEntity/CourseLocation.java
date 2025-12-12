package common.Entity.courseEntity;

import common.Entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CourseLocation extends BaseEntity {
    private String building;
    private String roomNumber;

    public CourseLocation(){}

    public CourseLocation(String building, String roomNumber) {
        this.building = building;
        this.roomNumber = roomNumber;
    }

    public CourseLocation(Long id, String building, String roomNumber) {
        super(id);
        this.building = building;
        this.roomNumber = roomNumber;
    }

    @Override
    public String toString(){
        return building+" "+roomNumber;
    }

    public static CourseLocation toLocation(String courseLocation){
        String [] ret=courseLocation.split(" ");
        CourseLocation location=new CourseLocation();
        location.roomNumber=ret[1];
        location.building=ret[0];
        return location;
    }
}
