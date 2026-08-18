package com.example.dao;

public class Copy {

    private int copyNumber;
    private String grade;
    private boolean onLoan;
    private int membershipId;

    public Copy(int copyNumber, String grade) {
        this.copyNumber = copyNumber;
        this.grade = grade;
        this.onLoan = false;
        this.membershipId = -1;
    }

    public int getCopyNumber() {
        return copyNumber;
    }

    public String getGrade() {
        return grade;
    }

    public boolean isOnLoan() {
        return onLoan;
    }

    public int getMembershipId() {
        return membershipId;
    }

    public void issueTo(int membershipId) {
        this.onLoan = true;
        this.membershipId = membershipId;
    }

    public void returnCopy() {
        this.onLoan = false;
        this.membershipId = -1;
    }

    @Override
    public String toString() {
        return "Copy{" +
                "copyNumber=" + copyNumber +
                ", grade='" + grade + '\'' +
                ", onLoan=" + onLoan +
                ", membershipId=" + membershipId +
                '}';
    }
}