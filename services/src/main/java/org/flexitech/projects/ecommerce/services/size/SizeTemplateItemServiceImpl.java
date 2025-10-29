package org.flexitech.projects.ecommerce.services.size;

import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.size.SizeTemplateItemDTO;
import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplate;
import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplateItem;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.size.SizeTemplateItemRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.size.SizeTemplateRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SizeTemplateItemServiceImpl implements SizeTemplateItemService {

	private final SizeTemplateItemRepository sizeTemplateItemRepository;
	private final SizeTemplateRepository sizeTemplateRepository;
	private final AuthenticationService authenticationService;

	public SizeTemplateItemServiceImpl(SizeTemplateItemRepository sizeTemplateItemRepository,
			SizeTemplateRepository sizeTemplateRepository, AuthenticationService authenticationService) {
		this.sizeTemplateItemRepository = sizeTemplateItemRepository;
		this.sizeTemplateRepository = sizeTemplateRepository;
		this.authenticationService = authenticationService;
	}

	@Override
	public SizeTemplateItemDTO manageSizeTemplateItem(SizeTemplateItemDTO dto) {
		SizeTemplateItem item;
		User user = authenticationService.getLoggedInUser();
		Date current = new Date();

		if (CommonValidators.validLong(dto.getId())) {
			// Update existing
			item = sizeTemplateItemRepository.findById(dto.getId())
					.orElseThrow(() -> new EntityNotFoundException("Size template item doesn't exist!"));
			item.setUpdatedBy(user);
			item.setUpdatedTime(current);
		} else {
			// Create new
			item = new SizeTemplateItem();
			item.setCreatedBy(user);
			item.setUpdatedBy(user);
		}

		// Link to SizeTemplate
		if (CommonValidators.validLong(dto.getTemplateId())) {
			SizeTemplate template = sizeTemplateRepository.findById(dto.getTemplateId())
					.orElseThrow(() -> new EntityNotFoundException("Size template not found!"));
			item.setSizeTemplate(template);
		} else {
			throw new IllegalArgumentException("Size template ID is required!");
		}

		// Set fields
		item.setName(dto.getName());
		item.setDescription(dto.getDescription());
		item.setSequence(dto.getSequence());
		item.setStatus(dto.getStatus());

		// Save
		item = sizeTemplateItemRepository.save(item);

		return new SizeTemplateItemDTO(item);
	}

	@Override
	public SizeTemplateItemDTO getSizeTemplateItemById(Long id) throws Exception {
		SizeTemplateItem item = sizeTemplateItemRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Size template item doesn't exist!"));
		return new SizeTemplateItemDTO(item);
	}

	@Override
	public List<SizeTemplateItemDTO> getAllSizeTemplateItemByTemplateAndStatus(Long templateId, Integer status) {
		return sizeTemplateItemRepository.findBySizeTemplateIdAndStatus(templateId, status).stream()
				.map(SizeTemplateItemDTO::new).toList();
	}

	@Override
	public void deleteSizeTemplateItem(Long id) throws Exception {
		SizeTemplateItem item = sizeTemplateItemRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Size template item doesn't exist!"));
		sizeTemplateItemRepository.delete(item);
	}
}
