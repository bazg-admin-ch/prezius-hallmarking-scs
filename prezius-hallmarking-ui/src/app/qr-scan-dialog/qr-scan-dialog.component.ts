import { Component, OnInit, inject } from '@angular/core';
import { DialogRef } from '@angular/cdk/dialog';
import { QdFormBuilder, QdFormGroup, QdValidators, QdFormInputConfiguration } from '@quadrel-enterprise-ui/framework';

const ORDER_BUSINESS_ID_PATTERN = /^\d{6}-PMHM-0[1-9]-\d{6}\/[1-9]\d?$/;

@Component({
  selector: 'app-qr-scan-modal',
  templateUrl: './qr-scan-dialog.component.html',
  styleUrls: ['./qr-scan-dialog.component.scss'],
  standalone: false
})
export class QrScanDialogComponent implements OnInit {
  private dialogRef = inject<DialogRef<QrScanModalResult>>(DialogRef);
  private fb = inject(QdFormBuilder);


  form: QdFormGroup;
  scanInputConfig: QdFormInputConfiguration = {
    inputType: "text",
    hasAutofocus: true,
    label: { i18n: 'i18n.prezius.hallmarking.qrScanModal.scannedText.label' },
    hint: { i18n: 'i18n.prezius.hallmarking.qrScanModal.scannedText.hint' },
  };

  get qrScanResult(): QrScanModalResult {
    const scannedText = this.form.get('scannedText')?.value;
    if (!scannedText) {
      return null;
    }
    const [orderBusinessId, positionNumber] = scannedText.split('/');
    if (!orderBusinessId || !positionNumber) {
      return null;
    }
    return {
      orderBusinessId: orderBusinessId,
      positionNumber: positionNumber
    }
  }

  ngOnInit(): void {
    this.form = this.fb.group({
      scannedText: [null, [QdValidators.pattern(ORDER_BUSINESS_ID_PATTERN), QdValidators.required()]]
    });
  }

  cancel(): void {
    this.dialogRef.close(this.qrScanResult)
  }

  submit(): void {
    if (this.form.valid) {
      this.dialogRef.close(this.qrScanResult);
    }
  }
}

export interface QrScanModalResult {
  orderBusinessId: string;
  positionNumber: string;
}

