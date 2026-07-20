import { Component } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: []
})
export class RegisterComponent {
  // Topic 13: Template-driven form backing model
  registerModel = {
    name: '',
    email: '',
    password: '',
    role: 'CUSTOMER' // Default value, can be CUSTOMER or PARTNER
  };

  loading = false;
  successMessage = '';
  errorMessage = '';

  constructor(private authService: AuthService, private router: Router) {
    // Redirect if already logged in
    if (this.authService.isLoggedIn()) {
      this.router.navigate(['/dashboard']);
    }
  }

  // Handle template-driven form submission (topic 13)
  onRegisterSubmit(isValid: boolean | null): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!isValid) {
      this.errorMessage = 'Molimo vas da ispravno popunite sva obavezna polja.';
      return;
    }

    this.loading = true;

    // Call service to register (topic 16, 17, 18, 19)
    this.authService.register(this.registerModel).subscribe({
      next: () => {
        this.loading = false;
        this.successMessage = 'Registracija je uspešna! Možete se prijaviti.';
        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 2000);
      },
      error: err => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Greška prilikom registracije. Možda email već postoji.';
        console.error('Registration failed', err);
      }
    });
  }
}
