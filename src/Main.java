import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("=== DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM ===");
            System.out.println("1. Load input data");
            System.out.println("2. Generate timetable");
            System.out.println("3. View weekly timetable");
            System.out.println("4. View unscheduled sessions and warnings");
            System.out.println("5. Modify assignment");
            System.out.println("6. Classroom request draft");
            System.out.println("7. Save outputs");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            if (!scanner.hasNextLine()) break;
            String input=scanner.nextLine().trim();
            if (input.equals("0")) {System.out.println("Goodbye."); break;}
            switch(input) {
                case "1": case "2": case "3": case "4": case "5": case "6": case "7":
                    System.out.println("Not implemented in Code v1 skeleton."); break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}
