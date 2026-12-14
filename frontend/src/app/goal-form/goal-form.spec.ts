import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { vi } from 'vitest';
import { GoalForm } from './goal-form';
import { GoalData } from '../services/goal-data';
import { Goal } from '../models/goal.model';
import { HttpErrorResponse } from '@angular/common/http';
import { NEVER, of, throwError } from 'rxjs';

const existingGoal: Goal = {
  id: 7,
  name: 'Retire at 60',
  currentAge: 35,
  targetAge: 60,
  targetAmount: 1_200_000,
  currentSavings: 85_000,
  monthlyContribution: 1_500,
};

describe('GoalForm', () => {
  const addGoal = vi.fn();
  const updateGoal = vi.fn();
  const getGoal = vi.fn();
  let fixture: ComponentFixture<GoalForm>;
  let page: HTMLElement;
  let router: Router;

  beforeEach(async () => {
    addGoal.mockReset();
    updateGoal.mockReset();
    getGoal.mockReset();

    await TestBed.configureTestingModule({
      imports: [GoalForm],
      providers: [provideRouter([]), { provide: GoalData, useValue: { addGoal, updateGoal, getGoal } }],
    }).compileComponents();

    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);

    fixture = TestBed.createComponent(GoalForm);
    page = fixture.nativeElement;
  });

  async function render(id?: string): Promise<void> {
    if (id !== undefined) {
      fixture.componentRef.setInput('id', id);
    }
    await fixture.whenStable();
  }

  function input(testId: string): HTMLInputElement {
    return page.querySelector<HTMLInputElement>(`[data-testid="${testId}"]`)!;
  }

  function type(testId: string, value: string): void {
    input(testId).value = value;
    input(testId).dispatchEvent(new Event('input'));
  }

  function fillValidForm(): void {
    type('name-input', 'Retire at 62');
    type('current-age-input', '35');
    type('target-amount-input', '900000');
    type('target-age-input', '62');
    type('current-savings-input', '40000');
    type('monthly-contribution-input', '1000');
  }

  async function submit(): Promise<void> {
    page.querySelector<HTMLButtonElement>('[data-testid="save-button"]')!.click();
    await fixture.whenStable();
  }

  describe('creating a goal', () => {
    beforeEach(async () => {
      await render();
    });

    it('shows the create title', () => {
      expect(page.querySelector('[data-testid="form-title"]')?.textContent).toContain('Create a goal');
    });

    it('does not save and shows an error when a required field is empty', async () => {
      fillValidForm();
      type('name-input', '');

      await submit();

      expect(page.querySelector('[data-testid="name-error"]')).toBeTruthy();
      expect(addGoal).not.toHaveBeenCalled();
      expect(router.navigate).not.toHaveBeenCalled();
    });

    it('does not save and shows an error for a negative amount', async () => {
      fillValidForm();
      type('current-savings-input', '-50');

      await submit();

      expect(page.querySelector('[data-testid="current-savings-error"]')).toBeTruthy();
      expect(addGoal).not.toHaveBeenCalled();
    });

    it('does not save when the target age is not after the current age', async () => {
      fillValidForm();
      type('current-age-input', '62');

      await submit();

      expect(page.querySelector('[data-testid="target-age-order-error"]')).toBeTruthy();
      expect(addGoal).not.toHaveBeenCalled();
    });

    it('saves a valid goal and returns to the dashboard', async () => {
      addGoal.mockReturnValue(of({ id: 9, name: 'Retire at 62', currentAge: 35, targetAmount: 900_000, targetAge: 62, currentSavings: 40_000, monthlyContribution: 1_000 }));
      fillValidForm();

      await submit();

      expect(addGoal).toHaveBeenCalledWith({
        name: 'Retire at 62',
        currentAge: 35,
        targetAmount: 900_000,
        targetAge: 62,
        currentSavings: 40_000,
        monthlyContribution: 1_000,
      });
      expect(updateGoal).not.toHaveBeenCalled();
      expect(router.navigate).toHaveBeenCalledWith(['/']);
    });
    // fake 400 shaped like my ApiExceptionHandler problem detail
    // the user should see each server message and stay on the form
    it('shows the server field errors when the server rejects the goal', async () => {
      addGoal.mockReturnValue(throwError(() => new HttpErrorResponse({
        status: 400,
        error: { title: 'Invalid goal', errors: { name: 'must not be blank' } },
      })));
      fillValidForm();

      await submit();

      expect(page.querySelector('[data-testid="save-error"]')).toBeTruthy();
      expect(page.querySelector('[data-testid="server-error"]')?.textContent).toContain('Goal name: must not be blank');
      expect(router.navigate).not.toHaveBeenCalled();
    });

    // status 0 is what the browser reports when the server is down or cors blocks it
    it('shows a general message when saving fails for another reason', async () => {
      addGoal.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
      fillValidForm();

      await submit();

      expect(page.querySelector('[data-testid="save-error"]')?.textContent).toContain('Could not save');
      expect(page.querySelectorAll('[data-testid="server-error"]').length).toBe(0);
    });

    // NEVER never answers so the request stays in flight
    it('disables the save button while the goal is saving', async () => {
      addGoal.mockReturnValue(NEVER);
      fillValidForm();

      await submit();

      expect(page.querySelector<HTMLButtonElement>('[data-testid="save-button"]')!.disabled).toBe(true);
    });
  });

  describe('editing a goal', () => {
    it('fills the form with the existing goal', async () => {
      getGoal.mockReturnValue(of(existingGoal));

      await render('7');

      expect(getGoal).toHaveBeenCalledWith(7);
      expect(page.querySelector('[data-testid="form-title"]')?.textContent).toContain('Edit goal');
      expect(input('name-input').value).toBe('Retire at 60');
      expect(input('target-amount-input').value).toBe('1200000');
    });

    it('saves changes under the same id and returns to the dashboard', async () => {
      getGoal.mockReturnValue(of(existingGoal));
      await render('7');

      type('name-input', 'Retire at 62');
      updateGoal.mockReturnValue(of({ ...existingGoal, name: 'Retire at 62' }));
      await submit();

      expect(updateGoal).toHaveBeenCalledWith({ ...existingGoal, name: 'Retire at 62' });
      expect(addGoal).not.toHaveBeenCalled();
      expect(router.navigate).toHaveBeenCalledWith(['/']);
    });

    it('returns to the dashboard when the goal does not exist', async () => {
      // the server answers 404 for an id it doesn't have
      getGoal.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 404 })));

      await render('999');

      expect(router.navigate).toHaveBeenCalledWith(['/']);
    });
  });
});
