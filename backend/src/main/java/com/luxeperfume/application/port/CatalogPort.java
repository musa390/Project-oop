package com.luxeperfume.application.port;
import java.util.Optional;
/** Implemented by an adapter over Member 2's product/variant module. */
public interface CatalogPort { Optional<VariantInfo> findVariant(long variantId); }
