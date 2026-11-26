import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientModule } from '@angular/common/http';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { TranslateService } from '@ngx-translate/core';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { PositionDetailsComponent } from "./position-details.component";
import { FakeTranslateLoader, mockAuthorizationService, mockQdFormBuilder } from '../test/service-mocks';
import { RouterTestingModule } from "@angular/router/testing";
import { QdDialogService, QdDialogSize, QdFormBuilder } from '@quadrel-enterprise-ui/framework';
import { HallmarkingFormComponent } from '../hallmarking-form/hallmarking-form.component';
import { HallmarkingService } from '../service/hallmarking.service';
import { BehaviorSubject, firstValueFrom, Subject } from 'rxjs';
import { PositionDetails } from '../models/PositionDetails';
import { GoodsType } from '../enums/GoodsType';
import { HallmarkingType } from '../enums/HallmarkingType';
import { HallmarkingMethod } from '../enums/HallmarkingMethod';

const mockPositionDetails: PositionDetails = {
  id: 'pos-123', positionNumber: 1, orderId: 'order-1', orderBusinessId: '123456-PMHM-01-000001/1',
  goodsType: GoodsType.JEWELRY, batchCount: 2, pieceCount: 5,
  hasSilver: true, hasGold: true, hasPlatinum: false, hasPalladium: false,
  hallmarkingDone: false,
  hallmarkings: [
    { id: 'h1', hallmarkingType: HallmarkingType.SINGLE_SWISS, hallmarkingMethod: HallmarkingMethod.LASER, hallmarkingToolReference: 'ref1' }
  ]
};

describe('PositionDetailsComponent', (): void => {
  let component: PositionDetailsComponent;
  let fixture: ComponentFixture<PositionDetailsComponent>;
  let mockDialogService: Partial<jest.Mocked<QdDialogService>>;

  beforeEach(async (): Promise<void> => {
    mockDialogService = {
      open: jest.fn()
    };

    await TestBed.configureTestingModule({
      declarations: [PositionDetailsComponent],
      imports: [
        HttpClientModule,
        RouterTestingModule,
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader }
        })
      ],
      providers: [
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: QdDialogService, useValue: mockDialogService }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
  });

  beforeEach((): void => {
    fixture = TestBed.createComponent(PositionDetailsComponent);
    component = fixture.componentInstance;

  });

  it('detailsConfig title is correct', (): void => {
    expect(component.detailsConfig.title.i18n).toBe('i18n.prezius.hallmarking.positionDetails.form.title')
  });

  it('hallmarkingConfig title is correct', (): void => {
    expect(component.hallmarkingConfig.title.i18n).toBe('i18n.prezius.hallmarking.positionList.table.title')
  });

  it('addNew action handler should call openCreateHallmarkingModal (and open the dialog)', () => {
    const spy = jest.spyOn(component, 'openCreateHallmarkingModal');
    component.resolvedPositionDetails = { id: '123' } as any;
    const action = component.hallmarkingConfig.actions!.find(a => a.type === 'addNew')!;
    action.handler();
    expect(spy).toHaveBeenCalled();
    expect(mockDialogService.open).toHaveBeenCalledWith(
      HallmarkingFormComponent,
      {
        dialogSize: QdDialogSize.Small,
        title: { i18n: 'i18n.prezius.hallmarking.hallmarkingForm.title.create' },
        hideCloseHeaderButton: false,
        data: { positionId: '123', isEditing: false }
      }
    );
  });
});

describe('PositionDetailsComponent (with mocks)', () => {
  let component: PositionDetailsComponent;
  let fixture: ComponentFixture<PositionDetailsComponent>;
  let mockHallmarkingService: any;
  let mockDialogService: any;
  let positionDetailsSubject: BehaviorSubject<PositionDetails>;
  let closedSubject: Subject<any>;

  beforeEach(async () => {
    positionDetailsSubject = new BehaviorSubject<PositionDetails>({ ...mockPositionDetails });
    closedSubject = new Subject<any>();

    mockHallmarkingService = {
      orderBusinessId: '123456-PMHM-01-000001/1',
      orderId: 'order-1',
      positionList$: new BehaviorSubject([]).asObservable(),
      positionDetails$: positionDetailsSubject.asObservable(),
      positionDetails: positionDetailsSubject,
      hasCreateHallmarkingRole: false,
      hasUpdateHallmarkingRole: true,
      hasDeleteHallmarkingRole: true,
      fetchPositionList: jest.fn().mockReturnValue(new BehaviorSubject([]).asObservable()),
      fetchPositionDetails: jest.fn().mockReturnValue(positionDetailsSubject.asObservable()),
      setPositionHallmarkingDone: jest.fn().mockReturnValue(new BehaviorSubject(null).asObservable()),
      deleteHallmarking: jest.fn().mockReturnValue(new BehaviorSubject(null).asObservable()),
      updateHallmarking: jest.fn().mockReturnValue(new BehaviorSubject(null).asObservable()),
      createHallmarking: jest.fn().mockReturnValue(new BehaviorSubject(null).asObservable()),
    };

    mockDialogService = {
      open: jest.fn().mockReturnValue({ closed: closedSubject.asObservable() })
    };

    await TestBed.configureTestingModule({
      declarations: [PositionDetailsComponent],
      imports: [
        HttpClientModule,
        RouterTestingModule,
        TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })
      ],
      providers: [
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: HallmarkingService, useValue: mockHallmarkingService },
        { provide: QdDialogService, useValue: mockDialogService },
        { provide: QdFormBuilder, useValue: mockQdFormBuilder }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PositionDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('ngOnInit sets resolvedPositionDetails from positionDetails$', () => {
    expect(component.resolvedPositionDetails).toEqual({ ...mockPositionDetails });
  });

  it('ngOnInit creates form with goodsType from positionDetails', () => {
    expect(component.form.get('goodsType')?.value).toBe(GoodsType.JEWELRY);
  });

  it('ngOnInit creates form with batchCount from positionDetails', () => {
    expect(component.form.get('batchCount')?.value).toBe(2);
  });

  it('ngOnInit creates form with pieceCount from positionDetails', () => {
    expect(component.form.get('pieceCount')?.value).toBe(5);
  });

  it('showSetHallmarkingDoneDialogAction returns true when hallmarkingDone is false', () => {
    component.resolvedPositionDetails = { ...mockPositionDetails, hallmarkingDone: false };
    expect(component.showSetHallmarkingDoneDialogAction).toBe(true);
  });

  it('showSetHallmarkingDoneDialogAction returns false when hallmarkingDone is true', () => {
    component.resolvedPositionDetails = { ...mockPositionDetails, hallmarkingDone: true };
    expect(component.showSetHallmarkingDoneDialogAction).toBe(false);
  });

  it('canPositionBeHallmarked returns true when pieceCount > 0', () => {
    component.resolvedPositionDetails = { ...mockPositionDetails, pieceCount: 5 };
    expect(component.canPositionBeHallmarked).toBe(true);
  });

  it('canPositionBeHallmarked returns false when pieceCount is 0', () => {
    component.resolvedPositionDetails = { ...mockPositionDetails, pieceCount: 0 };
    expect(component.canPositionBeHallmarked).toBe(false);
  });

  it('setHallmarkingDone calls setPositionHallmarkingDone with position id', () => {
    component.setHallmarkingDone();
    expect(mockHallmarkingService.setPositionHallmarkingDone).toHaveBeenCalledWith('pos-123');
  });

  it('setHallmarkingDone sets hallmarkingDone to true', () => {
    component.setHallmarkingDone();
    expect(component.resolvedPositionDetails.hallmarkingDone).toBe(true);
  });

  it('setHallmarkingDone calls fetchPositionList after marking done', () => {
    component.setHallmarkingDone();
    expect(mockHallmarkingService.fetchPositionList).toHaveBeenCalled();
  });

  it('openEditHallmarkingModal calls dialogService.open with correct data', () => {
    component.openEditHallmarkingModal('h1');
    expect(mockDialogService.open).toHaveBeenCalledWith(
      HallmarkingFormComponent,
      expect.objectContaining({
        data: expect.objectContaining({
          positionId: 'pos-123',
          isEditing: true,
          hallmarkingFormData: expect.objectContaining({ id: 'h1' })
        })
      })
    );
  });

  it('openCreateHallmarkingModal calls dialogService.open with isEditing false', () => {
    component.openCreateHallmarkingModal();
    expect(mockDialogService.open).toHaveBeenCalledWith(
      HallmarkingFormComponent,
      expect.objectContaining({
        data: expect.objectContaining({ positionId: 'pos-123', isEditing: false })
      })
    );
  });

  it('getFormattedHallmarkingMethod returns translated key for hallmarking method', () => {
    const result = component.getFormattedHallmarkingMethod({ hallmarkingMethod: HallmarkingMethod.LASER } as any);
    expect(result).toContain('LASER');
  });

  it('hallmarkingTableConfig has 3 columns', () => {
    expect(component.hallmarkingTableConfig.columns).toHaveLength(3);
  });

  it('hallmarkingTableConfig includes edit and delete secondary actions when roles exist', () => {
    const types = component.hallmarkingTableConfig.secondaryActions!.map(a => a.type);
    expect(types).toContain('edit');
    expect(types).toContain('delete');
  });

  it('delete secondary action calls deleteHallmarking', () => {
    const deleteAction = component.hallmarkingTableConfig.secondaryActions!.find(a => a.type === 'delete')!;
    (deleteAction as any).handler({ rowData: { id: 'h1' } });
    expect(mockHallmarkingService.deleteHallmarking).toHaveBeenCalledWith('h1');
  });

  it('edit secondary action handler calls openEditHallmarkingModal', () => {
    const spy = jest.spyOn(component, 'openEditHallmarkingModal');
    const editAction = component.hallmarkingTableConfig.secondaryActions!.find(a => a.type === 'edit')!;
    (editAction as any).handler({ rowData: { id: 'h1' } });
    expect(spy).toHaveBeenCalledWith('h1');
  });

  it('edit secondary action isDisabled returns true when pieceCount is 0', () => {
    component.resolvedPositionDetails = { ...mockPositionDetails, pieceCount: 0 };
    const editAction = component.hallmarkingTableConfig.secondaryActions!.find(a => a.type === 'edit')!;
    expect((editAction as any).isDisabled()).toBe(true);
  });

  it('edit secondary action isDisabled returns false when pieceCount is greater than 0', () => {
    component.resolvedPositionDetails = { ...mockPositionDetails, pieceCount: 3 };
    const editAction = component.hallmarkingTableConfig.secondaryActions!.find(a => a.type === 'edit')!;
    expect((editAction as any).isDisabled()).toBe(false);
  });

  it('delete secondary action isDisabled returns true when pieceCount is 0', () => {
    component.resolvedPositionDetails = { ...mockPositionDetails, pieceCount: 0 };
    const deleteAction = component.hallmarkingTableConfig.secondaryActions!.find(a => a.type === 'delete')!;
    expect((deleteAction as any).isDisabled()).toBe(true);
  });

  it('delete secondary action isDisabled returns false when pieceCount is greater than 0', () => {
    component.resolvedPositionDetails = { ...mockPositionDetails, pieceCount: 3 };
    const deleteAction = component.hallmarkingTableConfig.secondaryActions!.find(a => a.type === 'delete')!;
    expect((deleteAction as any).isDisabled()).toBe(false);
  });

  it('translateService onLangChange triggers updateHallmarkingTableData', async () => {
    const translateService = TestBed.inject(TranslateService);
    const updateSpy = jest.spyOn(component as any, 'updateHallmarkingTableData');
    await firstValueFrom(translateService.use('de'));
    expect(updateSpy).toHaveBeenCalled();
  });
});

describe('PositionDetailsComponent (metals form branches)', () => {
  let component: PositionDetailsComponent;
  let fixture: ComponentFixture<PositionDetailsComponent>;

  const platinumPalladiumPosition: PositionDetails = {
    id: 'pos-456', positionNumber: 2, orderId: 'order-1', orderBusinessId: '123456-PMHM-01-000001/1',
    goodsType: GoodsType.JEWELRY, batchCount: 1, pieceCount: 3,
    hasSilver: false, hasGold: false, hasPlatinum: true, hasPalladium: true,
    hallmarkingDone: false, hallmarkings: []
  };

  beforeEach(async () => {
    const positionSubject = new BehaviorSubject<PositionDetails>(platinumPalladiumPosition);
    const mockService = {
      orderBusinessId: '123456-PMHM-01-000001/1',
      positionList$: new BehaviorSubject([]).asObservable(),
      positionDetails$: positionSubject.asObservable(),
      hasUpdateHallmarkingRole: false,
      hasDeleteHallmarkingRole: false,
      fetchPositionList: jest.fn().mockReturnValue(new BehaviorSubject([]).asObservable()),
    };

    await TestBed.configureTestingModule({
      declarations: [PositionDetailsComponent],
      imports: [
        HttpClientModule,
        RouterTestingModule,
        TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })
      ],
      providers: [
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: HallmarkingService, useValue: mockService },
        { provide: QdDialogService, useValue: { open: jest.fn() } },
        { provide: QdFormBuilder, useValue: mockQdFormBuilder }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PositionDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('form metals includes pl and pd when hasPlatinum and hasPalladium are true', () => {
    expect(component.form.get('metals')?.value).toContain('pl');
    expect(component.form.get('metals')?.value).toContain('pd');
  });

  it('form metals does not include au and ag when hasGold and hasSilver are false', () => {
    expect(component.form.get('metals')?.value).not.toContain('au');
    expect(component.form.get('metals')?.value).not.toContain('ag');
  });
});
