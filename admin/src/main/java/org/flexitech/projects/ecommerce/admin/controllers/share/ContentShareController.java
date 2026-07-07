package org.flexitech.projects.ecommerce.admin.controllers.share;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flexitech.projects.ecommerce.dto.api_response.BaseResponse;
import org.flexitech.projects.ecommerce.dto.share.ContentShareDTO;
import org.flexitech.projects.ecommerce.services.share.ContentShareService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("content/share")
@RequiredArgsConstructor
public class ContentShareController {

	private final ContentShareService contentShareService;

	@Value("${app.url}")
	private String appUrl;

	@PostMapping("/generate")
	public ResponseEntity<BaseResponse<Map<String, Object>>> generateShareLink(@RequestBody ContentShareDTO dto) {
		ContentShareDTO savedDto = contentShareService.manage(dto);
		String shareLink = createAbsoluteLink(savedDto.getCode());

		Map<String, Object> data = new HashMap<>();
		data.put("shareInfo", savedDto);
		data.put("shareLink", shareLink);

		BaseResponse<Map<String, Object>> response = BaseResponse.success(data, "Share link generated successfully.",
				HttpStatus.CREATED.value());

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	@GetMapping("/item/{itemId}")
	public ResponseEntity<BaseResponse<List<Map<String, Object>>>> getLinksByItemId(@PathVariable Long itemId) {
		List<ContentShareDTO> dtos = contentShareService.findByItems(itemId);

		List<Map<String, Object>> dataList = dtos.stream().map(dto -> {
			Map<String, Object> map = new HashMap<>();
			map.put("shareInfo", dto);
			map.put("shareLink", createAbsoluteLink(dto.getCode()));
			return map;
		}).collect(Collectors.toList());

		BaseResponse<List<Map<String, Object>>> response = BaseResponse.success(dataList,
				"Share links retrieved successfully.", HttpStatus.OK.value());

		return ResponseEntity.ok(response);
	}

	private String createAbsoluteLink(String code) {
		String base = appUrl.endsWith("/") ? appUrl : appUrl + "/";
		return base + "s/" + code;
	}
}