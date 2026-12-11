"use client";

import React from "react";
import { useRouter } from "next/navigation";
import { MotionConfig } from "framer-motion";
import { useSlicko } from "@/providers/AppProviders";
import { GetStartedOnboarding } from "@/components/onboarding/GetStartedOnboarding";

export default function WelcomePage() {
  const router = useRouter();
  const { user, completeOnboarding } = useSlicko();

  return (
    <MotionConfig reducedMotion="user">
      <GetStartedOnboarding
        onGetStarted={() => {
          completeOnboarding();
          router.push(user ? "/" : "/signup");
        }}
        onAlreadyHaveAccount={() => {
          completeOnboarding();
          router.push(user ? "/" : "/login");
        }}
      />
    </MotionConfig>
  );
}
