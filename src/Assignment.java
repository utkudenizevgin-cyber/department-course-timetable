public class Assignment {
    private final Session session;
    private final TimeSlot timeSlot;
    private final Room room;
    public Assignment(Session session,TimeSlot slot,Room room){this.session=session;this.timeSlot=slot;this.room=room;}
    public Session getSession(){return session;}
    public Room getRoom(){return room;}
    public TimeSlot getTimeSlot(){return timeSlot;}
}
