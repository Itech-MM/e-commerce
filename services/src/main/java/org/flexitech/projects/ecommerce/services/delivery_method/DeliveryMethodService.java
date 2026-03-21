package org.flexitech.projects.ecommerce.services.delivery_method;

import java.util.List;

import org.flexitech.projects.ecommerce.dto.delivery_method.DeliveryMethodDTO;

public interface DeliveryMethodService {
	DeliveryMethodDTO manageDeliveryMethod(DeliveryMethodDTO dto) throws Exception;
	List<DeliveryMethodDTO> getAllDeliveryMethodsByStatus(Integer status);
	DeliveryMethodDTO getDeliveryMethodById(Long id) throws Exception;
	void deleteDeliveryMethod(Long id) throws Exception;
}
