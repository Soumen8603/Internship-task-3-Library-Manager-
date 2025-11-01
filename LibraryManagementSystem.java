import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class LibraryManagementSystem {

    private static Library library = new Library();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        seedData();

        while (true) {
            showMenu();
            int choice = -1;
            
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue; 
            }

            switch (choice) {
                case 1:
                    addBook();
                    break;
                case 2:
                    addMember();
                    break;
                case 3:
                    issueBook();
                    break;
                case 4:
                    returnBook();
                    break;
                case 5:
                    library.listAllBooks();
                    break;
                case 6:
                    library.listAvailableBooks();
                    break;
                case 7:
                    library.listAllMembers();
                    break;
                case 0:
                    System.out.println("Thank you for using the Library Management System. Goodbye!");
                    scanner.close(); 
                    return; 
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine(); 
        }
    }

    private static void showMenu() {
        System.out.println("\n--- Library Management System ---");
        System.out.println("1. Add a new Book");
        System.out.println("2. Add a new Member");
        System.out.println("3. Issue a Book");
        System.out.println("4. Return a Book");
        System.out.println("5. List all Books");
        System.out.println("6. List available Books");
        System.out.println("7. List all Members");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void addBook() {
        System.out.print("Enter Book ID (e.g., B001): ");
        String id = scanner.nextLine();
        System.out.print("Enter Book Title: ");
        String title = scanner.nextLine();
        System.out.print("Enter Book Author: ");
        String author = scanner.nextLine();

        Book newBook = new Book(id, title, author);
        library.addBook(newBook);
        System.out.println("Book added successfully!");
    }

    private static void addMember() {
        System.out.print("Enter Member ID (e.g., M001): ");
        String id = scanner.nextLine();
        System.out.print("Enter Member Name: ");
        String name = scanner.nextLine();

        Member newMember = new Member(id, name);
        library.addMember(newMember);
        System.out.println("Member added successfully!");
    }

    private static void issueBook() {
        System.out.print("Enter Book ID to issue: ");
        String bookId = scanner.nextLine();
        System.out.print("Enter Member ID to issue to: ");
        String memberId = scanner.nextLine();

        library.issueBook(bookId, memberId);
    }

    private static void returnBook() {
        System.out.print("Enter Book ID to return: ");
        String bookId = scanner.nextLine();
        library.returnBook(bookId);
    }
    
    private static void seedData() {
        library.addBook(new Book("B001", "The Great Gatsby", "F. Scott Fitzgerald"));
        library.addBook(new Book("B002", "To Kill a Mockingbird", "Harper Lee"));
        library.addBook(new Book("B003", "1984", "George Orwell"));
        
        library.addMember(new Member("M001", "Alice Smith"));
        library.addMember(new Member("M002", "Bob Johnson"));
    }
}

class Library {
    private List<Book> books;
    private List<Member> members;

    public Library() {
        this.books = new ArrayList<>();
        this.members = new ArrayList<>();
    }
    
    public void addBook(Book book) {
        books.add(book);
    }

    public Book findBookById(String id) {
        for (Book book : books) {
            if (book.getId().equalsIgnoreCase(id)) {
                return book;
            }
        }
        return null; 
    }

    public void listAllBooks() {
        System.out.println("\n--- All Books ---");
        if (books.isEmpty()) {
            System.out.println("No books in the library.");
            return;
        }
        for (Book book : books) {
            System.out.println(book); 
        }
    }

    public void listAvailableBooks() {
        System.out.println("\n--- Available Books ---");
        boolean found = false;
        for (Book book : books) {
            if (!book.isIssued()) {
                System.out.println(book);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No books are currently available.");
        }
    }

    public void addMember(Member member) {
        members.add(member);
    }

    public Member findMemberById(String id) {
        for (Member member : members) {
            if (member.getId().equalsIgnoreCase(id)) {
                return member;
            }
        }
        return null; 
    }

    public void listAllMembers() {
        System.out.println("\n--- All Members ---");
        if (members.isEmpty()) {
            System.out.println("No members in the library.");
            return;
        }
        for (Member member : members) {
            System.out.println(member); 
        }
    }

    public void issueBook(String bookId, String memberId) {
        Book book = findBookById(bookId);
        Member member = findMemberById(memberId);

        if (book == null) {
            System.out.println("Error: Book not found.");
            return;
        }
        if (member == null) {
            System.out.println("Error: Member not found.");
            return;
        }
        if (book.isIssued()) {
            System.out.println("Error: Book is already issued.");
            return;
        }

        book.setIssued(true, member);
        member.issueBook(book);
        System.out.println("Successfully issued '" + book.getTitle() + "' to " + member.getName());
    }

    public void returnBook(String bookId) {
        Book book = findBookById(bookId);

        if (book == null) {
            System.out.println("Error: Book not found.");
            return;
        }
        if (!book.isIssued()) {
            System.out.println("Error: Book is not currently issued.");
            return;
        }

        Member member = book.getIssuedTo();
        if (member != null) {
            member.returnBook(book);
            book.setIssued(false, null); 
            System.out.println("Successfully returned '" + book.getTitle() + "' from " + member.getName());
        } else {
            System.out.println("Error: Book is marked as issued, but no member is recorded. Returning to library.");
            book.setIssued(false, null);
        }
    }
}

class Book {
    private String id;
    private String title;
    private String author;
    private boolean isIssued;
    private Member issuedTo; 

    public Book(String id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isIssued = false; 
        this.issuedTo = null;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public boolean isIssued() {
        return isIssued;
    }

    public Member getIssuedTo() {
        return issuedTo;
    }
    
    public void setIssued(boolean issued, Member member) {
        this.isIssued = issued;
        this.issuedTo = member;
    }

    @Override
    public String toString() {
        String status;
        if (isIssued) {
            status = "Issued to: " + issuedTo.getName() + " (ID: " + issuedTo.getId() + ")";
        } else {
            status = "Available";
        }
        return "ID: " + id + ", Title: '" + title + "', Author: " + author + ", Status: " + status;
    }
}

class Member {
    private String id;
    private String name;
    private List<Book> booksIssued;

    public Member(String id, String name) {
        this.id = id;
        this.name = name;
        this.booksIssued = new ArrayList<>(); 
    }
    
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Book> getBooksIssued() {
        return booksIssued;
    }
    
    public void issueBook(Book book) {
        booksIssued.add(book);
    }
    
    public void returnBook(Book book) {
        booksIssued.remove(book);
    }
    
    @Override
    public String toString() {
        return "ID: " + id + ", Name: " + name + ", Books Issued: " + booksIssued.size();
    }
}

