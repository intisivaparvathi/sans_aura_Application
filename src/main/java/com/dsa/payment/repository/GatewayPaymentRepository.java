package com.dsa.payment.repository;

import com.dsa.payment.entity.GatewayPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GatewayPaymentRepository extends JpaRepository<GatewayPayment, Long> {
    Optional<GatewayPayment> findByGatewayPaymentId(String gatewayPaymentId);
}

