import {Injectable, inject} from '@angular/core';
import {ActivatedRouteSnapshot, CanActivate, Router, RouterStateSnapshot} from '@angular/router';
import {HallmarkingService} from "./service/hallmarking.service";
import {serviceBaseURLs} from "../environments/environment";
import {APP_BROWSER_LOCATION} from "./shared/browser-location";

@Injectable({
    providedIn: 'root'
})
export class OrdersRedirectGuard implements CanActivate {
  private router = inject(Router);
  private hallmarkingService = inject(HallmarkingService);
  private browserLocation = inject(APP_BROWSER_LOCATION);


  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean {
    if (this.hallmarkingService.orderId) {
      this.browserLocation.href = `${serviceBaseURLs.order}orders/${this.hallmarkingService.orderId}/details`
    } else {
      this.browserLocation.href = `${serviceBaseURLs.order}orders`
    }
    return true;
  }
}
