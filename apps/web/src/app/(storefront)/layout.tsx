import { StorefrontNavbar } from "@/components/layout/StorefrontNavbar";
import { StorefrontFooter } from "@/components/layout/StorefrontFooter";

export default function StorefrontLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <div className="flex min-h-[calc(100vh-2.75rem)] flex-col">
      <StorefrontNavbar />
      <main className="flex-1">{children}</main>
      <StorefrontFooter />
    </div>
  );
}
