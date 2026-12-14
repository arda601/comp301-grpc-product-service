package com.example.product.client;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import com.google.protobuf.InvalidProtocolBufferException;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

public class ProductClient {

    private static final String HOST = "localhost";
    private static final int PORT = 9090;

    public static void main(String[] args) throws InterruptedException {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(HOST, PORT)
                .usePlaintext()
                .build();

        try {
            ProductServiceGrpc.ProductServiceBlockingStub blockingStub =
                    ProductServiceGrpc.newBlockingStub(channel);

            // Task 4.1: Unary RPC - GetProduct for at least 3 existing product IDs
            System.out.println("=== Task 4.1: GetProduct (Existing IDs) ===");
            int[] sampleIds = {1, 3, 6};
            for (int id : sampleIds) {
                ProductRequest request = ProductRequest.newBuilder()
                        .setProductId(id)
                        .build();
                Product product = blockingStub.getProduct(request);
                printProduct(product);
            }

            // Task 4.1: Unary RPC - GetAvailableProducts
            System.out.println("\n=== Task 4.1: GetAvailableProducts ===");
            ProductListResponse availableResponse = blockingStub.getAvailableProducts(
                    ProductListRequest.newBuilder().build()
            );
            System.out.println("Available product count: " + availableResponse.getProductsCount());
            for (Product product : availableResponse.getProductsList()) {
                printProduct(product);
            }

            // Task 4.2: Error Handling - NOT_FOUND
            System.out.println("\n=== Task 4.2: Error Handling (NOT_FOUND) ===");
            try {
                blockingStub.getProduct(ProductRequest.newBuilder().setProductId(999).build());
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                    System.out.println("Verified NOT_FOUND status: " + e.getStatus().getDescription());
                } else {
                    System.out.println("Unexpected gRPC error: " + e.getStatus());
                }
            }

            // Task 4.3: Deadline Handling (2 seconds)
            System.out.println("\n=== Task 4.3: Deadline Handling (2s) ===");
            try {
                Product product = blockingStub
                        .withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder().setProductId(2).build());
                System.out.println("Call succeeded within 2-second deadline:");
                printProduct(product);
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() == Status.Code.DEADLINE_EXCEEDED) {
                    System.out.println("Verified DEADLINE_EXCEEDED status: " + e.getStatus().getDescription());
                } else {
                    System.out.println("gRPC error during deadline test: " + e.getStatus());
                }
            }

            // Task 4.4: Server Streaming - StreamProducts
            System.out.println("\n=== Task 4.4: Server Streaming (StreamProducts) ===");
            Iterator<Product> productStream = blockingStub.streamProducts(
                    ProductListRequest.newBuilder().build()
            );
            while (productStream.hasNext()) {
                Product streamedProduct = productStream.next();
                System.out.print("[Streamed] ");
                printProduct(streamedProduct);
            }
            System.out.println("Stream completed.");

            // Task 5.1: Protobuf Serialization & Deserialization
            System.out.println("\n=== Task 5.1: Protobuf Serialization & Deserialization ===");
            runSerializationDemo();

        } finally {
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
            System.out.println("\nChannel closed gracefully.");
        }
    }

    private static void printProduct(Product product) {
        System.out.printf("ID: %d | Name: %s | Category: %s | Price: $%.2f | Available: %s | Rating: %.1f/5.0 | Desc: %s%n",
                product.getProductId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getAvailable(),
                product.getRating(),
                product.getDescription());
    }

    private static void runSerializationDemo() {
        ProductRequest request = ProductRequest.newBuilder()
                .setProductId(150)
                .build();

        byte[] data = request.toByteArray();
        StringBuilder hexBuilder = new StringBuilder();
        for (byte value : data) {
            hexBuilder.append(String.format("%02X ", value & 0xFF));
        }
        System.out.println("Serialized ProductRequest(150) hex: " + hexBuilder.toString().trim());

        try {
            ProductRequest decoded = ProductRequest.parseFrom(data);
            System.out.println("Deserialized productId: " + decoded.getProductId());
        } catch (InvalidProtocolBufferException e) {
            System.err.println("Failed to parse ProductRequest bytes: " + e.getMessage());
        }
    }
}