package com.gourmet.accounting;

import io.grpc.Server;
import io.grpc.ServerBuilder;

public class AccountingServiceServer {
    public static void main(String[] args) throws Exception {
        Server server = ServerBuilder.forPort(50053)
                .addService(new AccountingServiceImpl())
                .build()
                .start();

        System.out.println("AccountingService started on port 50053");
        server.awaitTermination();
    }
}