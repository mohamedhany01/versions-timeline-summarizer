"use client";

import { Building2, Layers, Search, X } from "lucide-react";
import type { Product, Vendor } from "@/lib/types";

interface CatalogRailProps {
  vendors: Vendor[];
  products: Product[];
  selectedVendorId: string | null;
  selectedProductId: string | null;
  searchQuery: string;
  loading: boolean;
  onSelectVendor: (vendorId: string | null) => void;
  onSelectProduct: (productId: string) => void;
  onSearchChange: (query: string) => void;
  onCloseMobile?: () => void;
}

export function CatalogRail({
  vendors,
  products,
  selectedVendorId,
  selectedProductId,
  searchQuery,
  loading,
  onSelectVendor,
  onSelectProduct,
  onSearchChange,
  onCloseMobile,
}: CatalogRailProps) {
  const vendorMap = new Map(vendors.map((v) => [v.id, v.name]));

  const filteredProducts = products.filter((product) => {
    const matchesVendor =
      !selectedVendorId || product.vendorId === selectedVendorId;
    const q = searchQuery.trim().toLowerCase();
    if (!q) return matchesVendor;
    const vendorName = (vendorMap.get(product.vendorId) ?? "").toLowerCase();
    return (
      matchesVendor &&
      (product.name.toLowerCase().includes(q) || vendorName.includes(q))
    );
  });

  return (
    <div className="flex h-full flex-col bg-surface">
      <div className="flex items-center justify-between border-b border-border px-5 py-4">
        <div className="flex items-center gap-2.5">
          <span className="flex h-7 w-7 items-center justify-center rounded-md bg-accent text-white">
            <Layers className="h-4 w-4" />
          </span>
          <span className="text-sm font-semibold tracking-tight text-foreground">
            Catalog
          </span>
        </div>
        {onCloseMobile && (
          <button
            type="button"
            onClick={onCloseMobile}
            aria-label="Close catalog"
            className="rounded-md p-1.5 text-muted-foreground transition-colors hover:bg-surface-muted hover:text-foreground lg:hidden"
          >
            <X className="h-4 w-4" />
          </button>
        )}
      </div>

      <div className="border-b border-border px-4 py-3">
        <div className="relative">
          <Search className="pointer-events-none absolute top-1/2 left-3 h-3.5 w-3.5 -translate-y-1/2 text-muted-foreground" />
          <input
            type="search"
            value={searchQuery}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder="Filter products..."
            aria-label="Filter products"
            className="w-full rounded-lg border border-border bg-background py-1.5 pr-3 pl-8 text-sm text-foreground placeholder:text-muted-foreground focus:border-accent focus:outline-none"
          />
        </div>
      </div>

      <div className="border-b border-border px-4 py-3">
        <div className="mb-2 flex items-center gap-1.5 text-[11px] font-medium tracking-wider text-muted-foreground uppercase">
          <Building2 className="h-3 w-3" />
          <span>Vendors</span>
        </div>
        <div className="flex flex-wrap gap-1.5">
          <button
            type="button"
            onClick={() => onSelectVendor(null)}
            className={`rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
              selectedVendorId === null
                ? "bg-accent text-white"
                : "bg-surface-muted text-muted-foreground hover:text-foreground"
            }`}
          >
            All
          </button>
          {vendors.map((vendor) => {
            const active = selectedVendorId === vendor.id;
            return (
              <button
                key={vendor.id}
                type="button"
                onClick={() => onSelectVendor(active ? null : vendor.id)}
                className={`rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
                  active
                    ? "bg-accent text-white"
                    : "bg-surface-muted text-muted-foreground hover:text-foreground"
                }`}
              >
                {vendor.name}
              </button>
            );
          })}
        </div>
      </div>

      <div className="flex-1 overflow-y-auto px-3 py-3">
        <div className="mb-2 px-2 text-[11px] font-medium tracking-wider text-muted-foreground uppercase">
          Products ({filteredProducts.length})
        </div>

        {loading ? (
          <div className="space-y-2 px-2">
            {[1, 2, 3, 4].map((item) => (
              <div
                key={item}
                className="h-12 animate-pulse rounded-lg bg-surface-muted"
              />
            ))}
          </div>
        ) : filteredProducts.length === 0 ? (
          <p className="px-2 py-6 text-center text-xs text-muted-foreground">
            No matching products.
          </p>
        ) : (
          <ul className="space-y-1">
            {filteredProducts.map((product) => {
              const active = product.id === selectedProductId;
              const vendorName = vendorMap.get(product.vendorId);
              return (
                <li key={product.id}>
                  <button
                    type="button"
                    onClick={() => {
                      onSelectProduct(product.id);
                      onCloseMobile?.();
                    }}
                    className={`flex w-full items-center justify-between rounded-lg px-3 py-2.5 text-left transition-colors ${
                      active
                        ? "bg-accent-soft text-accent"
                        : "text-foreground hover:bg-surface-muted"
                    }`}
                  >
                    <div className="min-w-0">
                      <div className="truncate text-sm font-medium">
                        {product.name}
                      </div>
                      {vendorName && (
                        <div className="truncate text-xs text-muted-foreground">
                          {vendorName}
                        </div>
                      )}
                    </div>
                    {active && (
                      <span className="ml-2 h-1.5 w-1.5 shrink-0 rounded-full bg-accent" />
                    )}
                  </button>
                </li>
              );
            })}
          </ul>
        )}
      </div>
    </div>
  );
}
