package org.example.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.io.IOException;

public class UnaryServer {

    public static void main(String[] args) throws IOException, InterruptedException {
        BookRepository repository = new BookRepository();

        Server server = ServerBuilder.forPort(9090)
                .addService(new BookLookupServiceImpl(repository)) // unary
                .addService(new BookCatalogServiceImpl(repository)) // streaming
                .build();

        server.start();
        System.out.println("Serveur gRPC en marche sur le port 9090 ...");
        server.awaitTermination();
    }
}