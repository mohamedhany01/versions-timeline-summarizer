"use client";

import {
  AlertCircle,
  FileText,
  ListChecks,
  Loader2,
  Milestone,
  Sparkles,
  Target,
  TrendingUp,
  X,
} from "lucide-react";
import type { SummarizeResponse } from "@/lib/types";

interface SummaryPanelProps {
  productName: string | null;
  from: string;
  to: string;
  focus: string;
  versionCount: number;
  summary: SummarizeResponse | null;
  loading: boolean;
  error: string | null;
  onFocusChange: (focus: string) => void;
  onSummarize: () => void;
  onSelectNotable: (versionNumber: string) => void;
  onCloseMobile?: () => void;
}

export function SummaryPanel({
  productName,
  from,
  to,
  focus,
  versionCount,
  summary,
  loading,
  error,
  onFocusChange,
  onSummarize,
  onSelectNotable,
  onCloseMobile,
}: SummaryPanelProps) {
  return (
    <div className="flex h-full flex-col bg-surface">
      <div className="flex items-center justify-between border-b border-border px-5 py-4">
        <div className="flex items-center gap-2">
          <Sparkles className="h-4 w-4 text-accent" />
          <h2 className="text-sm font-semibold tracking-tight text-foreground">
            Timeline Summary
          </h2>
        </div>
        {onCloseMobile && (
          <button
            type="button"
            onClick={onCloseMobile}
            aria-label="Close summary panel"
            className="rounded-md p-1.5 text-muted-foreground transition-colors hover:bg-surface-muted hover:text-foreground lg:hidden"
          >
            <X className="h-4 w-4" />
          </button>
        )}
      </div>

      <div className="border-b border-border p-4">
        <div className="space-y-3">
          <div className="relative">
            <Target className="pointer-events-none absolute top-1/2 left-3 h-3.5 w-3.5 -translate-y-1/2 text-muted-foreground" />
            <input
              type="text"
              value={focus}
              onChange={(e) => onFocusChange(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === "Enter" && productName && !loading) {
                  onSummarize();
                }
              }}
              placeholder="Focus (e.g. security, UI, performance)"
              aria-label="Summary focus"
              className="w-full rounded-lg border border-border bg-background py-2 pr-3 pl-8 text-sm text-foreground placeholder:text-muted-foreground focus:border-accent focus:outline-none"
            />
          </div>

          <div className="flex items-center justify-between gap-3">
            <span className="truncate font-mono text-[11px] text-muted-foreground">
              {from || to
                ? `${from || "Start"} → ${to || "Latest"} · ${versionCount} ${
                    versionCount === 1 ? "release" : "releases"
                  }`
                : "Latest release only"}
            </span>

            <button
              type="button"
              disabled={!productName || loading || versionCount === 0}
              onClick={onSummarize}
              className="inline-flex shrink-0 items-center gap-1.5 rounded-lg bg-accent px-3.5 py-2 text-xs font-medium text-white transition-colors hover:bg-accent-hover disabled:cursor-not-allowed disabled:opacity-50"
            >
              {loading ? (
                <>
                  <Loader2 className="h-3.5 w-3.5 animate-spin" />
                  <span>Summarizing</span>
                </>
              ) : (
                <>
                  <Sparkles className="h-3.5 w-3.5" />
                  <span>Summarize</span>
                </>
              )}
            </button>
          </div>
          {!from && !to && (
            <p className="text-[11px] text-muted-foreground">
              No date range selected — summarizes the latest release only.
            </p>
          )}
        </div>
      </div>

      <div className="flex-1 overflow-y-auto p-5">
        {error && (
          <div className="mb-4 flex items-start gap-2.5 rounded-lg border border-red-200 bg-red-50 p-3 text-xs text-red-700">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        {loading ? (
          <div className="space-y-5">
            <div className="space-y-2">
              <div className="h-3 w-24 animate-pulse rounded bg-surface-muted" />
              <div className="h-16 animate-pulse rounded-lg bg-surface-muted" />
            </div>
            <div className="space-y-2">
              <div className="h-3 w-24 animate-pulse rounded bg-surface-muted" />
              <div className="h-24 animate-pulse rounded-lg bg-surface-muted" />
            </div>
            <div className="space-y-2">
              <div className="h-3 w-28 animate-pulse rounded bg-surface-muted" />
              <div className="h-20 animate-pulse rounded-lg bg-surface-muted" />
            </div>
          </div>
        ) : !summary ? (
          <div className="flex h-full min-h-56 flex-col items-center justify-center text-center">
            <div className="mb-3 flex h-10 w-10 items-center justify-center rounded-full bg-accent-soft text-accent">
              <Sparkles className="h-5 w-5" />
            </div>
            <p className="text-sm font-medium text-foreground">
              Ready to summarize
            </p>
            <p className="mt-1 max-w-[240px] text-xs leading-relaxed text-muted-foreground">
              Optionally add a focus or date range, then run Summarize to
              distill key releases.
            </p>
          </div>
        ) : (
          <div className="space-y-6">
            <section>
              <div className="mb-2 flex items-center gap-1.5 text-xs font-semibold tracking-wider text-muted-foreground uppercase">
                <FileText className="h-3.5 w-3.5 text-accent" />
                <span>Overview</span>
              </div>
              <p className="text-sm leading-relaxed text-foreground/90">
                {summary.insights.overview}
              </p>
            </section>

            {summary.insights.highlights.length > 0 && (
              <section>
                <div className="mb-2.5 flex items-center gap-1.5 text-xs font-semibold tracking-wider text-muted-foreground uppercase">
                  <ListChecks className="h-3.5 w-3.5 text-accent" />
                  <span>Highlights</span>
                </div>
                <ul className="space-y-2">
                  {summary.insights.highlights.map((item, idx) => (
                    <li
                      key={`${idx}-${item.slice(0, 16)}`}
                      className="flex items-start gap-2.5 text-sm leading-relaxed text-foreground/85"
                    >
                      <span className="mt-2 h-1.5 w-1.5 shrink-0 rounded-full bg-accent" />
                      <span>{item}</span>
                    </li>
                  ))}
                </ul>
              </section>
            )}

            <section>
              <div className="mb-2 flex items-center gap-1.5 text-xs font-semibold tracking-wider text-muted-foreground uppercase">
                <TrendingUp className="h-3.5 w-3.5 text-accent" />
                <span>Evolution</span>
              </div>
              <p className="text-sm leading-relaxed text-foreground/85">
                {summary.insights.evolution}
              </p>
            </section>

            {summary.insights.notableVersions.length > 0 && (
              <section>
                <div className="mb-2.5 flex items-center gap-1.5 text-xs font-semibold tracking-wider text-muted-foreground uppercase">
                  <Milestone className="h-3.5 w-3.5 text-accent" />
                  <span>Notable Versions</span>
                </div>
                <div className="space-y-2">
                  {summary.insights.notableVersions.map((nv) => (
                    <button
                      key={`${nv.number}-${nv.launchDate}`}
                      type="button"
                      onClick={() => {
                        onSelectNotable(nv.number);
                        onCloseMobile?.();
                      }}
                      className="w-full rounded-lg border border-border bg-background p-3 text-left transition-colors hover:border-accent"
                    >
                      <div className="flex items-center justify-between gap-2">
                        <span className="font-mono text-xs font-semibold text-accent">
                          {nv.number}
                        </span>
                        <span className="font-mono text-[11px] text-muted-foreground">
                          {nv.launchDate}
                        </span>
                      </div>
                      <p className="mt-1 text-xs leading-relaxed text-muted-foreground">
                        {nv.reason}
                      </p>
                    </button>
                  ))}
                </div>
              </section>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
