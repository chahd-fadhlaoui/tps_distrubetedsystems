package org.example.grpc;

import org.example.grpc.generated.Book;
import org.example.grpc.generated.Author;
import org.example.grpc.generated.Publisher;

import java.util.ArrayList;
import java.util.List;

public class BookRepository {

    private final List<Book> books = new ArrayList<>();

    public BookRepository() {
        // Ajouter quelques livres
        books.add(Book.newBuilder()
                .setId(1)
                .setTitle("Le Petit Prince")
                .setCategory("Fiction")
                .setPrice(15.5)
                .setPublicationYear(1943)
                .setAuthor(Author.newBuilder().setId(1).setFirstName("Antoine").setLastName("de Saint-Exupéry").build())
                .setPublisher(Publisher.newBuilder().setId(1).setName("Gallimard").setCountry("France").build())
                .build());

        books.add(Book.newBuilder()
                .setId(2)
                .setTitle("Clean Code")
                .setCategory("Education")
                .setPrice(35.0)
                .setPublicationYear(2008)
                .setAuthor(Author.newBuilder().setId(2).setFirstName("Robert").setLastName("Martin").build())
                .setPublisher(Publisher.newBuilder().setId(2).setName("Prentice Hall").setCountry("USA").build())
                .build());
    }

    public Book findById(int id) {
        for (Book b : books) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    public List<Book> findByCategory(String category) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (b.getCategory().equalsIgnoreCase(category)) result.add(b);
        }
        return result;
    }
}