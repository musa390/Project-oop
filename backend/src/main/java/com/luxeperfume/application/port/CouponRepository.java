package com.luxeperfume.application.port;
import com.luxeperfume.domain.coupon.Coupon;
import java.util.Optional;
public interface CouponRepository {
    Optional<Coupon> findByCode(String code);
    int customerUses(String code, long customerId);
    void recordRedemption(String code, long customerId, String orderNumber);
    void removeRedemption(String code, long customerId, String orderNumber);
}
