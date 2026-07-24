import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../api.service';
import { UserProfile } from '../models';

@Component({
  selector: 'app-profile',
  imports: [RouterLink],
  templateUrl: './profile.html',
  styleUrl: './profile.css',
})
export class Profile implements OnInit {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);

  profile = signal<UserProfile | null>(null);
  loading = signal(true);
  notFound = signal(false);

  unlockedCountries = computed(() =>
    (this.profile()?.countries ?? []).filter((c) => c.unlocked),
  );

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      this.load(params.get('username') ?? '');
    });
  }

  load(username: string): void {
    this.loading.set(true);
    this.notFound.set(false);
    this.api.getUserProfile(username).subscribe({
      next: (p) => {
        this.profile.set(p);
        this.loading.set(false);
      },
      error: () => {
        this.notFound.set(true);
        this.loading.set(false);
      },
    });
  }
}
