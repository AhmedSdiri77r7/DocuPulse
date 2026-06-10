export type LanguageGroup = 'fr' | 'other';

export interface PublicArticleListItem {
  id: number | string;
  slug: string;
  title: string;
  summary: string;
  language: string;
  publishedAt?: string;
}

export interface PublicArticleDetail extends PublicArticleListItem {
  bodyHtml: string;
}
