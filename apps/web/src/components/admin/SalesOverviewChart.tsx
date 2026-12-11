"use client";

import { useMemo, useState } from "react";
import type { HourlySalesPoint, SalesTimeframe } from "@/lib/types";
import { cn, formatInr } from "@/lib/utils";

interface SalesOverviewChartProps {
  hourly: HourlySalesPoint[];
  weekly: HourlySalesPoint[];
  monthly: HourlySalesPoint[];
}

const TIMEFRAME_TABS: Array<{ id: SalesTimeframe; label: string; subtitle: string }> = [
  {
    id: "HOURLY",
    label: "Hourly",
    subtitle: "Intraday Bengaluru storefront velocity (6 AM – 9 PM)",
  },
  {
    id: "WEEKLY",
    label: "Weekly",
    subtitle: "7-day revenue curve with weekend flash-drop lift",
  },
  {
    id: "MONTHLY",
    label: "Monthly",
    subtitle: "4-week rolling GMV & order throughput",
  },
];

function formatAxisInr(value: number): string {
  if (value >= 10_000_000) {
    return `₹${(value / 10_000_000).toFixed(1)}Cr`;
  }
  if (value >= 100_000) {
    return `₹${(value / 100_000).toFixed(value % 100_000 === 0 ? 0 : 1)}L`;
  }
  return `₹${Math.round(value / 1000)}K`;
}

export function SalesOverviewChart({
  hourly,
  weekly,
  monthly,
}: SalesOverviewChartProps) {
  const [timeframe, setTimeframe] = useState<SalesTimeframe>("HOURLY");
  const data = useMemo(() => {
    if (timeframe === "WEEKLY") return weekly;
    if (timeframe === "MONTHLY") return monthly;
    return hourly;
  }, [timeframe, hourly, weekly, monthly]);

  const [hoveredIdx, setHoveredIdx] = useState<number>(Math.max(0, hourly.length - 2));
  const safeHoveredIdx = Math.min(hoveredIdx, Math.max(0, data.length - 1));

  const periodTotals = useMemo(() => {
    const rev = data.reduce((sum, pt) => sum + pt.revenueInr, 0);
    const ord = data.reduce((sum, pt) => sum + pt.ordersCount, 0);
    return {
      revenueInr: rev,
      ordersCount: ord,
      aovInr: ord > 0 ? Math.round(rev / ord) : 0,
    };
  }, [data]);

  const width = 760;
  const height = 260;
  const padX = 56;
  const padTop = 26;
  const padBottom = 38;
  const plotW = width - padX * 2;
  const plotH = height - padTop - padBottom;

  const maxRev = Math.max(...data.map((d) => d.revenueInr), 100_000);
  const stepUnit = maxRev >= 5_000_000 ? 2_000_000 : maxRev >= 1_000_000 ? 500_000 : 100_000;
  const niceMax = Math.ceil(maxRev / stepUnit) * stepUnit;

  const coords = data.map((point, idx) => {
    const x =
      padX + (data.length > 1 ? (idx / (data.length - 1)) * plotW : plotW / 2);
    const y = padTop + plotH - (point.revenueInr / niceMax) * plotH;
    return { ...point, x, y };
  });

  const linePath = coords.reduce((acc, pt, idx) => {
    if (idx === 0) return `M ${pt.x} ${pt.y}`;
    const prev = coords[idx - 1];
    const cx = (prev.x + pt.x) / 2;
    return `${acc} C ${cx} ${prev.y}, ${cx} ${pt.y}, ${pt.x} ${pt.y}`;
  }, "");

  const areaPath =
    coords.length > 0
      ? `${linePath} L ${coords[coords.length - 1].x} ${padTop + plotH} L ${coords[0].x} ${padTop + plotH} Z`
      : "";

  const activePoint = coords[safeHoveredIdx] ?? coords[0];
  const activeTabMeta = TIMEFRAME_TABS.find((t) => t.id === timeframe) ?? TIMEFRAME_TABS[0];

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h2 className="font-display text-lg font-extrabold">
            Live Revenue &amp; Order Pulse
          </h2>
          <p className="text-xs text-[#5C5752] dark:text-[#A6B2AC]">
            {activeTabMeta.subtitle}
          </p>
        </div>

        {/* Hourly / Weekly / Monthly Switcher */}
        <div
          role="tablist"
          aria-label="Sales chart timeframe"
          className="inline-flex rounded-xl border border-[#E7E2DA] bg-slicko-cream/70 p-1 dark:border-slicko-oled-border dark:bg-[#0F1614]"
        >
          {TIMEFRAME_TABS.map((tab) => {
            const active = tab.id === timeframe;
            return (
              <button
                key={tab.id}
                type="button"
                role="tab"
                aria-selected={active}
                onClick={() => {
                  setTimeframe(tab.id);
                  const nextSeries =
                    tab.id === "WEEKLY"
                      ? weekly
                      : tab.id === "MONTHLY"
                        ? monthly
                        : hourly;
                  setHoveredIdx(Math.max(0, nextSeries.length - 1));
                }}
                className={cn(
                  "rounded-lg px-3 py-1.5 text-xs font-bold transition",
                  active
                    ? "bg-slicko-emerald text-white shadow-sm"
                    : "text-[#5C5752] hover:text-[#1C1917] dark:text-[#A6B2AC] dark:hover:text-white"
                )}
              >
                {tab.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Period Summary + Active Point Telemetry */}
      <div className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-[#E7E2DA] bg-slicko-cream/40 px-4 py-2.5 text-xs dark:border-slicko-oled-border dark:bg-[#0F1614]">
        <div className="flex flex-wrap items-center gap-4">
          <div>
            <span className="text-[#8A837C]">Period GMV: </span>
            <span className="tabular-nums font-extrabold text-[#1C1917] dark:text-white">
              {formatInr(periodTotals.revenueInr)}
            </span>
          </div>
          <div>
            <span className="text-[#8A837C]">Orders: </span>
            <span className="tabular-nums font-extrabold text-[#1C1917] dark:text-white">
              {periodTotals.ordersCount.toLocaleString("en-IN")}
            </span>
          </div>
          <div>
            <span className="text-[#8A837C]">Avg Basket: </span>
            <span className="tabular-nums font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
              {formatInr(periodTotals.aovInr)}
            </span>
          </div>
        </div>

        {activePoint && (
          <div className="flex items-center gap-2.5 rounded-xl border border-slicko-emerald/25 bg-slicko-emerald-soft px-3 py-1.5 dark:bg-[#132E25]">
            <span className="font-bold text-slicko-emerald dark:text-[#6EE7B7]">
              {activePoint.timeSlot}
            </span>
            <span className="tabular-nums font-extrabold text-[#1C1917] dark:text-white">
              {formatInr(activePoint.revenueInr)}
            </span>
            <span className="tabular-nums text-[#5C5752] dark:text-[#A6B2AC]">
              ({activePoint.ordersCount} orders)
            </span>
          </div>
        )}
      </div>

      <div className="w-full overflow-x-auto">
        <svg
          viewBox={`0 0 ${width} ${height}`}
          className="h-auto w-full min-w-[520px] select-none"
          role="img"
          aria-label={`${timeframe.toLowerCase()} sales revenue area chart`}
        >
          <defs>
            <linearGradient id="slickoAreaGrad" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#0F6B4E" stopOpacity="0.38" />
              <stop offset="100%" stopColor="#0F6B4E" stopOpacity="0.02" />
            </linearGradient>
          </defs>

          {/* Horizontal Gridlines */}
          {[0, 0.25, 0.5, 0.75, 1].map((ratio) => {
            const y = padTop + plotH - ratio * plotH;
            const val = niceMax * ratio;
            return (
              <g key={ratio}>
                <line
                  x1={padX}
                  x2={width - padX}
                  y1={y}
                  y2={y}
                  stroke="currentColor"
                  strokeOpacity="0.1"
                  strokeDasharray="4 4"
                />
                <text
                  x={padX - 10}
                  y={y + 4}
                  textAnchor="end"
                  className="fill-[#8A837C] text-[10px] font-semibold"
                >
                  {formatAxisInr(val)}
                </text>
              </g>
            );
          })}

          {/* Area Fill + Smooth Emerald Line */}
          <path d={areaPath} fill="url(#slickoAreaGrad)" />
          <path
            d={linePath}
            fill="none"
            stroke="#0F6B4E"
            strokeWidth="3"
            strokeLinecap="round"
          />

          {/* Active Crosshair */}
          {activePoint && (
            <line
              x1={activePoint.x}
              x2={activePoint.x}
              y1={padTop}
              y2={padTop + plotH}
              stroke="#0F6B4E"
              strokeWidth="1.5"
              strokeDasharray="3 3"
              strokeOpacity="0.5"
            />
          )}

          {/* Interactive Data Points + X-Axis Labels */}
          {coords.map((pt, idx) => {
            const isHovered = idx === safeHoveredIdx;
            return (
              <g
                key={`${timeframe}-${pt.timeSlot}`}
                onMouseEnter={() => setHoveredIdx(idx)}
                onClick={() => setHoveredIdx(idx)}
                className="cursor-pointer"
              >
                <circle
                  cx={pt.x}
                  cy={pt.y}
                  r={isHovered ? 18 : 14}
                  fill="transparent"
                />
                {isHovered && (
                  <circle
                    cx={pt.x}
                    cy={pt.y}
                    r={9.5}
                    fill="#0F6B4E"
                    fillOpacity="0.22"
                  />
                )}
                <circle
                  cx={pt.x}
                  cy={pt.y}
                  r={isHovered ? 5.5 : 4}
                  fill={isHovered ? "#0F6B4E" : "#FFFFFF"}
                  stroke="#0F6B4E"
                  strokeWidth="2.5"
                />
                <text
                  x={pt.x}
                  y={height - 12}
                  textAnchor="middle"
                  className={
                    isHovered
                      ? "fill-[#0F6B4E] text-[11px] font-extrabold"
                      : "fill-[#8A837C] text-[11px] font-semibold"
                  }
                >
                  {pt.timeSlot}
                </text>
              </g>
            );
          })}
        </svg>
      </div>
    </div>
  );
}
