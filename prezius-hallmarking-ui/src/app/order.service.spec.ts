import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { OrderService, OrderReferenceDto } from './order.service';
import { appEnvironment } from '../environments/environment';

describe('OrderService', () => {
  let service: OrderService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [OrderService]
    });

    service = TestBed.inject(OrderService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('fetchOrderReference makes GET to correct URL with encoded parameter', done => {
    const orderBusinessId = '123456-PMHM-01-000001/1';
    const mockResponse: OrderReferenceDto = { orderId: 'order-uuid', orderBusinessId };

    service.fetchOrderReference(orderBusinessId).subscribe(result => {
      expect(result).toEqual(mockResponse);
      done();
    });

    const request = httpTestingController.expectOne(
      `${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/${encodeURIComponent(orderBusinessId)}/orderReference`
    );
    expect(request.request.method).toBe('GET');
    request.flush(mockResponse);
  });

  it('fetchOrderReference encodes special characters in parameter', done => {
    const orderId = 'order/with/slashes';

    service.fetchOrderReference(orderId).subscribe(() => done());

    const request = httpTestingController.expectOne(
      `${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/${encodeURIComponent(orderId)}/orderReference`
    );
    expect(request.request.url).toContain(encodeURIComponent(orderId));
    request.flush({ orderId: 'order-1', orderBusinessId: 'biz-1' });
  });

  it('fetchOrderReference returns observable with OrderReferenceDto', done => {
    const mockDto: OrderReferenceDto = { orderId: 'order-abc', orderBusinessId: '999999-PMHM-02-000002/2' };

    service.fetchOrderReference('999999-PMHM-02-000002/2').subscribe(result => {
      expect(result.orderId).toBe('order-abc');
      expect(result.orderBusinessId).toBe('999999-PMHM-02-000002/2');
      done();
    });

    const request = httpTestingController.expectOne(
      `${appEnvironment.BACKEND_SERVICE_API}api/ui/orders/${encodeURIComponent('999999-PMHM-02-000002/2')}/orderReference`
    );
    request.flush(mockDto);
  });
});
