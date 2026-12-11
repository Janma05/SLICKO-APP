import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  transpilePackages: ["@slicko/design-tokens", "@slicko/api-client"],
  images: {
    unoptimized: true,
    remotePatterns: [
      {
        protocol: "https",
        hostname: "images.unsplash.com",
      },
    ],
  },
};

export default nextConfig;
