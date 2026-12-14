import { Component, inject, signal, OnInit, computed, input } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { GoalData } from '../services/goal-data';
import { Goal } from '../models/goal.model';

type GoalField = 'name' |'currentAge'| 'targetAmount' | 'targetAge' | 'currentSavings' | 'monthlyContribution';

function targetAgeAfterCurrentAge(group: AbstractControl): ValidationErrors | null {
  const currentAge = group.get('currentAge')?.value;
  const targetAge = group.get('targetAge')?.value;
  if (currentAge == null || targetAge == null) {
    return null;
  }
  return targetAge > currentAge ? null : { targetAgeNotAfterCurrentAge: true };
}

// readable names for the field keys the server uses in its problem detail errors
// targetAgeAfterCurrentAge is the AssertTrue method name from GoalRequest in java
const FIELD_LABELS: Record<string, string> = {
  name: 'Goal name',
  currentAge: 'Current age',
  targetAmount: 'Target amount',
  targetAge: 'Target age',
  currentSavings: 'Current savings',
  monthlyContribution: 'Monthly contribution',
  targetAgeAfterCurrentAge: 'Target age',
};

@Component({
  selector: 'app-goal-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './goal-form.html',
  styleUrl: './goal-form.scss',
})

export class GoalForm implements OnInit {
  readonly id = input<string>();
  protected readonly isEditing = computed(() => this.id() !== undefined);

  private readonly fb = inject(FormBuilder);
  private readonly goalData = inject(GoalData);
  private readonly router = inject(Router);

  protected readonly submitted = signal(false);

  // true while the save request is in flight
  // disables the button so a double click cant send two requests
  protected readonly saving = signal(false);

  // message above the save button when the server says no
  // serverErrors is the per field list from the problem detail errors property
  protected readonly saveError = signal<string | null>(null);
  protected readonly serverErrors = signal<{ field: string; message: string }[]>([]);

  protected readonly form = this.fb.group({
      name: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(50)]),
      currentAge: this.fb.control<number | null>(null, [Validators.required, Validators.min(18), Validators.max(99)]),
      targetAmount: this.fb.control<number | null>(null, [Validators.required, Validators.min(1)]),
      targetAge: this.fb.control<number | null>(null, [Validators.required, Validators.min(18), Validators.max(100)]),
      currentSavings: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
      monthlyContribution: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    },
    {validators: targetAgeAfterCurrentAge },
  );

  protected showError(field: GoalField): boolean {
    const control = this.form.controls[field];
    return control.invalid && (control.touched || this.submitted());
  }

  // edit mode loads the goal from the server instead of the list in memory
  // so refreshing on /goals/1/edit still works
  // a 404 or any other error just goes back to the dashboard
  ngOnInit(): void {
    const id = this.id();
    if (id === undefined) {
      return;
    }

    this.goalData.getGoal(Number(id)).subscribe({
      next: (goal) => this.form.patchValue(goal),
      error: () => this.router.navigate(['/']),
    });
  }

  protected save(): void {
    this.submitted.set(true);
    if (this.form.invalid || this.saving()) {
      return;
    }

    const value = this.form.getRawValue();
    const goalValues = {
      name: value.name.trim(),
      currentAge: value.currentAge!,
      targetAmount: value.targetAmount!,
      targetAge: value.targetAge!,
      currentSavings: value.currentSavings!,
      monthlyContribution: value.monthlyContribution!,
    };

    // pick POST for a new goal or PUT for an edit
    // both give back an observable of the saved goal so the rest is the same
    const id = this.id();
    const request: Observable<Goal> = id === undefined
      ? this.goalData.addGoal(goalValues)
      : this.goalData.updateGoal({ ...goalValues, id: Number(id) });

    this.saving.set(true);
    this.saveError.set(null);
    this.serverErrors.set([]);

    // only leave the page once the server confirms the save
    request.subscribe({
      next: () => this.router.navigate(['/']),
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        this.showSaveError(error);
      },
    });
  }

  // a 400 from my ApiExceptionHandler has an errors object of field to message
  // list those with readable labels
  // anything else (server down 500 cors) gets a general message
  private showSaveError(error: HttpErrorResponse): void {
    const fieldErrors: Record<string, string> | undefined =
      error.status === 400 ? error.error?.errors : undefined;

    if (fieldErrors) {
      this.saveError.set('The server could not save this goal:');
      this.serverErrors.set(
        Object.entries(fieldErrors).map(([field, message]) => ({ field: FIELD_LABELS[field] ?? field, message })),
      );
    } else {
      this.saveError.set('Could not save your goal. Please try again later.');
    }
  }
}
