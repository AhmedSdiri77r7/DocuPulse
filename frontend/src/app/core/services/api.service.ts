import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map, switchMap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { Intake, IntakePatchPayload, UploadResponse } from '../models/intake.models';
import {
  LanguageGroup,
  PublicArticleDetail,
  PublicArticleListItem
} from '../models/public-article.models';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly apiBaseUrl = environment.apiBaseUrl;

  private mapIntake(dto: IntakeDetailApi): Intake {
    const language = dto.editedLanguage ?? dto.detectedLanguage ?? 'other';
    const title = dto.editedTitle ?? dto.generatedTitle ?? '';
    const summary = dto.editedSummary ?? dto.generatedSummary ?? '';
    const bodyHtml = dto.editedBodyHtml ?? dto.generatedBodyHtml ?? '';

    return {
      id: dto.id,
      status: dto.status,
      language,
      title,
      summary,
      bodyHtml,
      warnings: dto.parseWarnings ? [dto.parseWarnings] : [],
      createdAt: dto.createdAt,
      updatedAt: dto.updatedAt
    };
  }

  upload(file: File): Observable<Intake | UploadResponse> {
    const formData = new FormData();
    formData.append('file', file);

    return this.http.post<Intake | UploadResponse>(`${this.apiBaseUrl}/api/intake/upload`, formData);
  }

  getIntake(id: string): Observable<Intake> {
    return this.http
      .get<IntakeDetailApi>(`${this.apiBaseUrl}/api/intake/${id}`)
      .pipe(map((dto) => this.mapIntake(dto)));
  }

  patchIntake(id: string, payload: IntakePatchPayload): Observable<Intake> {
    return this.http
      .patch<IntakeDetailApi>(`${this.apiBaseUrl}/api/intake/${id}`, payload)
      .pipe(map((dto) => this.mapIntake(dto)));
  }

  regenerateTitle(id: string): Observable<Intake> {
    return this.http
      .post<RegenerateFieldResponseApi>(`${this.apiBaseUrl}/api/intake/${id}/regenerate-title`, {})
      .pipe(switchMap(() => this.getIntake(id)));
  }

  regenerateBody(id: string): Observable<Intake> {
    return this.http
      .post<RegenerateFieldResponseApi>(`${this.apiBaseUrl}/api/intake/${id}/regenerate-body`, {})
      .pipe(switchMap(() => this.getIntake(id)));
  }

  regenerateSummary(id: string): Observable<Intake> {
    return this.http
      .post<RegenerateFieldResponseApi>(`${this.apiBaseUrl}/api/intake/${id}/regenerate-summary`, {})
      .pipe(switchMap(() => this.getIntake(id)));
  }

  publishIntake(id: string): Observable<Intake> {
    return this.http
      .post<PublishResponseApi>(`${this.apiBaseUrl}/api/intake/${id}/publish`, {})
      .pipe(switchMap(() => this.getIntake(id)));
  }

  listPublicArticles(languageGroup: LanguageGroup): Observable<PublicArticleListItem[]> {
    return this.http.get<PublicArticleListItem[]>(
      `${this.apiBaseUrl}/api/public/articles?languageGroup=${languageGroup}`
    );
  }

  getPublicArticle(slug: string): Observable<PublicArticleDetail> {
    return this.http.get<PublicArticleDetail>(`${this.apiBaseUrl}/api/public/articles/${slug}`);
  }
}

interface IntakeDetailApi {
  id: number | string;
  status: string;
  sourceFilename: string;
  sourceMimeType: string;
  sourceStorageKey: string;
  sourceSha256: string;
  generatedTitle?: string;
  generatedSummary?: string;
  generatedBodyHtml?: string;
  detectedLanguage?: string;
  editedTitle?: string;
  editedSummary?: string;
  editedBodyHtml?: string;
  editedLanguage?: string;
  parserVersion?: string;
  parseWarnings?: string;
  publishedArticleId?: number | string;
  createdAt?: string;
  updatedAt?: string;
}

interface RegenerateFieldResponseApi {
  intakeId: number | string;
  field: string;
  value: string;
}

interface PublishResponseApi {
  articleId: number | string;
  slug: string;
  title: string;
  summary: string;
  language: string;
  publishedAt: string;
}
