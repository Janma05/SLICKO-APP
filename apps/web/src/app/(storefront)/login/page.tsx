"use client";

import { useRouter } from "next/navigation";
import { AuthExperience } from "@/components/onboarding/AuthExperience";

export default function LoginPage() {
  const router = useRouter();

  return (
    <AuthExperience
      initialMode="signin"
      onSuccess={() => router.push("/")}
      onRevisitIntro={() => router.push("/welcome")}
    />
  );
}
