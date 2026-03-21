package org.flexitech.projects.ecommerce.commons.exceptions;

public class EntityNotFoundException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 7792813299812257785L;

	public EntityNotFoundException(String message) {
		super(message);
	}
}
