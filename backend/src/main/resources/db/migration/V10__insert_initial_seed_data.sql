INSERT INTO roles(name) VALUES ('CUSTOMER'), ('ADMIN'), ('STAFF') ON DUPLICATE KEY UPDATE name = VALUES(name);
INSERT INTO categories(name, slug) VALUES ('Signature','signature'),('Lumiere','lumiere'),('Oud','oud'),('Fresh','fresh'),('Floral','floral'),('Woody','woody'),('Amber','amber'),('Citrus','citrus') ON DUPLICATE KEY UPDATE name = VALUES(name);
INSERT INTO brands(name, slug) VALUES ('Luxe Perfume','luxe-perfume') ON DUPLICATE KEY UPDATE name = VALUES(name);
INSERT INTO collections(name, slug) VALUES ('Signature','signature'),('Lumiere','lumiere'),('Oud','oud'),('Fresh','fresh'),('Floral','floral'),('Woody','woody'),('Amber','amber'),('Citrus','citrus') ON DUPLICATE KEY UPDATE name = VALUES(name);
INSERT INTO coupons(code,type,value,max_discount,min_order,per_customer_limit,active) VALUES ('LUXE10','PERCENTAGE',10,1000,0,2147483647,TRUE),('WELCOME5','PERCENTAGE',5,1000,0,1,TRUE) ON DUPLICATE KEY UPDATE code=VALUES(code);
