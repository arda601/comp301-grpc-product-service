package com.example.product.server;

import com.example.product.repository.ProductRepository;
import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class ProductServer {

    private static final int PORT = 9090;

    public static void main(String[] args) throws IOException, InterruptedException {
        ProductRepository repository = new ProductRepository();
        Server server = ServerBuilder.forPort(PORT)
                .addService(new ProductServiceImpl(repository))
                .build()
                .start();

        System.out.println("ProductService gRPC Server started on localhost:" + PORT);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down gRPC server...");
            server.shutdown();
            try {
                if (!server.awaitTermination(5, TimeUnit.SECONDS)) {
                    server.shutdownNow();
                }
            } catch (InterruptedException e) {
                server.shutdownNow();
                Thread.currentThread().interrupt();
            }
            System.out.println("Server shut down cleanly.");
        }));

        server.awaitTermination();
    }
}