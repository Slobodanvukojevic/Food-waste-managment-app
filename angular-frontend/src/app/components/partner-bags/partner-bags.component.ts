import { Component, OnInit } from '@angular/core';
import { RestaurantService, SurpriseBag, Restaurant } from '../../services/restaurant.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-partner-bags',
  templateUrl: './partner-bags.component.html',
  styleUrls: []
})
export class PartnerBagsComponent implements OnInit {
  restaurantId = 1; // Default to Pekara Klas for demo partner
  restaurant: Restaurant | null = null;
  bags: SurpriseBag[] = [];
  loading = false;
  
  // Form bindings
  showForm = false;
  isEditing = false;
  bagModel: SurpriseBag = this.getEmptyBagModel();
  
  successMessage = '';
  errorMessage = '';

  constructor(
    private restaurantService: RestaurantService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.loadRestaurant();
    this.loadBags();
  }

  getEmptyBagModel(): SurpriseBag {
    return {
      id: 0,
      restaurantId: this.restaurantId,
      name: '',
      description: '',
      originalPrice: 900,
      discountedPrice: 300,
      pickupStartTime: '19:00',
      pickupEndTime: '20:30',
      quantity: 5
    };
  }

  loadRestaurant() {
    const list = this.restaurantService.getLocalRestaurants();
    const found = list.find(r => r.id === this.restaurantId);
    if (found) {
      this.restaurant = found;
    }
  }

  loadBags() {
    this.loading = true;
    this.restaurantService.getSurpriseBags(this.restaurantId).subscribe({
      next: data => {
        this.bags = data;
        this.loading = false;
      },
      error: err => {
        console.error(err);
        this.loading = false;
      }
    });
  }

  openAddForm() {
    this.isEditing = false;
    this.bagModel = this.getEmptyBagModel();
    this.showForm = true;
    this.clearMessages();
  }

  openEditForm(bag: SurpriseBag) {
    this.isEditing = true;
    this.bagModel = { ...bag };
    this.showForm = true;
    this.clearMessages();
  }

  closeForm() {
    this.showForm = false;
    this.bagModel = this.getEmptyBagModel();
  }

  clearMessages() {
    this.successMessage = '';
    this.errorMessage = '';
  }

  onSubmit() {
    this.clearMessages();
    if (!this.bagModel.name || !this.bagModel.description || this.bagModel.originalPrice <= 0 || this.bagModel.discountedPrice <= 0 || this.bagModel.quantity < 0) {
      this.errorMessage = 'Molimo popunite sva obavezna polja ispravnim vrednostima.';
      return;
    }

    if (this.isEditing) {
      this.restaurantService.updateSurpriseBag(this.bagModel).subscribe({
        next: () => {
          this.successMessage = 'Paket uspešno ažuriran!';
          this.loadBags();
          this.closeForm();
        },
        error: () => {
          this.errorMessage = 'Greška prilikom ažuriranja paketa.';
        }
      });
    } else {
      this.restaurantService.addSurpriseBag(this.bagModel).subscribe({
        next: () => {
          this.successMessage = 'Novi paket iznenađenja uspešno dodat!';
          this.loadBags();
          this.closeForm();
        },
        error: () => {
          this.errorMessage = 'Greška prilikom kreiranja paketa.';
        }
      });
    }
  }

  deleteBag(id: number) {
    if (confirm('Da li ste sigurni da želite da obrišete ovaj paket?')) {
      this.clearMessages();
      this.restaurantService.deleteSurpriseBag(id).subscribe({
        next: () => {
          this.successMessage = 'Paket je uspešno obrisan!';
          this.loadBags();
        },
        error: () => {
          this.errorMessage = 'Greška prilikom brisanja paketa.';
        }
      });
    }
  }
}
