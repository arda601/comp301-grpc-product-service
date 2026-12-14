package com.example.product.server;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import com.example.product.repository.ProductRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.List;
import java.util.Optional;

public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    // Görev 4.3 (Deadline testi) için true yapıldığında GetProduct 3 saniye gecikmeli yanıt verir.
    // Normal gösterim için false bırakılmalıdır.
    private static final boolean SIMULATE_DEADLINE_DELAY = false;

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void getProduct(ProductRequest request, StreamObserver<Product> responseObserver) {
        try {
            if (SIMULATE_DEADLINE_DELAY) {
                Thread.sleep(3000);
            }

            int productId = request.getProductId();
            Optional<Product> productOpt = repository.findById(productId);

            if (productOpt.isEmpty()) {
                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Product not found with ID: " + productId)
                                .asRuntimeException()
                );
                return;
            }

            responseObserver.onNext(productOpt.get());
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(
                    Status.CANCELLED
                            .withDescription("Request interrupted")
                            .withCause(e)
                            .asRuntimeException()
            );
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Failed to retrieve product: " + e.getMessage())
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void getAvailableProducts(ProductListRequest request,
                                     StreamObserver<ProductListResponse> responseObserver) {
        try {
            List<Product> availableProducts = repository.findAvailable();
            ProductListResponse response = ProductListResponse.newBuilder()
                    .addAllProducts(availableProducts)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Failed to retrieve available products: " + e.getMessage())
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void streamProducts(ProductListRequest request, StreamObserver<Product> responseObserver) {
        try {
            List<Product> availableProducts = repository.findAvailable();
            for (Product product : availableProducts) {
                responseObserver.onNext(product);
                Thread.sleep(300);
            }
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(
                    Status.CANCELLED
                            .withDescription("Product stream interrupted")
                            .withCause(e)
                            .asRuntimeException()
            );
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Error while streaming products: " + e.getMessage())
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
}