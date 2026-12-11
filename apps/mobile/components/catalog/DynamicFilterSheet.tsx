import React, { useState } from "react";
import { Modal, Pressable, ScrollView, Text, View } from "react-native";

export interface MobileFacetAttribute {
  key: string;
  label: string;
  type: "multi_select" | "boolean";
  options: string[];
}

export interface MobileFacetSchema {
  sizeLabel: string;
  sizeSystem: string[];
  attributes: MobileFacetAttribute[];
}

export interface DynamicFilterSheetProps {
  visible: boolean;
  categoryName: string;
  facetSchema: MobileFacetSchema;
  initialSizes?: string[];
  initialAttrs?: Record<string, string[]>;
  initialExpressOnly?: boolean;
  initialLuxeOnly?: boolean;
  onApply: (filters: {
    sizes: string[];
    attrs: Record<string, string[]>;
    expressOnly: boolean;
    luxeOnly: boolean;
  }) => void;
  onClose: () => void;
}

/**
 * Expo + NativeWind Context-Aware Filter Bottom Sheet.
 * Automatically renders Watch Movement/Case Diameter, Footwear UK Sizes/Sole Type,
 * or Maternity Nursing Access/Fabric driven directly by Category.facet_schema.
 */
export function DynamicFilterSheet({
  visible,
  categoryName,
  facetSchema,
  initialSizes = [],
  initialAttrs = {},
  initialExpressOnly = false,
  initialLuxeOnly = false,
  onApply,
  onClose,
}: DynamicFilterSheetProps) {
  const [selectedSizes, setSelectedSizes] = useState<string[]>(initialSizes);
  const [selectedAttrs, setSelectedAttrs] =
    useState<Record<string, string[]>>(initialAttrs);
  const [expressOnly, setExpressOnly] = useState(initialExpressOnly);
  const [luxeOnly, setLuxeOnly] = useState(initialLuxeOnly);

  const toggleSize = (sz: string) => {
    setSelectedSizes((prev) =>
      prev.includes(sz) ? prev.filter((x) => x !== sz) : [...prev, sz]
    );
  };

  const toggleAttr = (key: string, val: string) => {
    setSelectedAttrs((prev) => {
      const current = prev[key] ?? [];
      const next = current.includes(val)
        ? current.filter((v) => v !== val)
        : [...current, val];
      if (next.length === 0) {
        const clone = { ...prev };
        delete clone[key];
        return clone;
      }
      return { ...prev, [key]: next };
    });
  };

  const resetAll = () => {
    setSelectedSizes([]);
    setSelectedAttrs({});
    setExpressOnly(false);
    setLuxeOnly(false);
  };

  return (
    <Modal visible={visible} animationType="slide" transparent onRequestClose={onClose}>
      <View className="flex-1 justify-end bg-black/55">
        <View className="max-h-[85%] rounded-t-3xl bg-[#F7F3EE] p-5 dark:bg-[#0B0F0E]">
          {/* Header */}
          <View className="mb-4 flex-row items-center justify-between border-b border-[#E7E2DA] pb-3 dark:border-[#24322D]">
            <View>
              <Text className="text-xs font-extrabold uppercase tracking-wider text-[#0F6B4E]">
                Smart Context Filters
              </Text>
              <Text className="text-lg font-extrabold text-[#1C1917] dark:text-white">
                {categoryName}
              </Text>
            </View>
            <View className="flex-row items-center gap-3">
              <Pressable onPress={resetAll}>
                <Text className="text-xs font-bold text-[#0F6B4E]">Reset</Text>
              </Pressable>
              <Pressable
                onPress={onClose}
                className="rounded-full bg-black/10 px-3 py-1.5 dark:bg-white/10"
              >
                <Text className="text-xs font-bold text-[#1C1917] dark:text-white">
                  Close
                </Text>
              </Pressable>
            </View>
          </View>

          <ScrollView showsVerticalScrollIndicator={false} className="mb-4">
            {/* Quick Express & Luxe Pills */}
            <View className="mb-4 flex-row gap-2">
              <Pressable
                onPress={() => setExpressOnly((v) => !v)}
                className={`rounded-full border px-3.5 py-2 ${
                  expressOnly
                    ? "border-[#0F6B4E] bg-[#0F6B4E]"
                    : "border-[#E7E2DA] bg-white dark:border-[#24322D] dark:bg-[#151C1A]"
                }`}
              >
                <Text
                  className={`text-xs font-extrabold ${
                    expressOnly ? "text-white" : "text-[#1C1917] dark:text-white"
                  }`}
                >
                  ⚡ 60-Min Express
                </Text>
              </Pressable>
              <Pressable
                onPress={() => setLuxeOnly((v) => !v)}
                className={`rounded-full border px-3.5 py-2 ${
                  luxeOnly
                    ? "border-[#8C6A43] bg-[#3B261D]"
                    : "border-[#E7E2DA] bg-white dark:border-[#24322D] dark:bg-[#151C1A]"
                }`}
              >
                <Text
                  className={`text-xs font-extrabold ${
                    luxeOnly ? "text-[#F5DEB3]" : "text-[#1C1917] dark:text-white"
                  }`}
                >
                  👑 Authenticated Luxe
                </Text>
              </Pressable>
            </View>

            {/* Category-Specific Size System */}
            <View className="mb-5">
              <Text className="mb-2 text-xs font-extrabold uppercase tracking-wider text-[#8A837C]">
                {facetSchema.sizeLabel}
              </Text>
              <View className="flex-row flex-wrap gap-2">
                {facetSchema.sizeSystem.map((sz) => {
                  const active = selectedSizes.includes(sz);
                  return (
                    <Pressable
                      key={sz}
                      onPress={() => toggleSize(sz)}
                      className={`rounded-xl border px-3 py-2 ${
                        active
                          ? "border-[#0F6B4E] bg-[#0F6B4E]"
                          : "border-[#E7E2DA] bg-white dark:border-[#24322D] dark:bg-[#151C1A]"
                      }`}
                    >
                      <Text
                        className={`text-xs font-bold ${
                          active ? "text-white" : "text-[#1C1917] dark:text-white"
                        }`}
                      >
                        {sz}
                      </Text>
                    </Pressable>
                  );
                })}
              </View>
            </View>

            {/* Dynamic JSONB Attribute Facets */}
            {facetSchema.attributes.map((facet) => (
              <View key={facet.key} className="mb-5">
                <Text className="mb-2 text-xs font-extrabold uppercase tracking-wider text-[#8A837C]">
                  {facet.label}
                </Text>
                <View className="flex-row flex-wrap gap-2">
                  {facet.options.map((opt) => {
                    const active = (selectedAttrs[facet.key] ?? []).includes(opt);
                    const label =
                      facet.type === "boolean"
                        ? opt === "true"
                          ? "Yes"
                          : "No"
                        : opt;
                    return (
                      <Pressable
                        key={opt}
                        onPress={() => toggleAttr(facet.key, opt)}
                        className={`rounded-full border px-3.5 py-1.5 ${
                          active
                            ? "border-[#0F6B4E] bg-[#0F6B4E]"
                            : "border-[#E7E2DA] bg-white dark:border-[#24322D] dark:bg-[#151C1A]"
                        }`}
                      >
                        <Text
                          className={`text-xs font-semibold ${
                            active ? "text-white" : "text-[#5C5752] dark:text-[#A6B2AC]"
                          }`}
                        >
                          {label}
                        </Text>
                      </Pressable>
                    );
                  })}
                </View>
              </View>
            ))}
          </ScrollView>

          <Pressable
            onPress={() => {
              onApply({
                sizes: selectedSizes,
                attrs: selectedAttrs,
                expressOnly,
                luxeOnly,
              });
              onClose();
            }}
            className="items-center rounded-2xl bg-[#0F6B4E] py-3.5"
          >
            <Text className="text-sm font-extrabold text-white">
              Apply Smart Filters
            </Text>
          </Pressable>
        </View>
      </View>
    </Modal>
  );
}
