import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ApiService } from '../../../core/services/api.service';
import { LanguageGroup, PublicArticleListItem } from '../../../core/models/public-article.models';

@Component({
  selector: 'app-public-articles-list',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatProgressSpinnerModule, DatePipe],
  templateUrl: './public-articles-list.component.html',
  styleUrl: './public-articles-list.component.scss'
})
export class PublicArticlesListComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(ApiService);

  languageGroup: LanguageGroup = 'fr';
  articles: PublicArticleListItem[] = [];
  loading = false;
  error: string | null = null;

  ngOnInit(): void {
    this.route.data.subscribe((data) => {
      const group = data['languageGroup'];
      this.languageGroup = group === 'other' ? 'other' : 'fr';
      this.loadArticles();
    });
  }

  private loadArticles(): void {
    this.loading = true;
    this.error = null;

    this.api.listPublicArticles(this.languageGroup).subscribe({
      next: (articles) => {
        this.articles = articles;
        this.loading = false;
      },
      error: () => {
        this.error = 'Unable to load public articles.';
        this.loading = false;
      }
    });
  }
}
