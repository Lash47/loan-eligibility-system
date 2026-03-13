package com.loaneligibility;


import java.util.Scanner;

// ── LoanApp — Console Entry Point ─────────────────────────────
public class LoanApp {

    static Scanner           scanner       = new Scanner(System.in);
    static PersonalLoanChecker personalChecker = new PersonalLoanChecker();
    static CarLoanChecker      carChecker      = new CarLoanChecker();
    static int                 applicantIdCounter = 1;

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║       LOAN ELIGIBILITY SYSTEM  v1.0          ║");
        System.out.println("║       Built by Ashish Kommula                ║");
        System.out.println("║       Core Java + OOP                        ║");
        System.out.println("╚══════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1: checkPersonalLoan();      break;
                case 2: checkCarLoan();           break;
                case 3: checkBothLoans();         break;
                case 4: runBatchDemo();           break;
                case 5: showHowItWorks();         break;
                case 6:
                    running = false;
                    System.out.println("\n  Thank you for using Loan Eligibility System. Goodbye!");
                    break;
                default:
                    System.out.println("  Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    // ── MENU ─────────────────────────────────────────────────
    static void printMenu() {
        System.out.println("\n╔════════════════════════════════╗");
        System.out.println("║           MAIN MENU            ║");
        System.out.println("╠════════════════════════════════╣");
        System.out.println("║  1. Check Personal Loan        ║");
        System.out.println("║  2. Check Car Loan             ║");
        System.out.println("║  3. Check Both Loans           ║");
        System.out.println("║  4. Run Demo (Sample Data)     ║");
        System.out.println("║  5. How Eligibility Works      ║");
        System.out.println("║  6. Exit                       ║");
        System.out.println("╚════════════════════════════════╝");
    }

    // ── 1. CHECK PERSONAL LOAN ────────────────────────────────
    static void checkPersonalLoan() {
        System.out.println("\n===== PERSONAL LOAN ELIGIBILITY CHECK =====");
        Applicant applicant = collectApplicantData();
        System.out.println("\n  --- Applicant Profile ---");
        applicant.displayProfile();
        LoanResult result = personalChecker.checkEligibility(applicant);
        result.displayResult();
    }

    // ── 2. CHECK CAR LOAN ─────────────────────────────────────
    static void checkCarLoan() {
        System.out.println("\n===== CAR LOAN ELIGIBILITY CHECK =====");
        Applicant applicant = collectApplicantData();
        System.out.println("\n  --- Applicant Profile ---");
        applicant.displayProfile();
        LoanResult result = carChecker.checkEligibility(applicant);
        result.displayResult();
    }

    // ── 3. CHECK BOTH LOANS ───────────────────────────────────
    static void checkBothLoans() {
        System.out.println("\n===== CHECK BOTH LOAN TYPES =====");
        Applicant applicant = collectApplicantData();

        System.out.println("\n  --- Applicant Profile ---");
        applicant.displayProfile();

        // Check Personal Loan
        LoanResult personalResult = personalChecker.checkEligibility(applicant);
        personalResult.displayResult();

        // Check Car Loan
        LoanResult carResult = carChecker.checkEligibility(applicant);
        carResult.displayResult();

        // Summary comparison
        System.out.println("\n  ===== SUMMARY =====");
        System.out.println("  Personal Loan : " + (personalResult.isApproved() ?
                "APPROVED - Rs." + String.format("%,.0f", personalResult.getApprovedAmount()) +
                " @ " + personalResult.getInterestRate() + "%" : "REJECTED"));
        System.out.println("  Car Loan      : " + (carResult.isApproved() ?
                "APPROVED - Rs." + String.format("%,.0f", carResult.getApprovedAmount()) +
                " @ " + carResult.getInterestRate() + "%" : "REJECTED"));
    }

    // ── 4. BATCH DEMO — shows system with 5 sample applicants ──
    static void runBatchDemo() {
        System.out.println("\n===== BATCH DEMO — 5 SAMPLE APPLICANTS =====");
        System.out.println("  Processing financial data for 5 applicants...");

        // id, name, age, income, creditScore, existingEMI, empType, empYears, requestedAmt
        Applicant[] applicants = {
            new Applicant(1, "Rahul Sharma",  29, 800000, 780, 5000,  "Salaried",      3, 500000),
            new Applicant(2, "Priya Patel",   26, 450000, 660, 0,     "Salaried",      2, 300000),
            new Applicant(3, "Arun Kumar",    35, 1200000,820, 15000, "Self-Employed",  5, 800000),
            new Applicant(4, "Sneha Reddy",   22, 280000, 590, 0,     "Salaried",      1, 200000),
            new Applicant(5, "Mohammed Asif", 31, 600000, 715, 8000,  "Salaried",      4, 450000)
        };

        System.out.println("\n  " + String.format("%-5s %-20s %-10s %-8s %-16s %-16s",
                "ID", "Name", "Income", "Score", "Personal Loan", "Car Loan"));
        System.out.println("  " + "-".repeat(80));

        for (Applicant a : applicants) {
            LoanResult pr = personalChecker.checkEligibility(a);
            LoanResult cr = carChecker.checkEligibility(a);

            String personalStatus = pr.isApproved()
                ? "APPROVED Rs." + String.format("%,.0f", pr.getApprovedAmount())
                : "REJECTED";

            String carStatus = cr.isApproved()
                ? "APPROVED Rs." + String.format("%,.0f", cr.getApprovedAmount())
                : "REJECTED";

            System.out.println("  " + String.format("%-5d %-20s %-10s %-8d %-22s %-22s",
                    a.getId(),
                    a.getName(),
                    "Rs." + String.format("%,.0f", a.getAnnualIncome()),
                    a.getCreditScore(),
                    personalStatus,
                    carStatus));
        }

        System.out.println("\n  --- Detailed Report for Top Applicant (Rahul Sharma) ---");
        LoanResult best = personalChecker.checkEligibility(applicants[0]);
        best.displayResult();
    }

    // ── 5. HOW IT WORKS ───────────────────────────────────────
    static void showHowItWorks() {
        System.out.println("\n===== HOW THE ELIGIBILITY ENGINE WORKS =====");
        System.out.println();
        System.out.println("  PERSONAL LOAN RULES:");
        System.out.println("  ├── Age            : 21 to 60 years");
        System.out.println("  ├── Min Income     : Rs.3,00,000 per year");
        System.out.println("  ├── Credit Score   : Minimum 650");
        System.out.println("  ├── Employment     : Minimum 1 year");
        System.out.println("  ├── FOIR           : Total EMI <= 50% of monthly income");
        System.out.println("  └── Max Amount     : 10x annual income");
        System.out.println();
        System.out.println("  CAR LOAN RULES:");
        System.out.println("  ├── Age            : 21 to 60 years");
        System.out.println("  ├── Min Income     : Rs.4,00,000 per year (higher)");
        System.out.println("  ├── Credit Score   : Minimum 700 (stricter)");
        System.out.println("  ├── Employment     : Minimum 1 year (2 yrs if Self-Employed)");
        System.out.println("  ├── FOIR           : Total EMI <= 50% of monthly income");
        System.out.println("  └── Max Amount     : 85% of car value OR 3x annual income");
        System.out.println();
        System.out.println("  INTEREST RATES:");
        System.out.println("  ┌─────────────────┬──────────────────┬────────────────┐");
        System.out.println("  │  Credit Score   │  Personal Loan   │   Car Loan     │");
        System.out.println("  ├─────────────────┼──────────────────┼────────────────┤");
        System.out.println("  │  750+ Excellent │    10.5% p.a.    │   7.5% p.a.    │");
        System.out.println("  │  700-749 Good   │    12.0% p.a.    │   8.5% p.a.    │");
        System.out.println("  │  650-699 Fair   │    14.5% p.a.    │  10.0% p.a.    │");
        System.out.println("  │  Below 650 Poor │    18.0% p.a.    │  12.5% p.a.    │");
        System.out.println("  └─────────────────┴──────────────────┴────────────────┘");
        System.out.println();
        System.out.println("  EMI FORMULA:");
        System.out.println("         P x R x (1+R)^N");
        System.out.println("  EMI = --------------------");
        System.out.println("           (1+R)^N - 1");
        System.out.println();
        System.out.println("  P = Principal  R = Monthly Rate  N = Tenure (months)");
    }

    // ── COLLECT APPLICANT DATA FROM USER ──────────────────────
    static Applicant collectApplicantData() {
        System.out.println();

        System.out.print("  Name                     : ");
        String name = scanner.nextLine().trim();

        int age = readInt("  Age                      : ");

        double income = readDouble("  Annual Income (Rs.)       : ");

        int creditScore = readInt("  Credit Score (300-900)    : ");

        double existingEMI = readDouble("  Existing Monthly EMI (Rs.) : ");

        System.out.print("  Employment (Salaried/Self-Employed): ");
        String empType = scanner.nextLine().trim();

        int empYears = readInt("  Years in current job      : ");

        double requestedAmt = readDouble("  Requested Loan Amount (Rs.): ");

        // Validate credit score range
        if (creditScore < 300 || creditScore > 900) {
            System.out.println("  Warning: Credit score out of range. Setting to 600.");
            creditScore = 600;
        }

        return new Applicant(applicantIdCounter++, name, age, income,
                             creditScore, existingEMI, empType,
                             empYears, requestedAmt);
    }

    // ── UTILITIES ─────────────────────────────────────────────
    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid whole number.");
            }
        }
    }

    static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }
}