public class Session {
    private Course course;
    private String kind;
    private int duration;
    private String requiredRoomType;
    public Session(Course course,String kind,int duration){this.course=course;this.kind=kind;this.duration=duration;this.requiredRoomType=kind.equals("L")?"Laboratory":"Classroom";}
    public Course getCourse(){return course;}
    public String getRequiredRoomType(){return requiredRoomType;}
    public int getDuration(){return duration;}
    public String getId(){return course.getCode()+"-"+kind;}
}
