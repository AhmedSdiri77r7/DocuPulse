export type IntakeStatus = 'DRAFT' | 'REVIEW' | 'READY' | 'PUBLISHED' | string;

export interface Intake {
  id: number | string;
  status: IntakeStatus;
  language: string;
  title: string;
  summary: string;
  bodyHtml: string;
  slug?: string;
  warnings?: string[];
  createdAt?: string;
  updatedAt?: string;
  publishedAt?: string;
}

export interface IntakePatchPayload {
  language: string;
  title: string;
  summary: string;
  bodyHtml: string;
}

export interface UploadResponse {
  id: number | string;
}
