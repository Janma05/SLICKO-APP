"use client";

import React, { use } from "react";
import Link from "next/link";
import {
  Heart,
  MessageCircle,
  ShoppingBag,
  Sparkles,
  ThumbsDown,
  ThumbsUp,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { cn, formatInr } from "@/lib/utils";
import { Button } from "@/components/ui/button";

export default function SharedLookVotePage({
  params,
}: {
  params: Promise<{ token: string }>;
}) {
  const { token } = use(params);
  const { products, cartSummary, sharedLookVotes, voteSharedLook, addToCart, pushToast } =
    useSlicko();

  const lookItems =
    cartSummary.items.length > 0
      ? cartSummary.items.map((item) => ({
          slug: item.productSlug,
          title: item.productTitle,
          brand: item.brandName,
          imageUrl: item.imageUrl,
          price: item.unitPrice,
          size: item.size,
        }))
      : products.slice(0, 3).map((p) => ({
          slug: p.slug,
          title: p.title,
          brand: p.brandName,
          imageUrl: p.imageUrl,
          price: p.variants[0].sellingPrice,
          size: p.variants[0].size,
        }));

  return (
    <div className="mx-auto max-w-5xl space-y-6 px-4 py-10 sm:px-6 lg:px-8">
      <div className="slicko-glass rounded-3xl p-6 text-center shadow-sm sm:p-8">
        <span className="inline-flex items-center gap-1.5 rounded-full bg-[#FCF6E3] px-3 py-1 text-xs font-extrabold text-[#6E1A2B] dark:bg-[#2B2111] dark:text-[#E2B84B]">
          <Sparkles className="h-3.5 w-3.5" />
          Slicko Social Voting · Poll #{token}
        </span>
        <h1 className="font-editorial mt-3 text-3xl font-bold sm:text-4xl">
          Help Pick the Winning Look!
        </h1>
        <p className="mx-auto mt-2 max-w-xl text-sm text-[#6E5258] dark:text-[#C8B5BC]">
          Vote <strong>Love It</strong> or <strong>Skip</strong> on each piece shared via WhatsApp. Votes update live so your friend checks out with total confidence.
        </p>
      </div>

      <div className="grid gap-5 md:grid-cols-2">
        {lookItems.map((item) => {
          const votes = sharedLookVotes[item.slug] ?? { love: 14, skip: 2 };
          const total = Math.max(1, votes.love + votes.skip);
          const lovePct = Math.round((votes.love / total) * 100);
          return (
            <div
              key={item.slug}
              className="slicko-glass overflow-hidden rounded-3xl shadow-sm"
            >
              <div className="relative aspect-[4/3] overflow-hidden bg-[#F3EAE4] dark:bg-[#2E1820]">
                <img
                  src={item.imageUrl}
                  alt={item.title}
                  className="h-full w-full object-cover"
                />
                <span className="tabular-nums absolute right-3 top-3 inline-flex items-center gap-1 rounded-full bg-[#6E1A2B]/90 px-3 py-1 text-xs font-extrabold text-white backdrop-blur">
                  <Heart className="h-3.5 w-3.5 fill-current" />
                  {lovePct}% Love It
                </span>
              </div>

              <div className="space-y-3 p-5">
                <div>
                  <p className="text-[11px] font-extrabold uppercase tracking-wider text-[#6E1A2B] dark:text-[#E2B84B]">
                    {item.brand} · Size {item.size}
                  </p>
                  <Link
                    href={`/product/${item.slug}`}
                    className="mt-0.5 block font-display text-lg font-extrabold hover:underline"
                  >
                    {item.title}
                  </Link>
                  <p className="tabular-nums mt-1 font-display text-base font-extrabold">
                    {formatInr(item.price)}
                  </p>
                </div>

                {/* Live Vote Bar */}
                <div>
                  <div className="mb-1 flex justify-between text-[11px] font-bold">
                    <span className="tabular-nums text-[#0F6B4E] dark:text-[#6EE7B7]">
                      Love It ({votes.love})
                    </span>
                    <span className="tabular-nums text-[#6E5258] dark:text-[#C8B5BC]">
                      Skip ({votes.skip})
                    </span>
                  </div>
                  <div className="h-2 w-full overflow-hidden rounded-full bg-[#EDE1D9] dark:bg-[#3A2029]">
                    <div
                      style={{ width: `${lovePct}%` }}
                      className="h-full rounded-full bg-[#0F6B4E] transition-all duration-300"
                    />
                  </div>
                </div>

                <div className="flex gap-2.5 pt-1">
                  <button
                    type="button"
                    onClick={() => voteSharedLook(item.slug, "love")}
                    className={cn(
                      "slicko-press flex min-h-[44px] flex-1 items-center justify-center gap-1.5 rounded-xl border text-xs font-extrabold transition",
                      votes.userVote === "love"
                        ? "border-[#0F6B4E] bg-[#0F6B4E] text-white"
                        : "border-[rgba(197,155,39,0.35)] bg-white/80 hover:border-[#0F6B4E] dark:bg-[#241219]"
                    )}
                  >
                    <ThumbsUp className="h-4 w-4" /> Love It
                  </button>
                  <button
                    type="button"
                    onClick={() => voteSharedLook(item.slug, "skip")}
                    className={cn(
                      "slicko-press flex min-h-[44px] flex-1 items-center justify-center gap-1.5 rounded-xl border text-xs font-extrabold transition",
                      votes.userVote === "skip"
                        ? "border-rose-600 bg-rose-600 text-white"
                        : "border-[rgba(197,155,39,0.35)] bg-white/80 hover:border-rose-500 dark:bg-[#241219]"
                    )}
                  >
                    <ThumbsDown className="h-4 w-4" /> Skip
                  </button>
                </div>

                <Button
                  size="sm"
                  variant="outline"
                  onClick={() => {
                    const matched = products.find((p) => p.slug === item.slug);
                    if (matched) addToCart(matched, matched.variants[0].id, 1);
                  }}
                  className="min-h-[40px] w-full"
                >
                  <ShoppingBag className="h-3.5 w-3.5" /> Shop This Pick Myself
                </Button>
              </div>
            </div>
          );
        })}
      </div>

      <div className="flex justify-center">
        <Button
          onClick={() =>
            pushToast({
              title: "Poll Link Copied!",
              description: "Share with your wedding or shopping group on WhatsApp.",
              tone: "emerald",
            })
          }
          className="min-h-[46px] bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
        >
          <MessageCircle className="h-4 w-4" /> Share Poll Link Again
        </Button>
      </div>
    </div>
  );
}
