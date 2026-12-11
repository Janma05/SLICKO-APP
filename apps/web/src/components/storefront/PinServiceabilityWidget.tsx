"use client";

import { useMemo, useState } from "react";
import { Banknote, CheckCircle2, MapPin, Truck, Zap } from "lucide-react";
import { useSlicko } from "@/providers/AppProviders";
import { evaluatePinServiceability } from "@/lib/ai-engine";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";

const QUICK_PINS = [
  { pin: "560041", label: "Jayanagar" },
  { pin: "560034", label: "Koramangala" },
  { pin: "560038", label: "Indiranagar" },
  { pin: "400001", label: "Mumbai" },
  { pin: "110001", label: "Delhi" },
];

export function PinServiceabilityWidget() {
  const { deliveryPin, setDeliveryPin } = useSlicko();
  const [pinInput, setPinInput] = useState(deliveryPin);

  const info = useMemo(
    () => evaluatePinServiceability(deliveryPin),
    [deliveryPin]
  );

  const handleCheck = (e: React.FormEvent) => {
    e.preventDefault();
    const clean = pinInput.replace(/\D/g, "").slice(0, 6);
    if (clean.length === 6) {
      setDeliveryPin(clean);
    }
  };

  return (
    <div className="rounded-2xl border border-[#E7E2DA] bg-white p-4 shadow-xs dark:border-slicko-oled-border dark:bg-slicko-oled-card">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2 text-xs font-extrabold">
          <MapPin className="h-4 w-4 text-slicko-emerald" />
          <span>PIN-Code Serviceability &amp; Delivery Promise</span>
        </div>
        {info.express60Available ? (
          <Badge variant="emerald">
            <Zap className="h-3 w-3" /> 60-Min Express Live
          </Badge>
        ) : (
          <Badge variant="sky">Pan-India Air Network</Badge>
        )}
      </div>

      <form onSubmit={handleCheck} className="mt-3 flex gap-2">
        <Input
          value={pinInput}
          onChange={(e) => setPinInput(e.target.value.replace(/\D/g, "").slice(0, 6))}
          placeholder="Enter 6-digit PIN (e.g. 560034)"
          className="h-10 font-mono text-xs font-bold"
          maxLength={6}
        />
        <Button type="submit" size="sm" variant="secondary">
          Check PIN
        </Button>
      </form>

      <div className="mt-2.5 flex flex-wrap gap-1.5">
        {QUICK_PINS.map((item) => (
          <button
            key={item.pin}
            type="button"
            onClick={() => {
              setPinInput(item.pin);
              setDeliveryPin(item.pin);
            }}
            className="rounded-full border border-[#E7E2DA] bg-slicko-cream/60 px-2.5 py-0.5 text-[10px] font-bold text-[#5C5752] hover:border-slicko-emerald hover:text-slicko-emerald dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#A6B2AC]"
          >
            {item.label} {item.pin}
          </button>
        ))}
      </div>

      {info.serviceable && (
        <div className="mt-3 grid gap-2 rounded-xl bg-slicko-cream/55 p-3 text-xs dark:bg-[#0F1614] sm:grid-cols-3">
          <div className="flex items-start gap-2">
            <Zap className="mt-0.5 h-3.5 w-3.5 shrink-0 text-amber-500" />
            <div>
              <p className="font-bold text-[#1C1917] dark:text-white">
                {info.zone}, {info.city}
              </p>
              <p className="text-[11px] text-slicko-emerald dark:text-[#6EE7B7]">
                {info.sameDayLabel}
              </p>
            </div>
          </div>

          <div className="flex items-start gap-2">
            <Truck className="mt-0.5 h-3.5 w-3.5 shrink-0 text-slicko-emerald" />
            <div>
              <p className="font-bold text-[#1C1917] dark:text-white">
                Standard Free ETA
              </p>
              <p className="text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
                {info.standardDeliveryDate}
              </p>
            </div>
          </div>

          <div className="flex items-start gap-2">
            <Banknote className="mt-0.5 h-3.5 w-3.5 shrink-0 text-slicko-emerald" />
            <div>
              <p className="flex items-center gap-1 font-bold text-[#1C1917] dark:text-white">
                <CheckCircle2 className="h-3 w-3 text-slicko-emerald" />
                {info.codEligible ? "COD Eligible" : "Prepaid Only"}
              </p>
              <p className="text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
                {info.codEligible
                  ? `Up to ₹${info.codMaxOrderInr.toLocaleString("en-IN")}`
                  : "UPI / Card accepted"}
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
