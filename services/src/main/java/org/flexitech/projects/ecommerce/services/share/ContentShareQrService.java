package org.flexitech.projects.ecommerce.services.share;

public interface ContentShareQrService {
	String getOrGenerateQrImageUrl(Long contentShareId, String target);

    String getExistingQrImagePath(Long contentShareId, String target);
}
