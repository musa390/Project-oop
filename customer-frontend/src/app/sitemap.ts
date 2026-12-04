import type { MetadataRoute } from "next";

const staticRoutes = [
  "", "/shop", "/collections", "/best-sellers", "/new-arrivals",
  "/about", "/contact", "/faq", "/policies", "/shipping-policy",
  "/return-refund-policy", "/privacy-policy", "/terms-conditions",
];

export default function sitemap(): MetadataRoute.Sitemap {
  const configuredUrl = process.env.NEXT_PUBLIC_SITE_URL;
  if (!configuredUrl) return [];

  let baseUrl: URL;
  try {
    baseUrl = new URL(configuredUrl);
    if (baseUrl.protocol !== "https:" && baseUrl.protocol !== "http:") return [];
  } catch {
    return [];
  }

  const base = baseUrl.toString().replace(/\/$/, "");
  const uniqueRoutes = staticRoutes;

  return uniqueRoutes.map((route) => ({
    url: `${base}${route}`,
    changeFrequency: "weekly",
    priority: route === "" ? 1 : 0.8,
  }));
}
