import type { EquipmentType } from "../../../features/rooms/model/roomsTypes.ts";

export type SortMode = "ID" | "CAPACITY_ASC" | "CAPACITY_DESC";

export interface SortFilterState {
    sortMode: SortMode;
    equipment: EquipmentType[];
}

export const DEFAULT_SORT_FILTER: SortFilterState = {
    sortMode: "ID",
    equipment: [],
};

export const buildSortParam = (sf: SortFilterState): string[] => {
    switch (sf.sortMode) {
        case "CAPACITY_ASC":
            return ["personCapacity,asc", "id,asc"];
        case "CAPACITY_DESC":
            return ["personCapacity,desc", "id,asc"];
        default:
            return ["id,asc"];
    }
};
