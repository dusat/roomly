import type {ReservationDto} from "../../reservations/model/reservationsTypes.ts";

export type EquipmentType = "TV" | "WASHING_MACHINE" | "FRIDGE";
export type BuildingType = "APARTMENT_BUILDING" | "FAMILY_HOUSE" | "OTHER";

export interface RoomDto {
    id: number;
    active: boolean;
    location: LocationDto;
    personCapacity: number;
    equipment: EquipmentType[];
    reservations: ReservationDto[];
    photoUrl?: string | null;
    buildingType: BuildingType;
    floor: number;
    hasElevator: boolean;
    airConditioned: boolean;
    wheelChairAccessible: boolean;
}

export interface LocationDto {
    id: number;
    country: string;
    city: string;
    street?: string;
    streetNumber: string;
}

export interface LocationVM {
    country: string;
    city: string;
    street?: string;
    streetNumber: string;
}

export interface RoomVM {
    id: number;
    title: string;
    location: LocationVM;
    capacity: number;
    equipment: EquipmentType[];
    imageUrl?: string | null;
    buildingType: BuildingType;
    floor: number;
    hasElevator: boolean;
    airConditioned: boolean;
    wheelChairAccessible: boolean;
}

export interface Page<T> {
    content: T[];
    totalElements: number;
    number: number;
    size: number;
    totalPages?: number;
    first?: boolean;
    last?: boolean;
}

export const toRoomVM = (room: RoomDto): RoomVM => ({
    id: room.id,
    title: "",
    location: {
        country: room.location.country,
        city: room.location.city,
        street: room.location.street ?? "",
        streetNumber: room.location.streetNumber,
    },
    capacity: room.personCapacity,
    equipment: room.equipment,
    imageUrl: room.photoUrl ?? null,
    buildingType: room.buildingType,
    floor: room.floor,
    hasElevator: room.hasElevator,
    airConditioned: room.airConditioned,
    wheelChairAccessible: room.wheelChairAccessible,
});