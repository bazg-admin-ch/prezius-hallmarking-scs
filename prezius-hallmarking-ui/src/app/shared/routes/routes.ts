import { Routes } from '@angular/router';
import { QdApplicationRoleFilter, QdAuthorizationGuard } from '@quadrel-enterprise-ui/auth';
import { HallmarkingResolverService } from '../../hallmarking-resolver.service';
import { PositionListComponent } from '../../position-list/position-list.component';
import { OrdersRedirectGuard } from '../../orders-redirect-guard';
import { NoAccessComponent } from '../../no-access/no-access.component';
import {LayoutComponent} from '../../layout/layout.component';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'views/hallmarkings',
    pathMatch: 'full'
  },
  {
    path: 'orders',
    canActivate: [OrdersRedirectGuard],
    component: OrdersRedirectGuard
  },
  {
    path: 'views',
    component: LayoutComponent,
    canActivate: [QdAuthorizationGuard],
    data: {
      roleFilter: [
        QdApplicationRoleFilter.hasRoleForAllPartners({
          system: 'prezius',
          resource: 'hallmarking',
          operation: 'read'
        })
      ]
    },
    children: [
      {
        path: 'hallmarkings',
        component: PositionListComponent,
        canLoad: [QdAuthorizationGuard],
        runGuardsAndResolvers: 'always',
        resolve: {
          positionList: HallmarkingResolverService
        },
        data: {
          isHome: true,
          name: 'hallmarkings',
          description: '',
          isInternal: false,
          pageLevel: 'detail',
          previousHref: 'orders',
        }
      }
    ]
  },
  {
    path: 'Forbidden',
    component: NoAccessComponent
  },
  {
    path: '**',
    redirectTo: 'views/hallmarkings'
  }
];
