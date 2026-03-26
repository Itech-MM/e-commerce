package org.flexitech.projects.ecommerce.dto.order;

import java.util.List;

import lombok.Data;

@Data
public class ConfirmOrderRequestDTO {
	private String couponCode;
	private Long deliveryMethodId;
	private Long addressId;
	private List<Long> cartIds;
	private Long shopId;
	private Long paymentTypeId;
	private String remark;
	private String paymentScreenshot; // base64 image
}
