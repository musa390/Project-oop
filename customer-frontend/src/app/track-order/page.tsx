import type { Metadata } from 'next';
import { TrackOrderPage } from '@/components/store';
export const metadata: Metadata = { title: 'Track Order', robots: { index: false, follow: false }, description: 'View order status linked to your signed-in LUXE account.' };
export default function Page() { return <TrackOrderPage />; }
