package org.flexitech.projects.ecommerce.services.realtime;

import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.order.OrderDTO;
import org.flexitech.projects.ecommerce.dto.order.RealtimeOrderDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RealtimeServiceImpl implements RealtimeService {

    @Value("${app.admin.url}")
    private String adminWebUrl;

    @Value("${app.url}")
    private String websiteUrl;

    private final RestTemplate restTemplate;

    @Override
    public void sendOrderConfirmNoti(OrderDTO order) {
        RealtimeOrderDTO dto = new RealtimeOrderDTO(order, 1);
        String url = buildUrl(adminWebUrl, "realtime/new-order");
        sendNotification(url, dto, order.getId(), "confirmation");
    }

    @Override
    public void sendOrderStatusUpdateNoti(OrderDTO order) {
        RealtimeOrderDTO dto = new RealtimeOrderDTO(order, 2);
        String url = buildUrl(websiteUrl, "realtime/order-change");
        sendNotification(url, dto, order.getId(), "status update");
    }

    @SuppressWarnings("rawtypes")
	private void sendNotification(String url, RealtimeOrderDTO dto, Long orderId, String notificationType) {
        log.info("Sending order {} notification to {} for order: {}", notificationType, url, orderId);

        try {
            ResponseEntity<BaseResponse> responseEntity = restTemplate.postForEntity(url, dto, BaseResponse.class);
            log.info("Received response status: {}", responseEntity.getStatusCode());

            if (responseEntity.getStatusCode().is2xxSuccessful()) {
                BaseResponse responseBody = responseEntity.getBody();
                if (responseBody != null && responseBody.isSuccess()) {
                    log.info("Order {} sent successfully for order: {}", notificationType, orderId);
                } else {
                    String errorMsg = responseBody != null ? responseBody.getMessage() : "Unknown error";
                    log.error("Business error while sending {} for order {}: {}", notificationType, orderId, errorMsg);
                }
            } else {
                log.error("Failed to send {} for order {}. HTTP status: {}", notificationType, orderId,
                        responseEntity.getStatusCode());
            }

        } catch (RestClientException e) {
            log.error("RestClientException while sending {} for order {}: {}", notificationType, orderId,
                    e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error while sending {} for order {}: {}", notificationType, orderId,
                    e.getMessage(), e);
        }
    }

    private String buildUrl(String baseUrl, String path) {
        if (baseUrl.endsWith("/")) {
            return baseUrl + path;
        } else {
            return baseUrl + "/" + path;
        }
    }
}