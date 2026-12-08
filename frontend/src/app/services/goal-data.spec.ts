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

  it('adds a goal with a new unique id', () => {
    loadServerGoals();
    const before = service.goals().length;

    const added = service.addGoal({
      name: 'Test Goal',
      currentAge: 40,
      targetAmount: 500_000,
      targetAge: 65,
      currentSavings: 1_000,
      monthlyContribution: 200,
    });

    const ids = service.goals().map((g) => g.id);
    expect(service.goals().length).toBe(before + 1);
    expect(service.goals()).toContainEqual(added);
    expect(new Set(ids).size).toBe(ids.length);
  });

  it('finds a goal by id, or returns undefined', () => {
    loadServerGoals();
    const first = service.goals()[0];

    expect(service.getGoal(first.id)).toEqual(first);
    expect(service.getGoal(-1)).toBeUndefined();
  });

  it('updates only the goal with a matching id', () => {
    loadServerGoals();
    const [first, second] = service.goals();

    service.updateGoal({ ...first, name: 'Renamed' });

    expect(service.getGoal(first.id)?.name).toBe('Renamed');
    expect(service.getGoal(second.id)).toEqual(second);
  });

  it('deletes only the goal with a matching id', () => {
    loadServerGoals();
    const [first, second] = service.goals();

    service.deleteGoal(first.id);

    expect(service.getGoal(first.id)).toBeUndefined();
    expect(service.getGoal(second.id)).toEqual(second);
  });
});
