import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { DialogRef } from '@angular/cdk/dialog';
import { QdFormBuilder } from '@quadrel-enterprise-ui/framework';
import { QrScanDialogComponent } from './qr-scan-dialog.component';
import { FakeTranslateLoader, mockQdFormBuilder } from '../test/service-mocks';


describe('QrScanDialogComponent', () => {
  let component: QrScanDialogComponent;
  let fixture: ComponentFixture<QrScanDialogComponent>;
  let mockDialogRef: any;

  beforeEach(async () => {
    mockDialogRef = {
      close: jest.fn(),
      config: { data: {} }
    };

    await TestBed.configureTestingModule({
      declarations: [QrScanDialogComponent],
      imports: [TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: FakeTranslateLoader } })],
      providers: [
        { provide: QdFormBuilder, useValue: mockQdFormBuilder },
        { provide: DialogRef, useValue: mockDialogRef }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();

    fixture = TestBed.createComponent(QrScanDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create the component', () => {
    expect(component).toBeTruthy();
  });

  it('ngOnInit creates form with fb.group', () => {
    expect(mockQdFormBuilder.group).toHaveBeenCalled();
    expect(component.form).toBeDefined();
  });

  it('form has scannedText control', () => {
    expect(component.form.get('scannedText')).toBeDefined();
  });

  it('scanInputConfig has inputType text', () => {
    expect(component.scanInputConfig.inputType).toBe('text');
  });

  describe('qrScanResult getter', () => {
    it('returns null when scannedText is null', () => {
      component.form.get('scannedText')?.setValue(null);
      expect(component.qrScanResult).toBeNull();
    });

    it('returns null when scannedText is empty string', () => {
      component.form.get('scannedText')?.setValue('');
      expect(component.qrScanResult).toBeNull();
    });

    it('parses valid scanned text into orderBusinessId and positionNumber', () => {
      component.form.get('scannedText')?.setValue('123456-PMHM-01-000001/1');
      const result = component.qrScanResult;
      expect(result).not.toBeNull();
      expect(result!.orderBusinessId).toBe('123456-PMHM-01-000001');
      expect(result!.positionNumber).toBe('1');
    });

    it('returns null when text has no slash separator (no positionNumber)', () => {
      component.form.get('scannedText')?.setValue('123456-PMHM-01-000001');
      expect(component.qrScanResult).toBeNull();
    });
  });

  describe('cancel()', () => {
    it('calls dialogRef.close with qrScanResult', () => {
      component.form.get('scannedText')?.setValue('123456-PMHM-01-000001/2');
      component.cancel();
      expect(mockDialogRef.close).toHaveBeenCalledWith(
        expect.objectContaining({ orderBusinessId: '123456-PMHM-01-000001', positionNumber: '2' })
      );
    });

    it('calls dialogRef.close with null when scannedText is empty', () => {
      component.form.get('scannedText')?.setValue(null);
      component.cancel();
      expect(mockDialogRef.close).toHaveBeenCalledWith(null);
    });
  });

  describe('submit()', () => {
    it('calls dialogRef.close when form is valid', () => {
      component.form.get('scannedText')?.setValue('123456-PMHM-01-000001/1');
      component.submit();
      expect(mockDialogRef.close).toHaveBeenCalled();
    });

    it('does NOT call dialogRef.close when form is invalid', () => {
      component.form.get('scannedText')?.setErrors({ required: true });
      component.submit();
      expect(mockDialogRef.close).not.toHaveBeenCalled();
    });

    it('closes with correct qrScanResult when valid', () => {
      component.form.get('scannedText')?.setValue('999999-PMHM-05-123456/3');
      component.submit();
      expect(mockDialogRef.close).toHaveBeenCalledWith(
        expect.objectContaining({ orderBusinessId: '999999-PMHM-05-123456', positionNumber: '3' })
      );
    });
  });
});
