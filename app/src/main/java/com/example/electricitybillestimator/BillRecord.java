package com.example.electricitybillestimator;

public class BillRecord {
    private int id;
    private String month;
    private double units;
    private double totalCharges;
    private double rebatePercent;
    private double finalCost;

    public BillRecord(int id, String month, double units, double totalCharges, double rebatePercent, double finalCost) {
        this.id = id;
        this.month = month;
        this.units = units;
        this.totalCharges = totalCharges;
        this.rebatePercent = rebatePercent;
        this.finalCost = finalCost;
    }

    public int getId() { return id; }
    public String getMonth() { return month; }
    public double getUnits() { return units; }
    public double getTotalCharges() { return totalCharges; }
    public double getRebatePercent() { return rebatePercent; }
    public double getFinalCost() { return finalCost; }
}
