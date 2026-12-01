import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner in=new Scanner(System.in);DataLoader loader=new DataLoader();
        List<Course> courses=new ArrayList<>();List<Instructor> instructors=new ArrayList<>();List<Room> rooms=new ArrayList<>();List<SpecialRequest> requests=new ArrayList<>();
        while(true){
            System.out.println("\n=== DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM ===");
            System.out.println("1. Load input data\n2. Generate timetable\n3. View timetable by year\n4. View all assignments\n5. View unscheduled sessions\n6. Modify assignment\n7. Classroom request draft\n8. Save outputs\n0. Exit");
            System.out.print("Choice: ");if(!in.hasNextLine())break;String choice=in.nextLine().trim();
            if(choice.equals("0")){System.out.println("Goodbye.");break;}
            if(choice.equals("1")){
                loader.clearWarnings();courses=loader.loadCourses("data/courses.csv");instructors=loader.loadInstructors("data/instructors.txt");rooms=loader.loadRooms("data/rooms.csv");
                Set<String> instructorIds=new HashSet<>();for(Instructor i:instructors)instructorIds.add(i.getId());
                courses.removeIf(c->{if(!instructorIds.contains(c.getInstructorId())){System.out.println("WARNING: "+c.getCode()+" unknown instructor "+c.getInstructorId()+"; skipped");return true;}return false;});
                requests=loader.loadRequests("data/constraints.txt",courses,rooms);
                System.out.println("Loaded: "+courses.size()+" courses, "+instructors.size()+" instructors, "+rooms.size()+" rooms, "+requests.size()+" requests");
                for(String w:loader.getWarnings())System.out.println("WARNING: "+w);
            }else if(choice.matches("[2-8]"))System.out.println("Planned for Code v3/v4 or later; not implemented in Code v2.");
            else System.out.println("Invalid option.");
        }
    }
}
