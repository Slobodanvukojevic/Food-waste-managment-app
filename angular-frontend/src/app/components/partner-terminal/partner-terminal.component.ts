import { Component, OnInit } from '@angular/core';
import { OrderService, Order } from '../../services/order.service';

@Component({
  selector: 'app-partner-terminal',
  templateUrl: './partner-terminal.component.html',
  styleUrls: []
})
export class PartnerTerminalComponent implements OnInit {
  pickupCode = '';
  loading = false;
  successMessage = '';
  errorMessage = '';
  
  verifiedOrder: Order | null = null;
  recentCollections: Order[] = [];

  constructor(private orderService: OrderService) {}

  ngOnInit(): void {
    this.loadRecentCollections();
  }

  loadRecentCollections() {
    this.orderService.getAllOrders().subscribe(list => {
      // Show completed pickups for restaurant (Pekara Klas for demo)
      this.recentCollections = list
        .filter(o => o.status === 'COMPLETED')
        .slice(0, 5); // Limit to top 5
    });
  }

  onVerifyCode() {
    this.successMessage = '';
    this.errorMessage = '';
    this.verifiedOrder = null;

    if (!this.pickupCode.trim()) {
      this.errorMessage = 'Molimo unesite kod za preuzimanje!';
      return;
    }

    this.loading = true;
    
    // Call verification service
    this.orderService.pickupOrder(this.pickupCode).subscribe({
      next: res => {
        this.loading = false;
        this.successMessage = `Uspešno verifikovano! Korisnik može preuzeti paket: "${res.order.surpriseBagName}"`;
        this.verifiedOrder = res.order;
        this.pickupCode = '';
        this.loadRecentCollections();
      },
      error: err => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Kod nije ispravan ili je već iskorišćen.';
      }
    });
  }
}
