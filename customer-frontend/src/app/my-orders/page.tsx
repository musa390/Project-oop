import type { Metadata } from "next";
import { OrdersPage } from "@/components/store";
export const metadata: Metadata = { title: 'My Orders', robots: { index: false, follow: false }, description: 'View orders saved to your LUXE customer account.' };
export default function Page() { return <OrdersPage />; }
