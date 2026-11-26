import { GoodsType } from '../enums/GoodsType';
import { HallmarkingType } from '../enums/HallmarkingType';

export interface PositionListItem {
  id: string;
  positionNumber: number;
  goodsType: GoodsType;
  batchCount: number;
  pieceCount: number;
  hallmarkingType: HallmarkingType;
  hallmarkingDone: boolean;
  hasSilver: boolean;
  hasGold: boolean;
  hasPlatinum: boolean;
  hasPalladium: boolean;
  singleMechanicalHallmarkingCount: number;
  singleLaserHallmarkingCount: number;
  doubleMechanicalHallmarkingCount: number;
  doubleLaserHallmarkingCount: number;
  hallmarkable: boolean;
}
