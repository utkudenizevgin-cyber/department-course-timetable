import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class Timetable {
    private List<Assignment> assignments=new ArrayList<>();
    public void assign(Session s,TimeSlot t,Room r){assignments.add(new Assignment(s,t,r));}
    public List<Assignment> getAssignments(){return Collections.unmodifiableList(assignments);}
    public boolean hasConflict(Session s,TimeSlot t,Room r){
        for(Assignment a:assignments){
            if(!a.getTimeSlot().overlaps(t))continue;
            if(a.getRoom().getId().equals(r.getId()))return true;
            if(a.getSession().getCourse().getInstructorId().equals(s.getCourse().getInstructorId()))return true;
            if(a.getSession().getCourse().getYearGroup()==s.getCourse().getYearGroup())return true;
        }
        return false;
    }
}
