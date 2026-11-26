import {Injectable, inject} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {BehaviorSubject, switchMap, tap} from 'rxjs';
import {appEnvironment} from '../../environments/environment';
import {HallmarkingFormData} from '../models/HallmarkingFormData';
import {PositionListItem} from '../models/PositionListItem';
import {PositionDetails} from '../models/PositionDetails';
import {HallmarkingUpdate} from '../models/HallmarkingUpdate';
import {HallmarkingCreation} from '../models/HallmarkingCreation';
import {QdAuthorizationService} from '@quadrel-enterprise-ui/auth';

@Injectable({
  providedIn: 'root'
})
export class HallmarkingService {
  private httpClient = inject(HttpClient);
  private authorizationService = inject(QdAuthorizationService);

  public orderBusinessId = null;
  public orderId = null;
  public positionList = new BehaviorSubject<PositionListItem[]>([]);
  public positionDetails = new BehaviorSubject<PositionDetails>(null);
  private _hasCreateHallmarkingRole = false;
  private _hasUpdateHallmarkingRole = false;
  private _hasDeleteHallmarkingRole = false;

  constructor() {
    this.authorizationService
      .hasRoleForAllPartners({
        resource: 'hallmarking',
        operation: 'create'
      })
      .subscribe(hasRole => (this._hasCreateHallmarkingRole = hasRole));
    this.authorizationService
      .hasRoleForAllPartners({
        resource: 'hallmarking',
        operation: 'update'
      })
      .subscribe(hasRole => (this._hasUpdateHallmarkingRole = hasRole));
    this.authorizationService
      .hasRoleForAllPartners({
        resource: 'hallmarking',
        operation: 'delete'
      })
      .subscribe(hasRole => (this._hasDeleteHallmarkingRole = hasRole));
  }

  get hasCreateHallmarkingRole() {
    return this._hasCreateHallmarkingRole;
  }
  get hasUpdateHallmarkingRole() {
    return this._hasUpdateHallmarkingRole;
  }
  get hasDeleteHallmarkingRole() {
    return this._hasDeleteHallmarkingRole;
  }

  get positionList$() {
    return this.positionList.asObservable();
  }
  get positionDetails$() {
    return this.positionDetails.asObservable();
  }

  fetchPositionList() {
    if (!this.orderId) {
      return;
    }
    return this.httpClient
      .get<PositionListItem[]>(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/positions?orderId=${encodeURIComponent(this.orderId)}`
      )
      .pipe(
        tap(positionList => {
          this.positionList.next(positionList);
        })
      );
  }

  fetchPositionDetails(positionId: string) {
    return this.httpClient
      .get<PositionDetails>(`${appEnvironment.BACKEND_SERVICE_API}api/ui/positions/${encodeURIComponent(positionId)}`)
      .pipe(
        tap((positionDetails: PositionDetails) => {
          this.positionDetails.next(positionDetails);
        })
      );
  }

  setPositionHallmarkingDone(positionId: string) {
    return this.httpClient.put<void>(
      `${appEnvironment.BACKEND_SERVICE_API}api/ui/positions/${encodeURIComponent(positionId)}/done`,
      {}
    );
  }

  getHallmarking(hallmarkingId: string) {
    return this.httpClient
      .get<HallmarkingFormData>(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/hallmarkings/${encodeURIComponent(hallmarkingId)}`
      )
      .pipe(
        tap(hallmarking => {
          const hallmarkingIndex = this.positionDetails.value.hallmarkings.findIndex(h => h.id === hallmarking.id);
          this.positionDetails.value.hallmarkings[hallmarkingIndex] = hallmarking;
          this.positionDetails.next(this.positionDetails.value);
        })
      );
  }

  updateHallmarking(hallmarkingId: string, hallmarkingData: HallmarkingUpdate) {
    return this.httpClient
      .put<void>(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/hallmarkings/${encodeURIComponent(hallmarkingId)}`,
        hallmarkingData
      )
      .pipe(
        switchMap(() => this.getHallmarking(hallmarkingId))
      );
  }

  createHallmarking(hallmarkingData: HallmarkingCreation) {
    return this.httpClient
      .post<HallmarkingFormData>(`${appEnvironment.BACKEND_SERVICE_API}api/ui/hallmarkings`, hallmarkingData)
      .pipe(
        tap(hallmarking => {
          this.positionDetails.value.hallmarkings.push(hallmarking);
          this.positionDetails.next(this.positionDetails.value);
        })
      );
  }

  deleteHallmarking(hallmarkingId: string) {
    return this.httpClient
      .delete<HallmarkingFormData>(
        `${appEnvironment.BACKEND_SERVICE_API}api/ui/hallmarkings/${encodeURIComponent(hallmarkingId)}`
      )
      .pipe(
        tap(() => {
          const hallmarkingIndex = this.positionDetails.value.hallmarkings.findIndex(
            hallmarking => hallmarking.id === hallmarkingId
          );
          this.positionDetails.value.hallmarkings.splice(hallmarkingIndex, 1);
          this.positionDetails.next(this.positionDetails.value);
        })
      );
  }
}
