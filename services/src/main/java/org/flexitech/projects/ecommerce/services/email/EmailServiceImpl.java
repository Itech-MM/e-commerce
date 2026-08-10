package org.flexitech.projects.ecommerce.services.email;

import org.flexitech.projects.ecommerce.commons.CommonValidators;
import org.flexitech.projects.ecommerce.commons.SystemSettingConstants;
import org.flexitech.projects.ecommerce.dto.system_setting.SystemSettingDTO;
import org.flexitech.projects.ecommerce.services.system_setting.SystemSettingService;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

	private final JavaMailSender mailSender;

	private final SystemSettingService systemSettingService;
	
	@Override
	public void contactUs(String name, String email, String description) {
		SimpleMailMessage message = new SimpleMailMessage();

		SystemSettingDTO emailSetting = this.systemSettingService.getByCode(SystemSettingConstants.CONTACT_EMAIL);
		
		if(emailSetting == null || !CommonValidators.validString(emailSetting.getValue())) {
			return;
		}
		
		String teamEmail = emailSetting.getValue();
		message.setFrom(email);
		message.setTo(teamEmail);
		message.setSubject("★ New Contact from " + name);

		String emailBody = String.format(
				"Sender Name: %s\nEmail Address: %s\n\nMessage / Description:\n%s",
				name, email, description);

		message.setText(emailBody);

		mailSender.send(message);
	}

}
