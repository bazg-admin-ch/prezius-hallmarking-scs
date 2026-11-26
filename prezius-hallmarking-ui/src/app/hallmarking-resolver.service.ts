import { Injectable, inject } from '@angular/core';
import { ActivatedRouteSnapshot, Resolve } from '@angular/router';
import { Observable, switchMap } from 'rxjs';
import { HallmarkingService } from './service/hallmarking.service';
import { PositionListItem } from './models/PositionListItem';
import { OrderService, OrderReferenceDto } from './order.service';

@Injectable({
  providedIn: 'root'
})
export class HallmarkingResolverService implements Resolve<PositionListItem[]> {
  private readonly hallmarkingService = inject(HallmarkingService);
  private readonly orderService = inject(OrderService);


  resolve(route: ActivatedRouteSnapshot): Observable<PositionListItem[]> {
    return this.orderService.fetchOrderReference(route.queryParams['order-business-id'] || route.queryParams['order-id']).pipe(
      switchMap((orderReferenceDto: OrderReferenceDto) => {
        this.hallmarkingService.orderId = orderReferenceDto.orderId;
        this.hallmarkingService.orderBusinessId = orderReferenceDto.orderBusinessId;
        return this.hallmarkingService.fetchPositionList();
      }));
  }
}
