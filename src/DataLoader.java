import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
public class DataLoader {
    private final List<String> warnings=new ArrayList<>();
    public List<String> getWarnings(){return Collections.unmodifiableList(warnings);}
    public void clearWarnings(){warnings.clear();}
    private List<String> lines(String path){
        try{return Files.readAllLines(Path.of(path),StandardCharsets.UTF_8);}
        catch(IOException e){warnings.add(path+": cannot read file ("+e.getMessage()+")");return Collections.emptyList();}
    }
    private void warn(String path,int line,String reason){warnings.add(path+", line "+line+": "+reason);}
    public List<Course> loadCourses(String path){
        List<Course> result=new ArrayList<>(); Set<String> ids=new HashSet<>(); List<String> lines=lines(path);
        for(int n=0;n<lines.size();n++){
            String line=lines.get(n).trim(); if(line.isEmpty()||line.startsWith("#")||line.startsWith("code,"))continue;
            String[] p=line.split(",",-1);
            try{
                if(p.length!=7)throw new IllegalArgumentException("expected 7 CSV fields");
                int year=Integer.parseInt(p[2].trim()),theory=Integer.parseInt(p[4].trim()),lab=Integer.parseInt(p[5].trim()),count=Integer.parseInt(p[6].trim());
                if(p[0].isBlank()||p[1].isBlank()||p[3].isBlank()||year<1||year>4||theory<0||lab<0||theory+lab==0||count<=0||theory>8||lab>8)
                    throw new IllegalArgumentException("invalid course fields or bounds");
                if(!ids.add(p[0].trim()))throw new IllegalArgumentException("duplicate course code");
                result.add(new Course(p[0].trim(),p[1].trim(),year,p[3].trim(),theory,lab,count));
            }catch(RuntimeException e){warn(path,n+1,"invalid record '"+line+"' ("+e.getMessage()+"); skipped");}
        }
        return result;
    }
    public List<Instructor> loadInstructors(String path){
        List<Instructor> result=new ArrayList<>();Set<String> ids=new HashSet<>();List<String> lines=lines(path);
        for(int n=0;n<lines.size();n++){
            String line=lines.get(n).trim();if(line.isEmpty()||line.startsWith("#"))continue;
            String[] p=line.split("\\|",-1);
            try{
                if(p.length!=4||p[0].isBlank()||p[1].isBlank()||!ids.add(p[0].trim()))throw new IllegalArgumentException("expected 4 fields / unique ID");
                Instructor item=new Instructor(p[0].trim(),p[1].trim(),p[3].trim());
                if(!p[2].isBlank())for(String v:p[2].split(";"))item.addUnavailable(TimeSlot.parse(v.trim()));
                result.add(item);
            }catch(RuntimeException e){warn(path,n+1,"invalid instructor record ("+e.getMessage()+"); skipped");}
        }
        return result;
    }
    public List<Room> loadRooms(String path){
        List<Room> result=new ArrayList<>(); Set<String> ids=new HashSet<>();List<String> lines=lines(path);
        for(int n=0;n<lines.size();n++){
            String line=lines.get(n).trim();if(line.isEmpty()||line.startsWith("#")||line.startsWith("id,"))continue;
            String[] p=line.split(",",-1);
            try{
                if(p.length<3||p.length>4||p[0].isBlank()||!ids.add(p[0].trim()))throw new IllegalArgumentException("invalid room fields / duplicate ID");
                String kind=p[1].trim(); if(!kind.equalsIgnoreCase("Classroom")&&!kind.equalsIgnoreCase("Laboratory"))throw new IllegalArgumentException("unknown room type");
                int cap=Integer.parseInt(p[2].trim());if(cap<=0)throw new IllegalArgumentException("capacity must be positive");
                Room item=new Room(p[0].trim(),kind,cap);
                if(p.length==4&&!p[3].isBlank())for(String v:p[3].split(";"))item.addUnavailable(TimeSlot.parse(v.trim()));
                result.add(item);
            }catch(RuntimeException e){warn(path,n+1,"invalid room record ("+e.getMessage()+"); skipped");}
        }
        return result;
    }
    public List<SpecialRequest> loadRequests(String path, List<Course> courses, List<Room> rooms){
        Set<String> sessionIds=new HashSet<>(); for(Course c:courses){if(c.getTheoryHours()>0)sessionIds.add(c.getCode()+"-T");if(c.getLabHours()>0)sessionIds.add(c.getCode()+"-L");}
        Set<String> roomIds=new HashSet<>();for(Room r:rooms)roomIds.add(r.getId());
        List<SpecialRequest> result=new ArrayList<>();List<String> lines=lines(path);
        for(int n=0;n<lines.size();n++){
            String line=lines.get(n).trim();if(line.isEmpty()||line.startsWith("#"))continue;
            String[] p=line.split("\\|",-1);
            try{
                if(p.length!=4)throw new IllegalArgumentException("expected 4 fields");
                String type=p[0].trim().toUpperCase(),id=p[1].trim(),val=p[2].trim(),priority=p[3].trim().toUpperCase();
                if(!priority.equals("MANDATORY")&&!priority.equals("PREFERRED"))throw new IllegalArgumentException("priority must be mandatory or preferred");
                if(type.equals("FIXED_TIME")){
                    if(!id.endsWith("-T")&&!id.endsWith("-L"))id=id+"-T";
                    if(!sessionIds.contains(id))throw new IllegalArgumentException("unknown session: "+id);
                    TimeSlot.parse(val);
                }else if(type.equals("SPECIFIC_ROOM")){
                    if(!sessionIds.contains(id))throw new IllegalArgumentException("unknown session: "+id);
                    if(!roomIds.contains(val))throw new IllegalArgumentException("unknown room: "+val);
                }else throw new IllegalArgumentException("unsupported request type: "+type);
                result.add(new SpecialRequest(type,id,val,priority));
            }catch(RuntimeException e){warn(path,n+1,"invalid request ("+e.getMessage()+"); skipped");}
        }
        return result;
    }
}
