import java.util.List;
import java.util.ArrayList;
public class Scheduler {
    private final Timetable timetable=new Timetable();
    private final List<Session> unscheduled=new ArrayList<>();
    // Full HC-01..HC-09 verification and automatic scheduling are future tasks.
    public boolean checkHardConstraints(Assignment a){
        throw new UnsupportedOperationException("Full hard-constraint validation not implemented in Code v1");
    }
    public Timetable generate(List<Session> sessions){
        throw new UnsupportedOperationException("Automatic scheduler not implemented in Code v1");
    }
    public List<Session> getUnscheduled(){return new ArrayList<>(unscheduled);}
}
