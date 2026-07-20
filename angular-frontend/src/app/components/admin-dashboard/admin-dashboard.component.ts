import { Component, OnInit } from '@angular/core';
import { OrderService, Order } from '../../services/order.service';
import { RestaurantService } from '../../services/restaurant.service';

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrls: []
})
export class AdminDashboardComponent implements OnInit {
  orders: Order[] = [];
  restaurantsCount = 0;
  bagsCount = 0;
  loading = false;

  // Global metrics for display
  totalMealsSaved = 1482;
  totalCo2Saved = 3705.4;
  totalUsers = 312;
  
  // Table filters
  selectedStatus = 'ALL';
  filteredOrders: Order[] = [];

  constructor(
    private orderService: OrderService,
    private restaurantService: RestaurantService
  ) {}

  ngOnInit(): void {
    this.loadStats();
    this.loadGlobalOrders();
  }

  loadStats() {
    this.restaurantsCount = this.restaurantService.getLocalRestaurants().length;
    
    // Count active bags
    const bagsStr = localStorage.getItem('surpriseBags');
    if (bagsStr) {
      const bags = JSON.parse(bagsStr);
      this.bagsCount = bags.reduce((acc: number, b: any) => acc + b.quantity, 0);
    }
  }

  loadGlobalOrders() {
    this.loading = true;
    this.orderService.getAllOrders().subscribe({
      next: data => {
        this.orders = data;
        this.applyFilter();
        this.loading = false;
      },
      error: err => {
        console.error(err);
        this.loading = false;
      }
    });
  }

  applyFilter() {
    if (this.selectedStatus === 'ALL') {
      this.filteredOrders = [...this.orders];
    } else {
      this.filteredOrders = this.orders.filter(o => o.status === this.selectedStatus);
    }
  }

  updateOrderStatus(orderId: number, newStatus: 'PENDING' | 'COMPLETED' | 'CANCELLED') {
    const ordersStr = localStorage.getItem('orders');
    if (ordersStr) {
      let ordersList: Order[] = JSON.parse(ordersStr);
      ordersList = ordersList.map(o => {
        if (o.id === orderId) {
          o.status = newStatus;
          if (newStatus === 'COMPLETED' && !o.pickupTime) {
            o.pickupTime = new Date().toISOString();
          }
        }
        return o;
      });
      localStorage.setItem('orders', JSON.stringify(ordersList));
      this.loadGlobalOrders();
    }
  }
}
