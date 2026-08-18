import com.example.dao.Copy;
import com.example.dao.Loan;
import com.example.dao.Member;
import com.example.exception.CopyNotAvailableException;
import com.example.exception.InvalidMemberTierException;
import com.example.service.BookService;

public class Run {

    public static void main(String[] args) {

        testCase("TC1 - Standard copy returned within 14 days",
                Run::tc1);

        testCase("TC2 - Standard copy returned late",
                Run::tc2);

        testCase("TC3 - Premium copy two weeks late",
                Run::tc3);

        testCase("TC4 - Archive copy four weeks late",
                Run::tc4);

        testCase("TC5 - Basic member can borrow Standard",
                Run::tc5);

        testCase("TC6 - Basic member cannot borrow Premium",
                Run::tc6);

        testCase("TC7 - Plus member can borrow Premium",
                Run::tc7);

        testCase("TC8 - Returned copy becomes available",
                Run::tc8);

        testCase("TC9 - First available entitled copy is selected",
                Run::tc9);

        testCase("TC10 - Premium member can borrow Archive",
                Run::tc10);

        System.out.println();
        System.out.println("======================================");
        System.out.println("All test cases completed.");
        System.out.println("======================================");
    }


    // =========================================================
    // TEST CASE RUNNER
    // =========================================================

    private static void testCase(
            String testName,
            Test test
    ) {

        try {

            test.run();

            System.out.println(
                    "Test Case: " + testName +
                    " : Status: PASS"
            );

        } catch (Throwable e) {

            System.out.println(
                    "Test Case: " + testName +
                    " : Status: FAIL"
            );

            System.out.println(
                    "Reason: " + e.getMessage()
            );
        }
    }


    // =========================================================
    // TC1
    // Standard copy - no fine
    // 14 days or less = 0 fine
    // =========================================================

    private static void tc1() {

        BookService service = createService();

        double fine = service.calculateFine(
                "Standard",
                14
        );

        assertEquals(
                0.00,
                fine,
                "Standard copy should have no fine after 14 days"
        );
    }


    // =========================================================
    // TC2
    // Standard copy - 6 days late
    // 6 days late = 1 complete billed week
    // Fine = 15
    // =========================================================

    private static void tc2() {

        BookService service = createService();

        double fine = service.calculateFine(
                "Standard",
                20
        );

        assertEquals(
                15.00,
                fine,
                "Standard fine should be 15.00"
        );
    }


    // =========================================================
    // TC3
    // Premium copy - 8 days late
    // 8 days late = 2 billed weeks
    // Fine = 40 + 25 = 65
    // =========================================================

    private static void tc3() {

        BookService service = createService();

        double fine = service.calculateFine(
                "Premium",
                22
        );

        assertEquals(
                65.00,
                fine,
                "Premium fine should be 65.00"
        );
    }


    // =========================================================
    // TC4
    // Archive copy - 26 days late
    // 26 days late = 4 billed weeks
    // Fine = 90 + (4 - 1) * 50
    //      = 240
    // =========================================================

    private static void tc4() {

        BookService service = createService();

        double fine = service.calculateFine(
                "Archive",
                40
        );

        assertEquals(
                240.00,
                fine,
                "Archive fine should be 240.00"
        );
    }


    // =========================================================
    // TC5
    // Basic member can borrow Standard
    // =========================================================

    private static void tc5() {

        try {

            BookService service = createService();

            Loan loan = service.issueCopy(
                    101,
                    "Standard",
                    0
            );

            assertTrue(
                    loan != null,
                    "Loan should be created"
            );

            assertEquals(
                    5001,
                    loan.getCopyNumber(),
                    "Basic member should receive Standard copy"
            );

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }


    // =========================================================
    // TC6
    // Basic member cannot borrow Premium
    // =========================================================

    private static void tc6() {

        try {

            BookService service = createService();

            boolean exceptionThrown = false;

            try {

                service.issueCopy(
                        101,
                        "Premium",
                        0
                );

            } catch (CopyNotAvailableException e) {

                exceptionThrown = true;
            }

            assertTrue(
                    exceptionThrown,
                    "Basic member should not be allowed to borrow Premium copy"
            );

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }


    // =========================================================
    // TC7
    // Plus member can borrow Premium
    // =========================================================

    private static void tc7() {

        try {

            BookService service = createService();

            Loan loan = service.issueCopy(
                    102,
                    "Premium",
                    0
            );

            assertTrue(
                    loan != null,
                    "Loan should be created"
            );

            assertEquals(
                    5002,
                    loan.getCopyNumber(),
                    "Plus member should receive Premium copy"
            );

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }


    // =========================================================
    // TC8
    // Returned copy becomes available
    // =========================================================

    private static void tc8() {

        try {

            BookService service = createService();

            Loan loan = service.issueCopy(
                    101,
                    "Standard",
                    0
            );

            service.returnCopy(
                    loan.getId(),
                    14
            );

            Copy copy = service.findCopyByNumber(
                    loan.getCopyNumber()
            );

            assertTrue(
                    copy != null,
                    "Copy should exist"
            );

            assertFalse(
                    copy.isOnLoan(),
                    "Returned copy should become available"
            );

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }


    // =========================================================
    // TC9
    // First available entitled copy is selected
    // =========================================================

    private static void tc9() {

        try {

            BookService service = createService();

            Loan loan = service.issueCopy(
                    102,
                    "Standard",
                    0
            );

            assertEquals(
                    5001,
                    loan.getCopyNumber(),
                    "First available Standard copy should be selected"
            );

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }


    // =========================================================
    // TC10
    // Premium member can borrow Archive
    // =========================================================

    private static void tc10() {

        try {

            BookService service = createService();

            Loan loan = service.issueCopy(
                    103,
                    "Archive",
                    0
            );

            assertTrue(
                    loan != null,
                    "Loan should be created"
            );

            assertEquals(
                    5003,
                    loan.getCopyNumber(),
                    "Premium member should receive Archive copy"
            );

            assertFalse(
                    loan.isReturned(),
                    "New loan should not be returned"
            );

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }


    // =========================================================
    // CREATE TEST DATA
    // =========================================================

    private static BookService createService() {

        try {

            BookService service = new BookService();

            // Members

            service.addMember(
                    new Member(101, "Basic")
            );

            service.addMember(
                    new Member(102, "Plus")
            );

            service.addMember(
                    new Member(103, "Premium")
            );


            // Copies

            service.addCopy(
                    new Copy(5001, "Standard")
            );

            service.addCopy(
                    new Copy(5002, "Premium")
            );

            service.addCopy(
                    new Copy(5003, "Archive")
            );

            return service;

        } catch (InvalidMemberTierException e) {

            throw new RuntimeException(e);
        }
    }


    // =========================================================
    // ASSERTIONS
    // =========================================================

    private static void assertEquals(
            double expected,
            double actual,
            String message
    ) {

        if (Math.abs(expected - actual) > 0.001) {

            throw new AssertionError(
                    message +
                    " | Expected: " + expected +
                    " | Actual: " + actual
            );
        }
    }


    private static void assertEquals(
            int expected,
            int actual,
            String message
    ) {

        if (expected != actual) {

            throw new AssertionError(
                    message +
                    " | Expected: " + expected +
                    " | Actual: " + actual
            );
        }
    }


    private static void assertTrue(
            boolean condition,
            String message
    ) {

        if (!condition) {

            throw new AssertionError(message);
        }
    }


    private static void assertFalse(
            boolean condition,
            String message
    ) {

        if (condition) {

            throw new AssertionError(message);
        }
    }


    // =========================================================
    // FUNCTIONAL INTERFACE
    // =========================================================

    @FunctionalInterface
    private interface Test {

        void run() throws Exception;
    }
}