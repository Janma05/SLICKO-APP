"use client";

import { useState } from "react";
import { Flame, MapPin, Timer, TrendingUp, Zap } from "lucide-react";
import type { BengaluruZoneDemand } from "@/lib/types";
import { Badge } from "@/components/ui/badge";
import { cn, formatInr } from "@/lib/utils";

function heatTileClass(intensity: number, selected: boolean): string {
  const ring = selected
    ? "ring-2 ring-slicko-emerald ring-offset-2 dark:ring-offset-slicko-oled-card"
    : "";
  if (intensity >= 88) {
    return cn(
      "border-slicko-emerald bg-slicko-emerald text-white shadow-md",
      ring
    );
  }
  if (intensity >= 72) {
    return cn(
      "border-slicko-emerald/50 bg-slicko-emerald/80 text-white",
      ring
    );
  }
  if (intensity >= 60) {
    return cn(
      "border-amber-400/70 bg-amber-500/15 text-[#1C1917] dark:border-amber-600/60 dark:bg-amber-500/20 dark:text-white",
      ring
    );
  }
  return cn(
    "border-[#E7E2DA] bg-slicko-cream/80 text-[#1C1917] dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-white",
    ring
  );
}

export function BengaluruDemandHeatmap({
  zones,
}: {
  zones: BengaluruZoneDemand[];
}) {
  const [selectedPin, setSelectedPin] = useState<string>(zones[0]?.pinCode ?? "560034");
  const activeZone = zones.find((z) => z.pinCode === selectedPin) ?? zones[0];

  const totalBlrOrders = zones.reduce((sum, z) => sum + z.ordersCount, 0);

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-start justify-between gap-2">
        <div>
          <div className="flex items-center gap-2">
            <Flame className="h-5 w-5 text-amber-500" />
            <h2 className="font-display text-lg font-extrabold">
              Bengaluru PIN Demand Heatmap
            </h2>
          </div>
          <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
            Live order density &amp; 60-Min dark-store load by PIN code
          </p>
        </div>
        <Badge variant="emerald" className="tabular-nums">
          {totalBlrOrders} active orders
        </Badge>
      </div>

      {/* Interactive Heatmap Tile Grid */}
      <div className="grid grid-cols-2 gap-2.5 sm:grid-cols-3">
        {zones.map((zone) => {
          const isSelected = zone.pinCode === activeZone?.pinCode;
          const isHighHeat = zone.intensityScore >= 72;
          return (
            <button
              key={zone.pinCode}
              type="button"
              onClick={() => setSelectedPin(zone.pinCode)}
              className={cn(
                "group flex flex-col justify-between rounded-2xl border p-3.5 text-left transition-all hover:-translate-y-0.5",
                heatTileClass(zone.intensityScore, isSelected)
              )}
            >
              <div className="flex items-center justify-between gap-1">
                <span
                  className={cn(
                    "font-mono text-[11px] font-extrabold",
                    isHighHeat ? "text-emerald-100" : "text-slicko-emerald dark:text-[#6EE7B7]"
                  )}
                >
                  {zone.pinCode}
                </span>
                <span
                  className={cn(
                    "tabular-nums rounded-full px-1.5 py-0.5 text-[10px] font-bold",
                    isHighHeat
                      ? "bg-white/20 text-white"
                      : "bg-slicko-emerald/15 text-slicko-emerald dark:text-[#6EE7B7]"
                  )}
                >
                  {zone.intensityScore}%
                </span>
              </div>

              <div className="mt-2.5">
                <p className="truncate font-display text-sm font-extrabold">
                  {zone.zoneName}
                </p>
                <p
                  className={cn(
                    "tabular-nums text-[11px] font-semibold",
                    isHighHeat ? "text-emerald-50/90" : "text-[#5C5752] dark:text-[#A6B2AC]"
                  )}
                >
                  {zone.ordersCount} orders · {formatInr(zone.revenueInr)}
                </p>
              </div>
            </button>
          );
        })}
      </div>

      {/* Heat Legend */}
      <div className="flex items-center justify-between text-[11px] text-[#8A837C]">
        <span>Demand Intensity</span>
        <div className="flex items-center gap-1.5">
          <span>Normal</span>
          <span className="h-2.5 w-5 rounded bg-slicko-cream border border-[#E7E2DA]" />
          <span className="h-2.5 w-5 rounded bg-amber-400/50" />
          <span className="h-2.5 w-5 rounded bg-slicko-emerald/80" />
          <span className="h-2.5 w-5 rounded bg-slicko-emerald" />
          <span className="font-bold text-slicko-emerald">Peak Surge</span>
        </div>
      </div>

      {/* Selected Zone Telemetry Card */}
      {activeZone && (
        <div className="rounded-2xl border border-[#E7E2DA] bg-slicko-cream/60 p-4 dark:border-slicko-oled-border dark:bg-[#0F1614]">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <MapPin className="h-4 w-4 text-slicko-emerald" />
              <span className="font-display text-sm font-extrabold">
                {activeZone.zoneName} ({activeZone.pinCode})
              </span>
              <Badge variant="outline" className="font-mono text-[10px]">
                {activeZone.darkStoreCode}
              </Badge>
            </div>
            <span className="inline-flex items-center gap-1 text-xs font-bold text-slicko-emerald dark:text-[#6EE7B7]">
              <TrendingUp className="h-3.5 w-3.5" />+{activeZone.trendPercent}% vs yesterday
            </span>
          </div>

          <div className="mt-3 grid grid-cols-3 gap-2.5 text-center">
            <div className="rounded-xl bg-white p-2.5 dark:bg-slicko-oled-card">
              <p className="text-[10px] font-bold uppercase text-[#8A837C]">
                Zone GMV
              </p>
              <p className="tabular-nums mt-0.5 font-display text-sm font-extrabold">
                {formatInr(activeZone.revenueInr)}
              </p>
            </div>
            <div className="rounded-xl bg-white p-2.5 dark:bg-slicko-oled-card">
              <p className="flex items-center justify-center gap-1 text-[10px] font-bold uppercase text-[#8A837C]">
                <Zap className="h-3 w-3 text-amber-500" />
                60m Express
              </p>
              <p className="tabular-nums mt-0.5 font-display text-sm font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
                {activeZone.expressSharePercent}% share
              </p>
            </div>
            <div className="rounded-xl bg-white p-2.5 dark:bg-slicko-oled-card">
              <p className="flex items-center justify-center gap-1 text-[10px] font-bold uppercase text-[#8A837C]">
                <Timer className="h-3 w-3 text-slicko-emerald" />
                Avg ETA
              </p>
              <p className="tabular-nums mt-0.5 font-display text-sm font-extrabold">
                {activeZone.avgDeliveryMins} mins
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
