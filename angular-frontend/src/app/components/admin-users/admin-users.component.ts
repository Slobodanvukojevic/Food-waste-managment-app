import { Component, OnInit } from '@angular/core';

export interface UserAccount {
  id: number;
  email: string;
  name: string;
  role: 'CUSTOMER' | 'PARTNER' | 'ADMIN';
  savedBags: number;
  status: 'ACTIVE' | 'SUSPENDED';
}

@Component({
  selector: 'app-admin-users',
  templateUrl: './admin-users.component.html',
  styleUrls: []
})
export class AdminUsersComponent implements OnInit {
  users: UserAccount[] = [];
  loading = false;
  successMessage = '';
  errorMessage = '';

  constructor() {}

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers() {
    this.loading = true;
    
    // Check if we already have a user table in localStorage
    const stored = localStorage.getItem('users_database');
    if (stored) {
      this.users = JSON.parse(stored);
    } else {
      // Seed default accounts list for visual presentation
      this.users = [
        { id: 1, email: 'customer@savemeal.com', name: 'Marko Marković', role: 'CUSTOMER', savedBags: 8, status: 'ACTIVE' },
        { id: 2, email: 'partner@savemeal.com', name: 'Pekara Klas d.o.o.', role: 'PARTNER', savedBags: 0, status: 'ACTIVE' },
        { id: 3, email: 'admin@savemeal.com', name: 'Pavle Pavlović (Glavni Admin)', role: 'ADMIN', savedBags: 0, status: 'ACTIVE' },
        { id: 4, email: 'jelena@gmail.com', name: 'Jelena Petrović', role: 'CUSTOMER', savedBags: 12, status: 'ACTIVE' },
        { id: 5, email: 'slatkoisveze@restoran.com', name: 'Slatko & Sveže Poslastičarnica', role: 'PARTNER', savedBags: 0, status: 'ACTIVE' },
        { id: 6, email: 'miljan@hotmail.com', name: 'Miljan Ristić', role: 'CUSTOMER', savedBags: 3, status: 'SUSPENDED' }
      ];
      this.saveToStorage();
    }
    this.loading = false;
  }

  saveToStorage() {
    localStorage.setItem('users_database', JSON.stringify(this.users));
  }

  changeUserRole(userId: number, newRole: 'CUSTOMER' | 'PARTNER' | 'ADMIN') {
    this.users = this.users.map(u => {
      if (u.id === userId) {
        u.role = newRole;
      }
      return u;
    });
    this.saveToStorage();
    this.successMessage = 'Uloga korisnika je uspešno ažurirana!';
  }

  toggleUserStatus(userId: number) {
    this.users = this.users.map(u => {
      if (u.id === userId) {
        u.status = u.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE';
        this.successMessage = `Status korisnika je promenjen na: ${u.status}!`;
      }
      return u;
    });
    this.saveToStorage();
  }
}
