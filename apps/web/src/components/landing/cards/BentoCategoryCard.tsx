"use client";

import React from "react";
import Image from "next/image";
import Link from "next/link";
import { motion } from "framer-motion";
import { ArrowUpRight } from "lucide-react";
import type { BentoCategoryTile } from "@/data/landingSeed";
import { SLICKO_EASE } from "@/data/landingSeed";

interface BentoCategoryCardProps {
  tile: BentoCategoryTile;
  index: number;
}

export function BentoCategoryCard({ tile, index }: BentoCategoryCardProps) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true, amount: 0.2 }}
      transition={{ duration: 0.45, delay: index * 0.06, ease: SLICKO_EASE }}
      className={tile.spanClass}
    >
      <Link
        href={`/shop?category=${tile.slug}`}
        className="group relative flex h-full w-full flex-col justify-between overflow-hidden rounded-[26px] border border-[#E7E2DA] bg-[#151C1A] p-5 shadow-card transition-shadow duration-300 hover:shadow-card-hover sm:p-6 dark:border-[#24302C]"
      >
        {/* Parallax / Scale Background Photography */}
        <Image
          src={tile.imageUrl}
          alt={tile.title}
          fill
          sizes="(max-width: 768px) 100vw, (max-width: 1200px) 50vw, 40vw"
          className="object-cover transition-transform duration-500 ease-out group-hover:scale-105"
        />

        {/* Editorial Gradient Legibility Scrim */}
        <div className="pointer-events-none absolute inset-0 bg-gradient-to-t from-[#0B0F0E]/90 via-[#0B0F0E]/35 to-[#0B0F0E]/15 transition-opacity duration-300 group-hover:from-[#0B0F0E]/95" />

        {/* Top Bar: Accent Pill + Live Item Count */}
        <div className="relative z-10 flex items-center justify-between gap-2">
          <span className="inline-flex items-center rounded-full border border-white/20 bg-white/15 px-3 py-1 text-[10px] font-bold uppercase tracking-[0.14em] text-white backdrop-blur-md">
            {tile.accentTag}
          </span>
          <span className="tabular-nums inline-flex items-center rounded-full bg-black/45 px-2.5 py-1 text-[11px] font-semibold text-[#E7E2DA] backdrop-blur-md">
            {tile.countLabel}
          </span>
        </div>

        {/* Bottom Metadata + Gliding Diagonal Arrow */}
        <div className="relative z-10 mt-auto flex items-end justify-between gap-3 pt-12">
          <div>
            <h3 className="font-display text-xl font-extrabold tracking-tight text-white sm:text-2xl">
              {tile.title}
            </h3>
            <p className="mt-1 max-w-xs text-xs leading-relaxed text-white/80 sm:text-sm">
              {tile.subtitle}
            </p>
          </div>

          <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full border border-white/25 bg-white/15 text-white backdrop-blur-md transition-all duration-300 group-hover:translate-x-0.5 group-hover:-translate-y-0.5 group-hover:border-[#0F6B4E] group-hover:bg-[#0F6B4E]">
            <ArrowUpRight className="h-5 w-5 transition-transform duration-300 group-hover:translate-x-0.5 group-hover:-translate-y-0.5" />
          </span>
        </div>
      </Link>
    </motion.div>
  );
}
