import { Component, OnInit, inject } from '@angular/core';
import { PositionListItem } from '../models/PositionListItem';
import { HallmarkingService } from '../service/hallmarking.service';
import { TranslateService } from '@ngx-translate/core';
import { combineLatestWith, map, Observable } from 'rxjs';
import {
  QdDialogService,
  QdDialogSize,
  QdPageConfig,
  QdSectionConfig,
  QdTableData,
  QdTableConfig
} from '@quadrel-enterprise-ui/framework';
import { PositionDetailsComponent } from '../position-details/position-details.component';
import { QrScanDialogComponent, QrScanModalResult } from '../qr-scan-dialog/qr-scan-dialog.component';
import { ActivatedRoute, Params, Router} from '@angular/router';
import { PositionDetails } from '../models/PositionDetails';

type PositionListTableDefinition =
  | 'id'
  | 'positionNumber'
  | 'goodsType'
  | 'metals'
  | 'batchCount'
  | 'pieceCount'
  | 'hallmarkingType'
  | 'hallmarkingDone'
  | 'mechanicalHallmarkingCount'
  | 'laserHallmarkingCount'
  | 'hallmarkable';

@Component({
  selector: 'app-position-list',
  templateUrl: './position-list.component.html',
  standalone: false
})
export class PositionListComponent implements OnInit {
  private readonly translateService: TranslateService = inject(TranslateService);
  private readonly hallmarkingService: HallmarkingService = inject(HallmarkingService)
  private readonly dialogService: QdDialogService = inject(QdDialogService)
  private readonly router: Router = inject(Router)
  private readonly activatedRoute: ActivatedRoute = inject(ActivatedRoute)

  pageConfig$: Observable<QdPageConfig> = this.translateService
    .stream('i18n.prezius.hallmarking.positionList.title', {
      orderBusiness: this.orderBusinessId
    })
    .pipe(
      map(title => ({
        title: {
          i18n: title
        },
        pageType: 'custom'
      }))
    );

   sectionConfig: QdSectionConfig = {
      title: {
        i18n: 'i18n.prezius.hallmarking.positionList.table.title'},
      actions: [
        {
          type: 'qrScan',
          label: { i18n: '' },
          icon: 'barcodeScan',
          handler: () => this.openQrScanModal()
        }
      ]
    }

  public positionListTableData: Observable<QdTableData<PositionListTableDefinition>>;
  public positionListTableConfig: QdTableConfig<PositionListTableDefinition> = {
    columns: [
      {
        column: 'positionNumber',
        type: 'integer'
      },
      {
        column: 'goodsType',
        type: 'text'
      },
      {
        column: 'metals',
        type: 'text'
      },
      {
        column: 'batchCount',
        type: 'integer'
      },
      {
        column: 'pieceCount',
        type: 'integer'
      },
      {
        column: 'hallmarkingType',
        type: 'text'
      },
      {
        column: 'mechanicalHallmarkingCount',
        type: 'integer'
      },
      {
        column: 'laserHallmarkingCount',
        type: 'integer'
      },
      {
        column: 'hallmarkingDone',
        type: 'boolean'
      }
    ],
    mainColumn: 'goodsType',
    secondaryActions: [
      {
        type: 'edit',
        isDisabled: data => {
          return !data.hallmarkable;
        },
        handler: data => {
          this.openPositionDetailsModal(data.rowData.id.toString());
        }
      }
    ],
    i18ns: 'i18n.prezius.hallmarking.positionList.table',
    uid: 'positionList.table',
    emptyStateView: {
      action: false
    }
  };

  private resolvedPositionList: PositionListItem[] = [];

  get orderBusinessId() {
    return this.hallmarkingService.orderBusinessId;
  }

  ngOnInit(): void {
    this.updatePositionListTableData();
    this.translateService.onLangChange.subscribe((): void => {
      this.updatePositionListTableData();
    });
    this.hallmarkingService.positionList$.subscribe((positionList: PositionListItem[]): void => {
      this.resolvedPositionList = positionList;
    });

    this.activatedRoute.queryParams.subscribe((params: Params): void => {
      if (params['pos']) {
        const positionToOpen = this.getPositionByNumber(params['pos']);
        if (positionToOpen) {
          this.openPositionDetailsModal(positionToOpen.id);
        }
      }
    });
  }

  private updatePositionListTableData(): void {
    this.positionListTableData = this.hallmarkingService.positionList$.pipe(
      map((positionList: PositionListItem[]) =>
        positionList.map((positionListItem: PositionListItem) => ({
          id: positionListItem.id,
          positionNumber: positionListItem.positionNumber,
          goodsType: this.getFormattedGoodsType(positionListItem),
          metals: this.getFormattedMetals(positionListItem),
          batchCount: positionListItem.batchCount,
          pieceCount: positionListItem.pieceCount,
          hallmarkingType: this.getFormattedHallmarkingType(positionListItem),
          hallmarkingDone: positionListItem.hallmarkingDone,
          mechanicalHallmarkingCount: this.getFormattedMechanicalHallmarkingCount(positionListItem),
          laserHallmarkingCount: this.getFormattedLaserHallmarkingCount(positionListItem),
          hallmarkable: positionListItem.hallmarkable
        }))
      )
    );
  }

  private getFormattedGoodsType(position: PositionListItem): string {
    return this.translateService.instant('i18n.prezius.hallmarking.positionList.goodsType.' + position.goodsType);
  }

  private getFormattedMetals(position: PositionListItem): string {
    let metals: string = '';
    if (position.hasGold) {
      metals += 'Au, ';
    }
    if (position.hasSilver) {
      metals += 'Ag, ';
    }
    if (position.hasPlatinum) {
      metals += 'Pt, ';
    }
    if (position.hasPalladium) {
      metals += 'Pd, ';
    }
    return metals.slice(0, -2);
  }

  private getFormattedHallmarkingType(position: PositionListItem): string {
    return this.translateService.instant(
      'i18n.prezius.hallmarking.positionList.hallmarkingType.' + position.hallmarkingType
    );
  }

  private getFormattedHallmarkingMethodCount(singleCount: number, doubleCount: number) {
    return (
      `${singleCount} ` +
      this.translateService.instant('i18n.prezius.hallmarking.positionList.hallmarkingMethodCount.single') +
      ` / ${doubleCount} ` +
      this.translateService.instant('i18n.prezius.hallmarking.positionList.hallmarkingMethodCount.double')
    );
  }

  private getFormattedMechanicalHallmarkingCount(position: PositionListItem): string {
    return this.getFormattedHallmarkingMethodCount(
      position.singleMechanicalHallmarkingCount,
      position.doubleMechanicalHallmarkingCount
    );
  }

  private getFormattedLaserHallmarkingCount(position: PositionListItem): string {
    return this.getFormattedHallmarkingMethodCount(
      position.singleLaserHallmarkingCount,
      position.doubleLaserHallmarkingCount
    );
  }

  public openPositionDetailsModal(positionId: string): void {
    const subscription = this.hallmarkingService.fetchPositionDetails(positionId)
      .pipe(
        combineLatestWith(this.translateService.get('i18n.prezius.hallmarking.positionDetails.title')),
      )
      .subscribe(([positionDetails, title]: [PositionDetails, string]): void => {
      this.dialogService.open(PositionDetailsComponent, {
        dialogSize: QdDialogSize.Default,
        title: { i18n: title.concat(' ', positionDetails.positionNumber.toString()) },
        hideCloseHeaderButton: false,
      }).closed.subscribe((): void => {
        // Reload position list on modal close to update hallmarking aggregated data in table
        this.hallmarkingService.fetchPositionList().subscribe();
      });
      subscription.unsubscribe();
    });
  }

  private getPositionByNumber(positionNumber: string): PositionListItem {
    return this.resolvedPositionList.find((position: PositionListItem): boolean => position.positionNumber.toString() === positionNumber);
  }

  openQrScanModal(): void {
    this.dialogService.open(QrScanDialogComponent, {
      dialogSize: QdDialogSize.Default,
      title: { i18n: 'i18n.prezius.hallmarking.qrScanModal.title' },
      hideCloseHeaderButton: false,
    }).closed.subscribe((dialogResult: QrScanModalResult | string): void => {
      if (!dialogResult || typeof dialogResult === 'string') {
        return;
      }

      if (this.hallmarkingService.orderBusinessId != dialogResult.orderBusinessId) {
        this.router.navigate(['views/hallmarkings'], {
          queryParams: {
            'order-business-id': dialogResult.orderBusinessId,
            pos: dialogResult.positionNumber
          }
        });
        return;
      }

      const positionToOpen: PositionListItem = this.getPositionByNumber(dialogResult.positionNumber);
      if (!positionToOpen) {
        return;
      } else {
        this.openPositionDetailsModal(positionToOpen.id);
      }
    });
  }
}
