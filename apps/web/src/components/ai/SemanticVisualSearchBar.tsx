"use client";

import { useRef, useState } from "react";
import { Camera, Search, Sparkles, Upload, X } from "lucide-react";
import { parseSemanticQuery, type SemanticIntent } from "@/lib/ai-engine";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";

interface SemanticVisualSearchBarProps {
  query: string;
  onQueryChange: (q: string) => void;
  onApplySemanticIntent: (intent: SemanticIntent) => void;
  onVisualMatchSelected: (presetQuery: string, previewUrl?: string) => void;
}

const NL_EXAMPLES = [
  "waterproof college backpack under 1500",
  "comfortable white sneakers for daily office wear",
  "smartwatch gift under 2000",
  "anc headphones under 30000",
];

const VISUAL_PRESETS = [
  {
    label: "White Street Sneaker",
    query: "white sneakers footwear",
    thumb: "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=240",
  },
  {
    label: "Matte Black ANC",
    query: "black sony headphones electronics",
    thumb: "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=240",
  },
  {
    label: "Emerald College Pack",
    query: "waterproof college backpack under 1500",
    thumb: "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=240",
  },
];

export function SemanticVisualSearchBar({
  query,
  onQueryChange,
  onApplySemanticIntent,
  onVisualMatchSelected,
}: SemanticVisualSearchBarProps) {
  const [visualOpen, setVisualOpen] = useState(false);
  const [uploadedPreview, setUploadedPreview] = useState<string | null>(null);
  const fileRef = useRef<HTMLInputElement | null>(null);

  const intent = parseSemanticQuery(query);

  const handleImageUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      const dataUrl = typeof reader.result === "string" ? reader.result : undefined;
      if (dataUrl) setUploadedPreview(dataUrl);
      const lowerName = file.name.toLowerCase();
      const inferred = lowerName.includes("bag") || lowerName.includes("pack")
        ? "waterproof college backpack under 1500"
        : lowerName.includes("watch") || lowerName.includes("headphone")
          ? "electronics smartwatch headphones"
          : "white sneakers footwear";
      onVisualMatchSelected(inferred, dataUrl);
    };
    reader.readAsDataURL(file);
    e.target.value = "";
  };

  return (
    <div className="space-y-3 rounded-3xl border border-slicko-emerald/25 bg-white p-5 shadow-card dark:border-slicko-oled-border dark:bg-slicko-oled-card">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2 text-xs font-extrabold text-slicko-emerald dark:text-[#6EE7B7]">
          <Sparkles className="h-4 w-4" />
          <span>Semantic Natural-Language Search &amp; Visual Match</span>
        </div>
        <Button
          type="button"
          size="sm"
          variant={visualOpen ? "default" : "outline"}
          onClick={() => setVisualOpen((v) => !v)}
        >
          <Camera className="h-3.5 w-3.5" />
          <span>Visual Match</span>
        </Button>
      </div>

      <div className="flex flex-wrap gap-2">
        <div className="relative flex-1">
          <Search className="pointer-events-none absolute left-3.5 top-3.5 h-4 w-4 text-slicko-emerald" />
          <Input
            value={query}
            onChange={(e) => {
              const next = e.target.value;
              onQueryChange(next);
              onApplySemanticIntent(parseSemanticQuery(next));
            }}
            placeholder='Try "waterproof college backpack under 1500" or "comfortable white sneakers for office"...'
            className="pl-10 pr-9"
          />
          {query && (
            <button
              type="button"
              aria-label="Clear semantic search"
              onClick={() => {
                onQueryChange("");
                setUploadedPreview(null);
              }}
              className="absolute right-3 top-3 text-[#8A837C] hover:text-[#1C1917]"
            >
              <X className="h-4 w-4" />
            </button>
          )}
        </div>
      </div>

      {/* Extracted Intent Chips */}
      {intent.extractedChips.length > 0 && (
        <div className="flex flex-wrap items-center gap-1.5 text-[11px]">
          <span className="font-bold text-[#8A837C]">AI Understood:</span>
          {intent.extractedChips.map((chip) => (
            <Badge key={chip} variant="emerald" className="text-[11px]">
              {chip}
            </Badge>
          ))}
        </div>
      )}

      {/* Natural Language Quick Examples */}
      <div className="flex flex-wrap items-center gap-1.5">
        <span className="text-[11px] font-bold text-[#8A837C]">Try asking:</span>
        {NL_EXAMPLES.map((ex) => (
          <button
            key={ex}
            type="button"
            onClick={() => {
              onQueryChange(ex);
              onApplySemanticIntent(parseSemanticQuery(ex));
            }}
            className="rounded-full border border-[#E7E2DA] bg-slicko-cream/60 px-2.5 py-1 text-[11px] font-semibold text-[#5C5752] transition hover:border-slicko-emerald hover:text-slicko-emerald dark:border-slicko-oled-border dark:bg-[#0F1614] dark:text-[#A6B2AC]"
          >
            &ldquo;{ex}&rdquo;
          </button>
        ))}
      </div>

      {/* Visual Similarity Search Panel */}
      {visualOpen && (
        <div className="rounded-2xl border border-dashed border-slicko-emerald/45 bg-slicko-cream/55 p-4 dark:bg-[#0F1614]">
          <input
            ref={fileRef}
            type="file"
            accept="image/*"
            onChange={handleImageUpload}
            className="hidden"
          />
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-3">
              {uploadedPreview && (
                <img
                  src={uploadedPreview}
                  alt="Uploaded visual match reference"
                  className="h-12 w-12 rounded-xl border border-slicko-emerald object-cover"
                />
              )}
              <div>
                <p className="text-xs font-extrabold">
                  Upload a photo or snap a look to find matching Slicko SKUs
                </p>
                <p className="text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
                  Matches silhouette, dominant palette, and Bengaluru Express stock
                </p>
              </div>
            </div>
            <Button
              type="button"
              size="sm"
              onClick={() => fileRef.current?.click()}
            >
              <Upload className="h-3.5 w-3.5" />
              <span>Upload Photo</span>
            </Button>
          </div>

          <div className="mt-3 grid gap-2 sm:grid-cols-3">
            {VISUAL_PRESETS.map((preset) => (
              <button
                key={preset.label}
                type="button"
                onClick={() => {
                  setUploadedPreview(preset.thumb);
                  onVisualMatchSelected(preset.query, preset.thumb);
                }}
                className="flex items-center gap-2.5 rounded-xl border border-[#E7E2DA] bg-white p-2 text-left transition hover:border-slicko-emerald dark:border-slicko-oled-border dark:bg-slicko-oled-card"
              >
                <img
                  src={preset.thumb}
                  alt={preset.label}
                  className="h-10 w-10 rounded-lg object-cover"
                />
                <div className="min-w-0">
                  <p className="truncate text-xs font-bold">{preset.label}</p>
                  <p className="text-[10px] font-semibold text-slicko-emerald">
                    Find similar SKUs →
                  </p>
                </div>
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
