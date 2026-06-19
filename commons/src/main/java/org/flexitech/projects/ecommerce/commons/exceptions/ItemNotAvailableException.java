package org.flexitech.projects.ecommerce.commons.exceptions;

public class ItemNotAvailableException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6636530154402333068L;

	public ItemNotAvailableException(String message) {
		super(message);
	}
}
