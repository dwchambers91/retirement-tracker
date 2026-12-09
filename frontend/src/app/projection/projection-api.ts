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

  // hardcoded for now like the goals url moves to config in the aws phase
  private readonly apiUrl = 'http://localhost:8082/api/projections';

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
