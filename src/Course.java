public class Course {
    private final String code,title,instructorId;
    private final int yearGroup,theoryHours,labHours,students;
    public Course(String code,String title,int yearGroup,String instructorId,int theoryHours,int labHours,int students){
        this.code=code;this.title=title;this.yearGroup=yearGroup;this.instructorId=instructorId;
        this.theoryHours=theoryHours;this.labHours=labHours;this.students=students;
    }
    public String getCode(){return code;}
    public String getTitle(){return title;}
    public int getYearGroup(){return yearGroup;}
    public String getInstructorId(){return instructorId;}
    public int getStudents(){return students;}
    public int getTheoryHours(){return theoryHours;}
    public int getLabHours(){return labHours;}
}
