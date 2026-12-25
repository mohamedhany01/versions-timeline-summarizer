export interface Vendor {
  id: string;
  name: string;
}

export interface Product {
  id: string;
  name: string;
  vendorId: string;
}

export interface Version {
  id: string;
  number: string;
  codeName: string | null;
  launchDate: string;
  description: string;
  productId: string;
}

export interface SummarizeRequest {
  from?: string;
  to?: string;
  focus?: string;
}

export interface NotableVersion {
  number: string;
  launchDate: string;
  reason: string;
}

export interface TimelineInsights {
  overview: string;
  highlights: string[];
  evolution: string;
  notableVersions: NotableVersion[];
}

export interface SummarizeResponse {
  productId: string;
  productName: string;
  from: string | null;
  to: string | null;
  versionCount: number;
  insights: TimelineInsights;
}
