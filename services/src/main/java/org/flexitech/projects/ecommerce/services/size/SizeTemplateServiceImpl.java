package org.flexitech.projects.ecommerce.services.size;

import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.size.SizeTemplateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.size.SizeTemplate;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.size.SizeTemplateRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SizeTemplateServiceImpl implements SizeTemplateService {

	private final SizeTemplateRepository sizeTemplateRepository;
	private final AuthenticationService authenticationService;

	public SizeTemplateServiceImpl(SizeTemplateRepository sizeTemplateRepository,
			AuthenticationService authenticationService) {
		this.sizeTemplateRepository = sizeTemplateRepository;
		this.authenticationService = authenticationService;
	}

	@Override
	public SizeTemplateDTO manageSizeTemplate(SizeTemplateDTO dto) throws Exception {
		SizeTemplate size = null;
		User user = this.authenticationService.getLoggedInUser();
		Date current = new Date();
		if (CommonValidators.validLong(dto.getId())) {
			size = this.sizeTemplateRepository.findById(dto.getId())
					.orElseThrow(() -> new EntityNotFoundException("Size template doesn't exist!"));
			size.setUpdatedBy(user);
			size.setUpdatedTime(current);
		} else {
			size = new SizeTemplate();
			size.setCreatedBy(user);
			size.setUpdatedBy(user);
		}

		size.setName(dto.getName());
		size.setSequence(dto.getSequence());
		size.setStatus(dto.getStatus());

		size = this.sizeTemplateRepository.save(size);

		return new SizeTemplateDTO(size);
	}

	@Override
	public SizeTemplateDTO getSizeTemplateById(Long id) throws Exception {
		SizeTemplate size = this.sizeTemplateRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Size template doesn't exist!"));

		return new SizeTemplateDTO(size);
	}

	@Override
	public List<SizeTemplateDTO> getAllSizeTemplateByStatus(Integer status) {
		return this.sizeTemplateRepository.findByStatusOrNull(status).stream().map(SizeTemplateDTO::new).toList();
	}

	@Override
	public void deleteSizeTemplate(Long id) throws Exception {
		SizeTemplate size = this.sizeTemplateRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Size template doesn't exist!"));
		sizeTemplateRepository.delete(size);
	}

}
