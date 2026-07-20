import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, tap, map } from 'rxjs';

export interface User {
  id: number;
  email: string;
  name: string;
  role: 'CUSTOMER' | 'PARTNER' | 'ADMIN';
}

export interface EcoStats {
  userId: number;
  savedBagsCount: number;
  savedCo2Kg: number;
  savedFoodWeightKg: number;
  ecoPoints: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080'; // API Gateway port
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {
    this.loadTokenUser();
  }

  // Load user from localStorage if token exists
  private loadTokenUser() {
    const token = localStorage.getItem('token');
    const userStr = localStorage.getItem('user');
    if (token && userStr) {
      try {
        this.currentUserSubject.next(JSON.parse(userStr));
      } catch (e) {
        this.logout();
      }
    }
  }

  public get currentUserValue(): User | null {
    return this.currentUserSubject.value;
  }

  public isLoggedIn(): boolean {
    return !!localStorage.getItem('token');
  }

  public getToken(): string | null {
    return localStorage.getItem('token');
  }

  // Task topic 13, 14: Register using Template-driven form
  register(userData: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/api/auth/register`, userData);
  }

  // Task topic 15: Login using Reactive form
  login(credentials: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/api/auth/login`, credentials).pipe(
      tap(res => {
        if (res && res.token) {
          localStorage.setItem('token', res.token);
          const userObj: User = {
            id: res.userId || 1, // Fallback for testing/demonstration
            email: credentials.email,
            name: res.name || credentials.email.split('@')[0],
            role: res.role || 'CUSTOMER'
          };
          localStorage.setItem('user', JSON.stringify(userObj));
          this.currentUserSubject.next(userObj);
        }
      })
    );
  }

  // Demo fallback for offline presentation & exam defense
  loginDemo(email: string): void {
    let role: 'CUSTOMER' | 'PARTNER' | 'ADMIN' = 'CUSTOMER';
    let name = 'Marko (Kupac)';
    let id = 1;

    const emailLower = email.toLowerCase();
    if (emailLower.includes('admin')) {
      role = 'ADMIN';
      name = 'Pavle Pavlović (Sistemski Administrator)';
      id = 99;
    } else if (emailLower.includes('partner') || emailLower.includes('klas') || emailLower.includes('restoran')) {
      role = 'PARTNER';
      name = 'Pekara Klas (Partner)';
      id = 1;
    }

    const userObj: User = {
      id,
      email,
      name,
      role
    };

    localStorage.setItem('token', 'mock-jwt-token-for-defense');
    localStorage.setItem('user', JSON.stringify(userObj));
    this.currentUserSubject.next(userObj);
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    this.currentUserSubject.next(null);
  }

  // GET user ecological statistics
  getEcoStats(userId: number): Observable<EcoStats> {
    return this.http.get<EcoStats>(`${this.apiUrl}/api/users/${userId}/eco-stats`);
  }
}
