package com.gourmet.kitchen;

import io.grpc.Server;
import io.grpc.ServerBuilder;

public class KitchenServiceServer {
    public static void main(String[] args) throws Exception {
        Server server = ServerBuilder.forPort(50052)
                .addService(new KitchenServiceImpl())
                .build()
                .start();

        System.out.println("KitchenService started on port 50052");
        server.awaitTermination();
    }
}