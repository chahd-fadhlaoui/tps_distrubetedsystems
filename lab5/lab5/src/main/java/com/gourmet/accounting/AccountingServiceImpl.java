package com.gourmet.accounting;

import io.grpc.stub.StreamObserver;

public class AccountingServiceImpl extends AccountingServiceGrpc.AccountingServiceImplBase {

    @Override
    public void authorizeCard(AuthorizeRequest request, StreamObserver<AuthorizeResponse> responseObserver) {
        System.out.println("Authorizing card for order " + request.getOrderId() + " amount " + request.getAmount());

        AuthorizeResponse response = AuthorizeResponse.newBuilder()
                .setAuthorized(false) // tu peux mettre false pour tester l'erreur
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}