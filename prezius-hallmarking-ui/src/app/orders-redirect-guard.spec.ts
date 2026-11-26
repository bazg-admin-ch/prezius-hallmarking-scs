import { TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { OrdersRedirectGuard } from './orders-redirect-guard';
import { HallmarkingService } from './service/hallmarking.service';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { mockAuthorizationService } from './test/service-mocks';
import { serviceBaseURLs } from '../environments/environment';
import { APP_BROWSER_LOCATION } from './shared/browser-location';
import { HttpClientTestingModule } from '@angular/common/http/testing';

describe('OrdersRedirectGuard', () => {
  let guard: OrdersRedirectGuard;
  let browserLocation: { href: string };
  let mockHallmarkingService: any;

  beforeEach(() => {
    mockHallmarkingService = {
      orderId: null,
      orderBusinessId: null,
      positionList$: { subscribe: jest.fn() },
      positionDetails$: { subscribe: jest.fn() },
      positionDetails: { value: null },
      hasCreateHallmarkingRole: false,
      hasUpdateHallmarkingRole: false,
      hasDeleteHallmarkingRole: false,
    };

    browserLocation = { href: '' };

    TestBed.configureTestingModule({
      imports: [RouterTestingModule, HttpClientTestingModule],
      providers: [
        OrdersRedirectGuard,
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: HallmarkingService, useValue: mockHallmarkingService },
        { provide: APP_BROWSER_LOCATION, useValue: browserLocation }
      ]
    });

    guard = TestBed.inject(OrdersRedirectGuard);
  });

  it('should be created', () => {
    expect(guard).toBeTruthy();
  });

  it('canActivate always returns true', () => {
    const route = {} as ActivatedRouteSnapshot;
    const state = {} as RouterStateSnapshot;
    const result = guard.canActivate(route, state);
    expect(result).toBe(true);
  });

  it('canActivate sets window.location.href to order details URL when orderId is present', () => {
    mockHallmarkingService.orderId = 'order-uuid-123';
    const route = {} as ActivatedRouteSnapshot;
    const state = {} as RouterStateSnapshot;
    guard.canActivate(route, state);
    expect(browserLocation.href).toBe(`${serviceBaseURLs.order}orders/order-uuid-123/details`);
  });

  it('canActivate sets window.location.href to orders list URL when orderId is absent', () => {
    mockHallmarkingService.orderId = null;
    const route = {} as ActivatedRouteSnapshot;
    const state = {} as RouterStateSnapshot;
    guard.canActivate(route, state);
    expect(browserLocation.href).toBe(`${serviceBaseURLs.order}orders`);
  });

  it('canActivate sets correct orders URL format for order details', () => {
    mockHallmarkingService.orderId = 'some-order-id';
    const route = {} as ActivatedRouteSnapshot;
    const state = {} as RouterStateSnapshot;
    guard.canActivate(route, state);
    expect(browserLocation.href).toContain('orders/some-order-id/details');
  });
});
