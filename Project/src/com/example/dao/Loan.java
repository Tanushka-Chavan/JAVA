package com.example.dao;

public class Loan {

    private int id;
    private int membershipId;
    private String copyGrade;
    private int copyNumber;
    private int issueDay;
    private int returnDay;
    private double fine;

    public Loan(
            int id,
            int membershipId,
            String copyGrade,
            int copyNumber,
            int issueDay
    ) {
        this.id = id;
        this.membershipId = membershipId;
        this.copyGrade = copyGrade;
        this.copyNumber = copyNumber;
        this.issueDay = issueDay;
        this.returnDay = -1;
        this.fine = 0.0;
    }

    public int getId() {
        return id;
    }

    public int getMembershipId() {
        return membershipId;
    }

    public String getCopyGrade() {
        return copyGrade;
    }

    public int getCopyNumber() {
        return copyNumber;
    }

    public int getIssueDay() {
        return issueDay;
    }

    public int getReturnDay() {
        return returnDay;
    }

    public double getFine() {
        return fine;
    }

    public void returnLoan(int returnDay, double fine) {
        this.returnDay = returnDay;
        this.fine = fine;
    }

    public boolean isReturned() {
        return returnDay != -1;
    }

    @Override
    public String toString() {
        return "Loan{" +
                "id=" + id +
                ", membershipId=" + membershipId +
                ", copyGrade='" + copyGrade + '\'' +
                ", copyNumber=" + copyNumber +
                ", issueDay=" + issueDay +
                ", returnDay=" + returnDay +
                ", fine=" + String.format("%.2f", fine) +
                '}';
    }
}
