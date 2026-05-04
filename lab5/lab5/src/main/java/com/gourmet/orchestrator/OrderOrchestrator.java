package com.gourmet.orchestrator;

import com.gourmet.order.OrderServiceGrpc;
import com.gourmet.order.UpdateStatusRequest;
import com.gourmet.order.UpdateStatusResponse;

import com.gourmet.kitchen.KitchenServiceGrpc;
import com.gourmet.kitchen.TicketRequest;
import com.gourmet.kitchen.TicketResponse;
import com.gourmet.kitchen.RejectRequest;
import com.gourmet.kitchen.RejectResponse;

import com.gourmet.accounting.AccountingServiceGrpc;
import com.gourmet.accounting.AuthorizeRequest;
import com.gourmet.accounting.AuthorizeResponse;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class OrderOrchestrator {

    public static void main(String[] args) {

        // ✅ Vérification des arguments
        if(args.length < 2) {
            System.out.println("Usage: java OrderOrchestrator <orderId> <amount>");
            return;
        }

        String orderId = args[0];
        double amount = Double.parseDouble(args[1]);

        // ✅ Création des canaux gRPC
        ManagedChannel orderChannel = ManagedChannelBuilder.forAddress("localhost", 50051).usePlaintext().build();
        ManagedChannel kitchenChannel = ManagedChannelBuilder.forAddress("localhost", 50052).usePlaintext().build();
        ManagedChannel accountingChannel = ManagedChannelBuilder.forAddress("localhost", 50053).usePlaintext().build();

        // ✅ Création des stubs (blocking)
        OrderServiceGrpc.OrderServiceBlockingStub orderStub = OrderServiceGrpc.newBlockingStub(orderChannel);
        KitchenServiceGrpc.KitchenServiceBlockingStub kitchenStub = KitchenServiceGrpc.newBlockingStub(kitchenChannel);
        AccountingServiceGrpc.AccountingServiceBlockingStub accountingStub = AccountingServiceGrpc.newBlockingStub(accountingChannel);

        try {
            // 1️⃣ Update Order → APPROVAL_PENDING
            UpdateStatusRequest updatePending = UpdateStatusRequest.newBuilder()
                    .setOrderId(orderId)
                    .setStatus("APPROVAL_PENDING")
                    .build();
            UpdateStatusResponse resPending = orderStub.updateStatus(updatePending);
            System.out.println("Order status updated to APPROVAL_PENDING: " + resPending.getAcknowledged());

            // 2️⃣ Create Kitchen Ticket
            TicketRequest ticketReq = TicketRequest.newBuilder()
                    .setOrderId(orderId)
                    .build();
            TicketResponse ticketRes = kitchenStub.createTicket(ticketReq);

            if(!ticketRes.getSuccess()) {
                System.err.println("Kitchen ticket creation failed! Stopping process.");
                return;
            }
            System.out.println("Kitchen ticket created successfully.");

            // 3️⃣ Authorize Card
            AuthorizeRequest authReq = AuthorizeRequest.newBuilder()
                    .setOrderId(orderId)
                    .setAmount(amount)
                    .build();
            AuthorizeResponse authRes = accountingStub.authorizeCard(authReq);

            if(!authRes.getAuthorized()) {
                System.err.println("Card not authorized! Triggering compensation...");

                // 3a️⃣ Revert Kitchen ticket
                RejectRequest rejectReq = RejectRequest.newBuilder()
                        .setOrderId(orderId)
                        .build();
                RejectResponse rejectRes = kitchenStub.rejectTicket(rejectReq);
                if(rejectRes.getAcknowledged()) {
                    System.out.println("Kitchen ticket rejected successfully");
                } else {
                    System.err.println("Failed to reject kitchen ticket");
                }

                // 3b️⃣ Update Order → REJECTED
                UpdateStatusRequest updateRejected = UpdateStatusRequest.newBuilder()
                        .setOrderId(orderId)
                        .setStatus("REJECTED")
                        .build();
                UpdateStatusResponse resRejected = orderStub.updateStatus(updateRejected);
                System.out.println("Order status updated to REJECTED: " + resRejected.getAcknowledged());

                return; // stop normal flow
            }
            System.out.println("Card authorized successfully.");

            // 4️⃣ Update Order → APPROVED
            UpdateStatusRequest updateApproved = UpdateStatusRequest.newBuilder()
                    .setOrderId(orderId)
                    .setStatus("APPROVED")
                    .build();
            UpdateStatusResponse resApproved = orderStub.updateStatus(updateApproved);
            System.out.println("Order status updated to APPROVED: " + resApproved.getAcknowledged());

        } catch(Exception e) {
            e.printStackTrace();
        } finally {
            // ✅ Fermeture des channels
            orderChannel.shutdown();
            kitchenChannel.shutdown();
            accountingChannel.shutdown();
        }
    }
}