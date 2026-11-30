import java.util.*;
public class Room {
    private final String id,type;
    private final int capacity;
    private final List<TimeSlot> unavailableSlots=new ArrayList<>();
    public Room(String id,String type,int capacity){this.id=id;this.type=type;this.capacity=capacity;}
    public String getId(){return id;}
    public String getType(){return type;}
    public int getCapacity(){return capacity;}
    public void addUnavailable(TimeSlot slot){unavailableSlots.add(slot);}
    public boolean isSuitableFor(Session session){return capacity>=session.getCourse().getStudents() && type.equalsIgnoreCase(session.getRequiredRoomType());}
    public boolean isAvailable(TimeSlot slot){for(TimeSlot b:unavailableSlots)if(b.overlaps(slot))return false;return true;}
}
