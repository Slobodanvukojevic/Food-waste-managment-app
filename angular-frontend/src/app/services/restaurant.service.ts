import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

export interface Restaurant {
  id: number;
  name: string;
  address: string;
  latitude: number;
  longitude: number;
  category: 'BAKERY' | 'VEGAN' | 'MEALS' | 'MARKET';
  rating: number;
}

export interface SurpriseBag {
  id: number;
  restaurantId: number;
  name: string;
  description: string;
  originalPrice: number;
  discountedPrice: number;
  pickupStartTime: string;
  pickupEndTime: string;
  quantity: number;
}

@Injectable({
  providedIn: 'root'
})
export class RestaurantService {
  private apiUrl = 'http://localhost:8080/api'; // API Gateway route prefix

  constructor(private http: HttpClient) {
    this.initLocalStorageDb();
  }

  // Pre-seed local storage with sample data if empty for offline presentation
  private initLocalStorageDb() {
    if (!localStorage.getItem('restaurants')) {
      const defaultRestaurants: Restaurant[] = [
        { id: 1, name: 'Pekara Klas', address: 'Bulevar Kralja Aleksandra 44, Beograd', latitude: 44.8101, longitude: 20.4611, category: 'BAKERY', rating: 4.8 },
        { id: 2, name: 'Green Salad Oasis', address: 'Knez Mihailova 12, Beograd', latitude: 44.8161, longitude: 20.4601, category: 'VEGAN', rating: 4.5 },
        { id: 3, name: 'Tradicionalni Kuvar', address: 'Ruzveltova 18, Beograd', latitude: 44.8091, longitude: 20.4721, category: 'MEALS', rating: 4.2 },
        { id: 4, name: 'Supermarket Idea', address: 'Kralja Milana 3, Beograd', latitude: 44.8115, longitude: 20.4622, category: 'MARKET', rating: 4.0 }
      ];
      localStorage.setItem('restaurants', JSON.stringify(defaultRestaurants));
    }

    if (!localStorage.getItem('surpriseBags')) {
      const defaultBags: SurpriseBag[] = [
        {
          id: 101,
          restaurantId: 1,
          name: 'Mix Slatkih i Slanih Peciva',
          description: 'Ukusne sveže kifle, pite sa sirom, kroasani i štrudle preostale od današnje smene. Sve je zapakovano i spremno.',
          originalPrice: 900.0,
          discountedPrice: 300.0,
          pickupStartTime: '19:30',
          pickupEndTime: '21:00',
          quantity: 3
        },
        {
          id: 102,
          restaurantId: 1,
          name: 'Glavni Obrok Paket',
          description: 'Zdrav, kuvan obrok, salata i domaći hleb. Izuzetan kvalitet hrane po trećini regularne cene.',
          originalPrice: 1200.0,
          discountedPrice: 400.0,
          pickupStartTime: '20:00',
          pickupEndTime: '21:30',
          quantity: 2
        },
        {
          id: 103,
          restaurantId: 2,
          name: 'Raw-Vegan Energetski Paket',
          description: 'Tri presne hladno ceđene salate, chia puding i proteinski bar. Savršen hranljiv obrok za kraj dana.',
          originalPrice: 1500.0,
          discountedPrice: 500.0,
          pickupStartTime: '18:00',
          pickupEndTime: '19:30',
          quantity: 5
        },
        {
          id: 104,
          restaurantId: 3,
          name: 'Domaći Kuvar Paket',
          description: 'Glavno jelo (musaka ili pasulj sa kobasicom) uz sezonsku salatu i pogaču.',
          originalPrice: 1100.0,
          discountedPrice: 350.0,
          pickupStartTime: '19:00',
          pickupEndTime: '20:30',
          quantity: 4
        }
      ];
      localStorage.setItem('surpriseBags', JSON.stringify(defaultBags));
    }
  }

  // Get all restaurants locally (helper for offline sync and administration)
  getLocalRestaurants(): Restaurant[] {
    const list = localStorage.getItem('restaurants');
    return list ? JSON.parse(list) : [];
  }

  // Get nearby restaurants using query params (illustrates HttpClient options - topic 20)
  getNearbyRestaurants(lat: number, lng: number, radiusKm: number): Observable<Restaurant[]> {
    const params = new HttpParams()
      .set('latitude', lat.toString())
      .set('longitude', lng.toString())
      .set('radius', radiusKm.toString());

    return this.http.get<Restaurant[]>(`${this.apiUrl}/restaurants/nearby`, { params }).pipe(
      catchError(() => {
        // Safe demo fallback
        return of(this.getLocalRestaurants());
      })
    );
  }

  // Get surprise bags for a specific restaurant (topic 19)
  getSurpriseBags(restaurantId: number): Observable<SurpriseBag[]> {
    return this.http.get<SurpriseBag[]>(`${this.apiUrl}/surprise-bags/restaurant/${restaurantId}`).pipe(
      catchError(() => {
        const allBagsStr = localStorage.getItem('surpriseBags');
        const allBags: SurpriseBag[] = allBagsStr ? JSON.parse(allBagsStr) : [];
        const filtered = allBags.filter(b => b.restaurantId === restaurantId);
        return of(filtered);
      })
    );
  }

  // PARTNER: Manage surprise bags (CRUD)
  addSurpriseBag(bag: Omit<SurpriseBag, 'id'>): Observable<SurpriseBag> {
    const allBagsStr = localStorage.getItem('surpriseBags');
    const allBags: SurpriseBag[] = allBagsStr ? JSON.parse(allBagsStr) : [];
    const newBag: SurpriseBag = {
      ...bag,
      id: Math.floor(Math.random() * 100000) + 200
    };
    allBags.push(newBag);
    localStorage.setItem('surpriseBags', JSON.stringify(allBags));
    return of(newBag);
  }

  updateSurpriseBag(bag: SurpriseBag): Observable<SurpriseBag> {
    const allBagsStr = localStorage.getItem('surpriseBags');
    let allBags: SurpriseBag[] = allBagsStr ? JSON.parse(allBagsStr) : [];
    allBags = allBags.map(b => b.id === bag.id ? bag : b);
    localStorage.setItem('surpriseBags', JSON.stringify(allBags));
    return of(bag);
  }

  deleteSurpriseBag(id: number): Observable<boolean> {
    const allBagsStr = localStorage.getItem('surpriseBags');
    let allBags: SurpriseBag[] = allBagsStr ? JSON.parse(allBagsStr) : [];
    allBags = allBags.filter(b => b.id !== id);
    localStorage.setItem('surpriseBags', JSON.stringify(allBags));
    return of(true);
  }

  // ADMIN: Manage restaurants
  addRestaurant(restaurant: Omit<Restaurant, 'id'>): Observable<Restaurant> {
    const allRestaurants = this.getLocalRestaurants();
    const newRest: Restaurant = {
      ...restaurant,
      id: Math.floor(Math.random() * 10000) + 10,
      rating: 4.5
    };
    allRestaurants.push(newRest);
    localStorage.setItem('restaurants', JSON.stringify(allRestaurants));
    return of(newRest);
  }

  deleteRestaurant(id: number): Observable<boolean> {
    let allRestaurants = this.getLocalRestaurants();
    allRestaurants = allRestaurants.filter(r => r.id !== id);
    localStorage.setItem('restaurants', JSON.stringify(allRestaurants));
    return of(true);
  }
}
