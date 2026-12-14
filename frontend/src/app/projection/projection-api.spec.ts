import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ProjectionApi } from './projection-api';
import { Projection } from './projection';
import { Goal } from '../models/goal.model';

describe('ProjectionApi', () => {
  let api: ProjectionApi;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(ProjectionApi);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  // checks the request matches the java ProjectionRequest contract
  // only the 5 numbers no id or name
  it('posts only the goal numbers and returns the projection', () => {
    const goal: Goal = { id: 7, name: 'Retire at 60', currentAge: 35, targetAmount: 1_200_000, targetAge: 60, currentSavings: 85_000, monthlyContribution: 1_500 };
    const serverAnswer: Projection = { projectedBalance: 1_189_174.25, onTrack: false, requiredMonthlyContribution: 1_518.18, extraMonthlyNeeded: 18.18 };
    let result: Projection | undefined;

    api.project(goal).subscribe((projection) => (result = projection));

    const request = httpMock.expectOne('http://localhost:8082/api/projections');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ currentAge: 35, targetAmount: 1_200_000, targetAge: 60, currentSavings: 85_000, monthlyContribution: 1_500 });
    request.flush(serverAnswer);

    expect(result).toEqual(serverAnswer);
  });
});
