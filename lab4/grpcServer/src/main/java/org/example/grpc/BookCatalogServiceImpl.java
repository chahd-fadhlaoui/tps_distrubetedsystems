package org.example.grpc;

import org.example.grpc.generated.Book;
import org.example.grpc.generated.BookCatalogServiceGrpc;
import org.example.grpc.generated.CategoryRequest;

import io.grpc.stub.StreamObserver;

import java.util.List;

public class BookCatalogServiceImpl extends BookCatalogServiceGrpc.BookCatalogServiceImplBase {

    private final BookRepository repository;

    public BookCatalogServiceImpl(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public void listBooksByCategory(CategoryRequest request, StreamObserver<Book> responseObserver) {
        List<Book> books = repository.findByCategory(request.getCategory());
        for (Book b : books) {
            responseObserver.onNext(b); // envoie chaque book
        }
        responseObserver.onCompleted(); // fin du stream
    }
}