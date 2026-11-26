import {HallmarkingType} from '../enums/HallmarkingType';
import {HallmarkingMethod} from '../enums/HallmarkingMethod';

export interface HallmarkingCreation {
  positionId: string;
  hallmarkingType: HallmarkingType;
  hallmarkingMethod: HallmarkingMethod;
  hallmarkingToolReference: string;
}
