package org.flexitech.projects.ecommerce.services.color;

import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.dto.color.ColorTemplateDTO;
import org.flexitech.projects.ecommerce.persistence.entities.color.ColorTemplate;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.color.ColorTemplateRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ColorTemplateServiceImpl implements ColorTemplateService {

	private final AuthenticationService authenticationService;
	private final ColorTemplateRepository colorTemplateRepository;

	public ColorTemplateServiceImpl(ColorTemplateRepository colorTemplateRepository,
			AuthenticationService authenticationService) {
		this.authenticationService = authenticationService;
		this.colorTemplateRepository = colorTemplateRepository;
	}

	@Override
	public ColorTemplateDTO manageColorTemplate(ColorTemplateDTO dto) throws Exception {
		ColorTemplate c = null;
		User loggedUser = authenticationService.getLoggedInUser();
		Date current = new Date();
		if (CommonValidators.validLong(dto.getId())) {
			c = this.colorTemplateRepository.findById(dto.getId())
					.orElseThrow(() -> new EntityNotFoundException("Color template doesn't exist!"));
			c.setUpdatedBy(loggedUser);
			c.setUpdatedTime(current);
		} else {
			c = new ColorTemplate();
			c.setCreatedBy(loggedUser);
			c.setCreatedTime(current);
		}

		c.setName(dto.getName());
		c.setCode(dto.getCode());
		c.setStatus(dto.getStatus());
		c.setSequence(dto.getSequence());

		c = colorTemplateRepository.save(c);

		return new ColorTemplateDTO(c);
	}

	@Override
	public ColorTemplateDTO getColorTemplateById(Long id) throws Exception {
		ColorTemplate c = this.colorTemplateRepository.findById(id)
				.orElseThrow(()-> new EntityNotFoundException("Color template doesn't exist!"));
		return new ColorTemplateDTO(c);
	}

	@Override
	public List<ColorTemplateDTO> getAllByStatus(Integer status) {
		return colorTemplateRepository.findAllByStatusOrNullOrderBySequenceAsc(status)
				.stream().map(ColorTemplateDTO::new).toList();
	}

	@Override
	public boolean deleteColorTemplate(Long id) throws Exception {
		ColorTemplate c = this.colorTemplateRepository.findById(id)
				.orElseThrow(()-> new EntityNotFoundException("Color template doesn't exist!"));
		this.colorTemplateRepository.delete(c);
		return true;
	}

	@Override
	public boolean isNameAlreadyExist(String name, Long ignoreId) {
		return colorTemplateRepository.findByNameAndIgnoreId(name, ignoreId).isPresent();
	}

	@Override
	public boolean isCodeAlreadyExist(String code, Long ignoreId) {
		return colorTemplateRepository.findByCodeAndIgnoreId(code, ignoreId).isPresent();
	}

}
