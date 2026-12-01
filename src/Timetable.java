import java.util.*;
public class Timetable {
    private final List<Assignment> assignments=new ArrayList<>();
    public void clear(){assignments.clear();}
    public void assign(Session s,TimeSlot t,Room r){assignments.add(new Assignment(s,t,r));}
    public List<Assignment> getAssignments(){return Collections.unmodifiableList(assignments);}
    public Assignment find(String sessionId){for(Assignment a:assignments)if(a.getSession().getId().equals(sessionId))return a;return null;}
    public boolean remove(String sessionId){return assignments.removeIf(a->a.getSession().getId().equals(sessionId));}
    public boolean hasConflict(Session s,TimeSlot t,Room r){
        for(Assignment a:assignments){
            if(a.getSession().getId().equals(s.getId()))return true;
            if(!a.getTimeSlot().overlaps(t))continue;
            if(a.getRoom().getId().equals(r.getId()))return true;
            if(a.getSession().getCourse().getInstructorId().equals(s.getCourse().getInstructorId()))return true;
            if(a.getSession().getCourse().getYearGroup()==s.getCourse().getYearGroup())return true;
        }
        return false;
    }
}
