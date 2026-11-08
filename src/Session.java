public class Session {
    private final Course course;
    private final String kind;
    private final int duration;
    public Session(Course course,String kind,int duration){this.course=course;this.kind=kind;this.duration=duration;}
    public String getId(){return course.getCode()+"-"+kind;}
    public int getDuration(){return duration;}
    public Course getCourse(){return course;}
    public String getKind(){return kind;}
}
