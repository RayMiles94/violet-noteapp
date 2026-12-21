import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';

interface Note { id: number; author: string; text: string; created: string; likes: number; dislikes: number; myVote: number }
interface Comment { id: number; author: string; text: string; created: string }
interface Me { username: string; following: string[]; blocked: string[] }

@Component({ selector: 'app-root', imports: [FormsModule, DatePipe], templateUrl: './app.html', styleUrl: './app.css' })
export class App {
  private http = inject(HttpClient);
  me = signal<Me | null>(null);
  notes = signal<Note[]>([]);
  comments = signal<Comment[]>([]);
  openNote = signal<number | null>(null);
  panel = signal<'login' | 'register' | 'me' | null>(null);
  onlyFollowing = signal(false);
  error = signal('');
  shown = computed(() => this.onlyFollowing()
    ? this.notes().filter(n => this.me()?.following.includes(n.author)) : this.notes());
  username = ''; password = ''; draft = ''; reply = '';

  constructor() {
    if (sessionStorage.getItem('token')) this.loadMe();
    this.load();
  }

  private fail = (e: HttpErrorResponse) => {
    if (e.status === 401 && !e.url?.includes('/api/auth/')) {
      if (sessionStorage.getItem('token')) this.signOut();
      this.error.set('Your session ended. Log in again.');
    }
    else this.error.set(({
      400: 'Check what you entered.', 401: 'Wrong username or password.',
      403: 'You cannot do that with this user.', 409: 'That username is taken.'
    } as Record<number, string>)[e.status]
      ?? 'The server is not reachable. Try again in a moment.');
  };

  load() { this.http.get<Note[]>('/api/notes').subscribe({ next: n => this.notes.set(n), error: this.fail }); }
  loadMe() { this.http.get<Me>('/api/users/me').subscribe({ next: m => this.me.set(m), error: () => this.signOut() }); }

  show(p: 'login' | 'register' | 'me') { this.error.set(''); this.panel.set(this.panel() === p ? null : p); }

  submit() {
    this.error.set('');
    this.http.post<{ token: string }>(`/api/auth/${this.panel()}`, { username: this.username, password: this.password })
      .subscribe({
        next: s => {
          sessionStorage.setItem('token', s.token);
          this.password = ''; this.panel.set(null); this.loadMe(); this.load();
        }, error: this.fail
      });
  }

  signOut() {
    sessionStorage.removeItem('token');
    this.me.set(null); this.panel.set(null); this.onlyFollowing.set(false); this.openNote.set(null); this.load();
  }

  create() {
    this.http.post('/api/notes', { text: this.draft })
      .subscribe({ next: () => { this.draft = ''; this.load(); }, error: this.fail });
  }

  react(n: Note, vote: 1 | -1) {
    this.http.post<Note>(`/api/notes/${n.id}/react?vote=${vote}`, {})
      .subscribe({ next: u => this.notes.update(l => l.map(x => x.id === u.id ? u : x)), error: this.fail });
  }

  relate(user: string, type: 'follow' | 'block', on: boolean) {
    this.http.put<Me>(`/api/users/${user}/${type}?on=${on}`, {}).subscribe({
      next: m => {
        this.me.set(m);
        // blocks reach the note service through Kafka, so reload shortly after
        if (type === 'block') setTimeout(() => this.load(), 1000);
      }, error: this.fail
    });
  }

  toggleComments(id: number) {
    this.comments.set([]); this.reply = '';
    this.openNote.set(this.openNote() === id ? null : id);
    if (this.openNote()) this.loadComments(id);
  }

  loadComments(id: number) {
    this.http.get<Comment[]>(`/api/comments?noteId=${id}`)
      .subscribe({ next: c => { if (this.openNote() === id) this.comments.set(c); }, error: this.fail });
  }

  comment(noteId: number) {
    this.http.post('/api/comments', { noteId, text: this.reply })
      .subscribe({ next: () => { this.reply = ''; this.loadComments(noteId); }, error: this.fail });
  }
}
