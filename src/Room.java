import java.util.List;
import java.util.ArrayList;
public class Room {
    private final String id, type;
    private final int capacity;
    private final List<TimeSlot> unavailableSlots = new ArrayList<>();
    public Room(String id,String type,int capacity){this.id=id;this.type=type;this.capacity=capacity;}
    public String getId(){return id;}
    public int getCapacity(){return capacity;}
    public boolean isSuitableFor(Session s){return capacity>=s.getCourse().getStudents() && (s.getKind().equals("L") ? type.equalsIgnoreCase("Laboratory") : type.equalsIgnoreCase("Classroom"));}
    public boolean isAvailable(TimeSlot slot){for(TimeSlot blocked: unavailableSlots)if(blocked.overlaps(slot))return false;return true;}
}
