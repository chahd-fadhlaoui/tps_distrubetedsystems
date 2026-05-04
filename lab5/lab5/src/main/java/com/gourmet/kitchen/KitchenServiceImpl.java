package com.gourmet.kitchen;

import io.grpc.stub.StreamObserver;

public class KitchenServiceImpl extends KitchenServiceGrpc.KitchenServiceImplBase {

    @Override
    public void createTicket(TicketRequest request, StreamObserver<TicketResponse> responseObserver) {
        System.out.println("Creating kitchen ticket for order " + request.getOrderId());

        TicketResponse response = TicketResponse.newBuilder()
                .setSuccess(true) // tu peux mettre false pour tester l'erreur
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}