package com.luxeperfume.application.port;
import com.luxeperfume.domain.payment.PaymentRecord;
import java.util.*;
public interface PaymentRepository { void save(PaymentRecord p); Optional<PaymentRecord> findByOrderNumber(String n); List<PaymentRecord> findAll(); }
