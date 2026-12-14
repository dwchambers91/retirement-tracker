import { Component, computed, inject, OnInit, signal} from '@angular/core';
import { CurrencyPipe, PercentPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { catchError, forkJoin, map, of, switchMap } from 'rxjs';
import { GoalData } from '../services/goal-data';
import { ProjectionApi } from '../projection/projection-api';
import { DEFAULT_ANNUAL_RETURN, Projection } from '../projection/projection';
import { Goal } from '../models/goal.model';

@Component({
  selector: 'app-goals-dashboard',
  imports: [CurrencyPipe, PercentPipe, RouterLink],
  templateUrl: './goals-dashboard.html',
  styleUrl: './goals-dashboard.scss',
})
export class GoalsDashboard implements OnInit {
  private readonly goalData = inject(GoalData);
  private readonly projectionApi = inject(ProjectionApi);

  protected readonly assumedReturn = DEFAULT_ANNUAL_RETURN;

  // passes the services error signal through so the template can show it
  protected readonly loadError = this.goalData.loadError;

  // goal id to projection from the java service
  // null means the projection requests failed
  // toObservable turns the goals signal into a stream that emits whenever the goals change
  // switchMap starts new requests for each new list and cancels any still running for the old list
  // forkJoin sends one request per goal in parallel and waits for all of them like Promise.all
  // catchError turns a failure into null so the dashboard can show a message instead of breaking
  // toSignal turns the result back into a signal the template can read
  private readonly projections = toSignal(
    toObservable(this.goalData.goals).pipe(
      switchMap((goals) =>
        goals.length === 0
          ? of(new Map<number, Projection>())
          : forkJoin(goals.map((goal) => this.projectionApi.project(goal))).pipe(
            map((results) => new Map(goals.map((goal, i) => [goal.id, results[i]]))),
            catchError(() => of(null)),
          ),
      ),
    ),
    { initialValue: new Map<number, Projection>() },
  );

  protected readonly projectionsFailed = computed(() => this.projections() === null);

  // each card gets its goal plus its projection
  // projection is undefined while the requests are still running
  protected readonly goalViews = computed(() => {
    const projections = this.projections();
    return this.goalData.goals().map((goal) => ({ goal, projection: projections?.get(goal.id) }));
  });

  // runs once when the dashboard opens so every visit gets the latest goals from the server
  ngOnInit(): void {
    this.goalData.load();
  }

  // message if a delete fails null means no problem
  protected readonly deleteError = signal<string | null>(null);

  // deleteGoal returns an observable so nothing happens until subscribe
  // the card only disappears after the server says it worked (pessimistic)
  protected remove(goal: Goal): void {
    if (!window.confirm(`Delete "${goal.name}"? This action cannot be undone.`)) {
      return;
    }
    this.deleteError.set(null);
    this.goalData.deleteGoal(goal.id).subscribe({
      error: () => this.deleteError.set(`Could not delete "${goal.name}". Please try again.`),
    });
  }
}
