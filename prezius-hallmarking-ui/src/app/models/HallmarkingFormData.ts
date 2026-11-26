import {HallmarkingType} from "../enums/HallmarkingType";
import {HallmarkingMethod} from "../enums/HallmarkingMethod";

export interface HallmarkingFormData {
  id: string;
  hallmarkingType: HallmarkingType;
  hallmarkingMethod: HallmarkingMethod;
  hallmarkingToolReference: string;
}
