# Current known limitations

- bKash and Nagad are demo payment methods only; no real money is collected.
- Courier-provider tracking is not connected; order status history is stored by the store.
- Customer review/rating submission is not connected; imported review counts were reset to zero.
- Email delivery/contact/newsletter integrations remain in demo mode.
- Admin modules outside Products, Inventory and Orders remain preview-only.
- Initial stock quantities are imported from the supplied storefront catalogue and must be checked against real warehouse stock.
- Full Docker build, Maven/JUnit, npm typecheck/lint and browser end-to-end verification must be run on the target machine.
