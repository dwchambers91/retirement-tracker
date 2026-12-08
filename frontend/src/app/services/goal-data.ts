import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Goal } from '../models/goal.model';

@Injectable({ providedIn: 'root' })
export class GoalData {
  private readonly http = inject(HttpClient);

  // goals service from lesson 10 hardcoded for now
  // moves to config in the docker and aws phase
  private readonly apiUrl = 'http://localhost:8081/api/goals';

  // starts empty now the real goals come from the server instead of mock data
  private readonly goalsSignal = signal<Goal[]>([]);
  readonly goals = this.goalsSignal.asReadonly();

  // null means no problem otherwise its a message the dashboard can show
  private readonly loadErrorSignal = signal<string | null>(null);
  readonly loadError = this.loadErrorSignal.asReadonly();

  // http.get only describes the request nothing is sent until subscribe (observables are lazy)
  // next runs once with the json already parsed into Goal[]
  // error runs instead if the server is down or the browser blocks it like cors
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


  addGoal(newGoal: Omit<Goal, 'id'>): Goal {
    const nextId = Math.max(0, ...this.goalsSignal().map((g) => g.id)) + 1;
    const goal: Goal = { ...newGoal, id: nextId };
    this.goalsSignal.update((goals) => [...goals, goal]);
    return goal;
  }

  getGoal(id: number): Goal | undefined {
    return this.goalsSignal().find(g => g.id === id);
  }

  updateGoal(update: Goal)  {
    this.goalsSignal.update((goals) => goals.map((g) => (g.id === update.id ? update : g)));
  }

  deleteGoal(id: number): void {
    this.goalsSignal.update((goals) => goals.filter((g) => g.id !== id));
  }
}
