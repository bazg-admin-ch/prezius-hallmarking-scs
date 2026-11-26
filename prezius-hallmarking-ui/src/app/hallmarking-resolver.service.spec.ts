import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ActivatedRouteSnapshot } from '@angular/router';
import { of } from 'rxjs';
import { HallmarkingResolverService } from './hallmarking-resolver.service';
import { HallmarkingService } from './service/hallmarking.service';
import { OrderService, OrderReferenceDto } from './order.service';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { mockAuthorizationService } from './test/service-mocks';
import { PositionListItem } from './models/PositionListItem';

describe('HallmarkingResolverService', () => {
  let resolver: HallmarkingResolverService;
  let mockHallmarkingService: any;
  let mockOrderService: any;

  const mockOrderReference: OrderReferenceDto = {
    orderId: 'order-uuid-1',
    orderBusinessId: '123456-PMHM-01-000001/1'
  };

  const mockPositionList: PositionListItem[] = [
    { id: 'pos-1', positionNumber: 1 } as any
  ];

  beforeEach(() => {
    mockHallmarkingService = {
      orderId: null,
      orderBusinessId: null,
      fetchPositionList: jest.fn().mockReturnValue(of(mockPositionList)),
      positionList$: of([]),
      positionDetails$: of(null),
      positionDetails: { value: null, next: jest.fn() },
      hasCreateHallmarkingRole: false,
      hasUpdateHallmarkingRole: false,
      hasDeleteHallmarkingRole: false,
    };

    mockOrderService = {
      fetchOrderReference: jest.fn().mockReturnValue(of(mockOrderReference))
    };

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        HallmarkingResolverService,
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: HallmarkingService, useValue: mockHallmarkingService },
        { provide: OrderService, useValue: mockOrderService }
      ]
    });

    resolver = TestBed.inject(HallmarkingResolverService);
  });

  it('should be created', () => {
    expect(resolver).toBeTruthy();
  });

  it('resolve calls orderService.fetchOrderReference with order-business-id query param', done => {
    const route = { queryParams: { 'order-business-id': '123456-PMHM-01-000001/1' } } as any as ActivatedRouteSnapshot;
    resolver.resolve(route).subscribe(() => {
      expect(mockOrderService.fetchOrderReference).toHaveBeenCalledWith('123456-PMHM-01-000001/1');
      done();
    });
  });

  it('resolve calls orderService.fetchOrderReference with order-id when order-business-id is absent', done => {
    const route = { queryParams: { 'order-id': 'order-uuid-1' } } as any as ActivatedRouteSnapshot;
    resolver.resolve(route).subscribe(() => {
      expect(mockOrderService.fetchOrderReference).toHaveBeenCalledWith('order-uuid-1');
      done();
    });
  });

  it('resolve sets hallmarkingService.orderId from response', done => {
    const route = { queryParams: { 'order-business-id': '123456-PMHM-01-000001/1' } } as any as ActivatedRouteSnapshot;
    resolver.resolve(route).subscribe(() => {
      expect(mockHallmarkingService.orderId).toBe('order-uuid-1');
      done();
    });
  });

  it('resolve sets hallmarkingService.orderBusinessId from response', done => {
    const route = { queryParams: { 'order-business-id': '123456-PMHM-01-000001/1' } } as any as ActivatedRouteSnapshot;
    resolver.resolve(route).subscribe(() => {
      expect(mockHallmarkingService.orderBusinessId).toBe('123456-PMHM-01-000001/1');
      done();
    });
  });

  it('resolve calls hallmarkingService.fetchPositionList after setting orderId', done => {
    const route = { queryParams: { 'order-business-id': '123456-PMHM-01-000001/1' } } as any as ActivatedRouteSnapshot;
    resolver.resolve(route).subscribe(() => {
      expect(mockHallmarkingService.fetchPositionList).toHaveBeenCalled();
      done();
    });
  });

  it('resolve returns the position list from fetchPositionList', done => {
    const route = { queryParams: { 'order-business-id': '123456-PMHM-01-000001/1' } } as any as ActivatedRouteSnapshot;
    resolver.resolve(route).subscribe(result => {
      expect(result).toEqual(mockPositionList);
      done();
    });
  });

  it('resolve uses order-business-id over order-id when both are present', done => {
    const route = { queryParams: { 'order-business-id': 'biz-id', 'order-id': 'order-id' } } as any as ActivatedRouteSnapshot;
    resolver.resolve(route).subscribe(() => {
      expect(mockOrderService.fetchOrderReference).toHaveBeenCalledWith('biz-id');
      done();
    });
  });
});
