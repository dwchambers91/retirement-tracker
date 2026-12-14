import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { GoalData } from './goal-data';
import { Goal } from '../models/goal.model';

describe('GoalData', () => {
  const apiUrl = 'http://localhost:8081/api/goals';
  let service: GoalData;
  let httpMock: HttpTestingController;

  const serverGoals: Goal[] = [
    { id: 1, name: 'Retire at 60', currentAge: 35, targetAmount: 1_200_000, targetAge: 60, currentSavings: 85_000, monthlyContribution: 1_500 },
    { id: 2, name: 'Early retirement', currentAge: 35, targetAmount: 1_500_000, targetAge: 55, currentSavings: 85_000, monthlyContribution: 2_000 },
  ];

  beforeEach(() => {
    TestBed.configureTestingModule({
      // provideHttpClientTesting has to come after provideHttpClient
      // it swaps the real network for a fake one nothing actually gets sent
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(GoalData);
    httpMock = TestBed.inject(HttpTestingController);
  });

  // fails the test if any request was made that the test didnt expect or answer
  afterEach(() => {
    httpMock.verify();
  });

  // helper that loads the two server goals for the tests that need data to start with
  // expectOne finds the request and flush answers it with fake json
  function loadServerGoals(): void {
    service.load();
    httpMock.expectOne(apiUrl).flush(serverGoals);
  }

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  // proves observables are lazy no request goes out until load subscribes
  it('starts with no goals and sends no request until load is called', () => {
    expect(service.goals()).toEqual([]);
    httpMock.expectNone(apiUrl);
  });

  it('loads goals from the goals service', () => {
    service.load();

    const request = httpMock.expectOne(apiUrl);
    expect(request.request.method).toBe('GET');
    request.flush(serverGoals);

    expect(service.goals()).toEqual(serverGoals);
    expect(service.loadError()).toBeNull();
  });

  // error with a ProgressEvent is how the browser reports a network failure
  // its also what a cors block looks like (status 0 no response at all)
  it('shows an error when the goals service cannot be reached', () => {
    service.load();

    httpMock.expectOne(apiUrl).error(new ProgressEvent('error'));

    expect(service.goals()).toEqual([]);
    expect(service.loadError()).toContain('Could not load');
  });

  // the server picks the id so the list gets the goal it sent back
  it('creates a goal on the server and adds the saved goal to the list', () => {
    loadServerGoals();
    const newGoal = { name: 'Test Goal', currentAge: 40, targetAmount: 500_000, targetAge: 65, currentSavings: 1_000, monthlyContribution: 200 };

    service.addGoal(newGoal).subscribe();

    const request = httpMock.expectOne(apiUrl);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(newGoal);
    request.flush({ ...newGoal, id: 3 });

    expect(service.goals().map((g) => g.id)).toEqual([1, 2, 3]);
  });

  it('gets one goal from the server by id', () => {
    let result: Goal | undefined;

    service.getGoal(2).subscribe((goal) => (result = goal));

    const request = httpMock.expectOne(`${apiUrl}/2`);
    expect(request.request.method).toBe('GET');
    request.flush(serverGoals[1]);

    expect(result).toEqual(serverGoals[1]);
  });

  // id goes in the url not the body to match GoalRequest in java
  it('updates a goal with PUT and replaces only that goal in the list', () => {
    loadServerGoals();
    const renamed = { ...serverGoals[0], name: 'Renamed' };

    service.updateGoal(renamed).subscribe();

    const request = httpMock.expectOne(`${apiUrl}/1`);
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).not.toHaveProperty('id');
    request.flush(renamed);

    expect(service.goals()[0].name).toBe('Renamed');
    expect(service.goals()[1]).toEqual(serverGoals[1]);
  });

  // flush with null and status 204 is how the fake server answers "deleted no body"
  it('deletes a goal on the server and then removes it from the list', () => {
    loadServerGoals();

    service.deleteGoal(1).subscribe();

    const request = httpMock.expectOne(`${apiUrl}/1`);
    expect(request.request.method).toBe('DELETE');
    request.flush(null, { status: 204, statusText: 'No Content' });

    expect(service.goals().map((g) => g.id)).toEqual([2]);
  });

  // pessimistic if the server fails the goal stays in the list
  it('keeps the goal in the list when the delete fails', () => {
    loadServerGoals();

    service.deleteGoal(1).subscribe({ error: () => {} });

    httpMock.expectOne(`${apiUrl}/1`).flush('boom', { status: 500, statusText: 'Server Error' });

    expect(service.goals().map((g) => g.id)).toEqual([1, 2]);
  });
});
