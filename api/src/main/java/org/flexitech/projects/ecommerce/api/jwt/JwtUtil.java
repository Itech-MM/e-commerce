package org.flexitech.projects.ecommerce.api.jwt;

import java.util.Date;

import org.flexitech.projects.ecommerce.persistence.entities.customer.Customer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtUtil {
	@Value("${app.jwt.secret}")
	private String SECRET_KEY;

	@Value("${app.jwt.validity}")
	private long EXPIRE_DURATION;

	@SuppressWarnings("deprecation")
	public String generateAccessToken(Customer user) {
		return Jwts.builder().setSubject(String.format("%s,%s", user.getId(), user.getPhoneNo()))
				.setIssuer("flexitech-api").setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + (EXPIRE_DURATION * 60) * 1000))
				.signWith(SignatureAlgorithm.HS256, SECRET_KEY).compact();
	}

	@SuppressWarnings("deprecation")
	public boolean validateAccessToken(String token) {
		try {
			Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
			return true;
		} catch (ExpiredJwtException ex) {
			log.error("JWT expired", ex.getMessage());
		} catch (IllegalArgumentException ex) {
			log.error("Token is null, empty or only whitespace", ex.getMessage());
		} catch (MalformedJwtException ex) {
			log.error("JWT is invalid", token + "\n" + ex);
		} catch (UnsupportedJwtException ex) {
			log.error("JWT is not supported", ex);
		} catch (SignatureException ex) {
			log.error("Signature validation failed");
		}
		return false;
	}

	public String getSubject(String token) {
		return parseClaims(token).getSubject();
	}

	public UserDetails getUserDetails(String token) {
		Customer userDetails = new Customer();
		Claims claims = this.parseClaims(token);
		String subject = (String) claims.get(Claims.SUBJECT);
		String[] jwtSubject = subject.split(",");
		userDetails.setId(Long.parseLong(jwtSubject[0]));
		userDetails.setPhoneNo(jwtSubject[1]);
		return userDetails;
	}

	@SuppressWarnings("deprecation")
	public Claims parseClaims(String token) {
		return Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token).getBody();
	}
}
