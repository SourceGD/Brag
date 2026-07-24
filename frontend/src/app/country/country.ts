import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api.service';
import { Country, Post, TRANSPORT_OPTIONS } from '../models';

@Component({
  selector: 'app-country',
  imports: [RouterLink, FormsModule],
  templateUrl: './country.html',
  styleUrl: './country.css',
})
export class CountryPage implements OnInit {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);

  code = '';
  country = signal<Country | null>(null);
  posts = signal<Post[]>([]);
  loading = signal(true);

  transportOptions = TRANSPORT_OPTIONS;

  form = { title: '', content: '', transportMode: 'TRAIN' };
  submitting = signal(false);
  formError = signal<string | null>(null);

  commentDrafts: Record<number, { text: string }> = {};

  ngOnInit(): void {
    this.code = (this.route.snapshot.paramMap.get('code') ?? '').toUpperCase();
    this.load();
  }

  load(): void {
    this.api.getCountry(this.code).subscribe({
      next: (c) => this.country.set(c),
    });
    this.api.getPosts(this.code).subscribe({
      next: (p) => {
        this.posts.set(p);
        for (const post of p) {
          if (!this.commentDrafts[post.id]) {
            this.commentDrafts[post.id] = { text: '' };
          }
        }
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  like(post: Post): void {
    this.api.likePost(post.id).subscribe({
      next: (res) => {
        this.posts.update((list) =>
          list.map((p) => (p.id === post.id ? { ...p, likeCount: res.likeCount } : p)),
        );
      },
    });
  }

  addComment(post: Post): void {
    const draft = this.commentDrafts[post.id];
    if (!draft || !draft.text.trim()) {
      return;
    }
    this.api.addComment(post.id, { text: draft.text }).subscribe({
      next: (comment) => {
        this.posts.update((list) =>
          list.map((p) =>
            p.id === post.id ? { ...p, comments: [...p.comments, comment] } : p,
          ),
        );
        draft.text = '';
      },
    });
  }

  submit(): void {
    if (!this.form.title.trim() || !this.form.content.trim()) {
      this.formError.set('Merci de remplir le titre et le récit.');
      return;
    }

    this.submitting.set(true);
    this.formError.set(null);

    this.api.createPost(this.code, { ...this.form }).subscribe({
      next: () => {
        this.form = { title: '', content: '', transportMode: 'TRAIN' };
        this.submitting.set(false);
        this.load();
      },
      error: () => {
        this.formError.set('Oups, la publication a échoué.');
        this.submitting.set(false);
      },
    });
  }
}
