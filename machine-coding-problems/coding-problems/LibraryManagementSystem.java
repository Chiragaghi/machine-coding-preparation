import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Book types
enum BookType {
    FICTION, NON_FICTION, REFERENCE
}

enum BookStatus {
    AVAILABLE, BORROWED, RESERVED, MAINTENANCE
}

// Book categories
enum BookCategory {
    SCIENCE, LITERATURE, HISTORY, TECHNOLOGY, ART, SPORTS
}

// Member types
enum MemberType {
    STUDENT, FACULTY, REGULAR
}

// Abstract Book class
abstract class Book {
    protected String bookId;
    protected String title;
    protected String author;
    protected String isbn;
    protected BookType type;
    protected BookCategory category;
    protected BookStatus status;
    protected LocalDate publishedDate;
    protected int totalCopies;
    protected int availableCopies;
    
    public Book(String bookId, String title, String author, String isbn, 
                BookType type, BookCategory category, LocalDate publishedDate, int totalCopies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.type = type;
        this.category = category;
        this.status = BookStatus.AVAILABLE;
        this.publishedDate = publishedDate;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }
    
    public abstract int getMaxBorrowDays();
    public abstract double getFinePerDay();
    
    public boolean canBorrow() {
        return availableCopies > 0 && status == BookStatus.AVAILABLE;
    }
    
    public void borrow() {
        if (availableCopies > 0) {
            availableCopies--;
            if (availableCopies == 0) {
                status = BookStatus.BORROWED;
            }
        }
    }
    
    public void returnBook() {
        availableCopies++;
        if (status == BookStatus.BORROWED) {
            status = BookStatus.AVAILABLE;
        }
    }
    
    // Getters
    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public BookType getType() { return type; }
    public BookCategory getCategory() { return category; }
    public BookStatus getStatus() { return status; }
    public LocalDate getPublishedDate() { return publishedDate; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    
    @Override
    public String toString() {
        return title + " by " + author + " (" + bookId + ")";
    }
}

// Concrete Book classes
class FictionBook extends Book {
    public FictionBook(String bookId, String title, String author, String isbn, 
                      BookCategory category, LocalDate publishedDate, int totalCopies) {
        super(bookId, title, author, isbn, BookType.FICTION, category, publishedDate, totalCopies);
    }
    
    @Override
    public int getMaxBorrowDays() {
        return 14; // 2 weeks
    }
    
    @Override
    public double getFinePerDay() {
        return 1.0; // $1 per day
    }
}

class NonFictionBook extends Book {
    public NonFictionBook(String bookId, String title, String author, String isbn, 
                         BookCategory category, LocalDate publishedDate, int totalCopies) {
        super(bookId, title, author, isbn, BookType.NON_FICTION, category, publishedDate, totalCopies);
    }
    
    @Override
    public int getMaxBorrowDays() {
        return 21; // 3 weeks
    }
    
    @Override
    public double getFinePerDay() {
        return 0.5; // $0.5 per day
    }
}

class ReferenceBook extends Book {
    public ReferenceBook(String bookId, String title, String author, String isbn, 
                        BookCategory category, LocalDate publishedDate, int totalCopies) {
        super(bookId, title, author, isbn, BookType.REFERENCE, category, publishedDate, totalCopies);
    }
    
    @Override
    public int getMaxBorrowDays() {
        return 7; // 1 week
    }
    
    @Override
    public double getFinePerDay() {
        return 2.0; // $2 per day
    }
}

// Member class
class Member {
    private String memberId;
    private String name;
    private String email;
    private MemberType type;
    private LocalDate registrationDate;
    private List<BorrowingRecord> borrowingHistory;
    private List<Reservation> reservations;
    private double totalFines;
    
    public Member(String memberId, String name, String email, MemberType type) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.type = type;
        this.registrationDate = LocalDate.now();
        this.borrowingHistory = new ArrayList<>();
        this.reservations = new ArrayList<>();
        this.totalFines = 0.0;
    }
    
    public void addBorrowingRecord(BorrowingRecord record) {
        borrowingHistory.add(record);
    }
    
    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
    }
    
    public void removeReservation(String bookId) {
        reservations.removeIf(r -> r.getBookId().equals(bookId));
    }
    
    public void addFine(double amount) {
        totalFines += amount;
    }
    
    public int getCurrentBorrowedBooks() {
        return (int) borrowingHistory.stream()
                .filter(record -> record.getReturnDate() == null)
                .count();
    }
    
    public int getMaxBorrowLimit() {
        switch (type) {
            case STUDENT: return 5;
            case FACULTY: return 10;
            case REGULAR: return 3;
            default: return 3;
        }
    }
    
    // Getters
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public MemberType getType() { return type; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public List<BorrowingRecord> getBorrowingHistory() { return borrowingHistory; }
    public List<Reservation> getReservations() { return reservations; }
    public double getTotalFines() { return totalFines; }
    
    @Override
    public String toString() {
        return name + " (" + memberId + ") - " + type;
    }
}

// Borrowing Record
class BorrowingRecord {
    private String recordId;
    private String memberId;
    private String bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fineAmount;
    
    public BorrowingRecord(String memberId, String bookId, LocalDate borrowDate, LocalDate dueDate) {
        this.recordId = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.fineAmount = 0.0;
    }
    
    public void returnBook(LocalDate returnDate, double fineAmount) {
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
    }
    
    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(dueDate);
    }
    
    public long getDaysOverdue() {
        if (returnDate == null && LocalDate.now().isAfter(dueDate)) {
            return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        }
        return 0;
    }
    
    // Getters
    public String getRecordId() { return recordId; }
    public String getMemberId() { return memberId; }
    public String getBookId() { return bookId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFineAmount() { return fineAmount; }
}

// Reservation
class Reservation {
    private String reservationId;
    private String memberId;
    private String bookId;
    private LocalDate reservationDate;
    private LocalDate expiryDate;
    private boolean isActive;
    
    public Reservation(String memberId, String bookId) {
        this.reservationId = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.bookId = bookId;
        this.reservationDate = LocalDate.now();
        this.expiryDate = LocalDate.now().plusDays(3); // 3 days to pick up
        this.isActive = true;
    }
    
    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }
    
    public void cancel() {
        this.isActive = false;
    }
    
    // Getters
    public String getReservationId() { return reservationId; }
    public String getMemberId() { return memberId; }
    public String getBookId() { return bookId; }
    public LocalDate getReservationDate() { return reservationDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public boolean isActive() { return isActive; }
}

// Fine Calculator Strategy
interface FineCalculator {
    double calculateFine(BorrowingRecord record, Book book);
}

class StandardFineCalculator implements FineCalculator {
    @Override
    public double calculateFine(BorrowingRecord record, Book book) {
        if (!record.isOverdue()) {
            return 0.0;
        }
        
        long daysOverdue = record.getDaysOverdue();
        return daysOverdue * book.getFinePerDay();
    }
}

class MemberTypeFineCalculator implements FineCalculator {
    @Override
    public double calculateFine(BorrowingRecord record, Book book) {
        if (!record.isOverdue()) {
            return 0.0;
        }
        
        long daysOverdue = record.getDaysOverdue();
        double baseFine = daysOverdue * book.getFinePerDay();
        
        // Apply member type discount
        // This would need access to member type, simplified here
        return baseFine * 0.9; // 10% discount
    }
}

// Book Factory
class BookFactory {
    public static Book createBook(BookType type, String bookId, String title, String author, 
                                 String isbn, BookCategory category, LocalDate publishedDate, int totalCopies) {
        switch (type) {
            case FICTION:
                return new FictionBook(bookId, title, author, isbn, category, publishedDate, totalCopies);
            case NON_FICTION:
                return new NonFictionBook(bookId, title, author, isbn, category, publishedDate, totalCopies);
            case REFERENCE:
                return new ReferenceBook(bookId, title, author, isbn, category, publishedDate, totalCopies);
            default:
                throw new IllegalArgumentException("Invalid book type");
        }
    }
}

// Library Manager
class LibraryManager {
    private Map<String, Book> books;
    private Map<String, Member> members;
    private Map<String, BorrowingRecord> activeBorrowings;
    private Map<String, Reservation> reservations;
    private FineCalculator fineCalculator;
    
    public LibraryManager() {
        this.books = new HashMap<>();
        this.members = new HashMap<>();
        this.activeBorrowings = new HashMap<>();
        this.reservations = new HashMap<>();
        this.fineCalculator = new StandardFineCalculator();
    }
    
    public void addBook(Book book) {
        books.put(book.getBookId(), book);
        System.out.println("Book added: " + book);
    }
    
    public void registerMember(Member member) {
        members.put(member.getMemberId(), member);
        System.out.println("Member registered: " + member);
    }
    
    public boolean borrowBook(String memberId, String bookId) {
        Member member = members.get(memberId);
        Book book = books.get(bookId);
        
        if (member == null) {
            System.out.println("Member not found");
            return false;
        }
        
        if (book == null) {
            System.out.println("Book not found");
            return false;
        }
        
        if (!book.canBorrow()) {
            System.out.println("Book not available for borrowing");
            return false;
        }
        
        if (member.getCurrentBorrowedBooks() >= member.getMaxBorrowLimit()) {
            System.out.println("Member has reached borrowing limit");
            return false;
        }
        
        // Create borrowing record
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(book.getMaxBorrowDays());
        BorrowingRecord record = new BorrowingRecord(memberId, bookId, borrowDate, dueDate);
        
        // Update book and member
        book.borrow();
        member.addBorrowingRecord(record);
        activeBorrowings.put(bookId, record);
        
        System.out.println("Book borrowed successfully. Due date: " + dueDate);
        return true;
    }
    
    public double returnBook(String memberId, String bookId) {
        BorrowingRecord record = activeBorrowings.get(bookId);
        Book book = books.get(bookId);
        
        if (record == null || !record.getMemberId().equals(memberId)) {
            System.out.println("No active borrowing record found");
            return 0.0;
        }
        
        // Calculate fine
        double fine = fineCalculator.calculateFine(record, book);
        
        // Update record
        record.returnBook(LocalDate.now(), fine);
        
        // Update book and member
        book.returnBook();
        if (fine > 0) {
            Member member = members.get(memberId);
            member.addFine(fine);
            System.out.println("Fine applied: $" + String.format("%.2f", fine));
        }
        
        // Remove from active borrowings
        activeBorrowings.remove(bookId);
        
        // Check for reservations
        checkReservations(bookId);
        
        System.out.println("Book returned successfully");
        return fine;
    }
    
    public void reserveBook(String memberId, String bookId) {
        Member member = members.get(memberId);
        Book book = books.get(bookId);
        
        if (member == null || book == null) {
            System.out.println("Member or book not found");
            return;
        }
        
        if (book.canBorrow()) {
            System.out.println("Book is available for borrowing, no need to reserve");
            return;
        }
        
        // Check if already reserved by this member
        boolean alreadyReserved = reservations.values().stream()
                .anyMatch(r -> r.getMemberId().equals(memberId) && r.getBookId().equals(bookId) && r.isActive());
        
        if (alreadyReserved) {
            System.out.println("Book already reserved by this member");
            return;
        }
        
        Reservation reservation = new Reservation(memberId, bookId);
        reservations.put(reservation.getReservationId(), reservation);
        member.addReservation(reservation);
        
        System.out.println("Book reserved successfully. Reservation expires on: " + reservation.getExpiryDate());
    }
    
    private void checkReservations(String bookId) {
        List<Reservation> bookReservations = reservations.values().stream()
                .filter(r -> r.getBookId().equals(bookId) && r.isActive() && !r.isExpired())
                .sorted(Comparator.comparing(Reservation::getReservationDate))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        
        if (!bookReservations.isEmpty()) {
            Reservation firstReservation = bookReservations.get(0);
            Member member = members.get(firstReservation.getMemberId());
            System.out.println("Book is now available for " + member.getName() + " (reserved)");
        }
    }
    
    public List<Book> searchBooks(String query) {
        String lowerQuery = query.toLowerCase();
        return books.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(lowerQuery) ||
                               book.getAuthor().toLowerCase().contains(lowerQuery) ||
                               book.getIsbn().toLowerCase().contains(lowerQuery))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    public List<Book> searchBooksByCategory(BookCategory category) {
        return books.values().stream()
                .filter(book -> book.getCategory() == category)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    public void displayOverdueBooks() {
        System.out.println("\n=== Overdue Books ===");
        activeBorrowings.values().stream()
                .filter(BorrowingRecord::isOverdue)
                .forEach(record -> {
                    Book book = books.get(record.getBookId());
                    Member member = members.get(record.getMemberId());
                    System.out.println(book.getTitle() + " - Borrowed by " + member.getName() + 
                                     " (Overdue by " + record.getDaysOverdue() + " days)");
                });
    }
    
    public void displayMemberStatus(String memberId) {
        Member member = members.get(memberId);
        if (member == null) {
            System.out.println("Member not found");
            return;
        }
        
        System.out.println("\n=== Member Status: " + member.getName() + " ===");
        System.out.println("Type: " + member.getType());
        System.out.println("Current borrowed books: " + member.getCurrentBorrowedBooks() + "/" + member.getMaxBorrowLimit());
        System.out.println("Total fines: $" + String.format("%.2f", member.getTotalFines()));
        
        System.out.println("\nActive reservations:");
        member.getReservations().stream()
                .filter(Reservation::isActive)
                .forEach(r -> {
                    Book book = books.get(r.getBookId());
                    System.out.println("- " + book.getTitle() + " (Expires: " + r.getExpiryDate() + ")");
                });
    }
    
    public void displayLibraryStatus() {
        System.out.println("\n=== Library Status ===");
        System.out.println("Total books: " + books.size());
        System.out.println("Total members: " + members.size());
        System.out.println("Active borrowings: " + activeBorrowings.size());
        System.out.println("Active reservations: " + reservations.values().stream()
                .filter(Reservation::isActive)
                .count());
    }
}

// Main class for testing
public class LibraryManagementSystem {
    public static void main(String[] args) {
        LibraryManager library = new LibraryManager();
        
        // Add some books
        library.addBook(BookFactory.createBook(BookType.FICTION, "B001", "The Great Gatsby", 
                "F. Scott Fitzgerald", "978-0-7432-7356-5", BookCategory.LITERATURE, 
                LocalDate.of(1925, 4, 10), 3));
        
        library.addBook(BookFactory.createBook(BookType.NON_FICTION, "B002", "Sapiens", 
                "Yuval Noah Harari", "978-0-06-231609-7", BookCategory.HISTORY, 
                LocalDate.of(2011, 1, 1), 2));
        
        library.addBook(BookFactory.createBook(BookType.REFERENCE, "B003", "Java Complete Reference", 
                "Herbert Schildt", "978-0-07-180855-2", BookCategory.TECHNOLOGY, 
                LocalDate.of(2014, 1, 1), 1));
        
        // Register members
        library.registerMember(new Member("M001", "Alice Johnson", "alice@email.com", MemberType.STUDENT));
        library.registerMember(new Member("M002", "Bob Smith", "bob@email.com", MemberType.FACULTY));
        
        // Borrow books
        library.borrowBook("M001", "B001");
        library.borrowBook("M002", "B002");
        
        // Search books
        System.out.println("\nSearch results for 'Java':");
        library.searchBooks("Java").forEach(System.out::println);
        
        // Reserve a book
        library.reserveBook("M001", "B002");
        
        // Display status
        library.displayLibraryStatus();
        library.displayMemberStatus("M001");
        
        // Return a book
        library.returnBook("M001", "B001");
        
        // Display final status
        library.displayLibraryStatus();
    }
}
