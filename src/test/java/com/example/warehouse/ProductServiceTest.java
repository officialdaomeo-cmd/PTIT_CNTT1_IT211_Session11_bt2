package com.example.warehouse;

import com.example.warehouse.ProductService.Product;
import com.example.warehouse.ProductService.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.verification.VerificationMode;

import java.util.Optional;

import static jdk.internal.classfile.impl.verifier.VerifierImpl.verify;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void shouldAddStock_WhenProductExists() {
        Product product = new Product("P001", 10);

        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int newStock = productService.updateStock("P001", 5);

        assertThat(newStock).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);

        verify(productRepository, never()).findById("P001");
        verify(productRepository, never()).save(product);
    }

    @org.junit.Test
    public void shouldSubtractStock_WhenProductExistsAndStockIsEnough() {
        Product product = new Product("P001", 10);

        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int newStock = productService.updateStock("P001", -4);

        assertThat(newStock).isEqualTo(6);
        assertThat(product.getStockQuantity()).isEqualTo(6);

        verify(productRepository, never()).findById("P001");
        verify(productRepository, never()).save(product);
    }

    @Test
    void shouldThrowException_WhenSubtractQuantityGreaterThanCurrentStock() {
        Product product = new Product("P001", 10);

        when(productRepository.findById("P001")).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock("P001", -15))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");

        assertThat(product.getStockQuantity()).isEqualTo(10);

        verify(productRepository, never()).findById("P001");
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldThrowException_WhenProductDoesNotExist() {
        when(productRepository.findById("P999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("P999", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: P999");

        verify(productRepository, never()).findById("P999");
        verify(productRepository, never()).save(any(Product.class));
    }

    @org.testng.annotations.Test
    void shouldCallSave_WhenStockUpdatedSuccessfully() {
        Product product = new Product("P001", 20);

        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        int newStock = productService.updateStock("P001", 10);

        assertThat(newStock).isEqualTo(30);

        verify(productRepository, times(1)).save(product);
    }

    @Test
    void shouldNotCallSave_WhenResultingStockIsNegative() {
        Product product = new Product("P001", 3);

        when(productRepository.findById("P001")).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock("P001", -4))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");

        verify(productRepository, never()).save(any(Product.class));
    }
}