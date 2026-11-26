import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientModule } from '@angular/common/http';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { RouterTestingModule } from '@angular/router/testing';

import { DialogRef } from '@angular/cdk/dialog';
import { QdFormBuilder } from '@quadrel-enterprise-ui/framework';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { HallmarkingFormComponent } from './hallmarking-form.component';
import { HallmarkingService } from '../service/hallmarking.service';
import { FakeTranslateLoader, mockAuthorizationService, mockQdFormBuilder } from '../test/service-mocks';
import { HallmarkingType } from '../enums/HallmarkingType';
import { HallmarkingMethod } from '../enums/HallmarkingMethod';
import { BehaviorSubject } from 'rxjs';


describe('HallmarkingFormComponent', () => {
  let component: HallmarkingFormComponent;
  let fixture: ComponentFixture<HallmarkingFormComponent>;
  let mockDialogRef: any;
  let mockHallmarkingService: any;

  const setupComponent = async (isEditing: boolean, hallmarkingFormData: any = null) => {
    mockDialogRef = {
      close: jest.fn(),
      config: {
        data: {
          positionId: 'pos-123',
          isEditing,
          hallmarkingFormData
        }
      }
    };

    mockHallmarkingService = {
      updateHallmarking: jest.fn().mockReturnValue(new BehaviorSubject(null).asObservable()),
      createHallmarking: jest.fn().mockReturnValue(new BehaviorSubject(null).asObservable()),
      hasCreateHallmarkingRole: false,
      hasUpdateHallmarkingRole: false,
      hasDeleteHallmarkingRole: false,
      positionDetails$: new BehaviorSubject(null).asObservable(),
      positionDetails: new BehaviorSubject(null),
      positionList$: new BehaviorSubject([]).asObservable(),
    };

    await TestBed.configureTestingModule({
      declarations: [HallmarkingFormComponent],
      imports: [
        HttpClientModule,
        RouterTestingModule,
        TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })
      ],
      providers: [
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: HallmarkingService, useValue: mockHallmarkingService },
        { provide: QdFormBuilder, useValue: mockQdFormBuilder },
        { provide: DialogRef, useValue: mockDialogRef }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();

    fixture = TestBed.createComponent(HallmarkingFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  };

  describe('ngOnInit (create mode)', () => {
    beforeEach(async () => {
      await setupComponent(false, null);
    });

    it('reads positionId from dialogRef.config.data', () => {
      expect(component.positionId).toBe('pos-123');
    });

    it('reads isEditing false from dialogRef.config.data', () => {
      expect(component.isEditing).toBe(false);
    });

    it('creates form with fb.group', () => {
      expect(mockQdFormBuilder.group).toHaveBeenCalled();
      expect(component.form).toBeDefined();
    });

    it('form has hallmarkingType control', () => {
      expect(component.form.get('hallmarkingType')).toBeDefined();
    });

    it('form has hallmarkingMethod control', () => {
      expect(component.form.get('hallmarkingMethod')).toBeDefined();
    });

    it('form has hallmarkingToolReference control', () => {
      expect(component.form.get('hallmarkingToolReference')).toBeDefined();
    });
  });

  describe('ngOnInit (edit mode)', () => {
    const hallmarkingFormData = {
      id: 'h1',
      hallmarkingType: HallmarkingType.SINGLE_SWISS,
      hallmarkingMethod: HallmarkingMethod.LASER,
      hallmarkingToolReference: 'ref123'
    };

    beforeEach(async () => {
      await setupComponent(true, hallmarkingFormData);
    });

    it('reads isEditing true from dialogRef.config.data', () => {
      expect(component.isEditing).toBe(true);
    });

    it('reads hallmarkingFormData from dialogRef.config.data', () => {
      expect(component.hallmarkingFormData).toEqual(hallmarkingFormData);
    });

    it('form is pre-filled with hallmarkingType', () => {
      expect(component.form.get('hallmarkingType')?.value).toBe(HallmarkingType.SINGLE_SWISS);
    });

    it('form is pre-filled with hallmarkingMethod', () => {
      expect(component.form.get('hallmarkingMethod')?.value).toBe(HallmarkingMethod.LASER);
    });

    it('form is pre-filled with hallmarkingToolReference', () => {
      expect(component.form.get('hallmarkingToolReference')?.value).toBe('ref123');
    });
  });

  describe('hallmarkingTypeRadioConfig', () => {
    beforeEach(async () => {
      await setupComponent(false, null);
    });

    it('has 3 options', () => {
      expect(component.hallmarkingTypeRadioConfig.options).toHaveLength(3);
    });

    it('includes DOUBLE option', () => {
      const values = component.hallmarkingTypeRadioConfig.options!.map((o: any) => o.value);
      expect(values).toContain(HallmarkingType.DOUBLE);
    });

    it('includes SINGLE_SWISS option', () => {
      const values = component.hallmarkingTypeRadioConfig.options!.map((o: any) => o.value);
      expect(values).toContain(HallmarkingType.SINGLE_SWISS);
    });

    it('includes SINGLE_INTERNATIONAL option', () => {
      const values = component.hallmarkingTypeRadioConfig.options!.map((o: any) => o.value);
      expect(values).toContain(HallmarkingType.SINGLE_INTERNATIONAL);
    });
  });

  describe('hallmarkingMethodRadioConfig', () => {
    beforeEach(async () => {
      await setupComponent(false, null);
    });

    it('has 2 options', () => {
      expect(component.hallmarkingMethodRadioConfig.options).toHaveLength(2);
    });

    it('includes MECHANICAL option', () => {
      const values = component.hallmarkingMethodRadioConfig.options!.map((o: any) => o.value);
      expect(values).toContain(HallmarkingMethod.MECHANICAL);
    });

    it('includes LASER option', () => {
      const values = component.hallmarkingMethodRadioConfig.options!.map((o: any) => o.value);
      expect(values).toContain(HallmarkingMethod.LASER);
    });
  });

  describe('submitForm (create mode)', () => {
    beforeEach(async () => {
      await setupComponent(false, null);
    });

    it('calls createHallmarking when isEditing is false', () => {
      component.form.patchValue({
        hallmarkingType: HallmarkingType.SINGLE_SWISS,
        hallmarkingMethod: HallmarkingMethod.LASER,
        hallmarkingToolReference: 'ref'
      });
      component.submitForm();
      expect(mockHallmarkingService.createHallmarking).toHaveBeenCalledWith(
        expect.objectContaining({
          positionId: 'pos-123',
          hallmarkingType: HallmarkingType.SINGLE_SWISS,
          hallmarkingMethod: HallmarkingMethod.LASER,
          hallmarkingToolReference: 'ref'
        })
      );
    });

    it('calls closeDialog after submitting in create mode', () => {
      component.submitForm();
      expect(mockDialogRef.close).toHaveBeenCalled();
    });
  });

  describe('submitForm (edit mode)', () => {
    const hallmarkingFormData = {
      id: 'h1',
      hallmarkingType: HallmarkingType.SINGLE_SWISS,
      hallmarkingMethod: HallmarkingMethod.LASER,
      hallmarkingToolReference: 'ref123'
    };

    beforeEach(async () => {
      await setupComponent(true, hallmarkingFormData);
    });

    it('calls updateHallmarking when isEditing is true', () => {
      component.form.patchValue({
        hallmarkingType: HallmarkingType.DOUBLE,
        hallmarkingMethod: HallmarkingMethod.MECHANICAL,
        hallmarkingToolReference: 'updated'
      });
      component.submitForm();
      expect(mockHallmarkingService.updateHallmarking).toHaveBeenCalledWith(
        'h1',
        expect.objectContaining({
          hallmarkingType: HallmarkingType.DOUBLE,
          hallmarkingMethod: HallmarkingMethod.MECHANICAL,
          hallmarkingToolReference: 'updated'
        })
      );
    });

    it('calls closeDialog after submitting in edit mode', () => {
      component.submitForm();
      expect(mockDialogRef.close).toHaveBeenCalled();
    });
  });

  describe('closeDialog', () => {
    beforeEach(async () => {
      await setupComponent(false, null);
    });

    it('calls dialogRef.close', () => {
      component.closeDialog();
      expect(mockDialogRef.close).toHaveBeenCalled();
    });
  });

  describe('hallmarkingToolReferenceInputConfig', () => {
    beforeEach(async () => {
      await setupComponent(false, null);
    });

    it('has inputType text', () => {
      expect((component.hallmarkingToolReferenceInputConfig as any).inputType).toBe('text');
    });
  });
});
