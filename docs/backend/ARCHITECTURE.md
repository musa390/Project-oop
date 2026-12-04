# Architecture

The target system is a modular monorepo: Next.js customer and admin clients call a versioned Spring Boot REST API. The backend applies domain rules in the Member 3 application layer, persists through JPA/Flyway-backed adapters, and uses MySQL as the system of record. Demo payments are domain adapters and do not call real gateways.

The current checkout has the domain/application/web layer and the Member 4 schema/contract baseline. Frontends and production persistence adapters remain integration work.
