import {HallmarkingType} from "../enums/HallmarkingType";
import {HallmarkingMethod} from "../enums/HallmarkingMethod";

export interface HallmarkingListItem {
  id: string;
  hallmarkingType: HallmarkingType;
  hallmarkingMethod: HallmarkingMethod;
  hallmarkingToolReference: string;
}
