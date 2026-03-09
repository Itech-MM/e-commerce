package org.flexitech.projects.ecommerce.commons.exceptions;

public class CustomerNotFoundException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6636530154402333068L;

	public CustomerNotFoundException(String message) {
		super(message);
	}
}
