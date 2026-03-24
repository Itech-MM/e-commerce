package org.flexitech.projects.ecommerce.services.payment;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.SearchResultDTO;
import org.flexitech.projects.ecommerce.dto.payment.PaymentTypeDTO;
import org.flexitech.projects.ecommerce.dto.payment.PaymentTypeSearchDTO;

public interface PaymentTypeService {
	PaymentTypeDTO managePaymentType(PaymentTypeDTO dto) throws Exception;
	PaymentTypeDTO getPaymentTypeById(Long id) throws Exception;
	SearchResultDTO<PaymentTypeDTO> searchPaymentType(PaymentTypeSearchDTO searchDTO);
	List<PaymentTypeDTO> getActivePaymentTypes();
	void deletePaymentType(Long id) throws Exception;
}
