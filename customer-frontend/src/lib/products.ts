export type ProductReview = { name: string; rating: number; title: string; comment: string; date: string };
export type Product = {
  id: string; slug: string; name: string; brand: string; gender: string; collection: string; price: number; oldPrice?: number; size: string; notes: string; description: string; image: string; images: string[]; badge?: string; rating: number; reviewCount: number;
  topNotes: string[]; heartNotes: string[]; baseNotes: string[]; fragranceFamily: string; longevity: string; sillage: string; stock: number; stockBySize: Record<'30ml'|'50ml'|'100ml', number>; priceBySize: Record<'30ml'|'50ml'|'100ml', number>; variantIdBySize: Record<'30ml'|'50ml'|'100ml', number|null>; reviews: ProductReview[];
};
// Product records are loaded from the shared backend catalogue at runtime.
export const productStock = (product: Product, size: string) => product.stockBySize[size as keyof Product['stockBySize']] ?? 0;
export const productPrice = (product: Product, size: string) => product.priceBySize[size as keyof Product["priceBySize"]] || (size === "30ml" ? Math.round(product.price * 0.58) : size === "50ml" ? Math.round(product.price * 0.78) : product.price);
export const money = (n: number) => `৳${n.toLocaleString("en-BD")}`;
