package org.flexitech.projects.ecommerce.services.share;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.utils.CommonUtils;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.share.ContentShareDTO;
import org.flexitech.projects.ecommerce.dto.share.ContentShareQRDTO;
import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.flexitech.projects.ecommerce.persistence.entities.share.ContentShare;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.item.ItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.share.ContentShareRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ContentShareServiceImpl implements ContentShareService {

	private final ContentShareRepository contentShareRepository;
	private final AuthenticationService authenticationService;
	private final ItemRepository itemRepository;

	private final ContentShareQrService contentShareQrService;

	private final ImageUtils imageUtils;

	@Override
	public ContentShareDTO findByCode(String code) {
		ContentShare c = contentShareRepository.findByCode(code).orElse(null);
		if (c == null)
			return null;
		return new ContentShareDTO(c);
	}

	@Override
	public List<ContentShareDTO> findByItems(Long itemId) {
	    return contentShareRepository.findByItemId(itemId).stream()
	            .map(this::resolveImagePath)
	            .collect(Collectors.toList());
	}

	@Override
	@Transactional
	public ContentShareDTO manage(ContentShareDTO dto) {
		ContentShare share = null;
		Date current = new Date();
		User user = authenticationService.getLoggedInUser();
		boolean isNew = true;
		boolean codeGeneratedSuccessfully = false;

		if (CommonValidators.validLong(dto.getId())) {
			share = this.contentShareRepository.findById(dto.getId())
					.orElseThrow(() -> new RuntimeException("Invalid id."));
			share.setUpdatedBy(user);
			share.setUpdatedTime(current);
			isNew = false;
		} else {
			share = new ContentShare();
			share.setCreatedBy(user);
			share.setCreatedTime(current);
		}

		if (CommonValidators.validLong(dto.getItemId())) {
			Item item = itemRepository.findById(dto.getItemId())
					.orElseThrow(() -> new RuntimeException("Invalid item id."));
			share.setItem(item);
		}

		boolean needsCode = isNew || share.getCode() == null;

		if (needsCode) {
			int maxRetries = 5;

			for (int attempt = 0; attempt < maxRetries; attempt++) {
				String generatedCode = CommonUtils.generateRandomCode().toLowerCase();

				if (contentShareRepository.findByCode(generatedCode).isEmpty()) {
					share.setCode(generatedCode);
					codeGeneratedSuccessfully = true;
					break;
				}
			}

			if (!codeGeneratedSuccessfully) {
				throw new RuntimeException("System failed to generate a unique share code after " + maxRetries
						+ " attempts. Please try again.");
			}
		}

		ContentShare saved = contentShareRepository.save(share);

		contentShareQrService.getOrGenerateQrImageUrl(saved.getId(), dto.getTarget());

		ContentShare refreshed = contentShareRepository.findById(saved.getId())
				.orElseThrow(() -> new RuntimeException("Share not found after save."));

		return resolveImagePath(refreshed);
	}

	private ContentShareDTO resolveImagePath(ContentShare cs) {
		ContentShareDTO cc = new ContentShareDTO(cs);
		if (CommonValidators.validList(cc.getContentShareQRs())) {
			for (ContentShareQRDTO d : cc.getContentShareQRs()) {
				if (CommonValidators.validString(d.getFilePath()))
					d.setFilePath(imageUtils.getImageUrl(d.getFilePath()));
			}
		}
		return cc;
	}
}