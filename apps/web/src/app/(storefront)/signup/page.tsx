"use client";

import { useRouter } from "next/navigation";
import { AuthExperience } from "@/components/onboarding/AuthExperience";

export default function SignupPage() {
  const router = useRouter();

  return (
    <AuthExperience
      initialMode="signup"
      onSuccess={() => router.push("/")}
      onRevisitIntro={() => router.push("/welcome")}
    />
  );
}
