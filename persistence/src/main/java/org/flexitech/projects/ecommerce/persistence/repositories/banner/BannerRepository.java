package org.flexitech.projects.ecommerce.persistence.repositories.banner;

import org.flexitech.projects.ecommerce.persistence.entities.banner.Banner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BannerRepository extends JpaRepository<Banner, Long>, JpaSpecificationExecutor<Banner>{

}
