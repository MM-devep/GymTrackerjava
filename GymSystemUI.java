import java.util.Scanner;
import java.util.InputMismatchException;
import java.io.File;
import java.io.FileNotFoundException;

public class GymSystemUI {
    private Scanner scanner;
    private GymBranch[] branches;
    private int branchCount = 0;
    private GymBranch activeBranch = null;
    private String[] planName;
    private double[] planPrice;
    private String[] planFeatures;
    private static final double GST_RATE = 0.10;
    private static final double PERSONAL_TRAINER_PRICE = 25.00;
    private static final double LOCKER_PRICE = 10.00;

    public GymSystemUI() {
        scanner = new Scanner(System.in);
        branches = new GymBranch[3]; // maximum of 3 branches
        planName = new String[3];
        planPrice = new double[3];
        planFeatures = new String[3];
        loadPlans();
    }

    public void displayMenu() {
        System.out.println("\n--- Gym Systems Menu ---");
        if (activeBranch != null) {
            System.out
                    .println("Active Branch: " + activeBranch.getBranchName() + " - ID: " + activeBranch.getBranchId());
        }
        System.out.println("1. Manage Branches");
        System.out.println("2. View Membership Plans");
        System.out.println("3. Register Member");
        System.out.println("4. Record a Gym Visit");
        System.out.println("5. View Member Summary");
        System.out.println("6. Compare Plans");
        System.out.println("7. Simulate Promotional Offers");
        System.out.println("8. Modify Last Registration");
        System.out.println("9. Cancel Last Registration");
        System.out.println("10. View All Registered Members");
        System.out.println("11. Save Branch Data");
        System.out.println("12. Load Branch Data");
        System.out.println("13. Exit");
    }

    public void run() {
        if (branchCount == 0) {
            System.out.println("No branches available. Creating new branch now.");
            addBranch();
        }

        int choice = -1;
        while (choice != 13) {
            displayMenu();
            choice = readInt("Choice: ", 1, 13);
            switch (choice) {
                case 1:
                    manageBranches();
                    break;
                case 2:
                    viewMembershipPlans();
                    break;
                case 3:
                    registerMember();
                    break;
                case 4:
                    recordVisit();
                    break;
                case 5:
                    viewMemberSummary();
                    break;
                case 6:
                    comparePlans();
                    break;
                case 7:
                    simulatePromotions();
                    break;
                case 8:
                    modifyLastRegistration();
                    break;
                case 9:
                    cancelLastRegistration();
                    break;
                case 10:
                    viewAllMembers();
                    break;
                case 11:
                    saveBranchData();
                    break;
                case 12:
                    loadBranchData();
                    break;
                case 13:
                    System.out.println("Exiting the Gym System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }
    }

    private void divider() {
        System.out.println("=".repeat(55));
    }

    public void addBranch() { // method to add a new gym branch
        if (branchCount >= branches.length) {
            System.out.println("Cannot add more branches. Maximum limit reached.");
            return;
        }

        int branchId = readInt("Enter Branch ID: ", 1, 999);

        if (branchIdExists(branchId)) { // Check if the branch ID already exists    
            do {
                branchId = (int) (Math.random() * 900) + 100; // Generate a random ID between 100 and 999
            } while (branchIdExists(branchId));
            System.out.println("That ID already exists. A new ID has been generated: " + branchId);
        }
        String branchName = "";
        while (branchName.isEmpty()) {
            System.out.print("Enter Branch Name: ");
            branchName = scanner.nextLine().trim();
            if (branchName.isEmpty()) {
                System.out.println("Fill this part with name");
            }
        }

        branches[branchCount] = new GymBranch(branchId, branchName);
        branches[branchCount].setPlanPrices(getPlanPrice("Basic"), getPlanPrice("Standard"), getPlanPrice("Premium"));

        if (activeBranch == null) {
            activeBranch = branches[branchCount];
        }

        branchCount++;
        System.out.println("Branch created successfully.");
    }

    private boolean branchIdExists(int branchId) {
        for (int i = 0; i < branchCount; i++) {
            if (branches[i].getBranchId() == branchId) {
                return true;
            }
        }
        return false;
    }

    public void viewBranches() { // method to view all gym branches
        if (branchCount == 0) {
            System.out.println("No branches to display.");
            return;
        }

        System.out.println("\n === List of Branches ===");
        for (int i = 0; i < branchCount; i++) {
            System.out.println(branches[i].getBranchId() + ": " + branches[i].getBranchName() + " (Members: "
                    + branches[i].getMemberCount() + ")");
        }
    }

    private int readInt(String prompt, int min, int max) { // method to read an integer input from the user with           
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine();
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + " ");
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine();
            }
        }
    }

    private boolean readYesNo(String prompt) { // method to read a yes/no input from the user
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y"))
                return true;
            if (input.equals("n"))
                return false;
            System.out.println("Invalid input. Please enter 'y' or 'n'.");
        }

    }

    private String readPlan(String prompt) { // method to read a membership plan input from the user
        while (true) {
            System.out.print(prompt);
            String plan = scanner.nextLine().trim();

            if (plan.equalsIgnoreCase("basic") || plan.equalsIgnoreCase("standard")
                    || plan.equalsIgnoreCase("premium")) {
                return plan.substring(0, 1).toUpperCase() + plan.substring(1).toLowerCase();
            }
            System.out.println("Invalid plan. Please enter basic, standard or premium.");
        }
    }

    private GymBranch switchBranch() { // method to switch the active gym branch
        if (branchCount == 0) {
            System.out.println("No Branches yet. Please add a branch first.");
            return null;
        }

        viewBranches();
        int branchId = readInt("Enter Branch ID: ", 1, 999);

        for (int i = 0; i < branchCount; i++) {
            if (branches[i].getBranchId() == branchId) {
                activeBranch = branches[i];
                System.out.println("Branch " + activeBranch.getBranchName() + " selected.");
                return activeBranch;
            }
        }

        System.out.println("Branch not found.");
        return null;
    }

    private void registerMember() { // method to register a new member in the active gym branch
        if (activeBranch == null) {
            System.out.println("No active branch selected. Please select a branch first.");
            return;
        }
        if (activeBranch.isFull()) {
            System.out.println("This branch is full. Cannot register new members.");
            return;
        }

        int memberId = readInt("Enter Member ID: ", 1, 9999);
        String memberName = "";
        while (memberName.isEmpty()) {
            System.out.print("Enter Member Name: ");
            memberName = scanner.nextLine().trim();
            if (memberName.isEmpty()) {
                System.out.println("Name Cannot Be Empty");
            }

        }

        String plan = readPlan("Enter membership plan (Basic, Standard, Premium): ");

        int duration = readInt("Enter Membership Duration (1-12 months): ", 1, 12);

        int sessions = 0;
        boolean hasTrainer = false;
        boolean hasLocker = false;

        if (readYesNo("Would you like to add any extras?")) {
            if (readYesNo("Do you want a personal trainer?")) {
                hasTrainer = true;
                sessions = readInt("How many sessions per month? (1-4): ", 1, 4);
            }
            if (readYesNo("Do you want a locker?")) {
                hasLocker = true;
            }
        }

        int finalId = activeBranch.registerMember(memberId, memberName, plan, duration, hasTrainer, sessions, hasLocker,
                0);

        if (finalId == -1) {
            System.out.println("Branch is full. Cannot register new members.");
        } else {
            if (finalId != memberId) {
                System.out.println("That ID already exists. A new ID has been generated: " + finalId);
            } else {
                System.out.println("Member registered successfully with ID: " + finalId);
            }
            System.out.println(activeBranch.getLastMemberDetails());
        }

    }

    private void recordVisit() { // Method to record a gym visit to a activeBranch
        if (activeBranch.recordVisit()) {
            System.out.println("Visit recorded successfully.");
        } else {
            System.out.println("There are no members registered in this branch to record a visit.");
        }
    }

    private void cancelLastRegistration() { // Method to cancel the last member registration
        if (activeBranch.cancelLastRegistration()) {
            System.out.println("Last registration cancelled successfully.");
        } else {
            System.out.println("No registrations to cancel.");
        }
    }

    private void viewAllMembers() {
        System.out.println(activeBranch.getMemberTable());
    }

    private void manageBranches() { // Method to manage activeBranch
        int choice = 0;
        while (choice != 4) {
            System.out.println("\n--- Manage Branches ---");
            System.out.println("1. Add Branch");
            System.out.println("2. View Branches");
            System.out.println("3. Switch Branch");
            System.out.println("4. Back to Main Menu");
            choice = readInt("Enter your choice: ", 1, 4);

            switch (choice) {
                case 1:
                    addBranch();
                    break;
                case 2:
                    viewBranches();
                    break;
                case 3:
                    switchBranch();
                    break;
                case 4:
                    System.out.println("Returning to main menu.");
                    break;
            }
        }
    }

    private void viewMemberSummary() { // view summary of members with activeBranch check
        for (int i = 0; i < branchCount; i++) {
            System.out.println("\n----------------------------------------");
            System.out.println(branches[i].getBranchSummary());
        }
        System.out.println("\n--- Last Member Registered ---");
        System.out.println(activeBranch.getLastMemberDetails());
    }

    private void modifyLastRegistration() {
        System.out.println("Modifying last registration for branch: " + activeBranch.getBranchName());

        if (activeBranch.getMemberCount() == 0) {
            System.out.println("No members registered in this branch.");
            return;
        } else {
            System.out.println("Current details of the last registered member:");
            System.out.println(activeBranch.getLastMemberDetails());
        }

        String newPlan = activeBranch.getLastPlan();
        int newDuration = activeBranch.getLastDuration();

        if (readYesNo("Change plan?")) {
            newPlan = readPlan("Enter new membership plan (basic/standard/premium): ");
            while (newPlan.equalsIgnoreCase(activeBranch.getLastPlan())) {
                if (readYesNo("Keep current plan?")) {
                    break;
                }
                newPlan = readPlan("Enter new membership plan (basic/standard/premium): ");
            }
        }

        if (readYesNo("Change duration?")) {
            newDuration = readInt("Enter New Membership Duration: ", 1, 12);
        }

        if (activeBranch.modifyLastRegistration(newPlan, newDuration)) {
            System.out.println("Registration updated.");
            System.out.println(activeBranch.getLastMemberDetails());
        } else {
            System.out.println("Error, please try again.");
        }
    }

    private void saveBranchData() { // Method to save the branch made along with a branchId and and branchName
        System.out.print("Enter file name: ");
        String fileName = scanner.nextLine();

        if (activeBranch.saveToFile(fileName)) {
            System.out.println("Branch data saved to " + fileName);
        } else {
            System.out.println("Error could not save to " + fileName);
        }
    }

    private void loadBranchData() { // load branch data that was saved
        System.out.print("Enter file name: ");
        String fileName = scanner.nextLine();

        if (activeBranch.loadFromFile(fileName)) {
            System.out.println("Loaded from " + fileName + "\n" + activeBranch.getBranchSummary());
        } else {
            System.out.println("Error could not load from " + fileName);
        }
    }

    private void loadPlans() { // Method to load membership plans along with failsafe for errors
        planName[0] = "Basic";      planPrice[0] = 29.99;   planFeatures[0] = "Gym floor access only";
        planName[1] = "Standard";   planPrice[1] = 49.99;   planFeatures[1] = "Gym Floor + Group Classes";
        planName[2] = "Premium";   planPrice[2] = 79.99;   planFeatures[2] = "Gym floor + Classes + pool + sauna";
        try {
            Scanner fileScanner = new Scanner(new File("plans.txt"));
            int i = 0;
            while (fileScanner.hasNextLine() && i < 3) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");

                String name = parts[0].trim();
                double price = Double.parseDouble(parts[1].trim());
                String features = parts[2].trim();

                planName[i] = name;
                planPrice[i] = price;
                planFeatures[i] = features;
                i++;
            }
            fileScanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("plans.txt not found, Using default plans.");
        } catch (Exception e) {
            System.out.println("plans.txt has an error, Using default plans.");
        }
    }

    private void viewMembershipPlans() { // Method to view membership plans
        divider();
        System.out.printf("%-12s %-14s %s%n", "Plan", "Monthly Price", "Includes");

        for (int i = 0; i < 3; i++) {
            System.out.printf("%-12s $%-13.2f %s%n", planName[i], planPrice[i], planFeatures[i]);
        }

        divider();
        System.out.printf("%-26s %s%n", "Add-On", "Price");
        System.out.printf("%-26s %s%n", "Personal Trainer Session", "$25.00 per session/month");
        System.out.printf("%-26s %s%n", "Locker Rental", "$10.00 per month");
        divider();
    }

    private double getPlanPrice(String plan) {
        for (int i = 0; i < 3; i++) {
            if (planName[i].equalsIgnoreCase(plan)) {
                return planPrice[i];
            }
        }
        return -1;
    }

    private void comparePlans() { // Method to compare plans + different duration + add ons
        divider();
        System.out.println("Comparing plans..");
        String plan1 = readPlan("Enter first plan (basic/standard/premium): ");
        String plan2 = readPlan("Enter second plan (basic/standard/premium): ");

        double price1 = getPlanPrice(plan1);
        double price2 = getPlanPrice(plan2);

        if (price1 == -1 || price2 == -1) {
            System.out.println("Invalid plan entered. Please try again.");
            return;
        }

        if (plan1.equalsIgnoreCase(plan2)) {
            System.out.println("Please choose two different plans.");
            return;
        }

        int duration = readInt("Enter duration in months (1-12): ", 1, 12);

        double total1 = price1 * duration * (1 + GST_RATE);
        double total2 = price2 * duration * (1 + GST_RATE);

        System.out.printf("%-10s $%.2f%n", plan1, total1);
        System.out.printf("%-10s $%.2f%n", plan2, total2);

        if (total1 < total2) {
            System.out.println(plan1 + " is cheaper.");
        } else if (total2 < total1) {
            System.out.println(plan2 + " is cheaper.");
        } else {
            System.out.println("Both costs the same.");
        }

        divider();
    }

    private void simulatePromotions() { // Method to simulate promotions along with total costs with discounts

        if (activeBranch == null) {
            System.out.println("No active branch selected. Please select a branch first.");
            return;
        }
        if (activeBranch.isFull()) {
            System.out.println("This branch is full. Cannot register new members.");
            return;
        }

        int sessions = 0;
        boolean hasTrainer = false;
        boolean hasLocker = false;
        double personalTrainerCost = 0.0;
        double lockerCost = 0.0;

        System.out.println("Simulating promotions...");

        divider();
        int memberId = readInt("Enter Member ID: ", 1, 9999);
        String memberName = "";
        while (memberName.isEmpty()) {
            System.out.print("Enter member name: ");
            memberName = scanner.nextLine().trim();
            if (memberName.isEmpty()) {
                System.out.println("Name Cannot Be Empty"); 
            }
        }
        String plan = readPlan("Enter membership plan (basic/standard/premium): ");
        double planPrice = getPlanPrice(plan);
        int duration = readInt("Enter duration in months (1-12): ", 1, 12);

        if (readYesNo("Do you want any extras?")) {

            if (readYesNo("Do you want to add personal trainer sessions?")) {
                hasTrainer = true;
                sessions = readInt("How many sessions per month? (1-4): ", 1, 4);
                personalTrainerCost = sessions * PERSONAL_TRAINER_PRICE;
            }

            if (readYesNo("Do you want to add Locker Rental?")) {
                hasLocker = true;
                lockerCost = LOCKER_PRICE;
            }
        }

        double monthlyCost = planPrice + personalTrainerCost + lockerCost;
        double subtotal = monthlyCost * duration;

        // Pick a random offer: 1, 2 or 3
        int offer = (int) (Math.random() * 3) + 1;
        String offerName = "";
        String offerNote = "";
        double discount = 0.0;

        if (offer == 1) {
            offerName = "First Month Free";
            if (duration >= 2) {
                discount = planPrice;
            } else {
                offerNote = "Not applied (needs duration of 2+ months).";
            }
        } else if (offer == 2) {
            offerName = "20% Off Total";
            discount = subtotal * 0.20;
        } else {
            offerName = "Free Locker for 3 Months";
            if (lockerCost > 0) {
                int freeMonths = Math.min(3, duration);
                discount = lockerCost * freeMonths;
            } else {
                offerNote = "Not applied (no locker rental added).";
            }
        } 

        int finalId = activeBranch.registerMember(memberId, memberName, plan, duration, hasTrainer, sessions, hasLocker, discount);

        divider();
        System.out.println("MEMBERSHIP REGISTRATION RECEIPT");
        divider();
        System.out.println("Promotion selected: " + offerName);
        if (!offerNote.isEmpty()) {
            System.out.println(offerNote);
        }
        System.out.printf("Discount: -$%.2f%n", discount);
        if (finalId == -1) {
            System.out.println("Branch is full. Cannot register new members.");
        } else {
            if (finalId != memberId) {
                System.out.println("That ID already exists. A new ID has been generated: " + finalId);
            } else {
                System.out.println("Member registered successfully with ID: " + finalId);
            }
            System.out.println(activeBranch.getLastMemberDetails());
        }
        divider();
    }

    public static void main(String[] args) {
        GymSystemUI ui = new GymSystemUI();
        ui.run();
    }

}
