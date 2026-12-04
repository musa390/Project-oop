import type { Metadata } from "next";
import { ProductPage } from "@/components/store";
export async function generateMetadata({params}:{params:Promise<{slug:string}>}):Promise<Metadata>{const {slug}=await params;return {title:`${decodeURIComponent(slug).replace(/-/g," ")} | LUXE PERFUME`,description:"Explore the LUXE fragrance collection."};}
export default async function Page({params}:{params:Promise<{slug:string}>}){const {slug}=await params;return <ProductPage slug={slug}/>;}
