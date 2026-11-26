import {Component, OnInit, inject} from '@angular/core';
import {HallmarkingMethod} from '../enums/HallmarkingMethod';
import {HallmarkingType} from '../enums/HallmarkingType';
import {HallmarkingFormData} from '../models/HallmarkingFormData';
import {QdFormBuilder, QdFormGroup, QdValidators, QdFormRadioButtonsConfiguration, QdFormInputConfiguration} from '@quadrel-enterprise-ui/framework';
import {HallmarkingService} from '../service/hallmarking.service';
import {HallmarkingUpdate} from '../models/HallmarkingUpdate';
import {HallmarkingCreation} from '../models/HallmarkingCreation';
import {DialogRef} from '@angular/cdk/dialog';

@Component({
  selector: 'app-hallmarking-form',
  templateUrl: './hallmarking-form.component.html',
  styleUrls: ['./hallmarking-form.component.scss'],
  standalone: false
})
export class HallmarkingFormComponent implements OnInit {
  private dialogRef = inject<DialogRef<HallmarkingFormComponent>>(DialogRef);
  private fb = inject(QdFormBuilder);
  private hallmarkingService = inject(HallmarkingService);

  positionId: string;

  hallmarkingFormData: HallmarkingFormData = {
    id: null,
    hallmarkingType: null,
    hallmarkingMethod: null,
    hallmarkingToolReference: null
  };

  hallmarkingTypeRadioConfig: QdFormRadioButtonsConfiguration = {
    label: {i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingType.label'},
    hint: {i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingType.hint'},
    align: 'vertical',
    options: [
      {
        i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingType.options.' + HallmarkingType.DOUBLE,
        value: HallmarkingType.DOUBLE
      },
      {
        i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingType.options.' + HallmarkingType.SINGLE_SWISS,
        value: HallmarkingType.SINGLE_SWISS
      },
      {
        i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingType.options.' + HallmarkingType.SINGLE_INTERNATIONAL,
        value: HallmarkingType.SINGLE_INTERNATIONAL
      },
    ]
  };
  hallmarkingMethodRadioConfig: QdFormRadioButtonsConfiguration = {
    label: {i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingMethod.label'},
    hint: {i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingMethod.hint'},
    align: 'horizontal',
    options: [
      {
        i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingMethod.options.' + HallmarkingMethod.MECHANICAL,
        value: HallmarkingMethod.MECHANICAL
      },
      {
        i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingMethod.options.' + HallmarkingMethod.LASER,
        value: HallmarkingMethod.LASER
      },
    ]
  };
  hallmarkingToolReferenceInputConfig: QdFormInputConfiguration = {
    inputType: 'text',
    label: {i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingToolReference.label'},
    hint: {i18n: 'i18n.prezius.hallmarking.hallmarkingForm.hallmarkingToolReference.hint'},
  };

  form: QdFormGroup;

  isEditing: boolean;

  ngOnInit(): void {
    this.positionId = this.dialogRef.config.data.positionId;
    this.hallmarkingFormData = this.dialogRef.config.data?.hallmarkingFormData;
    this.isEditing = this.dialogRef.config.data.isEditing;

    this.form = this.fb.group({
      hallmarkingType: [this.hallmarkingFormData?.hallmarkingType, QdValidators.required()],
      hallmarkingMethod: [this.hallmarkingFormData?.hallmarkingMethod, QdValidators.required()],
      hallmarkingToolReference: [this.hallmarkingFormData?.hallmarkingToolReference, QdValidators.maxLength(20)]
    });
  }

  public submitForm(): void {
    if (this.isEditing) {
      const hallmarkingUpdate: HallmarkingUpdate = {
        hallmarkingType: this.form.get('hallmarkingType')?.value,
        hallmarkingMethod: this.form.get('hallmarkingMethod')?.value,
        hallmarkingToolReference: this.form.get('hallmarkingToolReference')?.value
      };
      this.hallmarkingService.updateHallmarking(this.hallmarkingFormData.id, hallmarkingUpdate).subscribe();
    } else {
      const hallmarkingCreation: HallmarkingCreation = {
        positionId: this.positionId,
        hallmarkingType: this.form.get('hallmarkingType')?.value,
        hallmarkingMethod: this.form.get('hallmarkingMethod')?.value,
        hallmarkingToolReference: this.form.get('hallmarkingToolReference')?.value
      };
      this.hallmarkingService.createHallmarking(hallmarkingCreation).subscribe();
    }
    this.closeDialog();
  }

  public closeDialog(): void {
    this.dialogRef.close();
  }
}
