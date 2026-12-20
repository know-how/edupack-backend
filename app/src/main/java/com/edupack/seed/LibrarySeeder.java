package com.edupack.seed;

import com.edupack.library.Models.ELibraryDigitalFile;
import com.edupack.library.Models.LibraryAuthor;
import com.edupack.library.Models.LibraryBook;
import com.edupack.library.Models.LibraryBorrowingRecord;
import com.edupack.library.Models.LibraryCategory;
import com.edupack.library.Models.LibraryFine;
import com.edupack.library.Models.LibraryReservation;
import com.edupack.library.Models.enums.BorrowingStatus;
import com.edupack.library.Models.enums.FineStatus;
import com.edupack.library.Models.enums.ReservationStatus;
import com.edupack.library.Repositories.ELibraryDigitalFileRepository;
import com.edupack.library.Repositories.LibraryAuthorRepository;
import com.edupack.library.Repositories.LibraryBookRepository;
import com.edupack.library.Repositories.LibraryBorrowingRecordRepository;
import com.edupack.library.Repositories.LibraryCategoryRepository;
import com.edupack.library.Repositories.LibraryFineRepository;
import com.edupack.library.Repositories.LibraryReservationRepository;
import com.edupack.usermanager.user.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class LibrarySeeder {

    private final SeedContext context;
    private final LibraryCategoryRepository categoryRepository;
    private final LibraryAuthorRepository authorRepository;
    private final LibraryBookRepository bookRepository;
    private final ELibraryDigitalFileRepository digitalFileRepository;
    private final LibraryBorrowingRecordRepository borrowingRepository;
    private final LibraryFineRepository fineRepository;
    private final LibraryReservationRepository reservationRepository;

    public void seed() {
        LibraryCategory cs = ensureCategory("Computer Science");
        LibraryCategory business = ensureCategory("Business & Accounting");
        LibraryCategory education = ensureCategory("Education");
        LibraryCategory literature = ensureCategory("Literature");
        LibraryCategory engineering = ensureCategory("Engineering");

        LibraryAuthor a1 = ensureAuthor("Thomas H. Cormen", "Computer scientist and author of Introduction to Algorithms");
        LibraryAuthor a2 = ensureAuthor("Jane Austen", "English novelist");
        LibraryAuthor a3 = ensureAuthor("John Wiley", "Accounting and finance author");
        LibraryAuthor a4 = ensureAuthor("Paulo Freire", "Brazilian educator and philosopher");
        LibraryAuthor a5 = ensureAuthor("R. S. Khurmi", "Engineering author");

        LibraryBook b1 = createBook("978-0-262-46134-4", "Introduction to Algorithms", "Comprehensive algorithms textbook",
                "MIT Press", Year.of(2022), 4, Set.of(a1), Set.of(cs));
        LibraryBook b2 = createBook("978-0-14-143951-8", "Pride and Prejudice", "Classic English novel",
                "Penguin Classics", Year.of(2003), 3, Set.of(a2), Set.of(literature));
        LibraryBook b3 = createBook("978-1-118-74424-6", "Financial Accounting", "Principles of financial accounting",
                "Wiley", Year.of(2020), 5, Set.of(a3), Set.of(business));
        LibraryBook b4 = createBook("978-0-8264-1271-3", "Pedagogy of the Oppressed", "Foundations of critical education",
                "Continuum", Year.of(2000), 3, Set.of(a4), Set.of(education));
        LibraryBook b5 = createBook("978-81-219-2526-9", "Strength of Materials", "Mechanics of materials for engineers",
                "S. Chand", Year.of(2018), 2, Set.of(a5), Set.of(engineering));
        LibraryBook b6 = createBook("978-0-13-110362-7", "The C Programming Language", "Classic C programming text",
                "Prentice Hall", Year.of(1988), 4, Set.of(a1), Set.of(cs));
        LibraryBook b7 = createBook("978-0-13-235088-4", "Clean Code", "A handbook of agile software craftsmanship",
                "Prentice Hall", Year.of(2008), 3, Set.of(a1), Set.of(cs));
        LibraryBook b8 = createBook("978-1-4082-6966-8", "Management and Cost Accounting", "Management accounting text",
                "Pearson", Year.of(2021), 4, Set.of(a3), Set.of(business));
        LibraryBook b9 = createBook("978-0-19-953556-9", "A Tale of Two Cities", "Historical novel",
                "Oxford University Press", Year.of(2008), 2, Set.of(a2), Set.of(literature));
        LibraryBook b10 = createBook("978-0-07-340134-7", "Engineering Mechanics: Dynamics", "Dynamics for engineers",
                "McGraw-Hill", Year.of(2019), 3, Set.of(a5), Set.of(engineering));

        createEbook(b1, "PDF", "/documents/library/algorithms-2022.pdf", 12.4);
        createEbook(b2, "EPUB", "/documents/library/pride-and-prejudice.epub", 2.1);
        createEbook(b3, "PDF", "/documents/library/financial-accounting.pdf", 8.7);
        createEbook(b4, "PDF", "/documents/library/pedagogy-of-the-oppressed.pdf", 4.3);
        createEbook(b5, "PDF", "/documents/library/strength-of-materials.pdf", 15.2);
        createEbook(b6, "PDF", "/documents/library/the-c-programming-language.pdf", 3.9);
        createEbook(b7, "EPUB", "/documents/library/clean-code.epub", 2.8);

        List<User> borrowers = new ArrayList<>();
        borrowers.addAll(context.getStudentUsers().values());
        borrowers.addAll(context.getStaffUsers());
        if (borrowers.size() < 6) {
            throw new IllegalStateException("Not enough seeded users for library loans (found " + borrowers.size() + ")");
        }

        // Two active loans
        createLoan(borrowers.get(0), b1, LocalDate.now().minusDays(3), LocalDate.now().plusDays(11), null, BorrowingStatus.ACTIVE);
        createLoan(borrowers.get(1), b3, LocalDate.now().minusDays(5), LocalDate.now().plusDays(9), null, BorrowingStatus.ACTIVE);
        // Overdue loan with unpaid fine
        LibraryBorrowingRecord overdue = createLoan(borrowers.get(2), b2, LocalDate.now().minusDays(30),
                LocalDate.now().minusDays(16), null, BorrowingStatus.OVERDUE);
        LibraryFine fine = new LibraryFine();
        fine.setLibraryBorrowingRecord(overdue);
        fine.setAmount(new BigDecimal("12.50"));
        fine.setIssueDate(LocalDate.now().minusDays(5));
        fine.setStatus(FineStatus.UNPAID);
        fineRepository.save(fine);
        // Returned historical loans
        createLoan(borrowers.get(3), b4, LocalDate.now().minusDays(45), LocalDate.now().minusDays(31),
                LocalDate.now().minusDays(33), BorrowingStatus.RETURNED);
        createLoan(borrowers.get(4), b5, LocalDate.now().minusDays(60), LocalDate.now().minusDays(46),
                LocalDate.now().minusDays(48), BorrowingStatus.RETURNED);
        // Reservation
        LibraryReservation reservation = new LibraryReservation();
        reservation.setUser(borrowers.get(5));
        reservation.setBook(b6);
        reservation.setReservationDate(LocalDateTime.now());
        reservation.setStatus(ReservationStatus.PENDING);
        reservationRepository.save(reservation);
        log.info("[demo-seed] Library: 10 physical titles (7 ebooks), 5 loans (2 active, 1 overdue+fine, 2 returned), 1 reservation");
    }

    private LibraryCategory ensureCategory(String name) {
        return categoryRepository.findAll().stream()
                .filter(c -> !c.isDeleted() && name.equalsIgnoreCase(c.getName()))
                .findFirst()
                .orElseGet(() -> {
                    LibraryCategory category = new LibraryCategory();
                    category.setName(name);
                    return categoryRepository.save(category);
                });
    }

    private LibraryAuthor ensureAuthor(String name, String biography) {
        return authorRepository.findAll().stream()
                .filter(a -> !a.isDeleted() && name.equalsIgnoreCase(a.getName()))
                .findFirst()
                .orElseGet(() -> {
                    LibraryAuthor author = new LibraryAuthor();
                    author.setName(name);
                    author.setBiography(biography);
                    return authorRepository.save(author);
                });
    }

    private LibraryBook createBook(String isbn, String title, String description, String publisher, Year year,
                                   int copies, Set<LibraryAuthor> authors, Set<LibraryCategory> categories) {
        LibraryBook book = new LibraryBook();
        book.setIsbn(isbn);
        book.setTitle(title);
        book.setDescription(description);
        book.setPublisher(publisher);
        book.setPublicationYear(year);
        book.setAvailableCopies(copies);
        book.setAuthors(new HashSet<>(authors));
        book.setCategories(new HashSet<>(categories));
        return bookRepository.save(book);
    }

    private void createEbook(LibraryBook book, String format, String url, double sizeMb) {
        ELibraryDigitalFile file = new ELibraryDigitalFile();
        file.setBook(book);
        file.setFormat(format);
        file.setFileUrl(url);
        file.setFileSizeInMb(sizeMb);
        digitalFileRepository.save(file);
    }

    private LibraryBorrowingRecord createLoan(User user, LibraryBook book, LocalDate borrowDate, LocalDate dueDate,
                                              LocalDate returnDate, BorrowingStatus status) {
        LibraryBorrowingRecord record = new LibraryBorrowingRecord();
        record.setUser(user);
        record.setBook(book);
        record.setBorrowDate(borrowDate);
        record.setDueDate(dueDate);
        record.setReturnDate(returnDate);
        record.setStatus(status);
        record = borrowingRepository.save(record);
        if (status != BorrowingStatus.RETURNED && book.getAvailableCopies() > 0) {
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            bookRepository.save(book);
        }
        return record;
    }
}
