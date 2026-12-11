"use client";

import { useState } from "react";
import { Mail, MapPin, Phone, Send } from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";

export default function ContactPage() {
  const { user, pushToast } = useSlicko();
  const [name, setName] = useState(user?.fullName || "");
  const [email, setEmail] = useState(user?.email || "");
  const [message, setMessage] = useState("");

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!message.trim()) return;
    pushToast({
      title: "Support ticket raised!",
      description: "Our Bengaluru concierge team will reply within 15 minutes.",
      tone: "emerald",
    });
    setMessage("");
  };

  return (
    <div className="mx-auto max-w-5xl space-y-8 px-4 py-10 sm:px-6 lg:px-8">
      <div>
        <h1 className="font-display text-3xl font-extrabold tracking-tight sm:text-4xl">
          Slicko Bengaluru Support
        </h1>
        <p className="mt-1 text-sm text-[#5C5752] dark:text-[#A6B2AC]">
          Need help with an order, UPI refund, or PIN serviceability? We&apos;re here 7 days a week.
        </p>
      </div>

      <div className="grid gap-8 lg:grid-cols-12">
        <div className="space-y-4 lg:col-span-5">
          <div className="rounded-2xl border border-[#E7E2DA] bg-white p-5 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
            <MapPin className="h-5 w-5 text-slicko-emerald" />
            <h2 className="mt-2 font-display text-base font-bold">
              Fulfillment &amp; Flagship Hub
            </h2>
            <p className="mt-1 text-xs leading-relaxed text-[#5C5752] dark:text-[#A6B2AC]">
              4th Block, Jayanagar, Bengaluru, Karnataka 560041
            </p>
          </div>

          <div className="rounded-2xl border border-[#E7E2DA] bg-white p-5 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
            <Phone className="h-5 w-5 text-slicko-emerald" />
            <h2 className="mt-2 font-display text-base font-bold">
              Concierge Helpline
            </h2>
            <p className="tabular-nums mt-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
              +91 80 4567 8900 · 8:00 AM – 10:00 PM IST
            </p>
          </div>

          <div className="rounded-2xl border border-[#E7E2DA] bg-white p-5 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
            <Mail className="h-5 w-5 text-slicko-emerald" />
            <h2 className="mt-2 font-display text-base font-bold">Email Desk</h2>
            <p className="mt-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
              care@slicko.in · orders@slicko.in
            </p>
          </div>
        </div>

        <form
          onSubmit={handleSubmit}
          className="space-y-4 rounded-3xl border border-[#E7E2DA] bg-white p-6 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card lg:col-span-7"
        >
          <h2 className="font-display text-lg font-extrabold">
            Send a Message
          </h2>
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Your Name
              </label>
              <Input
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-bold text-[#8A837C]">
                Email
              </label>
              <Input
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>
          </div>
          <div>
            <label className="mb-1 block text-xs font-bold text-[#8A837C]">
              How can we help?
            </label>
            <textarea
              required
              rows={4}
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              placeholder="Include your #SLK order number if inquiring about a delivery..."
              className="w-full rounded-xl border border-[#E7E2DA] bg-white p-3 text-sm focus:border-slicko-emerald focus:outline-none dark:border-slicko-oled-border dark:bg-[#0F1614]"
            />
          </div>
          <Button type="submit" size="lg">
            <Send className="h-4 w-4" />
            <span>Submit Request</span>
          </Button>
        </form>
      </div>
    </div>
  );
}
