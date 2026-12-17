import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Goal } from '../models/goal.model';
import { Projection } from './projection';

// talks to the projections service
// the server is now the one place the math happens so every screen gets the same answer
@Injectable({ providedIn: 'root' })
export class ProjectionApi {
  private readonly http = inject(HttpClient);

  // relative url same idea as GoalData, whatever is in front routes /api/projections to projections-service
  private readonly apiUrl = '/api/projections';

  // destructuring pulls out just the 5 numbers the server needs
  // so id and name dont get sent the request matches ProjectionRequest exactly
  // returns the observable without subscribing whoever calls this decides when it runs
  project(goal: Goal): Observable<Projection> {
    const { currentAge, targetAmount, targetAge, currentSavings, monthlyContribution } = goal;
    return this.http.post<Projection>(this.apiUrl, {
      currentAge,
      targetAmount,
      targetAge,
      currentSavings,
      monthlyContribution,
    });
  }
}
