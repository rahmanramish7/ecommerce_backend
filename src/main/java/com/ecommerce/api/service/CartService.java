package com.ecommerce.api.service;

import com.ecommerce.api.entity.*;
import com.ecommerce.api.exception.BusinessException;
import com.ecommerce.api.exception.ResourceNotFoundException;
import com.ecommerce.api.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    // -----------------------------
    // Get or create cart
    // -----------------------------
    public Cart getOrCreateCart(User user) {

        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    // -----------------------------
    // Add product to cart
    // -----------------------------
    public void addProductToCart(User user, Long productId, int quantity) {

    	if (quantity <= 0) {
    	    throw new BusinessException("Quantity must be greater than zero");
    	}
    	Product product = productRepository
    	        .findByIdAndDeletedFalse(productId)
    	        .orElseThrow(() ->
    	                new ResourceNotFoundException("Product not found")
    	        );



    	if (product.getStock() < quantity) {
    	    throw new BusinessException("Not enough stock available");
    	}


        Cart cart = getOrCreateCart(user);

        cartItemRepository.findByCartAndProduct(cart, product)
                .ifPresentOrElse(
                        // Product already in cart → update quantity
                        cartItem -> {
                            int newQty = cartItem.getQuantity() + quantity;

                            if (newQty > product.getStock()) {
                                throw new BusinessException("Quantity exceeds stock");
                            }


                            cartItem.setQuantity(newQty);
                            cartItemRepository.save(cartItem);
                        },
                        // Product not in cart → create new CartItem
                        () -> {
                            CartItem cartItem = new CartItem();
                            cartItem.setCart(cart);
                            cartItem.setProduct(product);
                            cartItem.setQuantity(quantity);
                            cartItemRepository.save(cartItem);
                        }
                );
    }

    // -----------------------------
    // View cart items
    // -----------------------------
    public List<CartItem> getCartItems(User user) {
        Cart cart = getOrCreateCart(user);
        return cartItemRepository.findAllByCart(cart);
    }

    // -----------------------------
    // Remove product from cart
    // -----------------------------
    public void removeProductFromCart(User user, Long productId) {

        Cart cart = getOrCreateCart(user);

        Product product = productRepository
                .findByIdAndDeletedFalse(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found")
                );

        CartItem cartItem = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElseThrow(() ->
                        new BusinessException("Product not in cart")
                );

        cartItemRepository.delete(cartItem);
    }

    // -----------------------------
    // Clear cart (used after order)
    // -----------------------------
    public void clearCart(Cart cart) {
        cartItemRepository.deleteByCart(cart);
    }
}








//
//Cart belongs to this user
//Product belongs to this cart
//One cart item per product (because of DB unique constraint)
