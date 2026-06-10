import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ApiService } from '../../../core/services/api.service';
import { PublicArticleDetail } from '../../../core/models/public-article.models';

@Component({
  selector: 'app-public-article-detail',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatProgressSpinnerModule, DatePipe],
  templateUrl: './public-article-detail.component.html',
  styleUrl: './public-article-detail.component.scss'
})
export class PublicArticleDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(ApiService);

  article: PublicArticleDetail | null = null;
  loading = false;
  error: string | null = null;

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      const slug = params.get('slug');
      if (!slug) {
        this.error = 'Missing article slug in route.';
        return;
      }

      this.loadArticle(slug);
    });
  }

  private loadArticle(slug: string): void {
    this.loading = true;
    this.error = null;

    this.api.getPublicArticle(slug).subscribe({
      next: (article) => {
        this.article = article;
        this.loading = false;
      },
      error: () => {
        this.error = 'Unable to load article detail.';
        this.loading = false;
      }
    });
  }
}
