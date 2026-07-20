import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

// Components (Topic 8)
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { RestaurantDetailComponent } from './components/restaurant-detail/restaurant-detail.component';
import { MyOrdersComponent } from './components/my-orders/my-orders.component';
import { RestaurantCardComponent } from './components/restaurant-card/restaurant-card.component';

// New Partner & Admin Components
import { PartnerBagsComponent } from './components/partner-bags/partner-bags.component';
import { PartnerTerminalComponent } from './components/partner-terminal/partner-terminal.component';
import { AdminDashboardComponent } from './components/admin-dashboard/admin-dashboard.component';
import { AdminRestaurantsComponent } from './components/admin-restaurants/admin-restaurants.component';
import { AdminUsersComponent } from './components/admin-users/admin-users.component';

// Directives (Topic 10, 11)
import { HoverCardDirective } from './directives/hover-card.directive';
import { IfRoleDirective } from './directives/if-role.directive';

// Pipes (Topic 9)
import { Co2FormatPipe } from './pipes/co2-format.pipe';

// Services & Interceptors (Topic 16, 17, 21)
import { AuthService } from './services/auth.service';
import { RestaurantService } from './services/restaurant.service';
import { OrderService } from './services/order.service';
import { TokenInterceptorService } from './services/token-interceptor.service';

@NgModule({
  // Topic 8: Declare custom components, directives, and pipes
  declarations: [
    AppComponent,
    LoginComponent,
    RegisterComponent,
    DashboardComponent,
    RestaurantDetailComponent,
    MyOrdersComponent,
    RestaurantCardComponent,
    PartnerBagsComponent,
    PartnerTerminalComponent,
    AdminDashboardComponent,
    AdminRestaurantsComponent,
    AdminUsersComponent,
    HoverCardDirective,
    IfRoleDirective,
    Co2FormatPipe
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule,
    BrowserAnimationsModule
  ],
  // Topic 17 & 21: Injecting application-scoped services and HTTP interceptor
  providers: [
    AuthService,
    RestaurantService,
    OrderService,
    {
      provide: HTTP_INTERCEPTORS,
      useClass: TokenInterceptorService,
      multi: true
    }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
