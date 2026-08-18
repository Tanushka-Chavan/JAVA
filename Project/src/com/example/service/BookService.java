package com.example.service;

import java.util.ArrayList;
import java.util.List;

import com.example.dao.Copy;
import com.example.dao.Loan;
import com.example.dao.Member;
import com.example.exception.CopyNotAvailableException;
import com.example.exception.CopyNotFoundException;
import com.example.exception.InvalidMemberTierException;
import com.example.exception.LoanNotFoundException;

import com.example.constants.BookConstants;
public class BookService {

    private final List<Member> members;
    private final List<Copy> copies;
    private final List<Loan> loans;

    private int nextLoanId = 1;

    public BookService() {
        members = new ArrayList<>();
        copies = new ArrayList<>();
        loans = new ArrayList<>();
    }

    

    public void addMember(Member member)
            throws InvalidMemberTierException {

        validateMemberTier(member.getTier());

        members.add(member);
    }

    private void validateMemberTier(String tier)
            throws InvalidMemberTierException {

        if (!BookConstants.BASIC.equals(tier)
                && !BookConstants.PLUS.equals(tier)
                && !BookConstants.PREMIUM.equals(tier)) {

            throw new InvalidMemberTierException(
                    "Invalid member tier: " + tier
            );
        }
    }

    private Member findMember(int membershipId) {

        for (Member member : members) {

            if (member.getMembershipId() == membershipId) {
                return member;
            }
        }

        return null;
    }

    
    public void addCopy(Copy copy) {

        copies.add(copy);
    }

    public List<Copy> getCopies() {

        return new ArrayList<>(copies);
    }

    
    public Loan issueCopy(
            int membershipId,
            String requiredGrade,
            int issueDay
    )
            throws CopyNotAvailableException,
                   InvalidMemberTierException {

        Member member = findMember(membershipId);

        if (member == null) {

            throw new InvalidMemberTierException(
                    "Member not found: " + membershipId
            );
        }

        validateMemberTier(member.getTier());

        for (Copy copy : copies) {

            if (!copy.isOnLoan()
                    && copy.getGrade().equals(requiredGrade)
                    && isMemberEntitled(member.getTier(), copy.getGrade())) {

                copy.issueTo(membershipId);

                Loan loan = new Loan(
                        nextLoanId++,
                        membershipId,
                        copy.getGrade(),
                        copy.getCopyNumber(),
                        issueDay
                );

                loans.add(loan);

                return loan;
            }
        }

        throw new CopyNotAvailableException(
                "No available " + requiredGrade +
                " copy for member " + membershipId
        );
    }

   
    private boolean isMemberEntitled(
            String memberTier,
            String copyGrade
    ) {

        int memberRank = getTierRank(memberTier);
        int requiredRank = getGradeRequiredRank(copyGrade);

        return memberRank >= requiredRank;
    }

    private int getTierRank(String tier) {

        if (BookConstants.BASIC.equals(tier)) {
            return 1;
        }

        if (BookConstants.PLUS.equals(tier)) {
            return 2;
        }

        if (BookConstants.PREMIUM.equals(tier)) {
            return 3;
        }

        return 0;
    }

    private int getGradeRequiredRank(String grade) {

        if (BookConstants.STANDARD.equals(grade)) {
            return 1;
        }

        if (BookConstants.PREMIUM_COPY.equals(grade)) {
            return 2;
        }

        if (BookConstants.ARCHIVE.equals(grade)) {
            return 3;
        }

        return 0;
    }

    
    public double returnCopy(
            int loanId,
            int returnDay
    )
            throws LoanNotFoundException,
                   CopyNotFoundException {

        Loan loan = findLoan(loanId);

        if (loan == null) {

            throw new LoanNotFoundException(
                    "Loan not found: " + loanId
            );
        }

        if (loan.isReturned()) {

            throw new LoanNotFoundException(
                    "Loan already returned: " + loanId
            );
        }

        int copyNumber = loan.getCopyNumber();

        Copy copy = findCopyByNumber(copyNumber);

        if (copy == null) {

            throw new CopyNotFoundException(
                    "Copy not found: " + copyNumber
            );
        }

        int daysHeld = returnDay - loan.getIssueDay();

        double fine = calculateFine(
                loan.getCopyGrade(),
                daysHeld
        );

        loan.returnLoan(returnDay, fine);

        copy.returnCopy();

        return fine;
    }

    
    private Copy findCopyByNumber(int copyNumber) {

        for (Copy copy : copies) {

            if (copy.getCopyNumber() == copyNumber) {
                return copy;
            }
        }

        return null;
    }

    private Loan findLoan(int loanId) {

        for (Loan loan : loans) {

            if (loan.getId() == loanId) {
                return loan;
            }
        }

        return null;
    }

    public double calculateFine(
            String copyGrade,
            int daysHeld
    ) {

        if (daysHeld <= BookConstants.ALLOWANCE_DAYS) {
            return 0.00;
        }

        int daysLate =
                daysHeld - BookConstants.ALLOWANCE_DAYS;

        int billedWeeks =
                (daysLate + 6) / 7;

        double baseFine;
        double extraWeekFine;

        if (BookConstants.STANDARD.equals(copyGrade)) {

            baseFine =
                    BookConstants.STANDARD_BASE_FINE;

            extraWeekFine =
                    BookConstants.STANDARD_EXTRA_WEEK_FINE;

        } else if (BookConstants.PREMIUM_COPY.equals(copyGrade)) {

            baseFine =
                    BookConstants.PREMIUM_BASE_FINE;

            extraWeekFine =
                    BookConstants.PREMIUM_EXTRA_WEEK_FINE;

        } else if (BookConstants.ARCHIVE.equals(copyGrade)) {

            baseFine =
                    BookConstants.ARCHIVE_BASE_FINE;

            extraWeekFine =
                    BookConstants.ARCHIVE_EXTRA_WEEK_FINE;

        } else {

            return 0.00;
        }

        return baseFine
                + Math.max(0, billedWeeks - 1)
                * extraWeekFine;
    }

    
    public List<Loan> getLoans() {

        return new ArrayList<>(loans);
    }

    public List<Loan> getActiveLoans() {

        List<Loan> activeLoans = new ArrayList<>();

        for (Loan loan : loans) {

            if (!loan.isReturned()) {
                activeLoans.add(loan);
            }
        }

        return activeLoans;
    }
}