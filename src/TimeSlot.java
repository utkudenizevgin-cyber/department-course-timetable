public class TimeSlot {
    private final int day, startHour, length;
    public TimeSlot(int day, int startHour, int length) { this.day=day; this.startHour=startHour; this.length=length; }
    public int getDay(){return day;}
    public int getStartHour(){return startHour;}
    public int getLength(){return length;}
    public boolean overlaps(TimeSlot other){return day==other.day && startHour<other.startHour+other.length && other.startHour<startHour+length;}
    public boolean withinWorkingHours(){return day>=1 && day<=5 && startHour>=9 && length>0 && startHour+length<=17;}
    public static int dayNumber(String code){
        switch(code.trim().toLowerCase()){
            case "mon": case "monday": return 1;
            case "tue": case "tuesday": return 2;
            case "wed": case "wednesday": return 3;
            case "thu": case "thursday": return 4;
            case "fri": case "friday": return 5;
            default: throw new IllegalArgumentException("Unknown day: "+code);
        }
    }
    public static TimeSlot parse(String text){
        String[] p=text.trim().split("\\s+");
        if(p.length!=2) throw new IllegalArgumentException("Expected e.g. 'Mon 09-12'");
        String[] h=p[1].split("-");
        if(h.length!=2) throw new IllegalArgumentException("Expected hour range 09-12");
        int start=Integer.parseInt(h[0]), end=Integer.parseInt(h[1]);
        TimeSlot t=new TimeSlot(dayNumber(p[0]),start,end-start);
        if(!t.withinWorkingHours())throw new IllegalArgumentException("Outside working hours: "+text);
        return t;
    }
    public String toString(){return new String[]{"?","Mon","Tue","Wed","Thu","Fri"}[day]+" "+String.format("%02d:00-%02d:00",startHour,startHour+length);}
}
