package com.loaneligibility;

// ── LoanChecker — ABSTRACT BASE CLASS (Abstraction + OOP) ────
//
// This is the "reusable system" mentioned in your resume.
// Every loan type (Personal, Car) extends this class and
// provides its own eligibility rules via checkEligibility().
//
// Common logic shared by ALL loan types lives here.
//
public abstract class LoanChecker {

    // ── Abstract method — subclass MUST implement ─────────────
    // Each loan type has different rules, so each implements this
    public abstract LoanResult checkEligibility(Applicant applicant);

    // ── Abstract method — each loan has different interest rate
    public abstract double getInterestRate(int creditScore);

    // ── Abstract method — each loan has different max amount ──
    public abstract double getMaxLoanAmount(Applicant applicant);

    // ── SHARED RULE 1: Age check — same for ALL loan types ────
    // Applicant must be between 21 and 60 years old
    protected boolean isAgeValid(int age) {
        return age >= 21 && age <= 60;
    }

    // ── SHARED RULE 2: EMI Ratio check ────────────────────────
    // Total EMI (existing + new) should NOT exceed 50% of monthly income
    // This is called FOIR — Fixed Obligation to Income Ratio
    protected boolean isEMIRatioValid(Applicant applicant, double newEMI) {
        double totalEMI      = applicant.getExistingEMI() + newEMI;
        double monthlyIncome = applicant.getMonthlyIncome();
        double foirRatio     = totalEMI / monthlyIncome;

        // FOIR must be <= 0.50 (50%)
        return foirRatio <= 0.50;
    }

    // ── SHARED RULE 3: Employment stability ───────────────────
    // Must be employed for at least 1 year
    protected boolean isEmploymentStable(Applicant applicant) {
        return applicant.getEmploymentYears() >= 1;
    }

    // ── SHARED UTILITY: Calculate EMI using standard formula ──
    //
    //         P * R * (1+R)^N
    //  EMI = -----------------
    //         (1+R)^N - 1
    //
    //  P = principal (loan amount)
    //  R = monthly interest rate (annual rate / 12 / 100)
    //  N = tenure in months
    //
    protected double calculateEMI(double principal, double annualRate, int months) {
        double monthlyRate = annualRate / 12.0 / 100.0;

        // Math.pow(base, exponent) = base ^ exponent
        double onePlusR_N = Math.pow(1 + monthlyRate, months);

        double emi = (principal * monthlyRate * onePlusR_N) / (onePlusR_N - 1);
        return Math.round(emi * 100.0) / 100.0; // round to 2 decimal places
    }

    // ── SHARED UTILITY: Credit score label ────────────────────
    protected String getCreditLabel(int score) {
        if (score >= 750) return "Excellent";
        if (score >= 700) return "Good";
        if (score >= 650) return "Fair";
        if (score >= 600) return "Poor";
        return                   "Very Poor";
    }

    // ── SHARED: Print the loan type banner ────────────────────
    protected void printBanner(String loanType) {
        System.out.println("\n  +------------------------------------------+");
        System.out.println("  |  Checking: " + loanType);
        System.out.println("  +------------------------------------------+");
    }
}