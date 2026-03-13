package com.loaneligibility;

// ── CarLoanChecker — Car Loan Rules ───────────────────────────
//
// Car loans are SECURED (the car is collateral), so:
// - Lower interest rates than personal loans
// - Higher income requirement (car is a big purchase)
// - Stricter credit score requirement
// - Loan amount based on car value, not just income
//
public class CarLoanChecker extends LoanChecker {

    // ── Car Loan Constants ────────────────────────────────────
    private static final double MIN_INCOME         = 400000;  // Rs.4 lakh/year minimum
    private static final int    MIN_CREDIT_SCORE   = 700;     // stricter than personal loan
    private static final double MAX_LOAN_PERCENT   = 0.85;    // max 85% of car value
    private static final int    DEFAULT_TENURE     = 84;      // 7 years (84 months)
    private static final double MAX_INCOME_MULTIPLE = 3.0;    // max 3x annual income

    // ── RULE: Lower rates because car is collateral ───────────
    @Override
    public double getInterestRate(int creditScore) {
        if (creditScore >= 750) return 7.5;    // Excellent
        if (creditScore >= 700) return 8.5;    // Good
        if (creditScore >= 650) return 10.0;   // Fair
        return 12.5;                            // Poor
    }

    // ── RULE: Max loan = 85% of requested amount or 3x income ─
    @Override
    public double getMaxLoanAmount(Applicant applicant) {
        double byIncome   = applicant.getAnnualIncome() * MAX_INCOME_MULTIPLE;
        double byCarValue = applicant.getRequestedAmount() * MAX_LOAN_PERCENT;
        // return the smaller of the two limits
        return Math.min(byIncome, byCarValue);
    }

    // ── MAIN ELIGIBILITY CHECK ────────────────────────────────
    @Override
    public LoanResult checkEligibility(Applicant applicant) {
        printBanner("Car Loan");

        // ── Step 1: Age check ─────────────────────────────────
        if (!isAgeValid(applicant.getAge())) {
            return new LoanResult("Car Loan", false, 0, 0, 0, 0,
                    "Rejected: Age " + applicant.getAge() +
                    " not in range 21-60.");
        }
        System.out.println("  [PASS] Age check          : " + applicant.getAge() + " years");

        // ── Step 2: Minimum income check ──────────────────────
        if (applicant.getAnnualIncome() < MIN_INCOME) {
            return new LoanResult("Car Loan", false, 0, 0, 0, 0,
                    "Rejected: Annual income Rs." +
                    String.format("%,.0f", applicant.getAnnualIncome()) +
                    " is below car loan minimum Rs." +
                    String.format("%,.0f", MIN_INCOME));
        }
        System.out.println("  [PASS] Income check       : Rs." +
                String.format("%,.0f", applicant.getAnnualIncome()));

        // ── Step 3: Credit score check (stricter than personal) ─
        if (applicant.getCreditScore() < MIN_CREDIT_SCORE) {
            return new LoanResult("Car Loan", false, 0, 0, 0, 0,
                    "Rejected: Credit score " + applicant.getCreditScore() +
                    " (" + getCreditLabel(applicant.getCreditScore()) +
                    ") is below car loan minimum " + MIN_CREDIT_SCORE +
                    ". Try a Personal Loan instead.");
        }
        System.out.println("  [PASS] Credit score check : " +
                applicant.getCreditScore() +
                " (" + getCreditLabel(applicant.getCreditScore()) + ")");

        // ── Step 4: Employment check ───────────────────────────
        if (!isEmploymentStable(applicant)) {
            return new LoanResult("Car Loan", false, 0, 0, 0, 0,
                    "Rejected: Employment less than 1 year. Need stable income.");
        }
        System.out.println("  [PASS] Employment check   : " +
                applicant.getEmploymentYears() + " years (" +
                applicant.getEmploymentType() + ")");

        // ── Step 5: Self-employed extra check ─────────────────
        // Banks are more cautious with self-employed for car loans
        if (applicant.getEmploymentType().equals("Self-Employed") &&
            applicant.getEmploymentYears() < 2) {
            return new LoanResult("Car Loan", false, 0, 0, 0, 0,
                    "Rejected: Self-employed applicants need minimum 2 years in business.");
        }

        // ── Step 6: Determine approved amount ─────────────────
        double maxAllowed  = getMaxLoanAmount(applicant);
        double approvedAmt = Math.min(applicant.getRequestedAmount(), maxAllowed);
        System.out.println("  [INFO] Max eligible amt   : Rs." +
                String.format("%,.0f", maxAllowed));

        // ── Step 7: Calculate EMI ─────────────────────────────
        double rate = getInterestRate(applicant.getCreditScore());
        double emi  = calculateEMI(approvedAmt, rate, DEFAULT_TENURE);

        // ── Step 8: FOIR check ────────────────────────────────
        if (!isEMIRatioValid(applicant, emi)) {
            double maxEMI     = (applicant.getMonthlyIncome() * 0.50) - applicant.getExistingEMI();
            double reducedAmt = calculateMaxPrincipal(maxEMI, rate, DEFAULT_TENURE);

            if (reducedAmt < 100000) {
                return new LoanResult("Car Loan", false, 0, 0, 0, 0,
                        "Rejected: EMI obligations too high. " +
                        "Total EMI would exceed 50% of monthly income.");
            }

            approvedAmt = reducedAmt;
            emi         = calculateEMI(approvedAmt, rate, DEFAULT_TENURE);
            System.out.println("  [WARN] Amount reduced to  : Rs." +
                    String.format("%,.0f", approvedAmt) + " (FOIR limit applied)");
        }

        System.out.println("  [PASS] EMI ratio check    : EMI Rs." +
                String.format("%,.0f", emi) + " within 50% income limit");

        // ── APPROVED ──────────────────────────────────────────
        String remark = "Approved at " + rate + "% p.a. (secured rate) | " +
                        "Credit: " + getCreditLabel(applicant.getCreditScore());
        if (approvedAmt < applicant.getRequestedAmount()) {
            remark += " | Amount adjusted to Rs." + String.format("%,.0f", approvedAmt);
        }

        return new LoanResult("Car Loan", true, approvedAmt,
                              rate, DEFAULT_TENURE, emi, remark);
    }

    // ── Reverse EMI formula ───────────────────────────────────
    private double calculateMaxPrincipal(double maxEMI, double annualRate, int months) {
        double r = annualRate / 12.0 / 100.0;
        double onePlusR_N = Math.pow(1 + r, months);
        double principal = maxEMI * (onePlusR_N - 1) / (r * onePlusR_N);
        return Math.floor(principal / 1000) * 1000;
    }
}