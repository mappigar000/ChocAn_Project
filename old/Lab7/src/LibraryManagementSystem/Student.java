
package LibraryManagementSystem; 

import java.util.ArrayList;

public class Student {
    public int studentID;
    public String name;
    public ArrayList<Book> borrowedBooks;

    void addBook(Book b) {
        borrowedBooks.add(b);
        b.isAvailable = false;
    }

    void returnList() {
        for (int i = 0; i < borrowedBooks.size(); i++) {
            borrowedBooks.get(i);
        }
    }
}
