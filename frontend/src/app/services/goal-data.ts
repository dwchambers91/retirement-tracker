import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Goal } from '../models/goal.model';

@Injectable({ providedIn: 'root' })
export class GoalData {
  private readonly http = inject(HttpClient);

  // relative url so the browser calls whatever server the page came from
  // ng serve proxy, nginx in docker compose and the aws load balancer each route /api/goals to goals-service
  private readonly apiUrl = '/api/goals';

  // starts empty the real goals come from the server
  private readonly goalsSignal = signal<Goal[]>([]);
  readonly goals = this.goalsSignal.asReadonly();

  // null means no problem otherwise its a message the dashboard can show
  private readonly loadErrorSignal = signal<string | null>(null);
  readonly loadError = this.loadErrorSignal.asReadonly();

  // http.get only describes the request nothing is sent until subscribe lazy
  // no unsubscribe needed http observables complete after one response
  load(): void {
    this.http.get<Goal[]>(this.apiUrl).subscribe({
      next: (goals) => {
        this.goalsSignal.set(goals);
        this.loadErrorSignal.set(null);
      },
      error: () => {
        this.loadErrorSignal.set('Could not load your goals. Please try again later.');
      },
    });
  }

  // the methods below return the observable instead of subscribing
  // so the caller knows when its done (navigate) or failed (show an error)
  // tap runs a side effect when the server answers without changing the value
  // here it keeps the shared goals list in sync
  // all of them are pessimistic the list only changes after the server says it worked

  // POST the new goal the server picks the id and sends back the saved goal
  addGoal(newGoal: Omit<Goal, 'id'>): Observable<Goal> {
    return this.http.post<Goal>(this.apiUrl, newGoal).pipe(
      tap((saved) => this.goalsSignal.update((goals) => [...goals, saved])),
    );
  }

  // asks the server for one goal so the edit page works even after a refresh
  // when the list in memory would be empty
  // a missing id comes back as a 404 error
  getGoal(id: number): Observable<Goal> {
    return this.http.get<Goal>(`${this.apiUrl}/${id}`);
  }

  // PUT replaces the whole goal
  // the id goes in the url and the rest goes in the body matching GoalRequest on the server
  updateGoal(goal: Goal): Observable<Goal> {
    const { id, ...changes } = goal;
    return this.http.put<Goal>(`${this.apiUrl}/${id}`, changes).pipe(
      tap((saved) => this.goalsSignal.update((goals) => goals.map((g) => (g.id === saved.id ? saved : g)))),
    );
  }

  // the server answers 204 with no body so the type is void
  deleteGoal(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      tap(() => this.goalsSignal.update((goals) => goals.filter((g) => g.id !== id))),
    );
  }
}
