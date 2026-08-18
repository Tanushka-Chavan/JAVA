import com.example.dao.Copy;
import com.example.dao.Member;
import com.example.exception.InvalidMemberTierException;
import com.example.service.BookService;

import com.example.controller.BookController;

public class BookApp {

    public static void main(String[] args) {

        BookService service =
                new BookService();

        try {

            service.addMember(
                    new Member(101, "Basic")
            );

            service.addMember(
                    new Member(102, "Plus")
            );

            service.addMember(
                    new Member(103, "Premium")
            );

        } catch (InvalidMemberTierException e) {

            System.out.println(
                    "Member setup failed: "
                            + e.getMessage()
            );

            return;
        }

        service.addCopy(
                new Copy(5001, "Standard")
        );

        service.addCopy(
                new Copy(5002, "Standard")
        );

        service.addCopy(
                new Copy(5003, "Premium")
        );

        service.addCopy(
                new Copy(5004, "Archive")
        );

        BookController controller =
                new BookController(service);

        controller.start();
    }
}