"use client";

import React, { useState } from "react";
import Link from "next/link";
import {
  Bell,
  CheckCheck,
  Package,
  Sparkles,
  Tag,
  Wallet,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";

export default function NotificationsPage() {
  const { notifications, markNotificationsRead, smartWallet } = useSlicko();
  const [filter, setFilter] = useState<"ALL" | "UNREAD">("ALL");

  const visible =
    filter === "UNREAD"
      ? notifications.filter((n) => n.unread)
      : notifications;

  return (
    <div className="mx-auto max-w-4xl space-y-6 px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="flex items-center gap-2 font-display text-3xl font-extrabold">
            <Bell className="h-7 w-7 text-[#C59B27]" />
            Notifications &amp; Live Alerts
          </h1>
          <p className="mt-1 text-sm text-[#6E5258] dark:text-[#C8B5BC]">
            Bengaluru Express rider dispatches, ₹500 → ₹100 cashback credits, and Royal Edit drops.
          </p>
        </div>

        <Button
          variant="outline"
          onClick={markNotificationsRead}
          className="min-h-[44px]"
        >
          <CheckCheck className="h-4 w-4 text-[#0F6B4E]" />
          Mark All Read
        </Button>
      </div>

      <div className="flex gap-2">
        {(["ALL", "UNREAD"] as const).map((tab) => (
          <button
            key={tab}
            type="button"
            onClick={() => setFilter(tab)}
            className={cn(
              "min-h-[38px] rounded-full px-4 text-xs font-extrabold transition",
              filter === tab
                ? "bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]"
                : "border border-[rgba(197,155,39,0.3)] bg-white/80 dark:bg-[#241219]"
            )}
          >
            {tab === "ALL"
              ? `All (${notifications.length})`
              : `Unread (${notifications.filter((n) => n.unread).length})`}
          </button>
        ))}
      </div>

      <div className="space-y-3">
        {visible.length === 0 ? (
          <div className="slicko-glass rounded-3xl p-10 text-center">
            <Sparkles className="mx-auto h-7 w-7 text-[#C59B27]" />
            <p className="mt-2 font-display text-lg font-bold">
              You&apos;re all caught up!
            </p>
            <p className="mt-1 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
              Smart Wallet balance ready: ₹{smartWallet.balanceInr.toLocaleString("en-IN")}
            </p>
          </div>
        ) : (
          visible.map((item) => {
            const isOrder = /order/i.test(item.title);
            const isWallet = /cash|wallet|₹/i.test(item.title);
            const Icon = isOrder ? Package : isWallet ? Wallet : Tag;
            const href = isOrder
              ? "/account/orders"
              : isWallet
                ? "/account/wallet"
                : "/shop?deals=true";
            return (
              <Link
                key={item.id}
                href={href}
                className={cn(
                  "slicko-glass flex items-start gap-4 rounded-2xl p-4 transition hover:border-[#6E1A2B]",
                  item.unread && "ring-1 ring-[#C59B27]/50"
                )}
              >
                <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl bg-[#6E1A2B] text-white dark:bg-[#E2B84B] dark:text-[#14090D]">
                  <Icon className="h-5 w-5" />
                </div>
                <div className="min-w-0 flex-1">
                  <div className="flex items-start justify-between gap-2">
                    <p className="font-display text-sm font-extrabold">
                      {item.title}
                    </p>
                    <span className="shrink-0 text-[11px] font-semibold text-[#8A837C]">
                      {item.time}
                    </span>
                  </div>
                  <p className="mt-1 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                    {item.subtitle}
                  </p>
                </div>
                {item.unread && (
                  <span className="mt-2 h-2.5 w-2.5 shrink-0 rounded-full bg-[#6E1A2B] dark:bg-[#E2B84B]" />
                )}
              </Link>
            );
          })
        )}
      </div>
    </div>
  );
}
