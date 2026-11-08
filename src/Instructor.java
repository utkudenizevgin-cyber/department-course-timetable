import java.util.List;
import java.util.ArrayList;
public class Instructor {
    private final String id;
    private final List<TimeSlot> unavailableSlots = new ArrayList<>();
    public Instructor(String id){this.id=id;}
    public String getId(){return id;}
    public boolean isAvailable(TimeSlot slot){
        for (TimeSlot blocked:unavailableSlots) if(blocked.overlaps(slot)) return false;
        return true;
    }
    public void addUnavailable(TimeSlot slot){unavailableSlots.add(slot);}
}
