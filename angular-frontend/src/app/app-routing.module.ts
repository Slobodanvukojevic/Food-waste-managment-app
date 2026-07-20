import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { RestaurantDetailComponent } from './components/restaurant-detail/restaurant-detail.component';
import { MyOrdersComponent } from './components/my-orders/my-orders.component';
import { authGuard } from './guards/auth.guard';

// New Partner & Admin Components
import { PartnerBagsComponent } from './components/partner-bags/partner-bags.component';
import { PartnerTerminalComponent } from './components/partner-terminal/partner-terminal.component';
import { AdminDashboardComponent } from './components/admin-dashboard/admin-dashboard.component';
import { AdminRestaurantsComponent } from './components/admin-restaurants/admin-restaurants.component';
import { AdminUsersComponent } from './components/admin-users/admin-users.component';

// Topic 22 & 23: Routing configuration & Route parameters
const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  
  // Customer Routes
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'restaurant/:id', component: RestaurantDetailComponent, canActivate: [authGuard] },
  { path: 'my-orders', component: MyOrdersComponent, canActivate: [authGuard] },

  // Partner Routes
  { path: 'partner-bags', component: PartnerBagsComponent, canActivate: [authGuard] },
  { path: 'partner-terminal', component: PartnerTerminalComponent, canActivate: [authGuard] },

  // Admin Routes
  { path: 'admin-dashboard', component: AdminDashboardComponent, canActivate: [authGuard] },
  { path: 'admin-restaurants', component: AdminRestaurantsComponent, canActivate: [authGuard] },
  { path: 'admin-users', component: AdminUsersComponent, canActivate: [authGuard] },
  
  // Fallbacks
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: '**', redirectTo: '/dashboard' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
