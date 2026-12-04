import type { Metadata } from "next";
import "./globals.css";
export const metadata: Metadata = { title: "LUXE PERFUME | Admin", description: "LUXE PERFUME administration" };
export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="en"><body>{children}</body></html>;
}