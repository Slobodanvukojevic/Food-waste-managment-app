import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { RestaurantDetailComponent } from './components/restaurant-detail/restaurant-detail.component';
import { MyOrdersComponent } from './components/my-orders/my-orders.component';
import { AuthGuard } from './guards/auth.guard';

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
  { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] },
  { path: 'restaurant/:id', component: RestaurantDetailComponent, canActivate: [AuthGuard] },
  { path: 'my-orders', component: MyOrdersComponent, canActivate: [AuthGuard] },

  // Partner Routes
  { path: 'partner-bags', component: PartnerBagsComponent, canActivate: [AuthGuard] },
  { path: 'partner-terminal', component: PartnerTerminalComponent, canActivate: [AuthGuard] },

  // Admin Routes
  { path: 'admin-dashboard', component: AdminDashboardComponent, canActivate: [AuthGuard] },
  { path: 'admin-restaurants', component: AdminRestaurantsComponent, canActivate: [AuthGuard] },
  { path: 'admin-users', component: AdminUsersComponent, canActivate: [AuthGuard] },
  
  // Fallbacks
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: '**', redirectTo: '/dashboard' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
