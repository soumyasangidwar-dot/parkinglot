import java.util.Scanner;

public class main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

       parkinglot lot = new parkinglot(5);

        lot.initializeSlots();

        int choice;

        do {

            System.out.println("\n===== PARKING LOT MANAGEMENT =====");
            System.out.println("1. Park Vehicle");
            System.out.println("2. Display Vehicles");
            System.out.println("3. Search Vehicle");
            System.out.println("4. Remove Vehicle");
            System.out.println("5. Available Slots");
            System.out.println("6. Exit");

            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:

                    System.out.print("Registration Number: ");
                    String number = sc.nextLine().trim().toUpperCase();

                    System.out.print("Owner Name: ");
                    String owner = sc.nextLine();

                    System.out.print("Vehicle Type: ");
                    String type = sc.nextLine();

                    Vehicle v = new Vehicle(number, owner, type);

                    lot.parkVehicle(v);

                    break;

                case 2:
                    lot.displayVehicles();
                    break;

                case 3:

                    System.out.print("Enter registration number: ");
                    String search = sc.nextLine().trim().toUpperCase();

                    lot.searchVehicle(search);

                    break;

                case 4:

                    System.out.print("Enter registration number: ");
                    String remove = sc.nextLine().trim().toUpperCase();

                    lot.removeVehicle(remove);

                    break;

                case 5:
                    lot.availableSlots();
                    break;

                case 6:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);

        sc.close();
    }
}