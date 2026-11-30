
package com.example.watt2k;

public class Bill {

    private final int id;
    private final String month;
    private final int units;
    private final int rebate;
    private final double totalCharges;
    private final double finalCost;

    // Constructor
    public Bill(int id,
                String month,
                int units,
                int rebate,
                double totalCharges,
                double finalCost) {

        this.id = id;
        this.month = month;
        this.units = units;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    // Getter methods
    public int getId() {
        return id;
    }

    public String getMonth() {
        return month;
    }

    public int getUnits() {
        return units;
    }

    public int getRebate() {
        return rebate;
    }

    public double getTotalCharges() {
        return totalCharges;
    }

    public double getFinalCost() {
        return finalCost;
    }
}
