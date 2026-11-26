import { Component, OnInit, inject } from '@angular/core';
import {PositionDetails} from '../models/PositionDetails';
import {HallmarkingService} from '../service/hallmarking.service';
import {map, Observable} from 'rxjs';
import {TranslateService} from '@ngx-translate/core';
import {HallmarkingListItem} from '../models/HallmarkingListItem';
import {GoodsType} from '../enums/GoodsType';
import {
  QdDialogService,
  QdDialogSize,
  QdFormBuilder,
  QdFormGroup,
  QdSectionConfig,
  QdTableConfig,
  QdTableData,
  QdFormCheckboxesConfiguration,
  QdFormDropdownConfiguration,
  QdFormInputConfiguration
} from '@quadrel-enterprise-ui/framework';
import {HallmarkingFormComponent} from '../hallmarking-form/hallmarking-form.component';

type HallmarkingTableColumnDefinition = 'id' | 'hallmarkingType' | 'hallmarkingMethod' | 'hallmarkingToolReference';

@Component({
  selector: 'app-position-details',
  templateUrl: './position-details.component.html',
  standalone: false
})
export class PositionDetailsComponent implements OnInit {
  private hallmarkingService = inject(HallmarkingService);
  private translateService = inject(TranslateService);
  private fb = inject(QdFormBuilder);
  private dialogService = inject(QdDialogService);


  detailsConfig: QdSectionConfig = {
    title: {i18n: 'i18n.prezius.hallmarking.positionDetails.form.title'},
  }
  hallmarkingConfig: QdSectionConfig = {
    title: {i18n: 'i18n.prezius.hallmarking.positionList.table.title'},
    actions: [
      {
        type: 'addNew',
        icon: '',
        handler: () => this.openCreateHallmarkingModal()
      }
    ]
  }
  public resolvedPositionDetails: PositionDetails = null;

  public hallmarkingTableConfig: QdTableConfig<HallmarkingTableColumnDefinition> = {
    columns: [
      {
        column: 'hallmarkingType',
        type: 'text'
      },
      {
        column: 'hallmarkingMethod',
        type: 'text'
      },
      {
        column: 'hallmarkingToolReference',
        type: 'text'
      }
    ],
    secondaryActions: [
      ...(this.hallmarkingService.hasUpdateHallmarkingRole
        ? [
            {
              type: 'edit',
              isDisabled: () => !this.canPositionBeHallmarked,
              handler: data => {
                this.openEditHallmarkingModal(data.rowData.id.toString());
              }
            }
          ]
        : []),
      ...(this.hallmarkingService.hasDeleteHallmarkingRole
        ? [
            {
              type: 'delete',
              isDisabled: () => !this.canPositionBeHallmarked,
              handler: data => {
                this.hallmarkingService.deleteHallmarking(data.rowData.id.toString()).subscribe();
              }
            }
          ]
        : [])
    ],
    mainColumn: 'hallmarkingToolReference',
    whichColumnFillsWidth: 'main',
    i18ns: 'i18n.prezius.hallmarking.positionDetails.hallmarkings.table',
    uid: 'batchDetails.hallmarkings.table',
    emptyStateView: {
      action: false
    }
  };
  public hallmarkingTableData: Observable<QdTableData<HallmarkingTableColumnDefinition>>;


  form: QdFormGroup;
  batchCountInputConfig: QdFormInputConfiguration = {
    inputType: 'number',
    readonly: true,
    label: { i18n: 'i18n.prezius.hallmarking.positionDetails.form.batchCount.label' }
  };

  pieceCountInputConfig: QdFormInputConfiguration = {
    inputType: 'number',
    readonly: true,
    label: { i18n: 'i18n.prezius.hallmarking.positionDetails.form.pieceCount.label' }
  };

  goodsTypeDropdownConfig: QdFormDropdownConfiguration = {
    label: { i18n: 'i18n.prezius.hallmarking.positionDetails.form.goodsType.label' },
    readonly: true,
    options: [
      {
        i18n: 'i18n.prezius.hallmarking.positionDetails.form.goodsType.options.WATCH_CASE',
        value: GoodsType.WATCH_CASE
      },
      { i18n: 'i18n.prezius.hallmarking.positionDetails.form.goodsType.options.JEWELRY', value: GoodsType.JEWELRY },
      {
        i18n: 'i18n.prezius.hallmarking.positionDetails.form.goodsType.options.NO_CONTROL',
        value: GoodsType.NO_CONTROL
      }
    ]
  };

  metalsCheckboxesConfig: QdFormCheckboxesConfiguration = {
    label: { i18n: 'i18n.prezius.hallmarking.positionDetails.form.metals.label' },
    align: 'horizontal',
    readonly: true,
    options: [
      { i18n: 'i18n.prezius.hallmarking.positionDetails.form.metals.options.au', value: 'au' },
      { i18n: 'i18n.prezius.hallmarking.positionDetails.form.metals.options.ag', value: 'ag' },
      { i18n: 'i18n.prezius.hallmarking.positionDetails.form.metals.options.pd', value: 'pd' },
      { i18n: 'i18n.prezius.hallmarking.positionDetails.form.metals.options.pl', value: 'pl' }
    ]
  };

  ngOnInit(): void {
    this.hallmarkingService.positionDetails$.subscribe(positionDetails => {
      this.resolvedPositionDetails = positionDetails;
    });
    this.updateHallmarkingTableData();
    this.translateService.onLangChange.subscribe(() => {
      this.updateHallmarkingTableData();
    });

    this.form = this.fb.group({
      goodsType: [this.resolvedPositionDetails.goodsType],
      metals: [
        [
          ...(this.resolvedPositionDetails.hasSilver ? ['ag'] : []),
          ...(this.resolvedPositionDetails.hasGold ? ['au'] : []),
          ...(this.resolvedPositionDetails.hasPalladium ? ['pd'] : []),
          ...(this.resolvedPositionDetails.hasPlatinum ? ['pl'] : [])
        ]
      ],
      batchCount: [this.resolvedPositionDetails.batchCount],
      pieceCount: [this.resolvedPositionDetails.pieceCount]
    });
  }

  get showSetHallmarkingDoneDialogAction() {
    return !this.resolvedPositionDetails.hallmarkingDone;
  }

  get canPositionBeHallmarked(): boolean {
    return this.resolvedPositionDetails.pieceCount > 0;
  }

  private updateHallmarkingTableData(): void {
    this.hallmarkingTableData = this.hallmarkingService.positionDetails$.pipe(
      map((batchDetails: PositionDetails) =>
        batchDetails.hallmarkings.map((hallmarking: HallmarkingListItem) => ({
          id: hallmarking.id,
          hallmarkingType: this.getFormattedHallmarkingType(hallmarking),
          hallmarkingMethod: this.getFormattedHallmarkingMethod(hallmarking),
          hallmarkingToolReference: hallmarking.hallmarkingToolReference
        }))
      )
    );
  }

  private getFormattedHallmarkingType(hallmarking: HallmarkingListItem): string {
    return this.translateService.instant(
      'i18n.prezius.hallmarking.positionDetails.hallmarkingType.' + hallmarking.hallmarkingType
    );
  }

  public getFormattedHallmarkingMethod(hallmarking: HallmarkingListItem): string {
    return this.translateService.instant(
      'i18n.prezius.hallmarking.positionDetails.hallmarkingMethod.' + hallmarking.hallmarkingMethod
    );
  }

  public openCreateHallmarkingModal(): void {
    this.dialogService.open(HallmarkingFormComponent, {
      dialogSize: QdDialogSize.Small,
      title: { i18n: 'i18n.prezius.hallmarking.hallmarkingForm.title.create' },
      hideCloseHeaderButton: false,
      data: {
        positionId: this.resolvedPositionDetails.id,
        isEditing: false
      }
    });
  }

  public openEditHallmarkingModal(hallmarkingId: string): void {
    this.dialogService.open(HallmarkingFormComponent, {
      dialogSize: QdDialogSize.Small,
      title: { i18n: 'i18n.prezius.hallmarking.hallmarkingForm.title.edit' },
      hideCloseHeaderButton: false,
      data: {
        positionId: this.resolvedPositionDetails.id,
        hallmarkingFormData: this.resolvedPositionDetails.hallmarkings.find(
          hallmarking => hallmarking.id === hallmarkingId
        ),
        isEditing: true
      }
    });
  }

  public setHallmarkingDone(): void {
    this.hallmarkingService.setPositionHallmarkingDone(this.resolvedPositionDetails.id).subscribe((): void => {
      this.resolvedPositionDetails.hallmarkingDone = true;
      this.hallmarkingService.fetchPositionList().subscribe();
    });
  }
}
