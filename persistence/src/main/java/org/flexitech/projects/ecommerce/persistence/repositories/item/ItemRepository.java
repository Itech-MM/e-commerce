package org.flexitech.projects.ecommerce.persistence.repositories.item;

import java.util.List;

import org.flexitech.projects.ecommerce.persistence.entities.item.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item>{

	List<Item> findByProduct_Id(Long productId);

}
