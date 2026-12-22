package org.bashaer.bashaerfoundationcharity.model;

public abstract class Donation {
    protected double amount;
    protected String donorName;

    // Filled in only when the donation is read back from the database
    private int id;
    private String category;
    private String date;

    public Donation(double amount, String donorName) {
        this.amount = amount;
        this.donorName = donorName;
    }

    public abstract String getDonationType();
    public double getAmount() { return amount; }
    public String getDonorName() { return donorName; }
    public void setAmount(double amount) { this.amount = amount; }

    public void setRecordInfo(int id, String category, String date) {
        this.id = id;
        this.category = category;
        this.date = date;
    }
    public int getId() { return getBaseDonation().id; }
    public String getCategory() { return getBaseDonation().category; }
    public String getDate() { return getBaseDonation().date; }

    public Donation getBaseDonation() { return this; } // decorators return the wrapped donation
}