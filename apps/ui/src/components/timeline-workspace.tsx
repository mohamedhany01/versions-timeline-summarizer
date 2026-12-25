"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import {
  AlertCircle,
  CalendarRange,
  Info,
  Layers,
  PanelRight,
  RotateCcw,
  Sparkles,
} from "lucide-react";
import {
  getProducts,
  getProductVersions,
  getVendors,
  summarizeProduct,
} from "@/lib/api";
import type { Product, SummarizeResponse, Vendor, Version } from "@/lib/types";
import { CatalogRail } from "./catalog-rail";
import { SummaryPanel } from "./summary-panel";
import { VersionTimeline } from "./version-timeline";

export function TimelineWorkspace() {
  const [vendors, setVendors] = useState<Vendor[]>([]);
  const [products, setProducts] = useState<Product[]>([]);
  const [versions, setVersions] = useState<Version[]>([]);

  const [selectedVendorId, setSelectedVendorId] = useState<string | null>(null);
  const [selectedProductId, setSelectedProductId] = useState<string | null>(
    null,
  );
  const [searchQuery, setSearchQuery] = useState("");

  const [fromDate, setFromDate] = useState("");
  const [toDate, setToDate] = useState("");
  const [focus, setFocus] = useState("");

  const [catalogLoading, setCatalogLoading] = useState(true);
  const [catalogError, setCatalogError] = useState<string | null>(null);
  const [versionsLoading, setVersionsLoading] = useState(false);
  const [versionsError, setVersionsError] = useState<string | null>(null);

  const [summary, setSummary] = useState<SummarizeResponse | null>(null);
  const [summaryLoading, setSummaryLoading] = useState(false);
  const [summaryError, setSummaryError] = useState<string | null>(null);

  const [highlightedVersion, setHighlightedVersion] = useState<string | null>(
    null,
  );
  const [mobileCatalogOpen, setMobileCatalogOpen] = useState(false);
  const [mobileSummaryOpen, setMobileSummaryOpen] = useState(false);
  const [desktopSummaryOpen, setDesktopSummaryOpen] = useState(true);

  const loadCatalog = useCallback(async (signal?: AbortSignal) => {
    try {
      const [vendorList, productList] = await Promise.all([
        getVendors(signal),
        getProducts(undefined, signal),
      ]);
      setVendors(vendorList);
      setProducts(productList);
      setCatalogError(null);
      setSelectedProductId((current) => current ?? productList[0]?.id ?? null);
    } catch (err) {
      if ((err as Error).name === "AbortError") return;
      setCatalogError(
        err instanceof Error ? err.message : "Failed to load catalog",
      );
    } finally {
      setCatalogLoading(false);
    }
  }, []);

  useEffect(() => {
    const controller = new AbortController();
    Promise.resolve().then(() => loadCatalog(controller.signal));
    return () => controller.abort();
  }, [loadCatalog]);

  useEffect(() => {
    if (!selectedProductId) return;

    const controller = new AbortController();
    getProductVersions(selectedProductId, controller.signal)
      .then((list) => {
        setVersions(list);
        setVersionsError(null);
      })
      .catch((err) => {
        if ((err as Error).name === "AbortError") return;
        setVersionsError(
          err instanceof Error ? err.message : "Failed to load versions",
        );
      })
      .finally(() => {
        setVersionsLoading(false);
      });

    return () => controller.abort();
  }, [selectedProductId]);

  const handleSelectProduct = (productId: string) => {
    if (productId === selectedProductId) return;
    setSelectedProductId(productId);
    setVersions([]);
    setVersionsLoading(true);
    setVersionsError(null);
    setSummary(null);
    setSummaryError(null);
    setHighlightedVersion(null);
    setFromDate("");
    setToDate("");
  };

  const handleRetryCatalog = () => {
    setCatalogLoading(true);
    setCatalogError(null);
    void loadCatalog();
  };

  const selectedProduct = useMemo(
    () => products.find((p) => p.id === selectedProductId) ?? null,
    [products, selectedProductId],
  );

  const selectedVendor = useMemo(() => {
    if (!selectedProduct) return null;
    return vendors.find((v) => v.id === selectedProduct.vendorId) ?? null;
  }, [vendors, selectedProduct]);

  const filteredVersions = useMemo(() => {
    return versions.filter((v) => {
      if (fromDate && v.launchDate < fromDate) return false;
      if (toDate && v.launchDate > toDate) return false;
      return true;
    });
  }, [versions, fromDate, toDate]);

  const notableNumbers = useMemo(() => {
    return new Set(
      summary?.insights.notableVersions.map((nv) => nv.number) ?? [],
    );
  }, [summary]);

  const handleSummarize = async () => {
    if (!selectedProductId) return;
    setSummaryLoading(true);
    setSummaryError(null);
    setDesktopSummaryOpen(true);

    try {
      const response = await summarizeProduct(selectedProductId, {
        ...(fromDate ? { from: fromDate } : {}),
        ...(toDate ? { to: toDate } : {}),
        ...(focus.trim() ? { focus: focus.trim() } : {}),
      });
      setSummary(response);
    } catch (err) {
      setSummaryError(
        err instanceof Error ? err.message : "Failed to summarize timeline",
      );
    } finally {
      setSummaryLoading(false);
    }
  };

  const handleSelectNotable = (versionNumber: string) => {
    setHighlightedVersion(versionNumber);
    const element = document.getElementById(`version-${versionNumber}`);
    element?.scrollIntoView({ behavior: "smooth", block: "center" });
  };

  const hasDateFilter = Boolean(fromDate || toDate);

  return (
    <div className="flex h-dvh w-full overflow-hidden bg-background text-foreground">
      {/* Desktop Left Catalog Rail */}
      <aside className="hidden w-64 shrink-0 border-r border-border lg:block xl:w-72">
        <CatalogRail
          vendors={vendors}
          products={products}
          selectedVendorId={selectedVendorId}
          selectedProductId={selectedProductId}
          searchQuery={searchQuery}
          loading={catalogLoading}
          onSelectVendor={setSelectedVendorId}
          onSelectProduct={handleSelectProduct}
          onSearchChange={setSearchQuery}
        />
      </aside>

      {/* Main Timeline Stage */}
      <div className="flex min-w-0 flex-1 flex-col">
        {/* Top Bar */}
        <header className="flex shrink-0 items-center justify-between gap-3 border-b border-border bg-surface px-4 py-3 sm:px-6">
          <div className="flex min-w-0 items-center gap-3">
            <button
              type="button"
              onClick={() => setMobileCatalogOpen(true)}
              aria-label="Open catalog"
              className="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-lg border border-border bg-background text-foreground transition-colors hover:bg-surface-muted lg:hidden"
            >
              <Layers className="h-4 w-4" />
            </button>

            <div className="min-w-0">
              <div className="flex items-center gap-2">
                <h1 className="truncate text-base font-semibold tracking-tight text-foreground sm:text-lg">
                  {selectedProduct?.name ?? "Versions Timeline"}
                </h1>
                {selectedVendor && (
                  <span className="hidden rounded-md bg-surface-muted px-2 py-0.5 text-xs font-medium text-muted-foreground sm:inline-block">
                    {selectedVendor.name}
                  </span>
                )}
              </div>
              <p className="font-mono text-xs text-muted-foreground">
                {filteredVersions.length}{" "}
                {filteredVersions.length === 1 ? "release" : "releases"}
                {hasDateFilter ? " (filtered)" : ""}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            {/* Mobile / Tablet Summary Drawer Trigger */}
            <button
              type="button"
              onClick={() => setMobileSummaryOpen(true)}
              className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3 py-2 text-xs font-medium text-white transition-colors hover:bg-accent-hover lg:hidden"
            >
              <Sparkles className="h-3.5 w-3.5" />
              <span>Summary</span>
            </button>

            {/* Desktop Summary Panel Toggle */}
            <button
              type="button"
              onClick={() => setDesktopSummaryOpen((prev) => !prev)}
              aria-label="Toggle summary panel"
              className={`hidden items-center gap-1.5 rounded-lg border px-3 py-1.5 text-xs font-medium transition-colors lg:inline-flex ${
                desktopSummaryOpen
                  ? "border-accent bg-accent-soft text-accent"
                  : "border-border bg-background text-muted-foreground hover:text-foreground"
              }`}
            >
              <PanelRight className="h-3.5 w-3.5" />
              <span>Summary</span>
            </button>
          </div>
        </header>

        {/* Date Filter Bar */}
        <div className="flex shrink-0 flex-wrap items-center justify-between gap-2 border-b border-border bg-surface/60 px-4 py-2.5 sm:px-6">
          <div className="flex flex-wrap items-center gap-2">
            <span className="inline-flex items-center gap-1.5 text-xs font-medium text-muted-foreground">
              <CalendarRange className="h-3.5 w-3.5" />
              <span className="hidden sm:inline">Range</span>
            </span>
            <input
              type="date"
              value={fromDate}
              onChange={(e) => setFromDate(e.target.value)}
              aria-label="From date"
              className="rounded-md border border-border bg-surface px-2.5 py-1 font-mono text-xs text-foreground focus:border-accent focus:outline-none"
            />
            <span className="text-xs text-muted-foreground">→</span>
            <input
              type="date"
              value={toDate}
              onChange={(e) => setToDate(e.target.value)}
              aria-label="To date"
              className="rounded-md border border-border bg-surface px-2.5 py-1 font-mono text-xs text-foreground focus:border-accent focus:outline-none"
            />
            {hasDateFilter ? (
              <button
                type="button"
                onClick={() => {
                  setFromDate("");
                  setToDate("");
                }}
                aria-label="Reset date range"
                className="inline-flex items-center gap-1 rounded-md px-2 py-1 text-xs font-medium text-muted-foreground transition-colors hover:bg-surface-muted hover:text-foreground"
              >
                <RotateCcw className="h-3 w-3" />
                <span>Reset</span>
              </button>
            ) : (
              <span className="inline-flex items-center gap-1 text-xs text-muted-foreground">
                <Info className="h-3.5 w-3.5 shrink-0" />
                <span>No range: summarizes latest release only</span>
              </span>
            )}
          </div>
        </div>

        {/* Scrollable Timeline Content */}
        <main className="flex-1 overflow-y-auto px-4 py-6 sm:px-8 sm:py-8">
          <div className="mx-auto max-w-3xl">
            {catalogError && (
              <div className="mb-6 flex items-center justify-between gap-3 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-xs text-red-700">
                <div className="flex items-center gap-2">
                  <AlertCircle className="h-4 w-4 shrink-0" />
                  <span>{catalogError}</span>
                </div>
                <button
                  type="button"
                  onClick={handleRetryCatalog}
                  className="shrink-0 font-medium underline"
                >
                  Retry
                </button>
              </div>
            )}

            {versionsError && (
              <div className="mb-6 flex items-center gap-2 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-xs text-red-700">
                <AlertCircle className="h-4 w-4 shrink-0" />
                <span>{versionsError}</span>
              </div>
            )}

            <VersionTimeline
              versions={filteredVersions}
              loading={
                versionsLoading || (catalogLoading && !selectedProductId)
              }
              notableNumbers={notableNumbers}
              highlightedVersion={highlightedVersion}
            />
          </div>
        </main>
      </div>

      {/* Desktop Right-Hand Summary Panel */}
      {desktopSummaryOpen && (
        <aside className="hidden w-96 shrink-0 border-l border-border lg:block xl:w-[420px]">
          <SummaryPanel
            productName={selectedProduct?.name ?? null}
            from={fromDate}
            to={toDate}
            focus={focus}
            versionCount={filteredVersions.length}
            summary={summary}
            loading={summaryLoading}
            error={summaryError}
            onFocusChange={setFocus}
            onSummarize={() => void handleSummarize()}
            onSelectNotable={handleSelectNotable}
          />
        </aside>
      )}

      {/* Mobile / Tablet Left Catalog Drawer */}
      {mobileCatalogOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div
            className="fixed inset-0 bg-foreground/30 backdrop-blur-[1px]"
            onClick={() => setMobileCatalogOpen(false)}
          />
          <div className="relative z-10 h-full w-80 max-w-[85vw] border-r border-border bg-surface shadow-xl">
            <CatalogRail
              vendors={vendors}
              products={products}
              selectedVendorId={selectedVendorId}
              selectedProductId={selectedProductId}
              searchQuery={searchQuery}
              loading={catalogLoading}
              onSelectVendor={setSelectedVendorId}
              onSelectProduct={handleSelectProduct}
              onSearchChange={setSearchQuery}
              onCloseMobile={() => setMobileCatalogOpen(false)}
            />
          </div>
        </div>
      )}

      {/* Mobile / Tablet Right Summary Drawer */}
      {mobileSummaryOpen && (
        <div className="fixed inset-0 z-50 flex justify-end lg:hidden">
          <div
            className="fixed inset-0 bg-foreground/30 backdrop-blur-[1px]"
            onClick={() => setMobileSummaryOpen(false)}
          />
          <div className="relative z-10 h-full w-96 max-w-[92vw] border-l border-border bg-surface shadow-xl">
            <SummaryPanel
              productName={selectedProduct?.name ?? null}
              from={fromDate}
              to={toDate}
              focus={focus}
              versionCount={filteredVersions.length}
              summary={summary}
              loading={summaryLoading}
              error={summaryError}
              onFocusChange={setFocus}
              onSummarize={() => void handleSummarize()}
              onSelectNotable={handleSelectNotable}
              onCloseMobile={() => setMobileSummaryOpen(false)}
            />
          </div>
        </div>
      )}
    </div>
  );
}
