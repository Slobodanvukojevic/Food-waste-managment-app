import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

export interface Order {
  id: number;
  userId: number;
  surpriseBagId: number;
  surpriseBagName?: string; // Enhanced client-side info
  restaurantName?: string; // Enhanced client-side info
  quantity: number;
  totalPrice: number;
  status: 'PENDING' | 'COMPLETED' | 'CANCELLED';
  pickupCode: string;
  orderTime: string;
  pickupTime?: string;
}

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private apiUrl = 'http://localhost:8080/api/orders';

  constructor(private http: HttpClient) {
    this.initLocalStorageDb();
  }

  // Pre-seed orders in localStorage for testing
  private initLocalStorageDb() {
    if (!localStorage.getItem('orders')) {
      const defaultOrders: Order[] = [
        {
          id: 501,
          userId: 1,
          surpriseBagId: 101,
          surpriseBagName: 'Mix Slatkih i Slanih Peciva',
          restaurantName: 'Pekara Klas',
          quantity: 1,
          totalPrice: 300,
          status: 'PENDING',
          pickupCode: 'XJ92FA',
          orderTime: new Date(Date.now() - 3600000 * 2).toISOString()
        },
        {
          id: 502,
          userId: 1,
          surpriseBagId: 103,
          surpriseBagName: 'Raw-Vegan Energetski Paket',
          restaurantName: 'Green Salad Oasis',
          quantity: 2,
          totalPrice: 1000,
          status: 'COMPLETED',
          pickupCode: 'CO782A',
          orderTime: new Date(Date.now() - 3600000 * 24 * 2).toISOString(),
          pickupTime: new Date(Date.now() - 3600000 * 24 * 2 + 1800000).toISOString()
        }
      ];
      localStorage.setItem('orders', JSON.stringify(defaultOrders));
    }
  }

  // Admin audit: Get all orders in system
  getAllOrders(): Observable<Order[]> {
    const ordersStr = localStorage.getItem('orders');
    const orders: Order[] = ordersStr ? JSON.parse(ordersStr) : [];
    return of(orders);
  }

  // Reserve a food package (topic 19)
  createOrder(userId: number, surpriseBagId: number, quantity: number, promoCode?: string): Observable<Order> {
    let params = new HttpParams()
      .set('userId', userId.toString())
      .set('surpriseBagId', surpriseBagId.toString())
      .set('quantity', quantity.toString());
      
    if (promoCode) {
      params = params.set('promoCode', promoCode);
    }

    return this.http.post<Order>(`${this.apiUrl}`, null, { params }).pipe(
      catchError(() => {
        // Safe local backup
        const ordersStr = localStorage.getItem('orders');
        const orders: Order[] = ordersStr ? JSON.parse(ordersStr) : [];
        
        // Find bag name and restaurant name for beauty
        const bagsStr = localStorage.getItem('surpriseBags');
        const bags = bagsStr ? JSON.parse(bagsStr) : [];
        const bag = bags.find((b: any) => b.id === surpriseBagId);
        
        const restsStr = localStorage.getItem('restaurants');
        const rests = restsStr ? JSON.parse(restsStr) : [];
        const rest = bag ? rests.find((r: any) => r.id === bag.restaurantId) : null;

        const price = bag ? bag.discountedPrice * quantity : 400 * quantity;
        const discount = promoCode === 'WELCOMESM' ? 150 : 0;
        const finalPrice = Math.max(0, price - discount);

        const newOrder: Order = {
          id: Math.floor(Math.random() * 10000) + 1000,
          userId,
          surpriseBagId,
          surpriseBagName: bag ? bag.name : 'Surprise Bag',
          restaurantName: rest ? rest.name : 'Partner Restoran',
          quantity,
          totalPrice: finalPrice,
          status: 'PENDING',
          pickupCode: Math.random().toString(36).substring(2, 8).toUpperCase(),
          orderTime: new Date().toISOString()
        };

        orders.unshift(newOrder);
        localStorage.setItem('orders', JSON.stringify(orders));

        // Deduct quantity from surpriseBags in local storage
        if (bag) {
          bag.quantity = Math.max(0, bag.quantity - quantity);
          localStorage.setItem('surpriseBags', JSON.stringify(bags));
        }

        return of(newOrder);
      })
    );
  }

  // Get reservation history for user (topic 19)
  getOrdersByUser(userId: number): Observable<Order[]> {
    return this.http.get<Order[]>(`${this.apiUrl}/user/${userId}`).pipe(
      catchError(() => {
        const ordersStr = localStorage.getItem('orders');
        const orders: Order[] = ordersStr ? JSON.parse(ordersStr) : [];
        const filtered = orders.filter(o => o.userId === userId);
        return of(filtered);
      })
    );
  }

  // Confirm code for pick up (Partners / Restaurants can verify and complete order)
  pickupOrder(pickupCode: string): Observable<any> {
    const params = new HttpParams().set('pickupCode', pickupCode);
    return this.http.post<any>(`${this.apiUrl}/pickup`, null, { params }).pipe(
      catchError(() => {
        // Offline / local verification logic
        const codeClean = pickupCode.trim().toUpperCase();
        const ordersStr = localStorage.getItem('orders');
        const orders: Order[] = ordersStr ? JSON.parse(ordersStr) : [];
        
        const index = orders.findIndex(o => o.pickupCode === codeClean);
        if (index === -1) {
          throw { status: 404, error: { message: 'Kod rezervacije nije pronađen u sistemu!' } };
        }

        if (orders[index].status === 'COMPLETED') {
          throw { status: 400, error: { message: 'Ovaj kod je već iskorišćen i verifikovan!' } };
        }

        if (orders[index].status === 'CANCELLED') {
          throw { status: 400, error: { message: 'Ova rezervacija je otkazana!' } };
        }

        orders[index].status = 'COMPLETED';
        orders[index].pickupTime = new Date().toISOString();
        localStorage.setItem('orders', JSON.stringify(orders));

        // Update ecological statistics in local session
        try {
          const userStr = localStorage.getItem('user');
          if (userStr) {
            const user = JSON.parse(userStr);
            // If the verified order matches the current user or generally for demo, we can grant points!
          }
        } catch (e) {}

        return of({ message: 'Uspešno verifikovano!', order: orders[index] });
      })
    );
  }
}
