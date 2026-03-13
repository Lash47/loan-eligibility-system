package com.loaneligibility;

// ── PersonalLoanChecker — Personal Loan Rules ─────────────────
//
// Extends LoanChecker and provides Personal Loan specific logic.
// Polymorphism: same checkEligibility() method name,
//               but completely different rules from CarLoanChecker.
//
public class PersonalLoanChecker extends LoanChecker {

    // ── Personal Loan Constants ───────────────────────────────
    private static final double MIN_INCOME         = 300000;  // Rs.3 lakh/year minimum
    private static final int    MIN_CREDIT_SCORE   = 650;     // minimum credit score
    private static final double MAX_LOAN_MULTIPLIER = 10;     // max = 10x annual income
    private static final int    DEFAULT_TENURE     = 60;      // 5 years (60 months)

    // ── RULE: Interest rate based on credit score ─────────────
    // Better credit score = lower interest rate (bank rewards good borrowers)
    @Override
    public double getInterestRate(int creditScore) {
        if (creditScore >= 750) return 10.5;   // Excellent — best rate
        if (creditScore >= 700) return 12.0;   // Good
        if (creditScore >= 650) return 14.5;   // Fair — higher risk
        return 18.0;                            // Poor — very high rate
    }

    // ── RULE: Max loan amount = 10x annual income ─────────────
    @Override
    public double getMaxLoanAmount(Applicant applicant) {
        return applicant.getAnnualIncome() * MAX_LOAN_MULTIPLIER;
    }

    // ── MAIN ELIGIBILITY CHECK ────────────────────────────────
    @Override
    public LoanResult checkEligibility(Applicant applicant) {
        printBanner("Personal Loan");

        // ── Step 1: Age check ─────────────────────────────────
        if (!isAgeValid(applicant.getAge())) {
            return new LoanResult("Personal Loan", false, 0, 0, 0, 0,
                    "Rejected: Age " + applicant.getAge() +
                    " not in range 21-60.");
        }
        System.out.println("  [PASS] Age check          : " + applicant.getAge() + " years");

        // ── Step 2: Minimum income check ──────────────────────
        if (applicant.getAnnualIncome() < MIN_INCOME) {
            return new LoanResult("Personal Loan", false, 0, 0, 0, 0,
                    "Rejected: Annual income Rs." +
                    String.format("%,.0f", applicant.getAnnualIncome()) +
                    " is below minimum Rs." +
                    String.format("%,.0f", MIN_INCOME));
        }
        System.out.println("  [PASS] Income check       : Rs." +
                String.format("%,.0f", applicant.getAnnualIncome()));

        // ── Step 3: Credit score check ────────────────────────
        if (applicant.getCreditScore() < MIN_CREDIT_SCORE) {
            return new LoanResult("Personal Loan", false, 0, 0, 0, 0,
                    "Rejected: Credit score " + applicant.getCreditScore() +
                    " (" + getCreditLabel(applicant.getCreditScore()) +
                    ") is below minimum " + MIN_CREDIT_SCORE);
        }
        System.out.println("  [PASS] Credit score check : " +
                applicant.getCreditScore() +
                " (" + getCreditLabel(applicant.getCreditScore()) + ")");

        // ── Step 4: Employment stability check ────────────────
        if (!isEmploymentStable(applicant)) {
            return new LoanResult("Personal Loan", false, 0, 0, 0, 0,
                    "Rejected: Employment less than 1 year. Need stable income.");
        }
        System.out.println("  [PASS] Employment check   : " +
                applicant.getEmploymentYears() + " years (" +
                applicant.getEmploymentType() + ")");

        // ── Step 5: Determine approved amount ─────────────────
        double maxAllowed  = getMaxLoanAmount(applicant);
        double approvedAmt = Math.min(applicant.getRequestedAmount(), maxAllowed);
        System.out.println("  [INFO] Max eligible amt   : Rs." +
                String.format("%,.0f", maxAllowed));

        // ── Step 6: Calculate EMI ─────────────────────────────
        double rate = getInterestRate(applicant.getCreditScore());
        double emi  = calculateEMI(approvedAmt, rate, DEFAULT_TENURE);

        // ── Step 7: EMI ratio check (FOIR) ───────────────────
        if (!isEMIRatioValid(applicant, emi)) {
            // Requested amount too high — try reducing to fit FOIR
            double maxEMI       = (applicant.getMonthlyIncome() * 0.50) - applicant.getExistingEMI();
            double reducedAmt   = calculateMaxPrincipal(maxEMI, rate, DEFAULT_TENURE);

            if (reducedAmt < 50000) {
                // Even a small loan won't fit — reject
                return new LoanResult("Personal Loan", false, 0, 0, 0, 0,
                        "Rejected: EMI obligations too high. " +
                        "Total EMI would exceed 50% of monthly income.");
            }

            // Approve reduced amount
            approvedAmt = reducedAmt;
            emi         = calculateEMI(approvedAmt, rate, DEFAULT_TENURE);
            System.out.println("  [WARN] Amount reduced to  : Rs." +
                    String.format("%,.0f", approvedAmt) +
                    " (FOIR limit applied)");
        }

        System.out.println("  [PASS] EMI ratio check    : EMI Rs." +
                String.format("%,.0f", emi) + " within 50% income limit");

        // ── All checks passed — APPROVED ──────────────────────
        String remark = "Approved at " + rate + "% p.a. | " +
                        "Credit: " + getCreditLabel(applicant.getCreditScore());
        if (approvedAmt < applicant.getRequestedAmount()) {
            remark += " | Amount reduced from Rs." +
                      String.format("%,.0f", applicant.getRequestedAmount()) +
                      " to Rs." + String.format("%,.0f", approvedAmt);
        }

        return new LoanResult("Personal Loan", true, approvedAmt,
                              rate, DEFAULT_TENURE, emi, remark);
    }

    // ── Reverse EMI formula: given EMI → find max principal ───
    // Used when we need to reduce the loan amount to fit FOIR
    private double calculateMaxPrincipal(double maxEMI, double annualRate, int months) {
        double r = annualRate / 12.0 / 100.0;
        double onePlusR_N = Math.pow(1 + r, months);
        double principal = maxEMI * (onePlusR_N - 1) / (r * onePlusR_N);
        return Math.floor(principal / 1000) * 1000; // round down to nearest 1000
    }
}