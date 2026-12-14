import { ComponentFixture, TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { GoalsDashboard } from './goals-dashboard';
import { GoalData } from '../services/goal-data';
import { Goal } from '../models/goal.model';
import {provideRouter} from '@angular/router';
import {vi} from 'vitest';
import { NEVER, of, throwError } from 'rxjs';
import { ProjectionApi } from '../projection/projection-api';
import { Projection } from '../projection/projection';

describe('GoalsDashboard', () => {
  const fakeGoals = signal<Goal[]>([]);
  // fake versions of the new GoalData members
  const fakeLoadError = signal<string | null>(null);
  // fake projections service
  // of() returns a value right away, throwError fails and NEVER never answers
  const project = vi.fn();
  const onTrack: Projection = { projectedBalance: 250_000, onTrack: true, requiredMonthlyContribution: 0, extraMonthlyNeeded: 0 };
  const behind: Projection = { projectedBalance: 0, onTrack: false, requiredMonthlyContribution: 900, extraMonthlyNeeded: 900 };
  const load = vi.fn();
  const deleteGoal =vi.fn();
  let fixture: ComponentFixture<GoalsDashboard>;
  let page: HTMLElement;

  beforeEach(async () => {
    fakeGoals.set([]);
    fakeLoadError.set(null);
    load.mockReset();
    deleteGoal.mockReset();
    deleteGoal.mockReturnValue(of(undefined));
    project.mockReset();
    // every test gets an on track answer unless it says otherwise
    project.mockReturnValue(of(onTrack));

    await TestBed.configureTestingModule({
      imports: [GoalsDashboard],
      providers: [
        provideRouter([]),
        {
          provide: GoalData,
          useValue: { goals: fakeGoals.asReadonly(), loadError: fakeLoadError.asReadonly(), load, deleteGoal },
        },
        {
          provide: ProjectionApi,
          useValue: { project }
        },

      ],
    }).compileComponents();

    fixture = TestBed.createComponent(GoalsDashboard);
    page = fixture.nativeElement;
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  const oneGoal: Goal = { id: 7, name: 'Retire at 60', currentAge: 35, targetAge: 60, targetAmount: 1_200_000, currentSavings: 85_000, monthlyContribution: 1_500 };

  it('links each goal to its edit page', async () => {
    fakeGoals.set([oneGoal]);
    await fixture.whenStable();

    expect(page.querySelector('[data-testid="edit-link"]')?.getAttribute('href')).toBe('/goals/7/edit');
  });

  it('deletes a goal after the user confirms', async () => {
    fakeGoals.set([oneGoal]);
    await fixture.whenStable();
    vi.spyOn(window, 'confirm').mockReturnValue(true);

    page.querySelector<HTMLButtonElement>('[data-testid="delete-button"]')!.click();

    expect(deleteGoal).toHaveBeenCalledWith(7);
  });

  it('keeps the goal when the user cancels', async () => {
    fakeGoals.set([oneGoal]);
    await fixture.whenStable();
    vi.spyOn(window, 'confirm').mockReturnValue(false);

    page.querySelector<HTMLButtonElement>('[data-testid="delete-button"]')!.click();

    expect(deleteGoal).not.toHaveBeenCalled();
  });

  it('shows "On track" when the projections service says so', async () => {
    project.mockReturnValue(of(onTrack));
    fakeGoals.set([oneGoal]);
    await fixture.whenStable();

    expect(page.querySelector('[data-testid="goal-status"]')?.textContent).toContain('On track');
    expect(page.querySelector('[data-testid="extra-needed"]')).toBeNull();
  });

  it('shows "Behind" and the extra monthly amount when the projections service says so', async () => {
    project.mockReturnValue(of(behind));
    fakeGoals.set([oneGoal]);
    await fixture.whenStable();

    expect(page.querySelector('[data-testid="goal-status"]')?.textContent).toContain('Behind');
    expect(page.querySelector('[data-testid="extra-needed"]')?.textContent).toContain('$900');
  });

  it('shows a message when there are no goals', async () => {
    await fixture.whenStable();

    expect(page.querySelector('[data-testid="empty-message"]')).toBeTruthy();
    expect(page.querySelectorAll('[data-testid="goal-card"]').length).toBe(0);
  });

  it('shows one card per goal with its name, target amount, and age', async () => {
    fakeGoals.set([
      { id: 1, name: 'Retire at 60', currentAge:30, targetAmount: 1_200_000, targetAge: 60, currentSavings: 0, monthlyContribution: 0 },
      { id: 2, name: 'Early retirement', currentAge:30, targetAmount: 1_500_000, targetAge: 55, currentSavings: 0, monthlyContribution: 0 },
    ]);
    await fixture.whenStable();



    const cards = page.querySelectorAll('[data-testid="goal-card"]');
    expect(cards.length).toBe(2);
    expect(cards[0].textContent).toContain('Retire at 60');
    expect(cards[0].textContent).toContain('$1,200,000');
    expect(cards[0].textContent).toContain('age 60');
    expect(page.querySelector('[data-testid="empty-message"]')).toBeNull();
  });

  // ngOnInit should ask the service for fresh data exactly once
  it('loads the latest goals when it opens', async () => {
    await fixture.whenStable();

    expect(load).toHaveBeenCalledTimes(1);
  });

  // a failed load shows the error not the "no goals yet" message
  it('shows an error instead of the empty message when goals fail to load', async () => {
    fakeLoadError.set('Could not load your goals. Please try again later.');
    await fixture.whenStable();

    expect(page.querySelector('[data-testid="load-error"]')?.textContent).toContain('Could not load');
    expect(page.querySelector('[data-testid="empty-message"]')).toBeNull();
  });

  // one request per goal and each gets its own goal
  it('asks the projections service once for each goal', async () => {
    const second: Goal = { ...oneGoal, id: 8, name: 'Early retirement' };
    fakeGoals.set([oneGoal, second]);
    await fixture.whenStable();

    expect(project).toHaveBeenCalledTimes(2);
    expect(project).toHaveBeenCalledWith(oneGoal);
    expect(project).toHaveBeenCalledWith(second);
  });

  // the number on screen comes from the server answer
  it('shows the projected balance from the projections service', async () => {
    project.mockReturnValue(of({ ...behind, projectedBalance: 1_189_174.25 }));
    fakeGoals.set([oneGoal]);
    await fixture.whenStable();

    expect(page.querySelector('[data-testid="goal-card"]')?.textContent).toContain('$1,189,174');
  });

  // NEVER never answers so the card stays in its loading state
  it('shows a calculating message while waiting for the projection', async () => {
    project.mockReturnValue(NEVER);
    fakeGoals.set([oneGoal]);
    await fixture.whenStable();

    expect(page.querySelector('[data-testid="projection-loading"]')).toBeTruthy();
  });

  // the goal card still shows with its name and actions
  // only the projection part says its unavailable
  it('shows a message when projections cannot be calculated', async () => {
    project.mockReturnValue(throwError(() => new Error('projections service down')));
    fakeGoals.set([oneGoal]);
    await fixture.whenStable();

    expect(page.querySelector('[data-testid="projection-error"]')).toBeTruthy();
    expect(page.querySelector('[data-testid="goal-card"]')?.textContent).toContain('Retire at 60');
  });

  // the card stays and the user gets told when the server cant delete
  it('shows an error when a delete fails', async () => {
    deleteGoal.mockReturnValue(throwError(() => new Error('server down')));
    fakeGoals.set([oneGoal]);
    await fixture.whenStable();
    vi.spyOn(window, 'confirm').mockReturnValue(true);

    page.querySelector<HTMLButtonElement>('[data-testid="delete-button"]')!.click();
    await fixture.whenStable();

    expect(page.querySelector('[data-testid="delete-error"]')?.textContent).toContain('Could not delete');
  });
});
