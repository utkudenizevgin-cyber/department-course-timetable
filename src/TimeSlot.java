public class TimeSlot {
    private final int day,startHour,length;
    // day 1=Monday ... 5=Friday
    public TimeSlot(int day,int startHour,int length){this.day=day;this.startHour=startHour;this.length=length;}
    public boolean overlaps(TimeSlot other){return day==other.day && startHour<other.startHour+other.length && other.startHour<startHour+length;}
    public boolean withinWorkingHours(){return day>=1&&day<=5&&startHour>=9&&length>0&&startHour+length<=17;}
    public int getDay(){return day;}
    public int getStartHour(){return startHour;}
    public int getLength(){return length;}
}
