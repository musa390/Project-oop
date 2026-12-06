import type { MetadataRoute } from "next";

const staticRoutes = [
  "", "/shop", "/collections", "/best-sellers", "/new-arrivals",
  "/about", "/contact", "/faq", "/policies", "/shipping-policy",
  "/return-refund-policy", "/privacy-policy", "/terms-conditions",
];

export const dynamic = "force-dynamic";

function readProductSlugs(payload: unknown): string[] {
  if (typeof payload !== "object" || payload === null || !("data" in payload) || !Array.isArray(payload.data)) {
    throw new Error("The product API returned an invalid sitemap response.");
  }

  return payload.data.map((product: unknown) => {
    if (typeof product !== "object" || product === null || !("slug" in product) || typeof product.slug !== "string" || !product.slug.trim()) {
      throw new Error("The product API returned a product without a valid slug.");
    }

    return product.slug;
  });
}

export default async function sitemap(): Promise<MetadataRoute.Sitemap> {
  const vercelHost = process.env.VERCEL_PROJECT_PRODUCTION_URL || process.env.VERCEL_URL;
  const configuredUrl = process.env.NEXT_PUBLIC_SITE_URL || (vercelHost ? `https://${vercelHost}` : "http://localhost:3000");

  let baseUrl: URL;
  try {
    baseUrl = new URL(configuredUrl);
  } catch {
    throw new Error("NEXT_PUBLIC_SITE_URL must be a valid absolute URL.");
  }

  if (baseUrl.protocol !== "https:" && baseUrl.protocol !== "http:") {
    throw new Error("NEXT_PUBLIC_SITE_URL must use HTTP or HTTPS.");
  }

  let products: string[] = [];
  const backendUrl = process.env.BACKEND_INTERNAL_URL || "http://localhost:8080";
  try {
    const response = await fetch(new URL("/api/v1/products", backendUrl), {
      cache: "no-store",
      signal: AbortSignal.timeout(5000),
    });
    if (response.ok) {
      products = readProductSlugs(await response.json());
    }
  } catch {
    // Keep static sitemap routes available even if the backend is sleeping on cold start.
  }

  const base = baseUrl.toString().replace(/\/$/, "");
  const uniqueRoutes = [...new Set([...staticRoutes, ...products.map((slug) => `/products/${encodeURIComponent(slug)}`)])];

  return uniqueRoutes.map((route) => ({
    url: `${base}${route}`,
    changeFrequency: "weekly",
    priority: route === "" ? 1 : 0.8,
  }));
}
