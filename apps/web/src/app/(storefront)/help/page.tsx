"use client";

import React, { useState } from "react";
import {
  CheckCircle2,
  Headphones,
  HelpCircle,
  MessageSquarePlus,
  ShieldCheck,
  Ticket,
} from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";

const FAQS = [
  {
    q: "How does 60-Min Try at Home work in Bengaluru?",
    a: "Available across Jayanagar (560041), Indiranagar, Koramangala, and Whitefield dark stores. Try your pieces at handover and pay only for what you keep.",
  },
  {
    q: "How does Open-Box 4-Digit OTP verification protect high-value items?",
    a: "Our rider opens the tamper-evident seal in front of you so you inspect product condition, serial number, and accessories before sharing the 4-digit OTP.",
  },
  {
    q: "When is ₹100 Smart Wallet Cashback credited on ₹500+ orders?",
    a: "Immediately upon OTP-verified delivery, ₹100 credits into your Smart Wallet ledger with zero expiry on future eligible categories.",
  },
  {
    q: "Do Banarasi Silk Sarees include an unstitched blouse piece?",
    a: "Yes — every Heritage Banarasi Silk Saree includes a verified 0.8m unstitched zari blouse piece matching the pallu weave.",
  },
];

export default function HelpCentrePage() {
  const { supportTickets, createSupportTicket, orders } = useSlicko();
  const [subject, setSubject] = useState("");
  const [category, setCategory] = useState("Delivery & Tracking");
  const [orderNumber, setOrderNumber] = useState(
    orders[0]?.orderNumber ?? "#SLK12345"
  );
  const [message, setMessage] = useState("");
  const [lastCreatedId, setLastCreatedId] = useState<string | null>(null);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!subject.trim() || !message.trim()) return;
    const id = createSupportTicket({
      subject: subject.trim(),
      category,
      orderNumber: orderNumber.trim() || undefined,
      message: message.trim(),
    });
    setLastCreatedId(id);
    setSubject("");
    setMessage("");
  };

  return (
    <div className="mx-auto max-w-6xl space-y-8 px-4 py-8 sm:px-6 lg:px-8">
      <div className="slicko-glass rounded-3xl p-6 shadow-sm sm:p-8">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-[#C59B27]">
              <Headphones className="h-4 w-4" />
              24×7 Bengaluru Concierge Desk
            </span>
            <h1 className="mt-1 font-display text-3xl font-extrabold">
              Slicko Help Centre
            </h1>
            <p className="mt-1 text-sm text-[#6E5258] dark:text-[#C8B5BC]">
              Instant answers, Open-Box OTP help, and live #TKT support ticket tracking.
            </p>
          </div>
          <span className="inline-flex items-center gap-1.5 rounded-full bg-[#E6F4EE] px-4 py-2 text-xs font-extrabold text-[#0F6B4E] dark:bg-[#0C2E22] dark:text-[#6EE7B7]">
            <ShieldCheck className="h-4 w-4" /> Avg Response: &lt; 8 mins
          </span>
        </div>
      </div>

      <div className="grid gap-8 lg:grid-cols-12">
        {/* Left: Raise #TKT Ticket Form */}
        <section className="slicko-glass rounded-3xl p-6 shadow-sm lg:col-span-6">
          <h2 className="flex items-center gap-2 font-display text-lg font-extrabold">
            <MessageSquarePlus className="h-5 w-5 text-[#6E1A2B] dark:text-[#E2B84B]" />
            Raise a Concierge Support Ticket
          </h2>

          {lastCreatedId && (
            <div className="mt-4 flex items-center gap-2 rounded-2xl bg-[#E6F4EE] p-3.5 text-xs font-bold text-[#0F6B4E] dark:bg-[#0C2E22] dark:text-[#6EE7B7]">
              <CheckCircle2 className="h-4 w-4 shrink-0" />
              Ticket <span className="font-mono">{lastCreatedId}</span> logged! Our Bengaluru specialist has been assigned.
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-4 space-y-3.5">
            <div>
              <label className="mb-1 block text-xs font-bold">Topic Category</label>
              <select
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className="h-11 w-full rounded-xl border border-[rgba(197,155,39,0.35)] bg-white px-3 text-sm font-semibold dark:bg-[#14090D]"
              >
                <option>Delivery &amp; Tracking</option>
                <option>Open-Box OTP &amp; Returns</option>
                <option>Smart Wallet &amp; Cashback</option>
                <option>Product &amp; Quality</option>
              </select>
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold">Order ID (Optional)</label>
              <Input
                value={orderNumber}
                onChange={(e) => setOrderNumber(e.target.value)}
                placeholder="#SLK12345"
                className="font-mono"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold">Subject</label>
              <Input
                value={subject}
                onChange={(e) => setSubject(e.target.value)}
                placeholder="e.g. Need evening express slot or exchange assistance"
                required
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold">Details</label>
              <textarea
                rows={4}
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                placeholder="Describe how our Bengaluru team can help..."
                required
                className="w-full rounded-xl border border-[rgba(197,155,39,0.35)] bg-white p-3 text-sm outline-none focus:border-[#6E1A2B] dark:bg-[#14090D]"
              />
            </div>

            <Button
              type="submit"
              className="slicko-press min-h-[48px] w-full bg-[#6E1A2B] text-white hover:bg-[#561321] dark:bg-[#E2B84B] dark:text-[#14090D]"
            >
              Submit Support Ticket
            </Button>
          </form>
        </section>

        {/* Right: Active #TKT Tickets + FAQs */}
        <div className="space-y-6 lg:col-span-6">
          <section className="slicko-glass rounded-3xl p-6 shadow-sm">
            <h2 className="flex items-center gap-2 font-display text-lg font-extrabold">
              <Ticket className="h-5 w-5 text-[#C59B27]" />
              Your Support Tickets ({supportTickets.length})
            </h2>
            <div className="mt-4 space-y-3">
              {supportTickets.map((tkt) => (
                <div
                  key={tkt.id}
                  className="rounded-2xl border border-[rgba(197,155,39,0.28)] bg-white/85 p-4 dark:bg-[#241219]"
                >
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <span className="font-mono text-xs font-extrabold text-[#6E1A2B] dark:text-[#E2B84B]">
                      {tkt.id} {tkt.orderNumber ? `· ${tkt.orderNumber}` : ""}
                    </span>
                    <Badge
                      variant={
                        tkt.status === "RESOLVED"
                          ? "emerald"
                          : tkt.status === "IN_PROGRESS"
                            ? "amber"
                            : "sky"
                      }
                    >
                      {tkt.status.replace("_", " ")}
                    </Badge>
                  </div>
                  <p className="mt-1.5 text-sm font-bold">{tkt.subject}</p>
                  <p className="mt-1 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                    {tkt.message}
                  </p>
                  <p className="mt-2 text-[10px] font-semibold text-[#8A837C]">
                    {tkt.category} · {tkt.createdAt}
                  </p>
                </div>
              ))}
            </div>
          </section>

          <section className="slicko-glass rounded-3xl p-6 shadow-sm">
            <h2 className="flex items-center gap-2 font-display text-lg font-extrabold">
              <HelpCircle className="h-5 w-5 text-[#C59B27]" />
              Frequently Asked Questions
            </h2>
            <div className="mt-4 space-y-3">
              {FAQS.map((f) => (
                <div
                  key={f.q}
                  className="rounded-2xl border border-[rgba(197,155,39,0.22)] bg-white/80 p-3.5 dark:bg-[#241219]"
                >
                  <p className="text-xs font-extrabold">{f.q}</p>
                  <p className="mt-1 text-xs text-[#6E5258] dark:text-[#C8B5BC]">
                    {f.a}
                  </p>
                </div>
              ))}
            </div>
          </section>
        </div>
      </div>
    </div>
  );
}
