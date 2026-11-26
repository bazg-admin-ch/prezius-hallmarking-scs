import {inject, TestBed} from '@angular/core/testing';
import {HttpClientTestingModule, HttpTestingController} from '@angular/common/http/testing';
import {appEnvironment} from '../../environments/environment';
import {HallmarkingService} from './hallmarking.service';
import {QdAuthorizationService} from '@quadrel-enterprise-ui/auth';
import {mockAuthorizationService} from '../test/service-mocks';
import {HallmarkingUpdate} from '../models/HallmarkingUpdate';
import {HallmarkingFormData} from '../models/HallmarkingFormData';
import {v4 as uuidv4} from 'uuid';

describe('HallmarkingService', (): void => {
  let serviceUnderTest: HallmarkingService;
  let httpTestingController: HttpTestingController;

  beforeEach((): void => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        HallmarkingService,
        {provide: QdAuthorizationService, useValue: mockAuthorizationService},
      ]
    })
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  beforeEach(inject([HallmarkingService], (invoiceService: HallmarkingService): void => {
    serviceUnderTest = invoiceService;
  }));

  it('when called setPositionHallmarkingDone() then call correct endpoint and return response', done => {
    const positionId = '760ac4b6-071d-453e-9973-eebb73cbc72e';
    serviceUnderTest.setPositionHallmarkingDone(positionId).subscribe(() => {
      done();
    });

    const request = httpTestingController.expectOne(
      `${appEnvironment.BACKEND_SERVICE_API}api/ui/positions/${positionId}/done`);
    expect(request.request.method).toBe('PUT');
    request.flush({});
    httpTestingController.verify();
  });

  it('should call PUT and then GET in updateAndReloadHallmarking', done => {
    const hallmarkingId = uuidv4();
    const updateData: HallmarkingUpdate = {
      hallmarkingType: 'SINGLE_SWISS',
      hallmarkingMethod: 'LASER',
      hallmarkingToolReference: 'toolReference'
    } as any;
    serviceUnderTest.positionDetails.next({hallmarkings: [{id: hallmarkingId}]} as any)

    const mockResponse: HallmarkingFormData = {
      id: 'd0a38069-1e17-4429-b751-77ee66fc06ab',
      hallmarkingType: 'SINGLE_SWISS',
      hallmarkingMethod: 'BOTH',
      hallmarkingToolReference: 'toolReference',
      positionId: '7f9d1751-71e5-4aa2-bb08-a1cbbe8bb90'
    } as any;

    serviceUnderTest.updateHallmarking(hallmarkingId, updateData).subscribe(data => {
      expect(data).toEqual(mockResponse);
      done();
    });

    // Expect PUT request
    const putReq = httpTestingController.expectOne(`${appEnvironment.BACKEND_SERVICE_API}api/ui/hallmarkings/${encodeURIComponent(hallmarkingId)}`);
    expect(putReq.request.method).toBe('PUT');
    expect(putReq.request.body).toEqual(updateData);
    putReq.flush(null, {status: 204, statusText: 'No Content'});

    // Expect GET request after PUT
    const getReq = httpTestingController.expectOne(`${appEnvironment.BACKEND_SERVICE_API}api/ui/hallmarkings/${encodeURIComponent(hallmarkingId)}`);
    expect(getReq.request.method).toBe('GET');
    getReq.flush(mockResponse);
  });

  it('fetchPositionList returns undefined when orderId is null', () => {
    serviceUnderTest.orderId = null;
    const result = serviceUnderTest.fetchPositionList();
    expect(result).toBeUndefined();
  });

  it('fetchPositionList makes GET request with orderId and updates positionList', done => {
    serviceUnderTest.orderId = 'test-order-id';
    const mockList = [{ id: 'pos-1', positionNumber: 1 }] as any;
    serviceUnderTest.fetchPositionList().subscribe(() => {
      expect(serviceUnderTest.positionList.value).toEqual(mockList);
      done();
    });
    const request = httpTestingController.expectOne(
      `${appEnvironment.BACKEND_SERVICE_API}api/ui/positions?orderId=${encodeURIComponent('test-order-id')}`
    );
    expect(request.request.method).toBe('GET');
    request.flush(mockList);
    httpTestingController.verify();
  });

  it('fetchPositionDetails makes GET to correct URL and updates positionDetails', done => {
    const positionId = 'pos-abc-123';
    const mockDetails = { id: positionId, positionNumber: 1, hallmarkings: [] } as any;
    serviceUnderTest.fetchPositionDetails(positionId).subscribe(() => {
      expect(serviceUnderTest.positionDetails.value).toEqual(mockDetails);
      done();
    });
    const request = httpTestingController.expectOne(
      `${appEnvironment.BACKEND_SERVICE_API}api/ui/positions/${encodeURIComponent(positionId)}`
    );
    expect(request.request.method).toBe('GET');
    request.flush(mockDetails);
    httpTestingController.verify();
  });

  it('getHallmarking makes GET and updates positionDetails hallmarkings', done => {
    const hallmarkingId = uuidv4();
    const existing = { id: hallmarkingId, hallmarkingType: 'SINGLE_SWISS' } as any;
    serviceUnderTest.positionDetails.next({ hallmarkings: [existing] } as any);
    const updated = { id: hallmarkingId, hallmarkingType: 'DOUBLE' } as any;
    serviceUnderTest.getHallmarking(hallmarkingId).subscribe(() => {
      expect(serviceUnderTest.positionDetails.value.hallmarkings[0]).toEqual(updated);
      done();
    });
    const request = httpTestingController.expectOne(
      `${appEnvironment.BACKEND_SERVICE_API}api/ui/hallmarkings/${encodeURIComponent(hallmarkingId)}`
    );
    expect(request.request.method).toBe('GET');
    request.flush(updated);
    httpTestingController.verify();
  });

  it('createHallmarking makes POST and adds hallmarking to positionDetails', done => {
    serviceUnderTest.positionDetails.next({ hallmarkings: [] } as any);
    const creation = { positionId: 'pos-1', hallmarkingType: 'SINGLE_SWISS', hallmarkingMethod: 'LASER', hallmarkingToolReference: 'ref' } as any;
    const created = { id: 'new-h1', hallmarkingType: 'SINGLE_SWISS', hallmarkingMethod: 'LASER', hallmarkingToolReference: 'ref' } as any;
    serviceUnderTest.createHallmarking(creation).subscribe(() => {
      expect(serviceUnderTest.positionDetails.value.hallmarkings).toContainEqual(created);
      done();
    });
    const request = httpTestingController.expectOne(
      `${appEnvironment.BACKEND_SERVICE_API}api/ui/hallmarkings`
    );
    expect(request.request.method).toBe('POST');
    request.flush(created);
    httpTestingController.verify();
  });

  it('deleteHallmarking makes DELETE and removes hallmarking from positionDetails', done => {
    const hallmarkingId = uuidv4();
    serviceUnderTest.positionDetails.next({ hallmarkings: [{ id: hallmarkingId }] } as any);
    serviceUnderTest.deleteHallmarking(hallmarkingId).subscribe(() => {
      expect(serviceUnderTest.positionDetails.value.hallmarkings).toHaveLength(0);
      done();
    });
    const request = httpTestingController.expectOne(
      `${appEnvironment.BACKEND_SERVICE_API}api/ui/hallmarkings/${encodeURIComponent(hallmarkingId)}`
    );
    expect(request.request.method).toBe('DELETE');
    request.flush({});
    httpTestingController.verify();
  });

  it('hasCreateHallmarkingRole returns false by default', () => {
    expect(serviceUnderTest.hasCreateHallmarkingRole).toBe(false);
  });

  it('hasUpdateHallmarkingRole returns false by default', () => {
    expect(serviceUnderTest.hasUpdateHallmarkingRole).toBe(false);
  });

  it('hasDeleteHallmarkingRole returns false by default', () => {
    expect(serviceUnderTest.hasDeleteHallmarkingRole).toBe(false);
  });

  it('positionList$ returns observable from BehaviorSubject', done => {
    const mockList = [{ id: 'p1' }] as any;
    serviceUnderTest.positionList.next(mockList);
    serviceUnderTest.positionList$.subscribe(list => {
      expect(list).toEqual(mockList);
      done();
    });
  });

  it('positionDetails$ returns observable from BehaviorSubject', done => {
    const mockDetails = { id: 'pd1', hallmarkings: [] } as any;
    serviceUnderTest.positionDetails.next(mockDetails);
    serviceUnderTest.positionDetails$.subscribe(details => {
      expect(details).toEqual(mockDetails);
      done();
    });
  });
});
