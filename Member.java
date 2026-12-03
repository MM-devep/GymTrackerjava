public class Member {
    private static final double PERSONAL_TRAINER_PRICE = 25.00;
    private static final double LOCKER_PRICE = 10.00;
    private static final double GST_RATE = 0.10;

    private int memberId;
    private String name;
    private String planType;
    private double planPrice;
    private int durationMonths;
    private boolean hasTrainer;
    private int trainerSessions;
    private boolean hasLocker;
    private double addOnsCost;
    private double subtotal;
    private double tax;
    private double totalCost;
    private int visitCount;

    // creates a member with their details and works out their costs
    public Member(int memberId, String name, String planType, int durationMonths, boolean hasTrainer,
            int trainerSession, boolean hasLocker, double planPrice) {
        this.memberId = memberId;
        this.name = name;
        this.planType = planType;
        this.durationMonths = durationMonths;
        this.hasTrainer = hasTrainer;
        this.trainerSessions = trainerSession;
        this.hasLocker = hasLocker;
        this.planPrice = planPrice;
        calculateCosts();
        this.visitCount = 0;
    }

    // getters for the member with their details and costs
    public int getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getPlanType() {
        return planType;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public boolean hasTrainer() {
        return hasTrainer;
    }

    public int getTrainerSessions() {
        return trainerSessions;
    }

    public boolean hasLocker() {
        return hasLocker;
    }

    public double getAddOnsCost() {
        return addOnsCost;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getTax() {
        return tax;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public int getVisitCount() {
        return visitCount;
    }

    // adds one visit to this member
    public void addVisit() {
        visitCount++;
    }

    // works out the add-ons, subtotal, tax and total cost
    private void calculateCosts() {
        this.addOnsCost = 0;
        if (hasTrainer) {
            this.addOnsCost += trainerSessions * PERSONAL_TRAINER_PRICE;
        }
        if (hasLocker) {
            this.addOnsCost += LOCKER_PRICE;
        }
        this.subtotal = (planPrice + addOnsCost) * durationMonths;
        this.tax = subtotal * GST_RATE;
        this.totalCost = subtotal + tax;
    }

    // changes the plan and its price, then updates the cost
    public void setPlanType(String planType, double planPrice) {
        this.planType = planType;
        this.planPrice = planPrice;
        calculateCosts();
    }

    // recalculates the cost and change the duration
    public void setDurationMonths(int durationMonths) {
        this.durationMonths = durationMonths;
        calculateCosts();
    }

    // set the visit count, used when loading member from a file
    public void setVisitCount(int visitCount) {
        this.visitCount = visitCount;
    }

    // takes a promo discount off the subtotal and recalculates tax and total
    public void applyDiscount(double discount) {
        this.subtotal -= discount;
        this.tax = subtotal * GST_RATE;
        this.totalCost = subtotal + tax;
    }

    // puts back saved costs when loading, so the promo discount are kept
    public void setCosts(double addOnsCost, double subtotal, double tax, double totalCost) {
        this.addOnsCost = addOnsCost;
        this.subtotal = subtotal;
        this.tax = tax;
        this.totalCost = totalCost;
    }

}