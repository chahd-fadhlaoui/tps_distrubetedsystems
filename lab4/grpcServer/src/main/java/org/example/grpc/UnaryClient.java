package org.example.grpc;

import org.example.grpc.generated.Book;
import org.example.grpc.generated.BookLookupServiceGrpc;
import org.example.grpc.generated.BookRequest;
import org.example.grpc.generated.BookCatalogServiceGrpc;
import org.example.grpc.generated.CategoryRequest;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.Iterator;

public class UnaryClient {

    public static void main(String[] args) {
        // --------------------------
        // 1️⃣ Ouvrir channel vers serveur
        // --------------------------
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9090)
                .usePlaintext() // pas SSL
                .build();

        // --------------------------
        // 2️⃣ Unary stub (GetBookById)
        // --------------------------
        BookLookupServiceGrpc.BookLookupServiceBlockingStub unaryStub =
                BookLookupServiceGrpc.newBlockingStub(channel);

        int bookId = 1; // tu peux changer l'id
        BookRequest unaryRequest = BookRequest.newBuilder().setBookId(bookId).build();

        try {
            Book book = unaryStub.getBookById(unaryRequest);
            System.out.println("=== Unary call ===");
            System.out.println("Book trouvé : " + book);
        } catch (Exception e) {
            System.out.println("Erreur unary : " + e.getMessage());
        }

        // --------------------------
        // 3️⃣ Streaming stub (ListBooksByCategory)
        // --------------------------
        BookCatalogServiceGrpc.BookCatalogServiceBlockingStub streamingStub =
                BookCatalogServiceGrpc.newBlockingStub(channel);

        CategoryRequest streamRequest = CategoryRequest.newBuilder()
                .setCategory("Fiction") // tu peux changer la category
                .build();

        System.out.println("\n=== Streaming call ===");
        Iterator<Book> booksIterator = streamingStub.listBooksByCategory(streamRequest);

        while (booksIterator.hasNext()) {
            Book b = booksIterator.next();
            System.out.println("Book streaming : " + b);
        }

        // --------------------------
        // 4️⃣ Fermer channel
        // --------------------------
        channel.shutdown();
    }
}