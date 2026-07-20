import { Component, OnInit } from '@angular/core';
import { RestaurantService, Restaurant } from '../../services/restaurant.service';

@Component({
  selector: 'app-admin-restaurants',
  templateUrl: './admin-restaurants.component.html',
  styleUrls: []
})
export class AdminRestaurantsComponent implements OnInit {
  restaurants: Restaurant[] = [];
  loading = false;
  showForm = false;
  
  // Model for adding a new restaurant
  restModel = this.getEmptyModel();
  
  successMessage = '';
  errorMessage = '';

  constructor(private restaurantService: RestaurantService) {}

  ngOnInit(): void {
    this.loadRestaurants();
  }

  getEmptyModel() {
    return {
      name: '',
      address: '',
      latitude: 44.8154,
      longitude: 20.4607,
      category: 'BAKERY' as 'BAKERY' | 'VEGAN' | 'MEALS' | 'MARKET',
      rating: 5.0
    };
  }

  loadRestaurants() {
    this.loading = true;
    this.restaurantService.getNearbyRestaurants(44.8154, 20.4607, 100).subscribe({
      next: data => {
        this.restaurants = data;
        this.loading = false;
      },
      error: err => {
        console.error(err);
        this.loading = false;
      }
    });
  }

  openAddForm() {
    this.restModel = this.getEmptyModel();
    this.showForm = true;
    this.clearMessages();
  }

  closeForm() {
    this.showForm = false;
  }

  clearMessages() {
    this.successMessage = '';
    this.errorMessage = '';
  }

  onSubmit() {
    this.clearMessages();
    if (!this.restModel.name || !this.restModel.address) {
      this.errorMessage = 'Sva polja su obavezna!';
      return;
    }

    this.restaurantService.addRestaurant(this.restModel).subscribe({
      next: () => {
        this.successMessage = 'Novi partner restoran je uspešno registrovan i odobren!';
        this.loadRestaurants();
        this.closeForm();
      },
      error: () => {
        this.errorMessage = 'Greška pri dodavanju restorana.';
      }
    });
  }

  deleteRestaurant(id: number) {
    if (confirm('Da li ste sigurni da želite da uklonite ovog partnera iz sistema? Sve njihove ponude biće deaktivirane.')) {
      this.clearMessages();
      this.restaurantService.deleteRestaurant(id).subscribe({
        next: () => {
          this.successMessage = 'Restoran je uspešno uklonjen sa platforme.';
          this.loadRestaurants();
        },
        error: () => {
          this.errorMessage = 'Greška pri brisanju restorana.';
        }
      });
    }
  }
}
