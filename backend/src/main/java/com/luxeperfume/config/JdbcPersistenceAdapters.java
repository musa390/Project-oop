package com.luxeperfume.config;

import com.luxeperfume.application.port.*;
import com.luxeperfume.domain.cart.*;
import com.luxeperfume.domain.wishlist.Wishlist;
import com.luxeperfume.domain.inventory.*;
import com.luxeperfume.domain.order.*;
import com.luxeperfume.domain.payment.*;
import com.luxeperfume.domain.coupon.Coupon;
import com.luxeperfume.domain.common.Money;
import com.luxeperfume.domain.discount.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.*;
import java.time.Instant;
import java.util.*;

/** JDBC adapters for the existing Flyway schema. Runtime no longer uses process-memory stores. */
@Configuration
public class JdbcPersistenceAdapters {
    @Bean CartRepository cartRepository(JdbcTemplate jdbc){return new Carts(jdbc);}
    @Bean WishlistRepository wishlistRepository(JdbcTemplate jdbc){return new Wishlists(jdbc);}
    @Bean CatalogPort catalogPort(JdbcTemplate jdbc){return new Catalog(jdbc);}
    @Bean InventoryRepository inventoryRepository(JdbcTemplate jdbc){return new Inventories(jdbc);}
    @Bean OrderRepository orderRepository(JdbcTemplate jdbc){return new Orders(jdbc);}
    @Bean PaymentRepository paymentRepository(JdbcTemplate jdbc){return new Payments(jdbc);}
    @Bean CouponRepository couponRepository(JdbcTemplate jdbc){return new Coupons(jdbc);}

    static final class Carts implements CartRepository {
        private final JdbcTemplate db; Carts(JdbcTemplate db){this.db=db;}
        @Override public Cart findOrCreate(long customerId){
            db.update("INSERT IGNORE INTO carts(customer_id) VALUES(?)",customerId);
            Long id=db.queryForObject("SELECT id FROM carts WHERE customer_id=? FOR UPDATE",Long.class,customerId);
            Cart cart=new Cart(customerId);
            List<CartItem> items = db.query(
                    "SELECT product_id,variant_id,quantity FROM cart_items WHERE cart_id=? ORDER BY variant_id",
                    (rs, rowNum) -> new CartItem(rs.getLong("product_id"), rs.getLong("variant_id"), rs.getInt("quantity")),
                    id);
            items.forEach(item -> cart.add(item.productId(), item.variantId(), item.quantity()));
            return cart;
        }
        @Override public void save(Cart cart){
            db.update("INSERT IGNORE INTO carts(customer_id) VALUES(?)",cart.customerId());
            Long id=db.queryForObject("SELECT id FROM carts WHERE customer_id=? FOR UPDATE",Long.class,cart.customerId());
            db.update("DELETE FROM cart_items WHERE cart_id=?",id);
            for(CartItem item:cart.items()) db.update("INSERT INTO cart_items(cart_id,product_id,variant_id,quantity) VALUES(?,?,?,?)",id,item.productId(),item.variantId(),item.quantity());
        }
    }

    static final class Wishlists implements WishlistRepository {
        private final JdbcTemplate db; Wishlists(JdbcTemplate db){this.db=db;}
        @Override public Wishlist findOrCreate(long customerId){
            db.update("INSERT IGNORE INTO wishlists(customer_id) VALUES(?)",customerId);
            Long id=db.queryForObject("SELECT id FROM wishlists WHERE customer_id=? FOR UPDATE",Long.class,customerId);
            Wishlist w=new Wishlist(customerId);
            db.query("SELECT product_id FROM wishlist_items WHERE wishlist_id=? ORDER BY product_id",rs->{while(rs.next())w.add(rs.getLong(1));},id);
            return w;
        }
        @Override public void save(Wishlist w){
            db.update("INSERT IGNORE INTO wishlists(customer_id) VALUES(?)",w.customerId());
            Long id=db.queryForObject("SELECT id FROM wishlists WHERE customer_id=? FOR UPDATE",Long.class,w.customerId());
            db.update("DELETE FROM wishlist_items WHERE wishlist_id=?",id);
            for(Long productId:w.productIds()) db.update("INSERT INTO wishlist_items(wishlist_id,product_id) VALUES(?,?)",id,productId);
        }
    }

    static final class Catalog implements CatalogPort {
        private final JdbcTemplate db; Catalog(JdbcTemplate db){this.db=db;}
        @Override public Optional<VariantInfo> findVariant(long id){
            List<VariantInfo> rows=db.query("SELECT v.id,v.product_id,p.name,v.sku,v.size_ml,v.price,p.active,v.active FROM product_variants v JOIN products p ON p.id=v.product_id WHERE v.id=?",(rs,n)->new VariantInfo(rs.getLong(1),rs.getLong(2),rs.getString(3),rs.getString(4),rs.getInt(5),Money.of(rs.getBigDecimal(6).toPlainString()),rs.getBoolean(7),rs.getBoolean(8)),id);
            return rows.stream().findFirst();
        }
    }

    static final class Inventories implements InventoryRepository {
        private final JdbcTemplate db; Inventories(JdbcTemplate db){this.db=db;}
        private record InventoryRow(long id,int available,int reserved,int sold,int threshold){}
        @Override public Optional<Inventory> find(long id){
            List<InventoryRow> rows=db.query("SELECT variant_id,available_qty,reserved_qty,sold_qty,low_stock_threshold FROM inventory WHERE variant_id=? FOR UPDATE",(rs,n)->new InventoryRow(rs.getLong(1),rs.getInt(2),rs.getInt(3),rs.getInt(4),rs.getInt(5)),id);
            if(rows.isEmpty())return Optional.empty(); InventoryRow row=rows.get(0);
            List<StockMovement> history=db.query("SELECT previous_qty,changed_qty,new_qty,reason,order_number,actor,created_at FROM inventory_movements WHERE variant_id=? ORDER BY id",(m,k)->new StockMovement(row.id(),m.getInt(1),m.getInt(2),m.getInt(3),m.getString(4),m.getString(5),m.getString(6),m.getTimestamp(7).toInstant()),id);
            return Optional.of(new Inventory(row.id(),row.available(),row.reserved(),row.sold(),row.threshold(),history));
        }
        @Override public List<Inventory> findAll(){return db.query("SELECT variant_id FROM inventory ORDER BY variant_id",(rs,n)->rs.getLong(1)).stream().map(this::find).flatMap(Optional::stream).toList();}
        @Override public void save(Inventory i){
            db.update("UPDATE inventory SET available_qty=?,reserved_qty=?,sold_qty=? WHERE variant_id=?",i.available(),i.reserved(),i.sold(),i.variantId());
            db.update("DELETE FROM inventory_movements WHERE variant_id=?",i.variantId());
            for(StockMovement m:i.history()) db.update("INSERT INTO inventory_movements(variant_id,previous_qty,changed_qty,new_qty,reason,order_number,actor,created_at) VALUES(?,?,?,?,?,?,?,?)",m.variantId(),m.previousQty(),m.changedQty(),m.newQty(),m.reason(),m.orderRef(),m.actor(),Timestamp.from(m.at()));
        }
    }

    static final class Orders implements OrderRepository {
        private final JdbcTemplate db; Orders(JdbcTemplate db){this.db=db;}
        @Override public String nextOrderNumber(){return "LUXE-"+UUID.randomUUID().toString().replace("-","").substring(0,20).toUpperCase(Locale.ROOT);}
        @Override public Optional<Order> findByIdempotencyKey(long cid,String key){List<String> n=db.query("SELECT order_number FROM orders WHERE customer_id=? AND idempotency_key=?",(r,i)->r.getString(1),cid,key);return n.stream().findFirst().flatMap(this::findByNumber);}
        @Override public Order saveIfKeyAbsent(Order o){
            List<String> existing=db.query("SELECT order_number FROM orders WHERE customer_id=? AND idempotency_key=?",(r,i)->r.getString(1),o.customerId(),o.idempotencyKey());
            if(!existing.isEmpty()) return findByNumber(existing.get(0)).orElseThrow();
            try { insert(o); return o; } catch(DuplicateKeyException race){return findByIdempotencyKey(o.customerId(),o.idempotencyKey()).orElseThrow(()->race);}
        }
        @Override public void save(Order o){
            List<Long> ids=db.query("SELECT id FROM orders WHERE order_number=?",(r,i)->r.getLong(1),o.orderNumber());
            if(ids.isEmpty()){insert(o);return;}
            Long id=ids.get(0); db.update("UPDATE orders SET status=? WHERE id=?",o.status().name(),id);
            db.update("DELETE FROM order_status_history WHERE order_id=?",id);
            for(StatusChange h:o.history()) db.update("INSERT INTO order_status_history(order_id,status,actor,changed_at) VALUES(?,?,?,?)",id,h.status().name(),h.actor(),Timestamp.from(h.at()));
        }
        private void insert(Order o){
            db.update("INSERT INTO orders(order_number,customer_id,customer_name,customer_email,customer_phone,addr_recipient,addr_line1,addr_city,addr_phone,subtotal,discount,shipping,tax,total,coupon_code,payment_method,status,idempotency_key,created_at) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                o.orderNumber(),o.customerId(),o.customer().name(),o.customer().email(),o.customer().phone(),o.address().recipient(),o.address().line1(),o.address().city(),o.address().phone(),o.subtotal().amount(),o.discount().amount(),o.shipping().amount(),o.tax().amount(),o.total().amount(),o.couponCode(),o.paymentMethod(),o.status().name(),o.idempotencyKey(),Timestamp.from(o.createdAt()));
            Long id=db.queryForObject("SELECT id FROM orders WHERE order_number=?",Long.class,o.orderNumber());
            for(OrderItem item:o.items()) db.update("INSERT INTO order_items(order_id,variant_id,product_id,product_name,sku,size_ml,unit_price,quantity) VALUES(?,?,?,?,?,?,?,?)",id,item.variantId(),item.productId(),item.productName(),item.sku(),item.ml(),item.unitPrice().amount(),item.quantity());
            for(StatusChange h:o.history()) db.update("INSERT INTO order_status_history(order_id,status,actor,changed_at) VALUES(?,?,?,?)",id,h.status().name(),h.actor(),Timestamp.from(h.at()));
        }
        private record OrderHeader(long id,String number,long customerId,String customerName,String customerEmail,String customerPhone,String recipient,String line1,String city,String addressPhone,BigDecimal subtotal,BigDecimal discount,BigDecimal shipping,BigDecimal tax,BigDecimal total,String coupon,String method,String key,Instant createdAt){}
        @Override public Optional<Order> findByNumber(String number){
            List<OrderHeader> headers=db.query("SELECT * FROM orders WHERE order_number=?",(rs,n)->new OrderHeader(rs.getLong("id"),rs.getString("order_number"),rs.getLong("customer_id"),rs.getString("customer_name"),rs.getString("customer_email"),rs.getString("customer_phone"),rs.getString("addr_recipient"),rs.getString("addr_line1"),rs.getString("addr_city"),rs.getString("addr_phone"),rs.getBigDecimal("subtotal"),rs.getBigDecimal("discount"),rs.getBigDecimal("shipping"),rs.getBigDecimal("tax"),rs.getBigDecimal("total"),rs.getString("coupon_code"),rs.getString("payment_method"),rs.getString("idempotency_key"),rs.getTimestamp("created_at").toInstant()),number);
            if(headers.isEmpty())return Optional.empty(); OrderHeader h=headers.get(0);
            List<OrderItem> items=db.query("SELECT variant_id,product_id,product_name,sku,size_ml,unit_price,quantity FROM order_items WHERE order_id=? ORDER BY id",(r,k)->new OrderItem(r.getLong(1),r.getLong(2),r.getString(3),r.getString(4),r.getInt(5),Money.of(r.getBigDecimal(6).toPlainString()),r.getInt(7)),h.id());
            Order o=new Order(h.number(),h.customerId(),new CustomerSnapshot(h.customerName(),h.customerEmail(),h.customerPhone()),new AddressSnapshot(h.recipient(),h.line1(),h.city(),h.addressPhone()),items,Money.of(h.subtotal().toPlainString()),Money.of(h.discount().toPlainString()),Money.of(h.shipping().toPlainString()),Money.of(h.tax().toPlainString()),Money.of(h.total().toPlainString()),h.coupon(),h.method(),h.key(),h.createdAt());
            List<StatusChange> history=db.query("SELECT status,actor,changed_at FROM order_status_history WHERE order_id=? ORDER BY changed_at,id",(r,k)->new StatusChange(OrderStatus.valueOf(r.getString(1)),r.getString(2),r.getTimestamp(3).toInstant()),h.id());
            for(StatusChange change:history) if(change.status()!=OrderStatus.PENDING && o.status()!=change.status()) o.transitionTo(change.status(),change.actor(),change.at());
            return Optional.of(o);
        }
        private Money money(ResultSet rs,String column)throws SQLException{return Money.of(rs.getBigDecimal(column).toPlainString());}
        @Override public List<Order> findByCustomer(long cid){return db.query("SELECT order_number FROM orders WHERE customer_id=? ORDER BY created_at DESC",(r,i)->r.getString(1),cid).stream().map(n->findByNumber(n).orElseThrow()).toList();}
        @Override public List<Order> findAll(){return db.query("SELECT order_number FROM orders ORDER BY created_at DESC",(r,i)->r.getString(1)).stream().map(n->findByNumber(n).orElseThrow()).toList();}
        @Override public void remove(String number){db.update("DELETE FROM orders WHERE order_number=?",number);}
    }

    static final class Payments implements PaymentRepository {
        private final JdbcTemplate db; Payments(JdbcTemplate db){this.db=db;}
        @Override public void save(PaymentRecord p){db.update("INSERT INTO payments(payment_id,order_number,method,amount,status,reference,demo,receipt_label,created_at) VALUES(?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE status=VALUES(status),reference=VALUES(reference)",p.paymentId(),p.orderNumber(),p.methodCode(),p.amount().amount(),p.status().name(),p.reference(),p.demo(),p.receiptLabel(),Timestamp.from(p.createdAt()));}
        @Override public Optional<PaymentRecord> findByOrderNumber(String number){List<PaymentRecord> rows=db.query("SELECT * FROM payments WHERE order_number=?",(rs,n)->payment(rs),number);return rows.stream().findFirst();}
        @Override public List<PaymentRecord> findAll(){return db.query("SELECT * FROM payments ORDER BY created_at DESC",(rs,n)->payment(rs));}
        private PaymentRecord payment(ResultSet rs)throws SQLException{PaymentStatus status=PaymentStatus.valueOf(rs.getString("status"));PaymentResult result=new PaymentResult(rs.getString("method"),status,rs.getString("reference"),Money.of(rs.getBigDecimal("amount").toPlainString()),rs.getBoolean("demo"),rs.getString("receipt_label"));PaymentRecord p=new PaymentRecord(rs.getString("payment_id"),rs.getString("order_number"),result,rs.getTimestamp("created_at").toInstant());if(status==PaymentStatus.CANCELLED)p.cancel();return p;}
    }

    static final class Coupons implements CouponRepository {
        private final JdbcTemplate db; Coupons(JdbcTemplate db){this.db=db;}
        @Override public Optional<Coupon> findByCode(String code){
            List<Coupon> rows=db.query("SELECT * FROM coupons WHERE code=? FOR UPDATE",(rs,n)->{
                String type=rs.getString("type"); BigDecimal value=rs.getBigDecimal("value"); BigDecimal max=rs.getBigDecimal("max_discount");
                DiscountStrategy strategy=type.equalsIgnoreCase("PERCENTAGE")?new PercentageDiscount(value,max==null?Money.of("999999999"):Money.of(max.toPlainString())):new FixedAmountDiscount(Money.of(value.toPlainString()));
                Timestamp expiry=rs.getTimestamp("expires_at"); int limit=rs.getInt("usage_limit"); Integer usage=rs.wasNull()?null:limit;
                Coupon c=new Coupon(rs.getString("code"),strategy,Money.of(rs.getBigDecimal("min_order").toPlainString()),expiry==null?null:expiry.toInstant(),usage,rs.getInt("per_customer_limit"));
                if(!rs.getBoolean("active"))c.deactivate();c.restoreUsedCount(rs.getInt("used_count"));return c;
            },code.toUpperCase(Locale.ROOT));
            return rows.stream().findFirst();
        }
        @Override public int customerUses(String code,long cid){Integer n=db.queryForObject("SELECT COUNT(*) FROM coupon_redemptions WHERE coupon_code=? AND customer_id=?",Integer.class,code,cid);return n==null?0:n;}
        @Override public void recordRedemption(String code,long cid,String order){db.update("INSERT INTO coupon_redemptions(coupon_code,customer_id,order_number) VALUES(?,?,?)",code,cid,order);db.update("UPDATE coupons SET used_count=used_count+1 WHERE code=?",code);}
        @Override public void removeRedemption(String code,long cid,String order){int n=db.update("DELETE FROM coupon_redemptions WHERE coupon_code=? AND customer_id=? AND order_number=?",code,cid,order);if(n>0)db.update("UPDATE coupons SET used_count=GREATEST(0,used_count-1) WHERE code=?",code);}
    }
}
