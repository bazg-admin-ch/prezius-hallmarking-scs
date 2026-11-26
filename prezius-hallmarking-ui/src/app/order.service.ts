import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { appEnvironment } from '../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private readonly httpClient = inject(HttpClient);


  fetchOrderReference(orderIdOrOrderBusinessId: string): Observable<OrderReferenceDto> {
    return this.httpClient.get<OrderReferenceDto>(`${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/${encodeURIComponent(orderIdOrOrderBusinessId)}/orderReference`);
  }
}

export interface OrderReferenceDto {
  orderId: string;
  orderBusinessId: string;
}


