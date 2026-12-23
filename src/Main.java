import java.io.*;
import java.nio.file.*;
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
            } else if (choice.equals("6")) {
                if (!generated) {
                    System.out.println("Generate timetable first.");
                    continue;
                }
                modifyAssignment(in, timetable, scheduler, instructors, rooms);
            } else if (choice.equals("7")) {
                if (!generated) {
                    System.out.println("Generate timetable first.");
                    continue;
                }
                generateClassroomRequest(in, scheduler);
            } else if (choice.equals("8")) {
                if (!generated) {
                    System.out.println("Generate timetable first.");
                    continue;
                }
                saveOutputs(timetable, scheduler, instructors);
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

    private static Instructor findInstructor(List<Instructor> instructors, String id) {
        for (Instructor i : instructors) {
            if (i.getId().equals(id)) return i;
        }
        return null;
    }

    private static Room findRoom(List<Room> rooms, String id) {
        for (Room r : rooms) {
            if (r.getId().equalsIgnoreCase(id)) return r;
        }
        return null;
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

    // 6. MANUAL MODIFICATION
    private static void modifyAssignment(Scanner in, Timetable timetable, Scheduler scheduler,
                                         List<Instructor> instructors, List<Room> rooms) {
        System.out.println("\n=== MODIFY AN ASSIGNMENT ===");
        System.out.print("Enter session ID to modify (e.g., SENG203-L): ");
        String sessionId = in.nextLine().trim();
        Assignment current = timetable.find(sessionId);
        if (current == null) {
            System.out.println("Session not found in scheduled timetable: " + sessionId);
            return;
        }

        System.out.println("Current assignment: " + current.getTimeSlot() + ", Room " + current.getRoom().getId());
        System.out.print("New day (1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri): ");
        int day;
        int startHour;
        try {
            day = Integer.parseInt(in.nextLine().trim());
            System.out.print("New start hour (9-16): ");
            startHour = Integer.parseInt(in.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Modification cancelled.");
            return;
        }

        System.out.print("New room ID: ");
        String roomId = in.nextLine().trim();
        Room newRoom = findRoom(rooms, roomId);
        if (newRoom == null) {
            System.out.println("Room not found: " + roomId);
            return;
        }

        Session session = current.getSession();
        Instructor instructor = findInstructor(instructors, session.getCourse().getInstructorId());
        TimeSlot newSlot = new TimeSlot(day, startHour, session.getDuration());

        // Check hard constraints by temporarily clearing and reassigning
        List<Assignment> backup = new ArrayList<>(timetable.getAssignments());
        timetable.clear();
        for (Assignment a : backup) {
            if (!a.getSession().getId().equals(sessionId)) {
                timetable.assign(a.getSession(), a.getTimeSlot(), a.getRoom());
            }
        }

        System.out.println("Checking hard constraints...");
        if (instructor != null && scheduler.checkHardConstraints(session, newSlot, newRoom, instructor)) {
            timetable.assign(session, newSlot, newRoom);
            System.out.println("[OK] Assignment updated: " + sessionId + " -> " + newSlot + ", Room " + newRoom.getId());
        } else {
            // Restore original timetable if rejected
            timetable.clear();
            for (Assignment a : backup) {
                timetable.assign(a.getSession(), a.getTimeSlot(), a.getRoom());
            }
            System.out.println("[X] Modification REJECTED: violates hard constraints (conflict, working hours, room type/capacity, or instructor unavailability).");
            System.out.println("Current assignment kept.");
        }
    }

    // 7. CLASSROOM REQUEST EMAIL DRAFT
    private static void generateClassroomRequest(Scanner in, Scheduler scheduler) {
        System.out.println("\n=== CLASSROOM REQUEST ===");
        List<Session> noRoomSessions = new ArrayList<>();
        for (Session s : scheduler.getUnscheduled()) {
            String reason = scheduler.getReasons().getOrDefault(s.getId(), "");
            if (reason.startsWith("NO ROOM")) {
                noRoomSessions.add(s);
            }
        }

        if (noRoomSessions.isEmpty()) {
            System.out.println("No sessions left unscheduled due to room shortage (NO ROOM).");
            return;
        }

        System.out.println("Sessions without a suitable room:");
        for (int i = 0; i < noRoomSessions.size(); i++) {
            Session s = noRoomSessions.get(i);
            String type = s.getId().endsWith("-L") ? "Laboratory" : "Classroom";
            System.out.printf("%d. %s (Year %d, %d students, %s, %d h)%n",
                    i + 1, s.getId(), s.getCourse().getYearGroup(),
                    s.getCourse().getStudents(), type, s.getDuration());
        }

        System.out.print("Select a session number: ");
        int idx;
        try {
            idx = Integer.parseInt(in.nextLine().trim()) - 1;
            if (idx < 0 || idx >= noRoomSessions.size()) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection.");
            return;
        }

        Session selected = noRoomSessions.get(idx);
        Course c = selected.getCourse();
        String roomType = selected.getId().endsWith("-L") ? "Computer Laboratory" : "Classroom";

        String draft = "Subject: Classroom Request - " + c.getCode() + "\n\n"
                + "Dear Student Affairs Office,\n\n"
                + "We are preparing the department course timetable for the upcoming semester.\n"
                + "A suitable classroom could not be assigned for the following session:\n\n"
                + "Course: " + c.getCode() + " - " + c.getTitle() + " (" + roomType + ")\n"
                + "Number of Students: " + c.getStudents() + "\n"
                + "Required Room Type: " + roomType + "\n"
                + "Duration: " + selected.getDuration() + " consecutive hour(s)\n\n"
                + "We kindly request your assistance in identifying an available room\n"
                + "that meets these requirements.\n\n"
                + "Best regards,\n"
                + "Department Timetable Coordinator\n";

        System.out.println("\n--- EMAIL DRAFT ---");
        System.out.println(draft);
        System.out.print("Save this email to a file? (y/n): ");
        String ans = in.nextLine().trim();
        if (ans.equalsIgnoreCase("y")) {
            try {
                Files.createDirectories(Paths.get("output"));
                Path filePath = Paths.get("output/classroom_request_" + c.getCode() + ".txt");
                Files.writeString(filePath, draft);
                System.out.println("Saved to " + filePath.toString());
            } catch (IOException e) {
                System.out.println("Error saving file: " + e.getMessage());
            }
        }
    }

    // 8. SAVE OUTPUTS TO FILE
    private static void saveOutputs(Timetable timetable, Scheduler scheduler, List<Instructor> instructors) {
        try {
            Files.createDirectories(Paths.get("output"));
            StringBuilder sb = new StringBuilder();
            sb.append("=== DEPARTMENT COURSE TIMETABLE ===\n\n");
            for (int year = 1; year <= 4; year++) {
                sb.append("--- YEAR ").append(year).append(" ---\n");
                List<Assignment> list = new ArrayList<>();
                for (Assignment a : timetable.getAssignments()) {
                    if (a.getSession().getCourse().getYearGroup() == year) {
                        list.add(a);
                    }
                }
                list.sort(Comparator.comparingInt((Assignment a) -> a.getTimeSlot().getDay())
                        .thenComparingInt(a -> a.getTimeSlot().getStartHour()));
                if (list.isEmpty()) {
                    sb.append("No scheduled sessions.\n");
                } else {
                    for (Assignment a : list) {
                        Course c = a.getSession().getCourse();
                        sb.append(String.format("%-16s | %-10s | %-28s | Room: %-6s | Instructor: %s%n",
                                a.getTimeSlot().toString(),
                                a.getSession().getId(),
                                c.getTitle(),
                                a.getRoom().getId(),
                                instructorName(instructors, c.getInstructorId())));
                    }
                }
                sb.append("\n");
            }
            sb.append("--- UNSCHEDULED SESSIONS ---\n");
            if (scheduler.getUnscheduled().isEmpty()) {
                sb.append("None.\n");
            } else {
                for (Map.Entry<String, String> e : scheduler.getReasons().entrySet()) {
                    sb.append("- ").append(e.getKey()).append(" -> ").append(e.getValue()).append("\n");
                }
            }
            sb.append("\n--- WARNINGS ---\n");
            if (scheduler.getWarnings().isEmpty()) {
                sb.append("None.\n");
            } else {
                for (String w : scheduler.getWarnings()) {
                    sb.append("- ").append(w).append("\n");
                }
            }

            Path outPath = Paths.get("output/timetable_output.txt");
            Files.writeString(outPath, sb.toString());
            System.out.println("Timetable saved to " + outPath.toString());
        } catch (IOException e) {
            System.out.println("Error saving timetable: " + e.getMessage());
        }
    }
}
