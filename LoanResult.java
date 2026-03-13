package com.loaneligibility;

// ── LoanResult — holds the outcome of one loan check ─────────
// Every time we check eligibility, we return a LoanResult object
public class LoanResult {

    private String  loanType;       // "Personal Loan" or "Car Loan"
    private boolean approved;       // true = eligible, false = rejected
    private double  approvedAmount; // how much is approved (may differ from requested)
    private double  interestRate;   // annual interest rate in %
    private int     tenureMonths;   // repayment period in months
    private double  emiAmount;      // calculated monthly EMI
    private String  remarks;        // reason for approval or rejection

    // ── Constructor ───────────────────────────────────────────
    public LoanResult(String loanType, boolean approved, double approvedAmount,
                      double interestRate, int tenureMonths,
                      double emiAmount, String remarks) {
        this.loanType       = loanType;
        this.approved       = approved;
        this.approvedAmount = approvedAmount;
        this.interestRate   = interestRate;
        this.tenureMonths   = tenureMonths;
        this.emiAmount      = emiAmount;
        this.remarks        = remarks;
    }

    // ── Getters ───────────────────────────────────────────────
    public String  getLoanType()       { return loanType; }
    public boolean isApproved()        { return approved; }
    public double  getApprovedAmount() { return approvedAmount; }
    public double  getInterestRate()   { return interestRate; }
    public int     getTenureMonths()   { return tenureMonths; }
    public double  getEmiAmount()      { return emiAmount; }
    public String  getRemarks()        { return remarks; }

    // ── Display result neatly ─────────────────────────────────
    public void displayResult() {
        System.out.println("\n  ==========================================");
        System.out.println("   LOAN TYPE  : " + loanType);
        System.out.println("   STATUS     : " + (approved ? "APPROVED" : "REJECTED"));
        System.out.println("  ==========================================");

        if (approved) {
            System.out.println("   Approved Amount : Rs." + String.format("%,.0f", approvedAmount));
            System.out.println("   Interest Rate   : " + interestRate + "% per annum");
            System.out.println("   Tenure          : " + tenureMonths + " months ("
                               + (tenureMonths / 12) + " years)");
            System.out.println("   Monthly EMI     : Rs." + String.format("%,.0f", emiAmount));
        }

        System.out.println("   Remarks         : " + remarks);
        System.out.println("  ==========================================");
    }
}