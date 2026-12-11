import React from "react";
import { Pressable, Switch, Text, TextInput, View } from "react-native";

export interface CheckoutTrustBarProps {
  activeRail: "UPI" | "COD" | "CARD" | "EMI";
  slickoCashBalanceInr: number;
  useSlickoCash: boolean;
  onToggleSlickoCash: (next: boolean) => void;
  onSwitchToUpi: () => void;
  claimB2bGst: boolean;
  onToggleB2bGst: (next: boolean) => void;
  gstin: string;
  onChangeGstin: (value: string) => void;
  companyName: string;
  onChangeCompanyName: (value: string) => void;
}

/**
 * Expo + NativeWind Indian Checkout Trust & Conversion Bar:
 * - Prepaid UPI nudge (Save ₹40 COD fee + ₹50 extra off)
 * - 1-Tap Slicko Cash Wallet toggle
 * - B2B GST Input Tax Credit toggle (CGST+SGST vs IGST)
 */
export function CheckoutTrustBar({
  activeRail,
  slickoCashBalanceInr,
  useSlickoCash,
  onToggleSlickoCash,
  onSwitchToUpi,
  claimB2bGst,
  onToggleB2bGst,
  gstin,
  onChangeGstin,
  companyName,
  onChangeCompanyName,
}: CheckoutTrustBarProps) {
  const isInterState = gstin.trim().length >= 2 && !gstin.trim().startsWith("29");

  return (
    <View className="gap-3">
      {/* Prepaid UPI Incentive Banner */}
      <View className="flex-row items-center justify-between rounded-2xl border border-[#0F6B4E]/35 bg-[#E8F6F0] p-3.5 dark:bg-[#132E25]">
        <View className="flex-1 pr-2">
          <Text className="text-xs font-extrabold text-[#0F6B4E] dark:text-[#6EE7B7]">
            Pay via UPI &amp; save ₹40 COD fee + ₹50 extra off
          </Text>
          <Text className="mt-0.5 text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
            Instant NPCI approval · Zero-wait refunds
          </Text>
        </View>
        {activeRail !== "UPI" ? (
          <Pressable
            onPress={onSwitchToUpi}
            className="rounded-xl bg-[#0F6B4E] px-3 py-2"
          >
            <Text className="text-[11px] font-extrabold text-white">
              Use UPI
            </Text>
          </Pressable>
        ) : (
          <Text className="text-[11px] font-extrabold text-[#0F6B4E] dark:text-[#6EE7B7]">
            ₹50 Off Active
          </Text>
        )}
      </View>

      {/* 1-Tap Slicko Cash Wallet */}
      {slickoCashBalanceInr > 0 && (
        <View className="flex-row items-center justify-between rounded-2xl border border-[#E7E2DA] bg-white p-3.5 dark:border-[#24322D] dark:bg-[#151C1A]">
          <View>
            <Text className="text-xs font-extrabold text-[#1C1917] dark:text-white">
              Use Slicko Cash Wallet
            </Text>
            <Text className="text-[11px] font-semibold text-[#0F6B4E] dark:text-[#6EE7B7]">
              Available: ₹{slickoCashBalanceInr.toLocaleString("en-IN")}
            </Text>
          </View>
          <Switch
            value={useSlickoCash}
            onValueChange={onToggleSlickoCash}
            trackColor={{ false: "#D6D1CA", true: "#0F6B4E" }}
          />
        </View>
      )}

      {/* B2B GST Input Tax Credit Toggle */}
      <View className="rounded-2xl border border-[#E7E2DA] bg-white p-3.5 dark:border-[#24322D] dark:bg-[#151C1A]">
        <View className="flex-row items-center justify-between">
          <View className="flex-1 pr-2">
            <Text className="text-xs font-extrabold text-[#1C1917] dark:text-white">
              Claim GST Input Tax Credit (B2B Invoice)
            </Text>
            <Text className="text-[11px] text-[#5C5752] dark:text-[#A6B2AC]">
              {isInterState
                ? "Auto-formatted with IGST 18%"
                : "Auto-formatted with CGST 9% + SGST 9%"}
            </Text>
          </View>
          <Switch
            value={claimB2bGst}
            onValueChange={onToggleB2bGst}
            trackColor={{ false: "#D6D1CA", true: "#0F6B4E" }}
          />
        </View>

        {claimB2bGst && (
          <View className="mt-3 gap-2">
            <TextInput
              value={gstin}
              onChangeText={(val) => onChangeGstin(val.toUpperCase().slice(0, 15))}
              placeholder="15-char GSTIN (e.g. 29AABCT1234F1Z2)"
              autoCapitalize="characters"
              className="rounded-xl border border-[#E7E2DA] px-3 py-2 text-xs font-bold text-[#1C1917] dark:border-[#24322D] dark:text-white"
            />
            <TextInput
              value={companyName}
              onChangeText={onChangeCompanyName}
              placeholder="Registered Company Name"
              className="rounded-xl border border-[#E7E2DA] px-3 py-2 text-xs text-[#1C1917] dark:border-[#24322D] dark:text-white"
            />
          </View>
        )}
      </View>
    </View>
  );
}
