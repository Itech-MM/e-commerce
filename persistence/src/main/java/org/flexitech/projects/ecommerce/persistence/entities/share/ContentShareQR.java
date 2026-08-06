package org.flexitech.projects.ecommerce.persistence.entities.share;

import org.flexitech.projects.ecommerce.commons.TableNames;
import org.flexitech.projects.ecommerce.persistence.BasedEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = TableNames.CONTENT_SHARE_QR,
       uniqueConstraints = @UniqueConstraint(columnNames = {"content_share_id", "target"}))
@NoArgsConstructor
public class ContentShareQR extends BasedEntity {

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "content_share_id", nullable = false)
	private ContentShare contentShare;

	@Column(name = "target", nullable = false)
	private String target;

	@Column(name = "file_path", nullable = false)
	private String filePath;
}