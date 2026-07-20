import { Component, Input, Output, EventEmitter } from '@angular/core';
import { Restaurant } from '../../services/restaurant.service';

@Component({
  selector: 'app-restaurant-card',
  templateUrl: './restaurant-card.component.html',
  styleUrls: []
})
export class RestaurantCardComponent {
  // Topic 12: Parent to Child data exchange using @Input
  @Input() restaurant!: Restaurant;

  // Topic 12: Child to Parent data exchange using @Output
  @Output() viewDetails = new EventEmitter<number>();

  onCardClick() {
    this.viewDetails.emit(this.restaurant.id);
  }

  getCategoryEmoji(category: string): string {
    switch (category) {
      case 'BAKERY': return '🥐 Pekara';
      case 'VEGAN': return '🥗 Vegan';
      case 'MEALS': return '🍲 Restoran obroka';
      case 'MARKET': return '🍎 Prodavnica / Market';
      default: return '🍔 Hrana';
    }
  }
}
