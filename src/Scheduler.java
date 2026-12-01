import java.util.*;
public class Scheduler {
    private final Timetable timetable;
    private final List<Session> unscheduled=new ArrayList<>();
    private final Map<String,String> reasons=new LinkedHashMap<>();
    private final List<String> warnings=new ArrayList<>();
    public Scheduler(Timetable timetable){this.timetable=timetable;}
    public List<Session> getUnscheduled(){return Collections.unmodifiableList(unscheduled);}
    public Map<String,String> getReasons(){return Collections.unmodifiableMap(reasons);}
    public List<String> getWarnings(){return Collections.unmodifiableList(warnings);}
    public boolean checkHardConstraints(Session s,TimeSlot t,Room r,Instructor i){
        return t.withinWorkingHours() && r.isSuitableFor(s) && r.isAvailable(t) && i.isAvailable(t) && !timetable.hasConflict(s,t,r);
    }
    private SpecialRequest request(List<SpecialRequest> list,String kind,String id){for(SpecialRequest r:list)if(r.getType().equals(kind)&&r.getSessionId().equals(id)&&r.mandatory())return r;return null;}
    private boolean place(Session s,TimeSlot t,List<Room> rooms,Instructor instructor,SpecialRequest forcedRoom){
        for(Room room:rooms){
            if(forcedRoom!=null&&!room.getId().equals(forcedRoom.getValue()))continue;
            if(!checkHardConstraints(s,t,room,instructor))continue;
            timetable.assign(s,t,room);return true;
        }
        return false;
    }
    private String failureReason(Session s,List<Room> rooms,SpecialRequest forcedRoom){
        for(Room room:rooms){
            if(forcedRoom!=null&&!room.getId().equals(forcedRoom.getValue()))continue;
            if(room.isSuitableFor(s))return "CONSTRAINT: no valid time/room combination";
        }
        return "NO ROOM: no room meets type/capacity or mandatory room request";
    }
    public void generate(List<Course> courses,List<Instructor> instructors,List<Room> rooms,List<SpecialRequest> requests){
        timetable.clear();unscheduled.clear();reasons.clear();warnings.clear();
        Map<String,Instructor> instructorMap=new HashMap<>();for(Instructor i:instructors)instructorMap.put(i.getId(),i);
        List<Session> sessions=new ArrayList<>();for(Course c:courses){if(c.getTheoryHours()>0)sessions.add(new Session(c,"T",c.getTheoryHours()));if(c.getLabHours()>0)sessions.add(new Session(c,"L",c.getLabHours()));}
        sessions.sort((a,b)->{
            boolean af=request(requests,"FIXED_TIME",a.getId())!=null,bf=request(requests,"FIXED_TIME",b.getId())!=null;
            if(af!=bf)return af?-1:1;
            if(a.getId().endsWith("-T")!=b.getId().endsWith("-T"))return a.getId().endsWith("-T")?-1:1;
            return Integer.compare(b.getDuration(),a.getDuration());
        });
        for(Session s:sessions){
            Instructor ins=instructorMap.get(s.getCourse().getInstructorId());
            SpecialRequest fixed=request(requests,"FIXED_TIME",s.getId()),forcedRoom=request(requests,"SPECIFIC_ROOM",s.getId());
            if(ins==null){mark(s,"CONSTRAINT: instructor not found");continue;}
            boolean placed=false;
            if(fixed!=null){
                TimeSlot t=TimeSlot.parse(fixed.getValue());
                if(t.getLength()!=s.getDuration())mark(s,"CONSTRAINT: fixed time length differs from session duration (HC-08)");
                else if(place(s,t,rooms,ins,forcedRoom)){placed=true;}
                else mark(s,failureReason(s,rooms,forcedRoom)+" for fixed time (HC-08)");
            }else{
                // Simple first-feasible strategy, deterministic day/hour/room search.
                outer:for(int day=1;day<=5;day++)for(int hour=9;hour+s.getDuration()<=17;hour++){
                    TimeSlot t=new TimeSlot(day,hour,s.getDuration());
                    if(place(s,t,rooms,ins,forcedRoom)){placed=true;break outer;}
                }
                if(!placed)mark(s,failureReason(s,rooms,forcedRoom));
            }
            if(placed){
                if(ins.getPreference().equalsIgnoreCase("Morning")&&timetable.find(s.getId()).getTimeSlot().getStartHour()>=12)
                    warnings.add(s.getId()+": SC-02 morning preference not met");
                if(s.getId().endsWith("-L")){
                    Assignment theory=timetable.find(s.getCourse().getCode()+"-T");Assignment lab=timetable.find(s.getId());
                    if(theory!=null&&lab!=null){TimeSlot a=theory.getTimeSlot(),b=lab.getTimeSlot();
                        if(b.getDay()<a.getDay()||(b.getDay()==a.getDay()&&b.getStartHour()<a.getStartHour()+a.getLength()))warnings.add(s.getId()+": SC-01 lab before theory");}
                }
            }
        }
    }
    private void mark(Session s,String reason){unscheduled.add(s);reasons.put(s.getId(),reason);}
}
