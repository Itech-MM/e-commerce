package org.flexitech.projects.ecommerce.services.delivery_method;

import java.util.Date;
import java.util.List;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.exceptions.EntityNotFoundException;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.delivery_method.DeliveryMethodDTO;
import org.flexitech.projects.ecommerce.persistence.entities.delivery_method.DeliveryMethod;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.delivery_method.DeliveryMethodRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeliveryMethodServiceImpl implements DeliveryMethodService {

	private final DeliveryMethodRepository repository;
	private final AuthenticationService authenticationService;
	private final ImageUtils imageUtils;

	@Override
	public DeliveryMethodDTO manageDeliveryMethod(DeliveryMethodDTO dto) throws Exception {
		Date date = new Date();
		User user = authenticationService.getLoggedInUser();
		DeliveryMethod method = null;

		if (CommonValidators.validLong(dto.getId())) {
			method = repository.findById(dto.getId())
					.orElseThrow(() -> new EntityNotFoundException("Delivery method not found id : " + dto.getId()));
			method.setUpdatedBy(user);
			method.setUpdatedTime(date);
		} else {
			method = new DeliveryMethod();
			method.setCreatedBy(user);
			method.setCreatedTime(date);
		}

		method.setName(dto.getName());
		method.setCode(dto.getCode());
		method.setStatus(
				CommonValidators.validInteger(dto.getStatus()) ? dto.getStatus() : ActiveStatus.ACTIVE.getCode());

		method.setOrderFeeStatus(dto.getOrderFee() ? ActiveStatus.ACTIVE.getCode(): ActiveStatus.INACTIVE.getCode());
		
		DeliveryMethod m = repository.save(method);

		if (CommonValidators.isValidObject(dto.getIconImageFile()) && !dto.getIconImageFile().isEmpty()) {
			if (m.getIconImage() != null) {
				imageUtils.deleteImage(m.getIconImage());
			}

			String imagePath = imageUtils.uploadImage(dto.getIconImageFile(), "delivery_method", m.getId());
			m.setIconImage(imagePath);
			m = this.repository.save(m);
		}

		return resolvedImagePath(m);
	}

	@Override
	public List<DeliveryMethodDTO> getAllDeliveryMethodsByStatus(Integer status) {
		return repository.findByStatusOrNull(status).stream().map(this::resolvedImagePath).toList();
	}

	@Override
	public DeliveryMethodDTO getDeliveryMethodById(Long id) throws Exception {
		DeliveryMethod method = repository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Delivery method not found by id : " + id));
		return resolvedImagePath(method);
	}

	@Override
	public void deleteDeliveryMethod(Long id) throws Exception {
		DeliveryMethod method = repository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Delivery method not found by id : " + id));
		repository.delete(method);
	}

	private DeliveryMethodDTO resolvedImagePath(DeliveryMethod b) {

		DeliveryMethodDTO bb = new DeliveryMethodDTO(b);
		bb.setIconImage(imageUtils.getImageUrl(bb.getIconImage()));
		return bb;
	}

}
