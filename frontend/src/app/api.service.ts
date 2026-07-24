import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Country, Post, CreatePost, Comment, CreateComment, UserProfile } from './models';

const API = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  getCountries(): Observable<Country[]> {
    return this.http.get<Country[]>(`${API}/countries`);
  }

  getCountry(code: string): Observable<Country> {
    return this.http.get<Country>(`${API}/countries/${code}`);
  }

  getPosts(code: string): Observable<Post[]> {
    return this.http.get<Post[]>(`${API}/countries/${code}/posts`);
  }

  createPost(code: string, post: CreatePost): Observable<Post> {
    return this.http.post<Post>(`${API}/countries/${code}/posts`, post);
  }

  likePost(postId: number): Observable<{ id: number; likeCount: number }> {
    return this.http.post<{ id: number; likeCount: number }>(
      `${API}/posts/${postId}/like`, {});
  }

  addComment(postId: number, comment: CreateComment): Observable<Comment> {
    return this.http.post<Comment>(`${API}/posts/${postId}/comments`, comment);
  }

  getUserProfile(username: string): Observable<UserProfile> {
    return this.http.get<UserProfile>(`${API}/users/${username}`);
  }
}
