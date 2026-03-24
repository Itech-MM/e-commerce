package org.flexitech.projects.ecommerce.services.payment;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.enums.ActiveStatus;
import org.flexitech.projects.ecommerce.commons.exceptions.EntityNotFoundException;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.payment.PaymentTypeDTO;
import org.flexitech.projects.ecommerce.dto.payment.PaymentTypeSearchDTO;
import org.flexitech.projects.ecommerce.persistence.entities.payment.PaymentType;
import org.flexitech.projects.ecommerce.persistence.entities.user.User;
import org.flexitech.projects.ecommerce.persistence.repositories.payment.PaymentTypeRepository;
import org.flexitech.projects.ecommerce.services.auth.AuthenticationService;
import org.flexitech.projects.ecommerce.services.specifications.payment.PaymentTypeSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentTypeServiceImpl implements PaymentTypeService {

    private final PaymentTypeRepository repository;
    private final AuthenticationService authenticationService;
    private final ImageUtils imageUtils;

    @Override
    public PaymentTypeDTO managePaymentType(PaymentTypeDTO dto) throws Exception {
        PaymentType type = null;
        User loggedUser = authenticationService.getLoggedInUser();
        Date date = new Date();

        if (CommonValidators.validLong(dto.getId())) {
            type = this.repository.findById(dto.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Payment type not found with id: " + dto.getId()));

            type.setUpdatedBy(loggedUser);
            type.setUpdatedTime(date);
        } else {
            type = new PaymentType();
            type.setCreatedBy(loggedUser);
            type.setCreatedTime(date);
        }

        type.setName(dto.getName());
        type.setCode(dto.getCode());
        type.setDescription(dto.getDescription());
        type.setInstruction(dto.getInstruction());
        type.setOnlineStatus(dto.getOnlineStatus());
        type.setStatus(dto.getStatus());
        type.setSequence(dto.getSequence());
        type.setPhoneNumber(dto.getPhoneNumber());
        type.setAccountNumber(dto.getAccountNumber());

        PaymentType saved = repository.save(type);

        if (CommonValidators.isValidObject(dto.getLogoFile()) && !dto.getLogoFile().isEmpty()) {
            if (saved.getLogo() != null) {
                imageUtils.deleteImage(saved.getLogo());
            }

            String imagePath = imageUtils.uploadImage(dto.getLogoFile(), "paymentType", saved.getId());
            saved.setLogo(imagePath);
            saved = repository.save(saved);
        }
        
        if (CommonValidators.isValidObject(dto.getQrImageFile()) && !dto.getQrImageFile().isEmpty()) {
            if (saved.getQrImage() != null) {
                imageUtils.deleteImage(saved.getQrImage());
            }

            String imagePath = imageUtils.uploadImage(dto.getQrImageFile(), "paymentType", saved.getId());
            saved.setQrImage(imagePath);
            saved = repository.save(saved);
        }

        return resolvedImagePath(saved);
    }

    @Override
    public PaymentTypeDTO getPaymentTypeById(Long id) throws Exception {
        PaymentType type = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment type not found with id: " + id));
        return resolvedImagePath(type);
    }

    @Override
    public SearchResultDTO<PaymentTypeDTO> searchPaymentType(PaymentTypeSearchDTO searchDTO) {
        Pageable pageable = PageRequest.of(searchDTO.getPageNo(), searchDTO.getLimit()).withSort(Sort.by(Order.asc("sequence")));
        Specification<PaymentType> spec = PaymentTypeSpecification.withSearchCriteria(searchDTO);
        Page<PaymentType> typePage = repository.findAll(spec, pageable);
        return convertToCommonSearchDTO(typePage);
    }

    @Override
    public void deletePaymentType(Long id) throws Exception {
        PaymentType type = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment type not found with id: " + id));
        if (type.getLogo() != null) {
            imageUtils.deleteImage(type.getLogo());
        }
        repository.delete(type);
    }

    private PaymentTypeDTO resolvedImagePath(PaymentType type) {
        PaymentTypeDTO dto = new PaymentTypeDTO(type);
        dto.setLogo(imageUtils.getImageUrl(dto.getLogo()));
        dto.setQrImage(imageUtils.getImageUrl(dto.getQrImage()));
        return dto;
    }

    private SearchResultDTO<PaymentTypeDTO> convertToCommonSearchDTO(Page<PaymentType> typePage) {
        SearchResultDTO<PaymentTypeDTO> result = new SearchResultDTO<>();

        result.setPageNo(typePage.getNumber());
        result.setLimit(typePage.getSize());
        result.setTotalPage(typePage.getTotalPages());
        result.setTotalRecords((int) typePage.getTotalElements());
        result.setPageCount(typePage.getNumberOfElements());
        result.setHasNextPage(typePage.hasNext());

        List<PaymentTypeDTO> dtos = typePage.getContent().stream()
                .map(this::resolvedImagePath)
                .collect(Collectors.toList());

        result.setResults(dtos);
        return result;
    }

	@Override
	public List<PaymentTypeDTO> getActivePaymentTypes() {
		List<PaymentType> types = repository.findByStatusOrderBySequenceAsc(ActiveStatus.ACTIVE.getCode());
	    return types.stream().map(this::resolvedImagePath).collect(Collectors.toList());
	}
}