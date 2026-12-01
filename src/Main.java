import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        DataLoader loader = new DataLoader();
        List<Course> courses = new ArrayList<>();
        List<Instructor> instructors = new ArrayList<>();
        List<Room> rooms = new ArrayList<>();
        List<SpecialRequest> requests = new ArrayList<>();
        Timetable timetable = new Timetable();
        Scheduler scheduler = new Scheduler(timetable);
        boolean loaded = false;
        boolean generated = false;

        while (true) {
            System.out.println("\n=== DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM ===");
            System.out.println("1. Load input data");
            System.out.println("2. Generate timetable");
            System.out.println("3. View timetable by year");
            System.out.println("4. View all assignments");
            System.out.println("5. View unscheduled sessions and warnings");
            System.out.println("6. Modify assignment");
            System.out.println("7. Classroom request draft");
            System.out.println("8. Save outputs");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            if (!in.hasNextLine()) break;
            String choice = in.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("Goodbye.");
                break;
            } else if (choice.equals("1")) {
                loader.clearWarnings();
                courses = loader.loadCourses("data/courses.csv");
                instructors = loader.loadInstructors("data/instructors.txt");
                rooms = loader.loadRooms("data/rooms.csv");
                Set<String> ids = new HashSet<>();
                for (Instructor i : instructors) ids.add(i.getId());
                courses.removeIf(c -> {
                    if (!ids.contains(c.getInstructorId())) {
                        System.out.println("WARNING: unknown instructor in " + c.getCode());
                        return true;
                    }
                    return false;
                });
                requests = loader.loadRequests("data/constraints.txt", courses, rooms);
                loaded = !courses.isEmpty() && !instructors.isEmpty() && !rooms.isEmpty();
                generated = false;
                System.out.println("Loaded: " + courses.size() + " courses, " + instructors.size()
                        + " instructors, " + rooms.size() + " rooms, " + requests.size() + " requests");
                for (String w : loader.getWarnings()) System.out.println("WARNING: " + w);
            } else if (choice.equals("2")) {
                if (!loaded) {
                    System.out.println("Load data first.");
                    continue;
                }
                scheduler.generate(courses, instructors, rooms, requests);
                generated = true;
                System.out.println("Scheduled " + timetable.getAssignments().size()
                        + " sessions; unscheduled " + scheduler.getUnscheduled().size());
                for (Map.Entry<String, String> e : scheduler.getReasons().entrySet()) {
                    System.out.println("UNSCHEDULED " + e.getKey() + ": " + e.getValue());
                }
                for (String warning : scheduler.getWarnings()) {
                    System.out.println("WARNING: " + warning);
                }
            } else if (choice.equals("3")) {
                if (!generated) {
                    System.out.println("Generate timetable first.");
                    continue;
                }
                System.out.print("Enter year group (1-4): ");
                if (!in.hasNextLine()) break;
                String yStr = in.nextLine().trim();
                int year;
                try {
                    year = Integer.parseInt(yStr);
                    if (year < 1 || year > 4) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    System.out.println("Invalid year group. Enter 1, 2, 3, or 4.");
                    continue;
                }
                printTimetableForYear(timetable, instructors, year);
            } else if (choice.equals("4")) {
                if (!generated) {
                    System.out.println("Generate timetable first.");
                    continue;
                }
                printAllAssignments(timetable, instructors);
            } else if (choice.equals("5")) {
                if (!generated) {
                    System.out.println("Generate timetable first.");
                    continue;
                }
                printUnscheduledAndWarnings(scheduler);
            } else if (choice.matches("[6-8]")) {
                System.out.println("Modification/email draft/file export planned for Code v5 or later.");
            } else {
                System.out.println("Invalid option.");
            }
        }
    }

    private static String instructorName(List<Instructor> instructors, String id) {
        for (Instructor i : instructors) {
            if (i.getId().equals(id)) return i.getName();
        }
        return id;
    }

    private static void printTimetableForYear(Timetable timetable, List<Instructor> instructors, int year) {
        List<Assignment> list = new ArrayList<>();
        for (Assignment a : timetable.getAssignments()) {
            if (a.getSession().getCourse().getYearGroup() == year) {
                list.add(a);
            }
        }
        list.sort(Comparator.comparingInt((Assignment a) -> a.getTimeSlot().getDay())
                .thenComparingInt(a -> a.getTimeSlot().getStartHour()));

        System.out.println("\n--- WEEKLY TIMETABLE: YEAR " + year + " ---");
        if (list.isEmpty()) {
            System.out.println("No scheduled sessions for Year " + year + ".");
            return;
        }
        for (Assignment a : list) {
            Course c = a.getSession().getCourse();
            System.out.printf("%-16s | %-10s | %-28s | Room: %-6s | Instructor: %s%n",
                    a.getTimeSlot().toString(),
                    a.getSession().getId(),
                    c.getTitle(),
                    a.getRoom().getId(),
                    instructorName(instructors, c.getInstructorId()));
        }
    }

    private static void printAllAssignments(Timetable timetable, List<Instructor> instructors) {
        List<Assignment> list = new ArrayList<>(timetable.getAssignments());
        list.sort(Comparator.comparingInt((Assignment a) -> a.getSession().getCourse().getYearGroup())
                .thenComparingInt(a -> a.getTimeSlot().getDay())
                .thenComparingInt(a -> a.getTimeSlot().getStartHour()));

        System.out.println("\n--- ALL SCHEDULED ASSIGNMENTS (" + list.size() + ") ---");
        if (list.isEmpty()) {
            System.out.println("No assignments scheduled.");
            return;
        }
        for (Assignment a : list) {
            Course c = a.getSession().getCourse();
            System.out.printf("Year %d | %-16s | %-10s | Room: %-6s | Instructor: %s%n",
                    c.getYearGroup(),
                    a.getTimeSlot().toString(),
                    a.getSession().getId(),
                    a.getRoom().getId(),
                    instructorName(instructors, c.getInstructorId()));
        }
    }

    private static void printUnscheduledAndWarnings(Scheduler scheduler) {
        System.out.println("\n--- UNSCHEDULED SESSIONS (" + scheduler.getUnscheduled().size() + ") ---");
        if (scheduler.getUnscheduled().isEmpty()) {
            System.out.println("All sessions were successfully scheduled.");
        } else {
            for (Map.Entry<String, String> e : scheduler.getReasons().entrySet()) {
                System.out.println("- " + e.getKey() + " -> " + e.getValue());
            }
        }
        System.out.println("\n--- SOFT-CONSTRAINT WARNINGS (" + scheduler.getWarnings().size() + ") ---");
        if (scheduler.getWarnings().isEmpty()) {
            System.out.println("No warnings.");
        } else {
            for (String w : scheduler.getWarnings()) {
                System.out.println("- " + w);
            }
        }
    }
}