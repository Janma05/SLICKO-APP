"use client";

import { use } from "react";
import { ProductDetailView } from "@/components/storefront/ProductDetailView";

export default function ProductsDetailAliasPage({
  params,
}: {
  params: Promise<{ slug: string }>;
}) {
  const { slug } = use(params);
  return <ProductDetailView slug={slug} />;
}
