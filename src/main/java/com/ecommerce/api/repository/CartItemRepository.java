package com.ecommerce.api.repository;

import com.ecommerce.api.entity.Cart;
import com.ecommerce.api.entity.CartItem;
import com.ecommerce.api.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

    List<CartItem> findAllByCart(Cart cart);

    void deleteByCart(Cart cart);
}


//Why these methods matter
//
//findByCartAndProduct
//→ update quantity instead of inserting duplicate row
//
//findAllByCart
//→ build cart response
//
//deleteByCart
//→ clear cart after order creation



//SELECT *
//FROM cart_items
//WHERE cart_id = ?
//AND product_id = ?