import {Observable} from 'rxjs';
import {Injectable, inject} from '@angular/core';
import {ServiceUrlsResponseDto, URLService} from '../modules/openapi';

@Injectable({
  providedIn: 'root'
})
export class ServiceUrlsService {
  private readonly serviceUrl = inject(URLService);


  getServiceUrls(): Observable<ServiceUrlsResponseDto> {
    return this.serviceUrl.getServiceUrls();
  }
}
