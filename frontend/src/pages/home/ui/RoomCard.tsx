import { Badge, Box, Button, Card, Group, Image, Stack, Text } from "@mantine/core";
import { useState } from "react";
import type { LocationVM } from "../../../features/rooms/model/roomsTypes.ts";
import { useTranslation } from "react-i18next";

interface RoomCardProps {
    room: {
        id: number;
        title: string;
        location: LocationVM;
        capacity: number;
        equipment: string[];
        imageUrl?: string | null;
    };
    onDetail?: () => void;
    onReserve?: () => void;
}

export const RoomCard = (props: RoomCardProps) => {
    const { room, onDetail, onReserve } = props;
    const { t: transl } = useTranslation();
    const [imgFailed, setImgFailed] = useState(false);
    const url = room.imageUrl?.trim();
    const showImage = Boolean(url) && !imgFailed;
    const equipmentLabel = (e: string): string =>
        transl(`home.roomCard.enums.equipment.${e}`, { defaultValue: e });
    const equipmentItems = room.equipment.slice(0, 3).map(equipmentLabel).join(", ");
    const hasEquipment = room.equipment.length > 0;
    const roomTitle = room.title?.trim() ? room.title : transl("common.room.titleWithNumber", { id: room.id });

    return (
        <Card withBorder radius="xl" p="lg">
            <Stack gap="sm">
                {showImage ? (
                    <Image
                        src={room.imageUrl!}
                        h={140}
                        radius={14}
                        fit="cover"
                        alt={roomTitle}
                        onError={() => setImgFailed(true)}
                    />
                ) : (
                    <Box
                        h={140}
                        style={{
                            borderRadius: 14,
                            background: "var(--mantine-color-gray-1)",
                        }}
                    />
                )}

                <Stack gap={2}>
                    <Text fw={700} size="lg">
                        {roomTitle}
                    </Text>
                </Stack>

                <Group gap="xs">
                    <Badge variant="light" radius="md">
                        {transl("home.roomCard.badges.capacity", { count: room.capacity })}
                    </Badge>
                </Group>

                <Group gap="xs">
                    <Badge variant="light" radius="md">
                        {hasEquipment
                            ? transl("home.roomCard.badges.equipment", { items: equipmentItems })
                            : transl("home.roomCard.badges.equipment", {
                                items: transl("home.roomCard.badges.noEquipment"),
                            })}
                    </Badge>
                </Group>

                <Group justify="space-between" mt="xs">
                    <Button variant="light" onClick={onDetail}>
                        {transl("home.roomCard.actions.detail")}
                    </Button>
                    <Button onClick={onReserve}>{transl("home.roomCard.actions.reserve")}</Button>
                </Group>
            </Stack>
        </Card>
    );
};