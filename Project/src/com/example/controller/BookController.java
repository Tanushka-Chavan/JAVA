package com.example.controller;

import java.util.List;
import java.util.Scanner;

import com.example.dao.Copy;
import com.example.dao.Loan;
import com.example.exception.CopyNotAvailableException;
import com.example.exception.CopyNotFoundException;
import com.example.exception.InvalidMemberTierException;
import com.example.exception.LoanNotFoundException;
import com.example.service.BookService;

public class BookController {

    private final BookService service;
    private final Scanner scanner;

    public BookController(
            BookService service
    ) {

        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void start() {

        boolean running = true;

        while (running) {

            printMenu();

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    issueCopy();
                    break;

                case 2:
                    returnCopy();
                    break;

                case 3:
                    showOnLoan();
                    break;

                case 4:
                    showCopies();
                    break;

                case 5:
                    running = false;
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }

        scanner.close();
    }

    private void printMenu() {

        System.out.println();
        System.out.println("===== LIBRARY DESK =====");
        System.out.println("1. Issue Copy");
        System.out.println("2. Return Copy");
        System.out.println("3. Show On Loan");
        System.out.println("4. Show Copies");
        System.out.println("5. Quit");
    }

    private void issueCopy() {

        int membershipId =
                readInt("Membership ID: ");

        String grade =
                readString("Copy Grade: ");

        int issueDay =
                readInt("Issue Day: ");

        try {

            Loan loan = service.issueCopy(
                    membershipId,
                    grade,
                    issueDay
            );

            System.out.println("Copy issued successfully.");
            System.out.println(loan);

        } catch (
                CopyNotAvailableException
                | InvalidMemberTierException e
        ) {

            System.out.println(
                    "Issue failed: " + e.getMessage()
            );
        }
    }

    private void returnCopy() {

        int loanId =
                readInt("Loan ID: ");

        int returnDay =
                readInt("Return Day: ");

        try {

            double fine =
                    service.returnCopy(
                            loanId,
                            returnDay
                    );

            System.out.printf(
                    "Copy returned successfully.%nFine: %.2f%n",
                    fine
            );

        } catch (
                LoanNotFoundException
                | CopyNotFoundException e
        ) {

            System.out.println(
                    "Return failed: " + e.getMessage()
            );
        }
    }

    private void showOnLoan() {

        List<Loan> loans =
                service.getActiveLoans();

        if (loans.isEmpty()) {

            System.out.println(
                    "No copies are currently on loan."
            );

            return;
        }

        System.out.println("Copies currently on loan:");

        for (Loan loan : loans) {

            System.out.println(loan);
        }
    }

    private void showCopies() {

        List<Copy> copies =
                service.getCopies();

        System.out.println("All Copies:");

        for (Copy copy : copies) {

            System.out.println(copy);
        }
    }

    private int readInt(String message) {

        System.out.print(message);

        while (!scanner.hasNextInt()) {

            System.out.println(
                    "Please enter a valid number."
            );

            scanner.next();
            System.out.print(message);
        }

        return scanner.nextInt();
    }

    private String readString(String message) {

        System.out.print(message);

        return scanner.next();
    }
}
