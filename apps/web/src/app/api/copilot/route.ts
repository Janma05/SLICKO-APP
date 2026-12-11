import { NextResponse } from "next/server";
import { GoogleGenAI } from "@google/genai";
import { INITIAL_PRODUCTS } from "@/lib/catalog-data";
import { runDeterministicCopilot } from "@/lib/ai-engine";

export async function POST(request: Request) {
  try {
    const body = (await request.json()) as {
      prompt?: string;
      currentProductSlug?: string;
    };
    const prompt = (body.prompt || "").trim();
    if (!prompt) {
      return NextResponse.json(
        { error: "Prompt is required." },
        { status: 400 }
      );
    }

    // Always build structured catalog grounding (comparison table, kit bundle, recommended SKUs)
    const grounded = runDeterministicCopilot(prompt, INITIAL_PRODUCTS);

    const apiKey = process.env.GEMINI_API_KEY;
    if (!apiKey) {
      return NextResponse.json(grounded);
    }

    try {
      const ai = new GoogleGenAI({ apiKey });
      const catalogDigest = INITIAL_PRODUCTS.slice(0, 10)
        .map(
          (p) =>
            `${p.title} (${p.brandName}, ${p.categoryName}) — ₹${p.variants[0]?.sellingPrice}, MRP ₹${p.variants[0]?.mrp}, Rating ${p.ratingAvg}★`
        )
        .join("\n");

      const currentContext = body.currentProductSlug
        ? `The shopper is currently viewing product slug: ${body.currentProductSlug}.`
        : "";

      const result = await ai.models.generateContent({
        model: "gemini-2.5-flash",
        contents: `You are Ask Slicko, a crisp Indian e-commerce shopping co-pilot for Slicko (Bengaluru same-day delivery, INR ₹ pricing).
${currentContext}
Catalog:
${catalogDigest}

Shopper question: "${prompt}"
Write a helpful, concrete 2-3 sentence recommendation in plain English referencing INR prices and actual catalog products above. Do not use markdown code blocks.`,
      });

      const aiText = result.text?.trim();
      if (aiText) {
        return NextResponse.json({
          ...grounded,
          answer: aiText,
          source: "gemini",
        });
      }
    } catch {
      // Gracefully fall back to deterministic catalog intelligence
    }

    return NextResponse.json(grounded);
  } catch {
    return NextResponse.json(
      { error: "Unable to process Slicko Co-Pilot request." },
      { status: 500 }
    );
  }
}
