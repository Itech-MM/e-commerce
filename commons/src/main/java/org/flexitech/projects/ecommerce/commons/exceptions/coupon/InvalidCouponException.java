package org.flexitech.projects.ecommerce.commons.exceptions.coupon;

public class InvalidCouponException extends RuntimeException{

	

	/**
	 * 
	 */
	private static final long serialVersionUID = -7672887048808839608L;
	
	public InvalidCouponException(String error) {
		super(error);
	}

}
