import java.io.PrintWriter;
import java.io.FileNotFoundException;
import java.io.File;
import java.util.Scanner;

public class GymBranch {
    private static final int MAX_MEMBERS = 15;

    private int branchId;
    private String branchName;
    private Member[] members;
    private int memberCount;
    private double totalRevenue;
    private int totalVisits;
    private int basicCount;
    private int standardCount;
    private int premiumCount;
    private int shortDurationCount;
    private int midDurationCount;
    private int longDurationCount;
    private int trainerCount;
    private int lockerCount;
    private double basicPrice = 29.99;
    private double standardPrice = 49.99;
    private double premiumPrice = 79.99;

    // creates a branch with an id, a name and an empty array for up to 15 members
    public GymBranch(int branchId, String branchName) {
        this.branchId = branchId;
        this.branchName = branchName;
        this.members = new Member[MAX_MEMBERS];
        this.memberCount = 0;
    }

    // getters for the branch's id, name, and member count
    public int getBranchId() {
        return branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public int getMemberCount() {
        return memberCount;
    }

    // return the last registered member's plan, or " if there are none"
    public String getLastPlan() {
        if (memberCount == 0) {
            return "";
        }
        return members[memberCount - 1].getPlanType();
    }

    // returns the last registered member's duration, or 0 if there are none
    public int getLastDuration() {
        if (memberCount == 0) {
            return 0;
        }
        return members[memberCount - 1].getDurationMonths();
    }
    // sets the plan prices form plan.txt, so new members use those prices
    public void setPlanPrices(double basic, double standard, double premium){
        basicPrice = basic;
        standardPrice = standard;
        premiumPrice = premium;
    }

    // checks if the branch is full (i.e., has reached the maximum number of
    // members)
    public boolean isFull() {
        return memberCount >= MAX_MEMBERS;
    }

    // returns true if a member with this id already exists in the branch, false
    // otherwise
    private boolean memberIdExists(int memberId) {
        for (int i = 0; i < memberCount; i++) {
            if (members[i].getMemberId() == memberId) {
                return true;
            }
        }
        return false;
    }

    // adds change to the count of the member's plan type (basic, standard, or
    // premium)
    private void updatePlanCount(String plan, int change) {
        if (plan.equalsIgnoreCase("basic")) {
            basicCount += change;
        } else if (plan.equalsIgnoreCase("standard")) {
            standardCount += change;
        } else {
            premiumCount += change;
        }
    }
    // returns the price for the given plan
    private double getPriceFor(String plan){
        if (plan.equalsIgnoreCase("basic")){
            return basicPrice;
        } else if (plan.equalsIgnoreCase("standard")){
            return standardPrice;
        } else {
            return premiumPrice;
        }
    }

    // adds change to the matching duration count (short, mid, or long) based on the
    // member's duration
    private void updateDurationCount(int duration, int change) {
        if (duration <= 3) {
            shortDurationCount += change;
        } else if (duration <= 6) {
            midDurationCount += change;
        } else {
            longDurationCount += change;
        }
    }

    // adds change to the trainer and locker counts if the member has a trainer or
    // locker
    private void updateAddOnCounts(int sessions, boolean hasLocker, int change) {
        if (sessions > 0) {
            trainerCount += change;
        }
        if (hasLocker) {
            lockerCount += change;
        }
    }

    // adds a new member to the branch and gives it a random ID if the ID is already
    // in use
    public int registerMember(int memberId, String name, String planType, int durationMonths, boolean hasTrainer,
            int trainerSessions, boolean hasLocker, double discount) {

        if (isFull()) {
            return -1; // branch is full
        }
        while (memberIdExists(memberId)) {
            memberId = (int) (Math.random() * 9000) + 1000; // generate a new random ID between 1000 and 9999
        }

        Member newMember = new Member(memberId, name, planType, durationMonths, hasTrainer, trainerSessions, hasLocker, getPriceFor(planType));
        if (discount > 0) {
            newMember.applyDiscount(discount);
        }
        members[memberCount] = newMember;
        memberCount++;
        totalRevenue += newMember.getTotalCost();
        updatePlanCount(planType, 1);
        updateDurationCount(durationMonths, 1);
        updateAddOnCounts(trainerSessions, hasLocker, 1);
        return memberId; // member registered, returns their final ID
    }

    // add one visit to the last registered member
    public boolean recordVisit() {
        if (memberCount == 0) {
            return false; // no members to record a visit for
        }
        members[memberCount - 1].addVisit(); // record a visit for the last registered member
        totalVisits++;
        return true;
    }

    // changes the last member's plan and duration, then updates the branch stats
    public boolean modifyLastRegistration(String newPlan, int newDuration) {
        if (memberCount == 0) {
            return false; // no members to modify
        }
        Member last = members[memberCount - 1];

        // 1. undo old stats
        totalRevenue -= last.getTotalCost();
        updatePlanCount(last.getPlanType(), -1);
        updateDurationCount(last.getDurationMonths(), -1);

        // 2. change the member
        last.setPlanType(newPlan, getPriceFor(newPlan));
        last.setDurationMonths(newDuration);

        // 3. update new stats
        totalRevenue += last.getTotalCost();
        updatePlanCount(newPlan, 1);
        updateDurationCount(newDuration, 1);
        return true;
    }

    // undoes the last member's stats and removes them from the array
    public boolean cancelLastRegistration() {
        if (memberCount == 0) {
            return false; // no members to cancel
        }
        Member last = members[memberCount - 1];
        // undo all their stats
        totalRevenue -= last.getTotalCost();
        totalVisits -= last.getVisitCount();
        updatePlanCount(last.getPlanType(), -1);
        updateDurationCount(last.getDurationMonths(), -1);
        updateAddOnCounts(last.getTrainerSessions(), last.hasLocker(), -1);

        // remove from the array
        members[memberCount - 1] = null;
        memberCount--;
        return true;
    }

    // returns a table of all members in this branch or a message if there are none
    public String getMemberTable() {
        if (memberCount == 0) {
            return "No members registered in this branch.";
        }
        String table = String.format("%-6s %-15s %-10s %-7s %-11s %s%n",
                "ID", "Name", "Plan", "Months", "Total", "Visits");

        for (int i = 0; i < memberCount; i++) {
            Member m = members[i];
            table += String.format("%-6d %-15s %-10s %-7d $%-10.2f %d%n",
                    m.getMemberId(), m.getName(), m.getPlanType(), m.getDurationMonths(), m.getTotalCost(),
                    m.getVisitCount());
        }
        return table;
    }

    // returns this branch's statistics as text
    public String getBranchSummary() {
        double average = 0;
        if (memberCount > 0) {
            average = totalRevenue / memberCount;
        }
        String s = "Branch " + branchId + " - " + branchName + "\n";
        s += "Total members: " + memberCount + "\n";
        s += String.format("Total revenue: $%.2f%n", totalRevenue);
        s += "Total visits: " + totalVisits + "\n";
        s += String.format("Average registration value: $%.2f%n", average);
        s += "Basic: " + basicCount + ", Standard: " + standardCount + ", Premium: " + premiumCount + "\n";
        s += "1-3 months: " + shortDurationCount + ", 4-6 months: " + midDurationCount + ", 7-12 months: "
                + longDurationCount + "\n";
        s += "Trainer: " + trainerCount + ", Locker: " + lockerCount + "\n";
        return s;
    }

    // returns the last registered member's details as text or a message if there
    // are none
    public String getLastMemberDetails() {
        if (memberCount == 0) {
            return "No members registered in this branch.";
        }
        Member last = members[memberCount - 1];

        String addOns = "None";
        if (last.getTrainerSessions() > 0 && last.hasLocker()) {
            addOns = last.getTrainerSessions() + " trainer session(s)/month, Locker";
        } else if (last.getTrainerSessions() > 0) {
            addOns = last.getTrainerSessions() + " trainer session(s)/month";
        } else if (last.hasLocker()) {
            addOns = "Locker";
        }
        String s = "Name: " + last.getName() + "\n";
        s += "Plan: " + last.getPlanType() + "\n";
        s += "Duration: " + last.getDurationMonths() + " month(s)\n";
        s += "Add-ons: " + addOns + "\n";
        s += String.format("Total cost: $%.2f%n", last.getTotalCost());
        s += "Visits: " + last.getVisitCount() + "\n";
        return s;
    }

    // writes the branch stats and all members to a file to return true if it worked
    public boolean saveToFile(String fileName) {
        try {
            PrintWriter out = new PrintWriter(fileName);
            
            out.println(branchId + "," + branchName + "," + String.format("%.2f", totalRevenue) + "," + memberCount + "," + totalVisits + ","
                    + basicCount + "," + standardCount + "," + premiumCount + "," + shortDurationCount + ","
                    + midDurationCount + "," + longDurationCount + "," + trainerCount + "," + lockerCount);

            for (int i = 0; i < memberCount; i++) {
                Member m = members[i];
                out.println(m.getMemberId() + "," + m.getName() + "," + m.getPlanType() + "," + m.getDurationMonths()
                        + "," + m.hasTrainer() + "," + m.getTrainerSessions() + "," + m.hasLocker() + ","
                        + String.format("%.2f", m.getAddOnsCost()) + "," + String.format("%.2f", m.getSubtotal()) + "," + String.format("%.2f", m.getTax()) + "," + String.format("%.2f", m.getTotalCost()) + ","
                        + m.getVisitCount());
            }
            out.close();
            return true;
        } catch (FileNotFoundException e) {
            return false;
        }
    }

    // reads a saved file back into this branch, returns false if the file is
    // missing or invalid
    public boolean loadFromFile(String fileName) {
        try {
            Scanner in = new Scanner(new File(fileName));

            // line 1: branch stats
            String[] s = in.nextLine().split(",");
            branchId = Integer.parseInt(s[0].trim());
            branchName = s[1].trim();
            totalRevenue = Double.parseDouble(s[2].trim());
            // s[3] is totalMembers - we count members as we load them instead
            totalVisits = Integer.parseInt(s[4].trim());
            basicCount = Integer.parseInt(s[5].trim());
            standardCount = Integer.parseInt(s[6].trim());
            premiumCount = Integer.parseInt(s[7].trim());
            shortDurationCount = Integer.parseInt(s[8].trim());
            midDurationCount = Integer.parseInt(s[9].trim());
            longDurationCount = Integer.parseInt(s[10].trim());
            trainerCount = Integer.parseInt(s[11].trim());
            lockerCount = Integer.parseInt(s[12].trim());

            // line 2:one member per line
            members = new Member[MAX_MEMBERS];
            memberCount = 0;

            while (in.hasNextLine() && memberCount < MAX_MEMBERS) {
                String line = in.nextLine();
                if (!line.trim().isEmpty()) {
                    String[] m = line.split(",");
                    Member member = new Member(
                            Integer.parseInt(m[0].trim()),
                            m[1].trim(),
                            m[2].trim(),
                            Integer.parseInt(m[3].trim()),
                            Boolean.parseBoolean(m[4].trim()),
                            Integer.parseInt(m[5].trim()),
                            Boolean.parseBoolean(m[6].trim()),
                            getPriceFor(m[2].trim()));
                    member.setVisitCount(Integer.parseInt(m[11].trim()));
                    member.setCosts(Double.parseDouble(m[7].trim()), Double.parseDouble(m[8].trim()),
                            Double.parseDouble(m[9].trim()), Double.parseDouble(m[10].trim()));
                    members[memberCount] = member;
                    memberCount++;
                }
            }
            in.close();
            return true;
        } catch (FileNotFoundException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
