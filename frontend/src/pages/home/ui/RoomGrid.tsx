import { SimpleGrid } from "@mantine/core";
import { RoomCard } from "./RoomCard.tsx";
import type { RoomVM } from "../../../features/rooms/model/roomsTypes.ts";

interface RoomsGridProps {
    rooms: RoomVM[];
    onRoomDetail?: (room: RoomVM) => void;
    onRoomReserve?: (room: RoomVM) => void;
}

export const RoomGrid = ({ rooms, onRoomDetail, onRoomReserve }: RoomsGridProps) => (
    <SimpleGrid cols={{ base: 1, sm: 2, lg: 3 }} spacing="md" verticalSpacing="md">
        {rooms.map((room) => (
            <RoomCard
                key={room.id}
                room={room}
                onDetail={() => onRoomDetail?.(room)}
                onReserve={() => onRoomReserve?.(room)}
            />
        ))}
    </SimpleGrid>
);