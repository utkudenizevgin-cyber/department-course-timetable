import java.util.List;
import java.util.ArrayList;
public class Timetable {
    private final List<Assignment> assignments=new ArrayList<>();
    public boolean hasConflict(Assignment candidate){
        for(Assignment existing:assignments){
            if(!existing.getTimeSlot().overlaps(candidate.getTimeSlot()))continue;
            if(existing.getRoom().getId().equals(candidate.getRoom().getId()))return true;
            if(existing.getSession().getCourse().getInstructorId().equals(candidate.getSession().getCourse().getInstructorId()))return true;
            if(existing.getSession().getCourse().getYearGroup()==candidate.getSession().getCourse().getYearGroup())return true;
        }
        return false;
    }
    public boolean assign(Assignment a){if(hasConflict(a))return false;assignments.add(a);return true;}
    public List<Assignment> getAssignments(){return new ArrayList<>(assignments);}
}
