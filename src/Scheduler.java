import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class Scheduler {
    private Timetable timetable;
    private List<Session> unscheduled=new ArrayList<>();
    public Scheduler(Timetable timetable){this.timetable=timetable;}
    public boolean checkHardConstraints(Session s,TimeSlot t,Room r,Instructor i){
        return t.withinWorkingHours() && r.isSuitableFor(s) && r.isAvailable(t)
            && i.isAvailable(t) && !timetable.hasConflict(s,t,r);
    }
    // Code v1: the algorithm is designed in SDD v2, but deliberately not implemented yet.
    public void generate(){throw new UnsupportedOperationException("Scheduling planned for Code v3");}
    public List<Session> getUnscheduled(){return Collections.unmodifiableList(unscheduled);}
}
