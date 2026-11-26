import {HallmarkingType} from "../enums/HallmarkingType";
import {HallmarkingMethod} from "../enums/HallmarkingMethod";

export interface HallmarkingUpdate {
  hallmarkingType: HallmarkingType;
  hallmarkingMethod: HallmarkingMethod;
  hallmarkingToolReference: string;
}
