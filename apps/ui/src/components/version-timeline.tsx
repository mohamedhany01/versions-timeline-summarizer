"use client";

import { useState } from "react";
import { Calendar, ChevronDown, ChevronUp, Milestone, Tag } from "lucide-react";
import type { Version } from "@/lib/types";

interface VersionTimelineProps {
  versions: Version[];
  loading: boolean;
  notableNumbers: Set<string>;
  highlightedVersion: string | null;
}

function formatDate(dateStr: string): string {
  const parsed = new Date(`${dateStr}T00:00:00`);
  if (Number.isNaN(parsed.getTime())) return dateStr;
  return parsed.toLocaleDateString("en-US", {
    year: "numeric",
    month: "short",
    day: "numeric",
  });
}

export function VersionTimeline({
  versions,
  loading,
  notableNumbers,
  highlightedVersion,
}: VersionTimelineProps) {
  const [expandedIds, setExpandedIds] = useState<Set<string>>(() => new Set());

  const toggleExpand = (id: string) => {
    setExpandedIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  if (loading) {
    return (
      <div className="space-y-6 py-4">
        {[1, 2, 3, 4].map((item) => (
          <div key={item} className="flex gap-4">
            <div className="mt-1.5 h-3 w-3 shrink-0 rounded-full bg-surface-muted" />
            <div className="h-24 flex-1 animate-pulse rounded-xl border border-border bg-surface" />
          </div>
        ))}
      </div>
    );
  }

  if (versions.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center rounded-xl border border-dashed border-border bg-surface px-6 py-16 text-center">
        <Calendar className="mb-3 h-7 w-7 text-muted-foreground" />
        <p className="text-sm font-medium text-foreground">
          No releases in this range
        </p>
        <p className="mt-1 text-xs text-muted-foreground">
          Adjust the date filter or choose another product.
        </p>
      </div>
    );
  }

  return (
    <div className="relative pl-6 sm:pl-8">
      <div
        aria-hidden="true"
        className="absolute top-2 bottom-4 left-[9px] w-px bg-border sm:left-[11px]"
      />

      <ol className="space-y-5">
        {versions.map((version) => {
          const isNotable = notableNumbers.has(version.number);
          const isHighlighted = highlightedVersion === version.number;
          const isExpanded = expandedIds.has(version.id);
          const isLongDescription = version.description.length > 140;

          return (
            <li
              key={version.id}
              id={`version-${version.number}`}
              className="relative"
            >
              <span
                aria-hidden="true"
                className={`absolute top-5 -left-6 flex h-5 w-5 items-center justify-center rounded-full border transition-colors sm:-left-8 ${
                  isHighlighted || isNotable
                    ? "border-accent bg-accent text-white"
                    : "border-border bg-surface"
                }`}
              >
                {isHighlighted || isNotable ? (
                  <Milestone className="h-2.5 w-2.5" />
                ) : (
                  <span className="h-1.5 w-1.5 rounded-full bg-muted-foreground/60" />
                )}
              </span>

              <article
                className={`rounded-xl border bg-surface p-4 transition-all sm:p-5 ${
                  isHighlighted
                    ? "border-accent ring-2 ring-accent/20"
                    : "border-border hover:border-foreground/20"
                }`}
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="inline-flex items-center gap-1.5 rounded-md bg-surface-muted px-2.5 py-0.5 font-mono text-xs font-semibold text-foreground">
                      <Tag className="h-3 w-3 text-accent" />
                      {version.number}
                    </span>

                    {version.codeName && (
                      <span className="rounded-md border border-border px-2 py-0.5 text-xs font-medium text-muted-foreground">
                        {version.codeName}
                      </span>
                    )}

                    {isNotable && (
                      <span className="rounded-md bg-accent-soft px-2 py-0.5 text-[11px] font-medium text-accent">
                        Notable
                      </span>
                    )}
                  </div>

                  <time
                    dateTime={version.launchDate}
                    className="font-mono text-xs text-muted-foreground"
                  >
                    {formatDate(version.launchDate)}
                  </time>
                </div>

                <p
                  className={`mt-3 text-sm leading-relaxed text-foreground/85 ${
                    isExpanded ? "" : "line-clamp-2"
                  }`}
                >
                  {version.description}
                </p>

                {isLongDescription && (
                  <button
                    type="button"
                    onClick={() => toggleExpand(version.id)}
                    className="mt-2 inline-flex items-center gap-1 text-xs font-medium text-accent hover:text-accent-hover"
                  >
                    {isExpanded ? (
                      <>
                        <span>Less</span>
                        <ChevronUp className="h-3.5 w-3.5" />
                      </>
                    ) : (
                      <>
                        <span>More</span>
                        <ChevronDown className="h-3.5 w-3.5" />
                      </>
                    )}
                  </button>
                )}
              </article>
            </li>
          );
        })}
      </ol>
    </div>
  );
}
