# Loan Eligibility System

A console-based Java application that automatically 
checks if a user qualifies for Personal or Car loans.

## Tech Stack
- Core Java
- OOP (Abstract Classes, Inheritance, Polymorphism)

## Features
- Checks Personal Loan and Car Loan eligibility
- Rule-based engine with 5 validation checks
- Calculates EMI using standard formula
- Auto-reduces loan amount to fit FOIR limit
- Batch processing for multiple applicants

## Eligibility Rules
- Age must be 21 to 60
- Minimum income check
- Credit score check
- Employment stability check
- FOIR - total EMI must be under 50% of income

## Project Structure
- Applicant.java            - stores applicant financial data
- LoanChecker.java          - abstract base with shared rules
- PersonalLoanChecker.java  - personal loan specific rules
- CarLoanChecker.java       - car loan specific rules
- LoanResult.java           - stores eligibility outcome
- LoanApp.java              - main console menu

## How to Run
1. Clone or download this repository
2. Open in Eclipse
3. Run LoanApp.java
