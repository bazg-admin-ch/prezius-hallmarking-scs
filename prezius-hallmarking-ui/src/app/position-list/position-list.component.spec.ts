import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientModule } from '@angular/common/http';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { TranslateService } from '@ngx-translate/core';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import {PositionListComponent} from './position-list.component';

import { firstValueFrom, BehaviorSubject, Subject} from "rxjs";
import { FakeTranslateLoader, mockAuthorizationService } from '../test/service-mocks';
import { RouterTestingModule} from "@angular/router/testing";
import { ActivatedRoute, Params } from '@angular/router';
import { HallmarkingService } from '../service/hallmarking.service';
import { QdDialogService } from '@quadrel-enterprise-ui/framework';
import { PositionListItem } from '../models/PositionListItem';
import { PositionDetails } from '../models/PositionDetails';
import { GoodsType } from '../enums/GoodsType';
import { HallmarkingType } from '../enums/HallmarkingType';
import { PositionDetailsComponent } from '../position-details/position-details.component';
import { QrScanDialogComponent } from '../qr-scan-dialog/qr-scan-dialog.component';
import { Router } from '@angular/router';

describe('PositionListComponent', (): void => {
  let component: PositionListComponent;
  let fixture: ComponentFixture<PositionListComponent>;

  beforeEach(async (): Promise<void> => {
    await TestBed.configureTestingModule({
      declarations: [PositionListComponent],
      imports: [
        HttpClientModule,
        RouterTestingModule,
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader }
        })
      ],
      providers: [{ provide: QdAuthorizationService, useValue: mockAuthorizationService }],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
  });

  beforeEach((): void => {
    fixture = TestBed.createComponent(PositionListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('pageConfig$ title is correct', async (): Promise<void> => {
    const config = await firstValueFrom(component.pageConfig$);
    expect(config.title.i18n).toBe('i18n.prezius.hallmarking.positionList.title');
  });

  it('sectionConfig title is correct', (): void => {
    expect(component.sectionConfig.title.i18n).toBe('i18n.prezius.hallmarking.positionList.table.title')
  });
});

describe('PositionListComponent (with mocks)', () => {
  let component: PositionListComponent;
  let fixture: ComponentFixture<PositionListComponent>;
  let mockHallmarkingService: any;
  let mockDialogService: any;
  let closedSubject: Subject<any>;
  let positionListSubject: BehaviorSubject<PositionListItem[]>;

  const mockPositionDetails: Partial<PositionDetails> = {
    id: 'pos-1', positionNumber: 1, hallmarkings: []
  };

  const mockPositionListItems: PositionListItem[] = [
    {
      id: 'pos-1', positionNumber: 1, goodsType: GoodsType.JEWELRY, batchCount: 2, pieceCount: 5,
      hallmarkingType: HallmarkingType.SINGLE_SWISS, hallmarkingDone: false,
      hasSilver: true, hasGold: true, hasPlatinum: false, hasPalladium: false,
      singleMechanicalHallmarkingCount: 1, doubleMechanicalHallmarkingCount: 0,
      singleLaserHallmarkingCount: 2, doubleLaserHallmarkingCount: 1, hallmarkable: true
    }
  ];

  beforeEach(async () => {
    positionListSubject = new BehaviorSubject<PositionListItem[]>([]);
    closedSubject = new Subject<any>();

    mockHallmarkingService = {
      orderBusinessId: '123456-PMHM-01-000001/1',
      orderId: 'order-1',
      positionList$: positionListSubject.asObservable(),
      positionDetails$: new BehaviorSubject<any>(null).asObservable(),
      positionDetails: new BehaviorSubject<any>(null),
      hasCreateHallmarkingRole: false,
      hasUpdateHallmarkingRole: false,
      hasDeleteHallmarkingRole: false,
      fetchPositionList: jest.fn().mockReturnValue(new BehaviorSubject([]).asObservable()),
      fetchPositionDetails: jest.fn().mockReturnValue(new BehaviorSubject(mockPositionDetails).asObservable()),
    };

    mockDialogService = {
      open: jest.fn().mockImplementation(() => ({ closed: closedSubject.asObservable() }))
    };

    await TestBed.configureTestingModule({
      declarations: [PositionListComponent],
      imports: [
        HttpClientModule,
        RouterTestingModule,
        TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })
      ],
      providers: [
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: HallmarkingService, useValue: mockHallmarkingService },
        { provide: QdDialogService, useValue: mockDialogService }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PositionListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('positionListTableConfig has 9 columns', () => {
    expect(component.positionListTableConfig.columns).toHaveLength(9);
  });

  it('positionListTableConfig mainColumn is goodsType', () => {
    expect(component.positionListTableConfig.mainColumn).toBe('goodsType');
  });

  it('positionListTableConfig secondaryActions has 1 action of type edit', () => {
    expect(component.positionListTableConfig.secondaryActions).toHaveLength(1);
    expect(component.positionListTableConfig.secondaryActions[0].type).toBe('edit');
  });

  it('sectionConfig has qrScan action', () => {
    const qrScanAction = component.sectionConfig.actions!.find(a => a.type === 'qrScan');
    expect(qrScanAction).toBeDefined();
  });

  it('openQrScanModal calls dialogService.open with QrScanDialogComponent', () => {
    component.openQrScanModal();
    expect(mockDialogService.open).toHaveBeenCalledWith(QrScanDialogComponent, expect.any(Object));
  });

  it('openQrScanModal returns early when dialog result is null', () => {
    const routerSpy = jest.spyOn(TestBed.inject(Router), 'navigate');
    component.openQrScanModal();
    closedSubject.next(null);
    expect(routerSpy).not.toHaveBeenCalled();
  });

  it('openQrScanModal returns early when dialog result is a string', () => {
    const routerSpy = jest.spyOn(TestBed.inject(Router), 'navigate');
    component.openQrScanModal();
    closedSubject.next('cancelled');
    expect(routerSpy).not.toHaveBeenCalled();
  });

  it('openQrScanModal navigates when orderBusinessId differs', () => {
    const routerSpy = jest.spyOn(TestBed.inject(Router), 'navigate');
    component.openQrScanModal();
    closedSubject.next({ orderBusinessId: 'different-order-id', positionNumber: '2' });
    expect(routerSpy).toHaveBeenCalledWith(
      ['views/hallmarkings'],
      { queryParams: { 'order-business-id': 'different-order-id', pos: '2' } }
    );
  });

  it('openQrScanModal opens position modal when orderBusinessId matches and position is found', () => {
    component['resolvedPositionList'] = mockPositionListItems;
    component.openQrScanModal();
    closedSubject.next({ orderBusinessId: '123456-PMHM-01-000001/1', positionNumber: '1' });
    expect(mockHallmarkingService.fetchPositionDetails).toHaveBeenCalledWith('pos-1');
  });

  it('openQrScanModal does nothing when orderBusinessId matches but position not found', () => {
    component['resolvedPositionList'] = mockPositionListItems;
    component.openQrScanModal();
    closedSubject.next({ orderBusinessId: '123456-PMHM-01-000001/1', positionNumber: '99' });
    expect(mockHallmarkingService.fetchPositionDetails).not.toHaveBeenCalled();
  });

  it('openPositionDetailsModal calls hallmarkingService.fetchPositionDetails', () => {
    component.openPositionDetailsModal('pos-1');
    expect(mockHallmarkingService.fetchPositionDetails).toHaveBeenCalledWith('pos-1');
  });

  it('openPositionDetailsModal calls dialogService.open with PositionDetailsComponent', () => {
    component.openPositionDetailsModal('pos-1');
    expect(mockDialogService.open).toHaveBeenCalledWith(PositionDetailsComponent, expect.any(Object));
  });

  it('openPositionDetailsModal dialog title includes position number', () => {
    component.openPositionDetailsModal('pos-1');
    const openCall = mockDialogService.open.mock.calls[0];
    expect(openCall[1].title.i18n).toContain('1');
  });

  it('openPositionDetailsModal fetches position list when dialog closes', () => {
    component.openPositionDetailsModal('pos-1');
    const openCall = mockDialogService.open.mock.calls[0];
    expect(openCall[0]).toBe(PositionDetailsComponent);
    closedSubject.next(undefined);
    expect(mockHallmarkingService.fetchPositionList).toHaveBeenCalled();
  });

  it('ngOnInit subscribes to positionList$ and updates resolvedPositionList', () => {
    positionListSubject.next(mockPositionListItems);
    expect(component['resolvedPositionList']).toEqual(mockPositionListItems);
  });

  it('positionListTableData maps position items to correct format', async () => {
    positionListSubject.next(mockPositionListItems);
    const data = await firstValueFrom(component.positionListTableData);
    expect(data[0].id).toBe('pos-1');
    expect(data[0].positionNumber).toBe(1);
    expect(data[0].batchCount).toBe(2);
    expect(data[0].pieceCount).toBe(5);
    expect(data[0].hallmarkingDone).toBe(false);
    expect(data[0].hallmarkable).toBe(true);
  });

  it('getFormattedMetals returns Au and Ag for hasGold and hasSilver', async () => {
    positionListSubject.next(mockPositionListItems);
    const data = await firstValueFrom(component.positionListTableData);
    expect(data[0].metals).toBe('Au, Ag');
  });

  it('getFormattedMetals returns Pt and Pd for hasPlatinum and hasPalladium', async () => {
    positionListSubject.next([{
      ...mockPositionListItems[0],
      hasSilver: false, hasGold: false, hasPlatinum: true, hasPalladium: true
    }]);
    const data = await firstValueFrom(component.positionListTableData);
    expect(data[0].metals).toBe('Pt, Pd');
  });

  it('getFormattedMetals returns empty string when no metals', async () => {
    positionListSubject.next([{
      ...mockPositionListItems[0],
      hasSilver: false, hasGold: false, hasPlatinum: false, hasPalladium: false
    }]);
    const data = await firstValueFrom(component.positionListTableData);
    expect(data[0].metals).toBe('');
  });

  it('getFormattedMetals returns all metals when all flags true', async () => {
    positionListSubject.next([{
      ...mockPositionListItems[0],
      hasSilver: true, hasGold: true, hasPlatinum: true, hasPalladium: true
    }]);
    const data = await firstValueFrom(component.positionListTableData);
    expect(data[0].metals).toBe('Au, Ag, Pt, Pd');
  });

  it('secondaryAction isDisabled returns true when not hallmarkable', () => {
    const editAction = component.positionListTableConfig.secondaryActions![0];
    const result = (editAction as any).isDisabled({ hallmarkable: false });
    expect(result).toBe(true);
  });

  it('secondaryAction isDisabled returns false when hallmarkable', () => {
    const editAction = component.positionListTableConfig.secondaryActions![0];
    const result = (editAction as any).isDisabled({ hallmarkable: true });
    expect(result).toBe(false);
  });

  it('secondaryAction handler calls openPositionDetailsModal', () => {
    const editAction = component.positionListTableConfig.secondaryActions![0];
    (editAction as any).handler({ rowData: { id: 'pos-1' } });
    expect(mockHallmarkingService.fetchPositionDetails).toHaveBeenCalledWith('pos-1');
  });

  it('sectionConfig qrScan action handler calls openQrScanModal', () => {
    const spy = jest.spyOn(component, 'openQrScanModal');
    const qrScanAction = component.sectionConfig.actions!.find(a => a.type === 'qrScan')!;
    (qrScanAction as any).handler();
    expect(spy).toHaveBeenCalled();
  });

  it('translateService onLangChange triggers updatePositionListTableData', async () => {
    const translateService = TestBed.inject(TranslateService);
    const updateSpy = jest.spyOn(component as any, 'updatePositionListTableData');
    await firstValueFrom(translateService.use('de'));
    expect(updateSpy).toHaveBeenCalled();
  });
});

describe('PositionListComponent (with queryParams)', () => {
  let component: PositionListComponent;
  let fixture: ComponentFixture<PositionListComponent>;
  let mockHallmarkingService: any;
  let mockDialogService: any;
  let queryParamsSubject: Subject<Params>;
  let closedSubject: Subject<any>;
  let positionListSubject: BehaviorSubject<PositionListItem[]>;

  const mockPositionListItems: PositionListItem[] = [
    {
      id: 'pos-1', positionNumber: 1, goodsType: GoodsType.JEWELRY, batchCount: 2, pieceCount: 5,
      hallmarkingType: HallmarkingType.SINGLE_SWISS, hallmarkingDone: false,
      hasSilver: true, hasGold: true, hasPlatinum: false, hasPalladium: false,
      singleMechanicalHallmarkingCount: 1, doubleMechanicalHallmarkingCount: 0,
      singleLaserHallmarkingCount: 2, doubleLaserHallmarkingCount: 1, hallmarkable: true
    }
  ];

  beforeEach(async () => {
    queryParamsSubject = new Subject<Params>();
    closedSubject = new Subject<any>();
    positionListSubject = new BehaviorSubject<PositionListItem[]>(mockPositionListItems);

    mockHallmarkingService = {
      orderBusinessId: '123456-PMHM-01-000001/1',
      positionList$: positionListSubject.asObservable(),
      positionDetails$: new BehaviorSubject<any>(null).asObservable(),
      positionDetails: new BehaviorSubject<any>(null),
      fetchPositionList: jest.fn().mockReturnValue(new BehaviorSubject([]).asObservable()),
      fetchPositionDetails: jest.fn().mockReturnValue(new BehaviorSubject({ id: 'pos-1', positionNumber: 1, hallmarkings: [] }).asObservable()),
    };

    mockDialogService = {
      open: jest.fn().mockReturnValue({ closed: closedSubject.asObservable() })
    };

    await TestBed.configureTestingModule({
      declarations: [PositionListComponent],
      imports: [
        HttpClientModule,
        RouterTestingModule,
        TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })
      ],
      providers: [
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: HallmarkingService, useValue: mockHallmarkingService },
        { provide: QdDialogService, useValue: mockDialogService },
        { provide: ActivatedRoute, useValue: { queryParams: queryParamsSubject.asObservable() } }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PositionListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('opens position modal when pos queryParam matches a position number', () => {
    queryParamsSubject.next({ pos: '1' });
    expect(mockHallmarkingService.fetchPositionDetails).toHaveBeenCalledWith('pos-1');
  });

  it('does not open position modal when pos queryParam does not match any position', () => {
    queryParamsSubject.next({ pos: '99' });
    expect(mockHallmarkingService.fetchPositionDetails).not.toHaveBeenCalled();
  });

  it('does nothing when pos queryParam is absent', () => {
    queryParamsSubject.next({});
    expect(mockHallmarkingService.fetchPositionDetails).not.toHaveBeenCalled();
  });
});
