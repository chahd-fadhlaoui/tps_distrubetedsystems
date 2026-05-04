package org.example.grpc;

import org.example.grpc.generated.Book;
import org.example.grpc.generated.BookLookupServiceGrpc;
import org.example.grpc.generated.BookRequest;

import io.grpc.stub.StreamObserver;

public class BookLookupServiceImpl extends BookLookupServiceGrpc.BookLookupServiceImplBase {

    private final BookRepository repository;

    // constructeur pour recevoir repository
    public BookLookupServiceImpl(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public void getBookById(BookRequest request, StreamObserver<Book> responseObserver) {
        int id = request.getBookId();
        Book book = repository.findById(id);

        if (book != null) {
            responseObserver.onNext(book);   // envoie book au client
            responseObserver.onCompleted();  // termine le call
        } else {
            responseObserver.onError(new Exception("Book with id " + id + " not found")); // erreur
        }
    }
}