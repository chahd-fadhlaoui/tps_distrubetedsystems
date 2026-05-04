package com.gourmet.order;

import io.grpc.Server;
import io.grpc.ServerBuilder;

public class OrderServiceServer {
    public static void main(String[] args) throws Exception {
        Server server = ServerBuilder.forPort(50051)
                .addService(new OrderServiceImpl())
                .build()
                .start();

        System.out.println("OrderService started on port 50051");
        server.awaitTermination();
    }
}