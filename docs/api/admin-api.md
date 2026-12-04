# Admin API

Admin order status, inventory and payment routes use server-side role authorization. The current controller assumes `ADMIN` or `STAFF`; Member 2 security must map those authorities before deployment.
