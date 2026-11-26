import {GoodsType} from '../enums/GoodsType';
import {HallmarkingListItem} from './HallmarkingListItem';

export interface PositionDetails {
  id: string;
  positionNumber: number;
  orderId: string;
  orderBusinessId: string;
  goodsType: GoodsType;
  batchCount: number;
  pieceCount: number;
  hasSilver: boolean;
  hasGold: boolean;
  hasPlatinum: boolean;
  hasPalladium: boolean;
  hallmarkingDone: boolean;
  hallmarkings: HallmarkingListItem[];
}
