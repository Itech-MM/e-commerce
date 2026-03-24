package org.flexitech.projects.ecommerce.persistence.repositories.payment;

import java.util.List;
import java.util.Optional;

import org.flexitech.projects.ecommerce.persistence.entities.payment.PaymentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PaymentTypeRepository extends JpaRepository<PaymentType, Long>, JpaSpecificationExecutor<PaymentType> {
    
    List<PaymentType> findByStatusOrderBySequenceAsc(Integer status);
    
    List<PaymentType> findByStatusAndOnlineStatusOrderBySequenceAsc(Integer status, Integer onlineStatus);
    
    Optional<PaymentType> findByCode(Integer code);
    
    boolean existsByCode(Integer code);
    
    List<PaymentType> findAllByOrderBySequenceAsc();
}