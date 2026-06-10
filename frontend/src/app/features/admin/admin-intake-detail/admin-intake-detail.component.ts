import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatDividerModule } from '@angular/material/divider';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ApiService } from '../../../core/services/api.service';
import { MessageService } from '../../../core/services/message.service';
import { Intake, IntakePatchPayload } from '../../../core/models/intake.models';

type ActionKey =
  | 'load'
  | 'save'
  | 'regenerateTitle'
  | 'regenerateBody'
  | 'regenerateSummary'
  | 'publish';

@Component({
  selector: 'app-admin-intake-detail',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatButtonModule,
    MatCardModule,
    MatChipsModule,
    MatDividerModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './admin-intake-detail.component.html',
  styleUrl: './admin-intake-detail.component.scss'
})
export class AdminIntakeDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);
  private readonly message = inject(MessageService);

  readonly form = this.fb.nonNullable.group({
    language: ['', [Validators.required]],
    title: ['', [Validators.required]],
    summary: [''],
    bodyHtml: ['']
  });

  intakeId = '';
  intake: Intake | null = null;

  loadingByAction: Record<ActionKey, boolean> = {
    load: false,
    save: false,
    regenerateTitle: false,
    regenerateBody: false,
    regenerateSummary: false,
    publish: false
  };

  errorByAction: Record<ActionKey, string | null> = {
    load: null,
    save: null,
    regenerateTitle: null,
    regenerateBody: null,
    regenerateSummary: null,
    publish: null
  };

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      const id = params.get('id');
      if (!id) {
        this.errorByAction.load = 'Missing intake id in route.';
        return;
      }

      this.intakeId = id;
      this.loadIntake();
    });
  }

  get status(): string {
    return this.intake?.status ?? 'UNKNOWN';
  }

  get warnings(): string[] {
    return this.intake?.warnings ?? [];
  }

  get isPublished(): boolean {
    return this.status === 'PUBLISHED';
  }

  loadIntake(): void {
    this.setLoading('load', true);
    this.clearError('load');

    this.api.getIntake(this.intakeId).subscribe({
      next: (intake) => {
        this.intake = intake;
        this.form.patchValue({
          language: intake.language ?? '',
          title: intake.title ?? '',
          summary: intake.summary ?? '',
          bodyHtml: intake.bodyHtml ?? ''
        });
        this.setLoading('load', false);
      },
      error: () => {
        this.setLoading('load', false);
        this.errorByAction.load = 'Unable to load intake.';
      }
    });
  }

  save(): void {
    if (this.form.invalid || this.isPublished) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: IntakePatchPayload = this.form.getRawValue();
    this.runAction('save', this.api.patchIntake(this.intakeId, payload), 'Intake saved.');
  }

  regenerateTitle(): void {
    if (this.isPublished) {
      return;
    }

    this.runAction(
      'regenerateTitle',
      this.api.regenerateTitle(this.intakeId),
      'Title regenerated.'
    );
  }

  regenerateBody(): void {
    if (this.isPublished) {
      return;
    }

    this.runAction('regenerateBody', this.api.regenerateBody(this.intakeId), 'Body regenerated.');
  }

  regenerateSummary(): void {
    if (this.isPublished) {
      return;
    }

    this.runAction(
      'regenerateSummary',
      this.api.regenerateSummary(this.intakeId),
      'Summary regenerated.'
    );
  }

  publish(): void {
    if (this.isPublished) {
      return;
    }

    this.runAction('publish', this.api.publishIntake(this.intakeId), 'Intake published.');
  }

  private runAction(action: ActionKey, request: import('rxjs').Observable<Intake>, successMessage: string): void {
    this.setLoading(action, true);
    this.clearError(action);

    request.subscribe({
      next: (intake) => {
        this.intake = intake;
        this.form.patchValue({
          language: intake.language ?? '',
          title: intake.title ?? '',
          summary: intake.summary ?? '',
          bodyHtml: intake.bodyHtml ?? ''
        });

        this.setLoading(action, false);
        this.message.success(successMessage);
      },
      error: () => {
        this.setLoading(action, false);
        this.errorByAction[action] = `Action failed: ${action}`;
      }
    });
  }

  private setLoading(action: ActionKey, isLoading: boolean): void {
    this.loadingByAction[action] = isLoading;
  }

  private clearError(action: ActionKey): void {
    this.errorByAction[action] = null;
  }
}
