import React, { useState } from "react";
import { Linking, Modal, Pressable, Text, View } from "react-native";

export interface ScratchRewardModalProps {
  visible: boolean;
  orderNumber: string;
  rewardInr?: number;
  referralCode?: string;
  onClaimReward: (amountInr: number) => void;
  onClose: () => void;
}

/**
 * Expo + NativeWind Post-Order Haptic Scratch-to-Reveal Reward & WhatsApp Referral Modal.
 */
export function ScratchRewardModal({
  visible,
  orderNumber,
  rewardInr = 125,
  referralCode = "SLICKO-YUVA250",
  onClaimReward,
  onClose,
}: ScratchRewardModalProps) {
  const [revealed, setRevealed] = useState(false);

  const handleReveal = async () => {
    if (revealed) return;
    setRevealed(true);
    try {
      // Optional expo-haptics pulse when available in Expo runtime
      const haptics = await import("expo-haptics");
      await haptics.notificationAsync(haptics.NotificationFeedbackType.Success);
    } catch {
      // Gracefully skip in web/preview runtimes
    }
    onClaimReward(rewardInr);
  };

  const handleWhatsAppRefer = async () => {
    const message = `Shop on Slicko Bengaluru and get ₹250 instant Slicko Cash! Use code ${referralCode}: https://slicko.in/?ref=${referralCode}`;
    const url = `https://wa.me/?text=${encodeURIComponent(message)}`;
    await Linking.openURL(url);
  };

  return (
    <Modal visible={visible} animationType="fade" transparent onRequestClose={onClose}>
      <View className="flex-1 items-center justify-center bg-black/65 px-5">
        <View className="w-full max-w-md rounded-3xl bg-white p-6 dark:bg-[#151C1A]">
          <Text className="text-center text-xs font-extrabold uppercase tracking-widest text-[#0F6B4E]">
            Order {orderNumber} Confirmed
          </Text>
          <Text className="mt-1 text-center text-2xl font-extrabold text-[#1C1917] dark:text-white">
            Scratch &amp; Win Slicko Cash
          </Text>

          <Pressable
            onPress={() => void handleReveal()}
            className={`mt-5 items-center justify-center rounded-2xl border-2 border-dashed p-7 ${
              revealed
                ? "border-[#0F6B4E] bg-[#E8F6F0] dark:bg-[#132E25]"
                : "border-amber-500 bg-amber-400"
            }`}
          >
            {revealed ? (
              <>
                <Text className="text-xs font-extrabold uppercase text-[#0F6B4E] dark:text-[#6EE7B7]">
                  Instant Cashback Unlocked!
                </Text>
                <Text className="mt-1 text-4xl font-extrabold text-[#1C1917] dark:text-white">
                  ₹{rewardInr}
                </Text>
                <Text className="mt-1 text-xs text-[#5C5752] dark:text-[#A6B2AC]">
                  Added to your Slicko Cash wallet
                </Text>
              </>
            ) : (
              <>
                <Text className="text-lg font-extrabold text-[#1C1917]">
                  Tap or Rub Foil to Reveal
                </Text>
                <Text className="mt-1 text-xs font-semibold text-[#3B261D]">
                  Guaranteed Slicko Cash on every Bengaluru order
                </Text>
              </>
            )}
          </Pressable>

          <Pressable
            onPress={() => void handleWhatsAppRefer()}
            className="mt-4 items-center rounded-xl bg-[#0F6B4E] py-3"
          >
            <Text className="text-xs font-extrabold text-white">
              Refer &amp; Earn ₹250 on WhatsApp ({referralCode})
            </Text>
          </Pressable>

          <Pressable onPress={onClose} className="mt-3 items-center py-2">
            <Text className="text-xs font-bold text-[#8A837C]">Done</Text>
          </Pressable>
        </View>
      </View>
    </Modal>
  );
}
