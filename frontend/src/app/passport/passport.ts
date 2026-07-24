import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService } from '../api.service';
import { Country } from '../models';

@Component({
  selector: 'app-passport',
  imports: [RouterLink],
  templateUrl: './passport.html',
  styleUrl: './passport.css',
})
export class Passport implements OnInit {
  private api = inject(ApiService);

  countries = signal<Country[]>([]);
  loading = signal(true);
  error = signal(false);

  unlockedCount = computed(() => this.countries().filter((c) => c.unlocked).length);

  ngOnInit(): void {
    this.api.getCountries().subscribe({
      next: (data) => {
        this.countries.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }
}
