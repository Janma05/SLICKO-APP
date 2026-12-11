"use client";

import React from "react";
import { cn } from "@/lib/utils";

export function ProductCardSkeleton({
  variant = "apparel",
}: {
  variant?: "apparel" | "accessory";
}) {
  return (
    <div
      aria-hidden="true"
      className="flex flex-col overflow-hidden rounded-2xl border border-[rgba(197,155,39,0.24)] bg-white p-0 shadow-sm dark:border-[rgba(226,184,75,0.22)] dark:bg-[#241219]"
    >
      <div
        className={cn(
          "slicko-skeleton w-full",
          variant === "apparel" ? "aspect-[4/5]" : "aspect-square"
        )}
      />
      <div className="space-y-3 p-4">
        <div className="flex items-center justify-between gap-2">
          <div className="slicko-skeleton h-3 w-20 rounded-full" />
          <div className="slicko-skeleton h-3 w-10 rounded-full" />
        </div>
        <div className="slicko-skeleton h-4 w-4/5 rounded-lg" />
        <div className="slicko-skeleton h-3 w-3/5 rounded-lg" />
        <div className="flex items-center gap-1.5 pt-1">
          <div className="slicko-skeleton h-4 w-4 rounded-full" />
          <div className="slicko-skeleton h-4 w-4 rounded-full" />
          <div className="slicko-skeleton h-4 w-4 rounded-full" />
        </div>
        <div className="flex items-center justify-between pt-2">
          <div className="space-y-1.5">
            <div className="slicko-skeleton h-5 w-20 rounded-lg" />
            <div className="slicko-skeleton h-3 w-14 rounded-lg" />
          </div>
          <div className="slicko-skeleton h-10 w-20 rounded-xl" />
        </div>
      </div>
    </div>
  );
}

export function CatalogGridSkeleton({ count = 6 }: { count?: number }) {
  return (
    <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
      {Array.from({ length: count }).map((_, idx) => (
        <ProductCardSkeleton
          key={idx}
          variant={idx % 3 === 1 ? "accessory" : "apparel"}
        />
      ))}
    </div>
  );
}
