package org.flexitech.projects.ecommerce.services.share;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

import org.flexitech.projects.ecommerce.commons.CommonConstants;
import org.flexitech.projects.ecommerce.commons.utils.ImageUtils;
import org.flexitech.projects.ecommerce.persistence.entities.share.ContentShare;
import org.flexitech.projects.ecommerce.persistence.entities.share.ContentShareQR;
import org.flexitech.projects.ecommerce.persistence.repositories.share.ContentShareQRRepository;
import org.flexitech.projects.ecommerce.persistence.repositories.share.ContentShareRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ContentShareQrServiceImpl implements ContentShareQrService {

	private final ContentShareRepository contentShareRepository;
	private final ContentShareQRRepository contentShareQrRepository;
	private final ImageUtils imageUtils;

	@Value("${app.url}")
	private String appUrl;

	
	@Override
	@Transactional
	public String getOrGenerateQrImageUrl(Long contentShareId, String rawTarget) {
		String target = normalizeTarget(rawTarget);

		Optional<ContentShareQR> existing =
				contentShareQrRepository.findByContentShare_IdAndTarget(contentShareId, target);

		if (existing.isPresent()) {
			return imageUtils.getImageUrl(existing.get().getFilePath());
		}

		return generateAndStore(contentShareId, target);
	}

	@Override
	public String getExistingQrImagePath(Long contentShareId, String rawTarget) {
		String target = normalizeTarget(rawTarget);
		return contentShareQrRepository.findByContentShare_IdAndTarget(contentShareId, target)
				.map(qr -> imageUtils.getImageUrl(qr.getFilePath()))
				.orElse(null);
	}

	private String generateAndStore(Long contentShareId, String target) {
		ContentShare share = contentShareRepository.findById(contentShareId)
				.orElseThrow(() -> new RuntimeException("Invalid content share id."));

		String link = buildLink(share.getCode(), target);
		byte[] pngBytes = generateQrPng(link);

		String relativePath;
		try {
			String base64 = Base64.getEncoder().encodeToString(pngBytes);
			relativePath = imageUtils.uploadImageFromBase64(
					"data:image/png;base64," + base64, CommonConstants.QR_ENTITY_TYPE, contentShareId);
		} catch (IOException e) {
			throw new RuntimeException("Failed to store QR code image.", e);
		}

		ContentShareQR qr = new ContentShareQR();
		qr.setContentShare(share);
		qr.setTarget(target);
		qr.setFilePath(relativePath);

		try {
			contentShareQrRepository.saveAndFlush(qr);
		} catch (DataIntegrityViolationException dupe) {
			deleteQuietly(relativePath);
			return contentShareQrRepository.findByContentShare_IdAndTarget(contentShareId, target)
					.map(winner -> imageUtils.getImageUrl(winner.getFilePath()))
					.orElseThrow(() -> dupe);
		}

		return imageUtils.getImageUrl(relativePath);
	}

	private String buildLink(String code, String target) {
		String base = appUrl.endsWith("/") ? appUrl : appUrl + "/";
		String link = base + "s/" + code;
		return target.isEmpty() ? link : link + "?target=" + URLEncoder.encode(target, StandardCharsets.UTF_8);
	}

	private String normalizeTarget(String target) {
		return (target == null || target.isBlank()) ? "" : target.trim().toLowerCase();
	}

	private byte[] generateQrPng(String content) {
		try {
			BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, CommonConstants.QR_SIZE, CommonConstants.QR_SIZE);
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			MatrixToImageWriter.writeToStream(matrix, "PNG", out);
			return out.toByteArray();
		} catch (WriterException | IOException e) {
			throw new RuntimeException("Failed to generate QR code.", e);
		}
	}

	private void deleteQuietly(String relativePath) {
		try {
			imageUtils.deleteImage(relativePath);
		} catch (IOException ignored) {
		}
	}
}