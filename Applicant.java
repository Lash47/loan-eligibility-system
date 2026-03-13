package com.loaneligibility;

// ── Applicant — stores all financial data about one person ────
// This is the MODEL class — pure data + getters/setters (Encapsulation)
public class Applicant {

    private int    id;
    private String name;
    private int    age;
    private double annualIncome;     // yearly salary in rupees
    private int    creditScore;      // 300 to 900 (higher = better)
    private double existingEMI;      // current monthly EMI obligations
    private String employmentType;   // "Salaried" or "Self-Employed"
    private int    employmentYears;  // how many years at current job
    private double requestedAmount;  // how much loan they want

    // ── Constructor ───────────────────────────────────────────
    public Applicant(int id, String name, int age, double annualIncome,
                     int creditScore, double existingEMI,
                     String employmentType, int employmentYears,
                     double requestedAmount) {
        this.id               = id;
        this.name             = name;
        this.age              = age;
        this.annualIncome     = annualIncome;
        this.creditScore      = creditScore;
        this.existingEMI      = existingEMI;
        this.employmentType   = employmentType;
        this.employmentYears  = employmentYears;
        this.requestedAmount  = requestedAmount;
    }

    // ── Getters ───────────────────────────────────────────────
    public int    getId()               { return id; }
    public String getName()             { return name; }
    public int    getAge()              { return age; }
    public double getAnnualIncome()     { return annualIncome; }
    public int    getCreditScore()      { return creditScore; }
    public double getExistingEMI()      { return existingEMI; }
    public String getEmploymentType()   { return employmentType; }
    public int    getEmploymentYears()  { return employmentYears; }
    public double getRequestedAmount()  { return requestedAmount; }

    // ── Monthly income helper — used by EMI ratio check ───────
    public double getMonthlyIncome() {
        return annualIncome / 12.0;
    }

    // ── Display applicant details neatly ──────────────────────
    public void displayProfile() {
        System.out.println("  ID               : " + id);
        System.out.println("  Name             : " + name);
        System.out.println("  Age              : " + age);
        System.out.println("  Annual Income    : Rs." + String.format("%,.0f", annualIncome));
        System.out.println("  Monthly Income   : Rs." + String.format("%,.0f", getMonthlyIncome()));
        System.out.println("  Credit Score     : " + creditScore + " / 900");
        System.out.println("  Existing EMI     : Rs." + String.format("%,.0f", existingEMI) + " / month");
        System.out.println("  Employment       : " + employmentType + " (" + employmentYears + " yrs)");
        System.out.println("  Requested Amount : Rs." + String.format("%,.0f", requestedAmount));
    }
}