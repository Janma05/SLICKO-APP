"use client";

import { useEffect, useRef, useState } from "react";
import Link from "next/link";
import {
  Bot,
  Check,
  Scale,
  Send,
  ShoppingBag,
  Sparkles,
  X,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import {
  runDeterministicCopilot,
  type CopilotStructuredReply,
} from "@/lib/ai-engine";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { cn, formatInr } from "@/lib/utils";

interface ChatTurn {
  id: string;
  role: "user" | "assistant";
  text: string;
  structured?: CopilotStructuredReply;
}

const QUICK_PROMPTS = [
  "Compare Nike Air Force 1 vs Adidas Ultraboost",
  "Best tech gifts under ₹2,000",
  "Build me a ₹5,000 gym starter kit",
];

export function AskSlickoDrawer() {
  const { user, products, addToCart, pushToast } = useSlicko();
  const [open, setOpen] = useState(false);
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const [addedKitIds, setAddedKitIds] = useState<string[]>([]);
  const firstName = user?.fullName?.trim().split(/\s+/)[0] || "";
  const welcomeCopy = firstName
    ? `Namaste, ${firstName}! I’m Ask Slicko, your AI shopping co-pilot. Compare two products side-by-side, find gifts under your ₹ budget, or build a multi-item kit and add everything in 1 tap.`
    : "Namaste! I’m Ask Slicko, your AI shopping co-pilot. Compare two products side-by-side, find gifts under your ₹ budget, or build a multi-item kit and add everything in 1 tap.";
  const [messages, setMessages] = useState<ChatTurn[]>([
    {
      id: "welcome",
      role: "assistant",
      text: welcomeCopy,
    },
  ]);

  useEffect(() => {
    setMessages((prev) =>
      prev.map((m) => (m.id === "welcome" ? { ...m, text: welcomeCopy } : m))
    );
  }, [welcomeCopy]);

  const scrollRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (scrollRef.current) {
      scrollRef.current.scrollTop = scrollRef.current.scrollHeight;
    }
  }, [messages, loading, open]);

  const sendPrompt = async (rawPrompt: string) => {
    const prompt = rawPrompt.trim();
    if (!prompt || loading) return;

    const userTurn: ChatTurn = {
      id: `u-${Date.now()}`,
      role: "user",
      text: prompt,
    };
    setMessages((prev) => [...prev, userTurn]);
    setInput("");
    setLoading(true);

    try {
      let structured: CopilotStructuredReply;
      try {
        const res = await fetch("/api/copilot", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ prompt }),
        });
        if (res.ok) {
          structured = (await res.json()) as CopilotStructuredReply;
        } else {
          structured = runDeterministicCopilot(prompt, products);
        }
      } catch {
        structured = runDeterministicCopilot(prompt, products);
      }

      setMessages((prev) => [
        ...prev,
        {
          id: `a-${Date.now()}`,
          role: "assistant",
          text: structured.answer,
          structured,
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  const handleAddKitToCart = (turnId: string, items: NonNullable<CopilotStructuredReply["kitBundle"]>["items"]) => {
    for (const product of items) {
      const variant =
        product.variants.find((v) => v.availableQty > 0) ?? product.variants[0];
      if (variant) {
        addToCart(product, variant.id, 1);
      }
    }
    setAddedKitIds((prev) => [...prev, turnId]);
    pushToast({
      title: `Added ${items.length}-item AI kit to cart!`,
      description: "Apply SLICKO10 or Slicko Cash at checkout for extra savings.",
      tone: "emerald",
    });
  };

  return (
    <>
      {/* Floating Ask Slicko FAB */}
      <button
        type="button"
        onClick={() => setOpen(true)}
        aria-label="Open Ask Slicko AI Co-Pilot"
        className={cn(
          "fixed bottom-5 right-5 z-[60] inline-flex items-center gap-2.5 rounded-full bg-gradient-to-r from-slicko-emerald to-[#094734] px-4 py-3 text-sm font-extrabold text-white shadow-2xl ring-4 ring-slicko-emerald/20 transition hover:scale-[1.03] active:scale-[0.98]",
          open && "pointer-events-none opacity-0"
        )}
      >
        <span className="flex h-7 w-7 items-center justify-center rounded-full bg-white/15">
          <Sparkles className="h-4 w-4 text-[#FCD34D]" />
        </span>
        <span>Ask Slicko AI</span>
      </button>

      {/* Slide-Over Co-Pilot Drawer */}
      {open && (
        <div
          className="fixed inset-0 z-[90] flex justify-end bg-black/45 backdrop-blur-xs"
          onClick={() => setOpen(false)}
        >
          <aside
            className="flex h-full w-full max-w-lg flex-col border-l border-[#E7E2DA] bg-white shadow-2xl dark:border-slicko-oled-border dark:bg-slicko-oled-card"
            onClick={(e) => e.stopPropagation()}
          >
            {/* Header */}
            <div className="flex items-center justify-between border-b border-[#E7E2DA] bg-gradient-to-r from-slicko-emerald to-[#094734] px-5 py-4 text-white dark:border-slicko-oled-border">
              <div className="flex items-center gap-3">
                <div className="flex h-10 w-10 items-center justify-center rounded-2xl bg-white/15">
                  <Bot className="h-5 w-5 text-[#A7F3D0]" />
                </div>
                <div>
                  <div className="flex items-center gap-2">
                    <h2 className="font-display text-base font-extrabold">
                      Ask Slicko Co-Pilot
                    </h2>
                    <span className="rounded-full bg-white/20 px-2 py-0.5 text-[10px] font-bold">
                      AI + LIVE STOCK
                    </span>
                  </div>
                  <p className="text-[11px] text-emerald-100/90">
                    Compare specs · Gift finder · 1-Tap Cart Builder
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setOpen(false)}
                aria-label="Close Ask Slicko drawer"
                className="rounded-xl p-1.5 text-white/80 hover:bg-white/10 hover:text-white"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            {/* Starter Prompt Chips */}
            <div className="flex gap-2 overflow-x-auto border-b border-[#E7E2DA] bg-slicko-cream/60 px-4 py-2.5 dark:border-slicko-oled-border dark:bg-[#0F1614]">
              {QUICK_PROMPTS.map((q) => (
                <button
                  key={q}
                  type="button"
                  onClick={() => void sendPrompt(q)}
                  className="shrink-0 rounded-full border border-slicko-emerald/30 bg-white px-3 py-1.5 text-[11px] font-bold text-slicko-emerald transition hover:bg-slicko-emerald hover:text-white dark:bg-slicko-oled-card dark:text-[#6EE7B7]"
                >
                  {q}
                </button>
              ))}
            </div>

            {/* Conversation Feed */}
            <div
              ref={scrollRef}
              className="flex-1 space-y-4 overflow-y-auto px-4 py-4"
            >
              {messages.map((turn) => (
                <div
                  key={turn.id}
                  className={cn(
                    "flex flex-col gap-2",
                    turn.role === "user" ? "items-end" : "items-start"
                  )}
                >
                  <div
                    className={cn(
                      "max-w-[90%] rounded-2xl px-4 py-3 text-xs leading-relaxed",
                      turn.role === "user"
                        ? "rounded-br-sm bg-slicko-espresso text-white"
                        : "rounded-bl-sm border border-[#E7E2DA] bg-slicko-cream/60 text-[#1C1917] dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#F3F0EB]"
                    )}
                  >
                    <p>{turn.text}</p>
                    {turn.structured?.source === "gemini" && (
                      <p className="mt-1.5 text-[10px] font-bold text-slicko-emerald">
                        Powered by Gemini · Grounded in live Slicko catalog
                      </p>
                    )}
                  </div>

                  {/* Structured Side-by-Side Comparison Table */}
                  {turn.structured?.comparison && (
                    <div className="w-full overflow-hidden rounded-2xl border border-[#E7E2DA] bg-white shadow-sm dark:border-slicko-oled-border dark:bg-[#0F1614]">
                      <div className="flex items-center gap-2 border-b border-[#E7E2DA] bg-slicko-emerald-soft/60 px-3.5 py-2 text-xs font-extrabold text-slicko-emerald dark:border-slicko-oled-border dark:bg-[#132E25] dark:text-[#6EE7B7]">
                        <Scale className="h-3.5 w-3.5" />
                        Side-by-Side Product Comparison
                      </div>
                      <table className="w-full text-left text-[11px]">
                        <thead>
                          <tr className="border-b border-[#E7E2DA] bg-slicko-cream/40 dark:border-slicko-oled-border">
                            <th className="p-2.5 font-bold text-[#8A837C]">Spec</th>
                            <th className="p-2.5 font-extrabold">
                              {turn.structured.comparison.left.title}
                            </th>
                            <th className="p-2.5 font-extrabold">
                              {turn.structured.comparison.right.title}
                            </th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-[#E7E2DA] dark:divide-slicko-oled-border">
                          {turn.structured.comparison.rows.map((row) => (
                            <tr key={row.label}>
                              <td className="p-2.5 font-semibold text-[#8A837C]">
                                {row.label}
                              </td>
                              <td className="tabular-nums p-2.5 font-semibold">
                                {row.leftValue}
                              </td>
                              <td className="tabular-nums p-2.5 font-semibold">
                                {row.rightValue}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                      <div className="border-t border-[#E7E2DA] bg-slicko-cream/40 p-3 text-[11px] font-semibold dark:border-slicko-oled-border">
                        <span className="font-extrabold text-slicko-emerald">
                          Verdict:{" "}
                        </span>
                        {turn.structured.comparison.verdict}
                      </div>
                    </div>
                  )}

                  {/* Multi-Item Kit Builder Card with 1-Tap Add All to Cart */}
                  {turn.structured?.kitBundle && (
                    <div className="w-full rounded-2xl border border-slicko-emerald/35 bg-white p-3.5 shadow-sm dark:border-slicko-emerald/40 dark:bg-[#0F1614]">
                      <div className="flex items-center justify-between gap-2">
                        <p className="font-display text-xs font-extrabold">
                          {turn.structured.kitBundle.title}
                        </p>
                        <Badge variant="emerald" className="tabular-nums">
                          Total {formatInr(turn.structured.kitBundle.totalInr)}
                        </Badge>
                      </div>
                      <p className="mt-1 text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
                        {turn.structured.kitBundle.rationale}
                      </p>
                      <div className="mt-3 space-y-2">
                        {turn.structured.kitBundle.items.map((item) => (
                          <div
                            key={item.slug}
                            className="flex items-center gap-2.5 rounded-xl border border-[#E7E2DA] p-2 dark:border-slicko-oled-border"
                          >
                            <img
                              src={item.imageUrl}
                              alt={item.title}
                              className="h-10 w-10 rounded-lg object-cover"
                            />
                            <div className="min-w-0 flex-1">
                              <Link
                                href={`/products/${item.slug}`}
                                onClick={() => setOpen(false)}
                                className="block truncate text-xs font-bold hover:text-slicko-emerald"
                              >
                                {item.title}
                              </Link>
                              <p className="text-[10px] text-[#8A837C]">
                                {item.categoryName} · {item.variants[0]?.size}
                              </p>
                            </div>
                            <span className="tabular-nums text-xs font-extrabold text-slicko-emerald">
                              {formatInr(item.variants[0]?.sellingPrice ?? 0)}
                            </span>
                          </div>
                        ))}
                      </div>
                      <Button
                        type="button"
                        size="sm"
                        className="mt-3 w-full"
                        onClick={() =>
                          handleAddKitToCart(
                            turn.id,
                            turn.structured!.kitBundle!.items
                          )
                        }
                      >
                        {addedKitIds.includes(turn.id) ? (
                          <>
                            <Check className="h-4 w-4" />
                            <span>Added All to Cart</span>
                          </>
                        ) : (
                          <>
                            <ShoppingBag className="h-4 w-4" />
                            <span>
                              Add All {turn.structured.kitBundle.items.length} to Cart ·{" "}
                              {formatInr(turn.structured.kitBundle.totalInr)}
                            </span>
                          </>
                        )}
                      </Button>
                    </div>
                  )}

                  {/* Budget / Recommended Product Cards */}
                  {turn.structured?.recommendedProducts &&
                    turn.structured.recommendedProducts.length > 0 && (
                      <div className="w-full space-y-2">
                        {turn.structured.recommendedProducts.map((item) => {
                          const v = item.variants[0];
                          return (
                            <div
                              key={item.slug}
                              className="flex items-center gap-3 rounded-2xl border border-[#E7E2DA] bg-white p-2.5 shadow-xs dark:border-slicko-oled-border dark:bg-[#0F1614]"
                            >
                              <img
                                src={item.imageUrl}
                                alt={item.title}
                                className="h-12 w-12 shrink-0 rounded-xl object-cover"
                              />
                              <div className="min-w-0 flex-1">
                                <Link
                                  href={`/products/${item.slug}`}
                                  onClick={() => setOpen(false)}
                                  className="block truncate text-xs font-extrabold hover:text-slicko-emerald"
                                >
                                  {item.title}
                                </Link>
                                <p className="tabular-nums text-[11px] font-bold text-slicko-emerald">
                                  {formatInr(v?.sellingPrice ?? 0)}{" "}
                                  <span className="font-normal text-[#8A837C]">
                                    · {item.ratingAvg.toFixed(1)}★
                                  </span>
                                </p>
                              </div>
                              <Button
                                type="button"
                                size="sm"
                                variant="outline"
                                onClick={() => v && addToCart(item, v.id, 1)}
                              >
                                + Cart
                              </Button>
                            </div>
                          );
                        })}
                      </div>
                    )}
                </div>
              ))}

              {loading && (
                <div className="inline-flex items-center gap-2 rounded-2xl border border-[#E7E2DA] bg-slicko-cream/60 px-4 py-2.5 text-xs font-semibold text-slicko-emerald dark:border-slicko-oled-border dark:bg-[#0F1614]">
                  <Sparkles className="h-3.5 w-3.5 animate-pulse" />
                  <span>Ask Slicko is scanning Bengaluru hub stock...</span>
                </div>
              )}
            </div>

            {/* Input Form */}
            <form
              onSubmit={(e) => {
                e.preventDefault();
                void sendPrompt(input);
              }}
              className="flex items-center gap-2 border-t border-[#E7E2DA] bg-white p-4 dark:border-slicko-oled-border dark:bg-slicko-oled-card"
            >
              <Input
                value={input}
                onChange={(e) => setInput(e.target.value)}
                placeholder="Ask anything (e.g. gifts under ₹2,000)..."
                className="flex-1 text-xs"
              />
              <Button type="submit" size="sm" disabled={loading || !input.trim()}>
                <Send className="h-4 w-4" />
              </Button>
            </form>
          </aside>
        </div>
      )}
    </>
  );
}
