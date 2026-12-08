import { Component, computed, inject, OnInit } from '@angular/core';
import { CurrencyPipe, PercentPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { GoalData } from '../services/goal-data';
import { DEFAULT_ANNUAL_RETURN, projectGoal } from '../projection/projection';
import { Goal } from '../models/goal.model';

@Component({
  selector: 'app-goals-dashboard',
  imports: [CurrencyPipe, PercentPipe, RouterLink],
  templateUrl: './goals-dashboard.html',
  styleUrl: './goals-dashboard.scss',
})

export class GoalsDashboard implements OnInit {
  private readonly goalData = inject(GoalData);

  protected readonly assumedReturn = DEFAULT_ANNUAL_RETURN;

  // passes the services error signal through so the template can show it
  protected readonly loadError = this.goalData.loadError;

  protected readonly goalViews = computed(() =>
    this.goalData.goals().map((goal) => ({ goal, projection: projectGoal(goal) })),
  );

  // runs once when the dashboard opens so every visit gets the latest goals from the server
  ngOnInit(): void {
    this.goalData.load();
  }

  protected remove(goal: Goal): void {
    if (window.confirm(`Delete "${goal.name}"? This action cannot be undone.`)) {
      this.goalData.deleteGoal(goal.id);
    }
  }
}
