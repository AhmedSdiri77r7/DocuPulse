import { Routes } from '@angular/router';
import { AdminIntakeDetailComponent } from './features/admin/admin-intake-detail/admin-intake-detail.component';
import { AdminUploadComponent } from './features/admin/admin-upload/admin-upload.component';
import { PublicArticleDetailComponent } from './features/public/public-article-detail/public-article-detail.component';
import { PublicArticlesListComponent } from './features/public/public-articles-list/public-articles-list.component';

export const routes: Routes = [
	{ path: 'admin/upload', component: AdminUploadComponent },
	{ path: 'admin/intake/:id', component: AdminIntakeDetailComponent },
	{ path: 'public/articles/fr', component: PublicArticlesListComponent, data: { languageGroup: 'fr' } },
	{
		path: 'public/articles/other',
		component: PublicArticlesListComponent,
		data: { languageGroup: 'other' }
	},
	{ path: 'public/articles/:slug', component: PublicArticleDetailComponent },
	{ path: '', redirectTo: '/admin/upload', pathMatch: 'full' },
	{ path: '**', redirectTo: '/admin/upload' }
];
