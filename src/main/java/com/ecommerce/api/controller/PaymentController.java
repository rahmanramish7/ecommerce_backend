package com.ecommerce.api.controller;

import com.ecommerce.api.dto.request.PaymentRequest;
import com.ecommerce.api.dto.response.PaymentResponse;
import com.ecommerce.api.entity.Payment;
import com.ecommerce.api.entity.User;
import com.ecommerce.api.exception.ResourceNotFoundException;
import com.ecommerce.api.repository.UserRepository;
import com.ecommerce.api.service.PaymentService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentService paymentService;
	private final UserRepository userRepository;

	public PaymentController(PaymentService paymentService, UserRepository userRepository) {
		this.paymentService = paymentService;
		this.userRepository = userRepository;
	}

	@PostMapping
	public PaymentResponse pay(@RequestBody PaymentRequest request, @AuthenticationPrincipal String username // ✅ FIX
	) {
		User user = userRepository.findByUsernameAndDeletedFalse(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		Payment payment = paymentService.processPayment(request.getOrderId(), user);

		return new PaymentResponse(payment.getStatus().name(), payment.getPaymentRef(),
				"Payment " + payment.getStatus().name().toLowerCase());
	}
}
