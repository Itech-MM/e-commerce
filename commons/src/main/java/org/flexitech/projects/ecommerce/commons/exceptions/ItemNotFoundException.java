package org.flexitech.projects.ecommerce.commons.exceptions;

public class ItemNotFoundException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6030387584414670146L;
	
	public ItemNotFoundException(String message) {
		super(message);
	}

}
