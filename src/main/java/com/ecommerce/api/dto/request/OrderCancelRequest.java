package com.ecommerce.api.dto.request;


public class OrderCancelRequest {
	
	private String reason;
	
	public OrderCancelRequest() {
	}
	
	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}
	
}