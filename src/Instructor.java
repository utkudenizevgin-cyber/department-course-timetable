import java.util.*;
public class Instructor {
    private final String id,name,preference;
    private final List<TimeSlot> unavailableSlots=new ArrayList<>();
    public Instructor(String id,String name,String preference){this.id=id;this.name=name;this.preference=preference;}
    public String getId(){return id;}
    public String getName(){return name;}
    public String getPreference(){return preference;}
    public void addUnavailable(TimeSlot s){unavailableSlots.add(s);}
    public boolean isAvailable(TimeSlot slot){for(TimeSlot b:unavailableSlots) if(b.overlaps(slot))return false;return true;}
}
