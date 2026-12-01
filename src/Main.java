import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner in=new Scanner(System.in);DataLoader loader=new DataLoader();
        List<Course> courses=new ArrayList<>();List<Instructor> instructors=new ArrayList<>();List<Room> rooms=new ArrayList<>();List<SpecialRequest> requests=new ArrayList<>();
        Timetable timetable=new Timetable();Scheduler scheduler=new Scheduler(timetable);boolean loaded=false;
        while(true){
            System.out.println("\n=== DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM ===");
            System.out.println("1. Load input data\n2. Generate timetable\n3. View timetable by year\n4. View all assignments\n5. View unscheduled sessions\n6. Modify assignment\n7. Classroom request draft\n8. Save outputs\n0. Exit");
            System.out.print("Choice: ");if(!in.hasNextLine())break;String choice=in.nextLine().trim();
            if(choice.equals("0")){System.out.println("Goodbye.");break;}
            if(choice.equals("1")){
                loader.clearWarnings();courses=loader.loadCourses("data/courses.csv");instructors=loader.loadInstructors("data/instructors.txt");rooms=loader.loadRooms("data/rooms.csv");
                Set<String> ids=new HashSet<>();for(Instructor i:instructors)ids.add(i.getId());
                courses.removeIf(c->{if(!ids.contains(c.getInstructorId())){System.out.println("WARNING: unknown instructor in "+c.getCode());return true;}return false;});
                requests=loader.loadRequests("data/constraints.txt",courses,rooms);loaded=!courses.isEmpty()&&!instructors.isEmpty()&&!rooms.isEmpty();
                System.out.println("Loaded: "+courses.size()+" courses, "+instructors.size()+" instructors, "+rooms.size()+" rooms, "+requests.size()+" requests");
                for(String w:loader.getWarnings())System.out.println("WARNING: "+w);
            }else if(choice.equals("2")){
                if(!loaded){System.out.println("Load data first.");continue;}
                scheduler.generate(courses,instructors,rooms,requests);
                System.out.println("Scheduled "+timetable.getAssignments().size()+" sessions; unscheduled "+scheduler.getUnscheduled().size());
                for(Map.Entry<String,String> e:scheduler.getReasons().entrySet())System.out.println("UNSCHEDULED "+e.getKey()+": "+e.getValue());
                for(String warning:scheduler.getWarnings())System.out.println("WARNING: "+warning);
            }else if(choice.matches("[3-8]"))System.out.println("Viewing/editing/output planned for Code v4 or later.");
            else System.out.println("Invalid option.");
        }
    }
}
