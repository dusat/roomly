import {
    Badge,
    Box,
    Card,
    Divider,
    Group,
    Image,
    SimpleGrid,
    Stack,
    Text,
} from "@mantine/core";
import { useState } from "react";
import type { BuildingType, EquipmentType, LocationVM, RoomVM } from "../../features/rooms/model/roomsTypes.ts";
import {
    IconMapPin,
    IconUsers,
    IconBuilding,
    IconStairsUp,
    IconElevator,
    IconSnowflake,
    IconWheelchair,
    IconDeviceTv,
    IconFridge,
    IconWashMachine,
} from "@tabler/icons-react";
import { InfoItem } from "../../shared/ui/InfoItem.tsx";
import { useTranslation } from "react-i18next";


interface RoomDetailCardProps {
    room: RoomVM;
}

const toBuildingTypeKey = (e: BuildingType | string): string => {
    switch (e) {
        case "APARTMENT_BUILDING":
        case "FAMILY_HOUSE":
        case "OTHER":
            return `roomDetail.enums.buildingType.${e}`;
        default:
            return "";
    }
};

const toEquipmentKey = (e: EquipmentType | string): string => {
    switch (e) {
        case "TV":
        case "FRIDGE":
        case "WASHING_MACHINE":
            return `roomDetail.enums.equipment.${e}`;
        default:
            return "";
    }
};

export const RoomDetailCard = (props: RoomDetailCardProps) => {
    const { room } = props;
    const { t: transl } = useTranslation();
    const [imgFailed, setImgFailed] = useState(false);
    const url = room.imageUrl?.trim() ?? "";
    const showImage = url.length > 0 && !imgFailed;

    const formatLocation = (location: LocationVM): string => {
        const streetPart = location.street
            ? `${location.street} ${location.streetNumber}`
            : location.streetNumber;
        return `${location.city}, ${streetPart}`;
    };

    const formatYesNo = (v: boolean | null | undefined): string => {
        if (v === true) return transl("roomDetail.values.yes");
        if (v === false) return transl("roomDetail.values.no");
        return transl("roomDetail.values.unknown");
    };

    const formatYesNoTone = (v: boolean | null | undefined) => {
        if (v === true) return "success" as const;
        return "dimmed" as const;
    };

    const getEquipmentIcon = (eq: EquipmentType) => {
        switch (eq) {
            case "TV":
                return <IconDeviceTv size={16} />;
            case "FRIDGE":
                return <IconFridge size={16} />;
            case "WASHING_MACHINE":
                return <IconWashMachine size={16} />;
            default:
                return null;
        }
    };

    const buildingTypeKey = toBuildingTypeKey(room.buildingType);
    const buildingTypeLabel = buildingTypeKey ? transl(buildingTypeKey) : String(room.buildingType);
    const roomTitle = room.title?.trim() ? room.title : transl("common.room.titleWithNumber", { id: room.id });

    return (
        <Card withBorder radius="xl" p="xl" shadow="sm">
            <Stack gap="lg">
                {showImage ? (
                    <Image
                        src={room.imageUrl!}
                        h={320}
                        radius="lg"
                        fit="cover"
                        alt={roomTitle}
                        onError={() => setImgFailed(true)}
                    />
                ) : (
                    <Box
                        h={320}
                        style={{
                            borderRadius: "var(--mantine-radius-lg)",
                            background: "var(--mantine-color-gray-2)",
                            display: "flex",
                            alignItems: "center",
                            justifyContent: "center",
                        }}
                    >
                        <Text c="dimmed">{transl("roomDetail.image.unavailable")}</Text>
                    </Box>
                )}

                <Stack gap="sm">
                    <Text fw={700} size="md">
                        {transl("roomDetail.sections.main")}
                    </Text>

                    <SimpleGrid cols={{ base: 1, sm: 1, md: 2 }} spacing="md" verticalSpacing="md">
                        <InfoItem
                            icon={<IconMapPin size={22} stroke={1.5} />}
                            label={transl("roomDetail.labels.location")}
                            value={formatLocation(room.location)}
                            tone="primary"
                            accentColor="blue"
                            clampLabel={false}
                        />

                        <InfoItem
                            icon={<IconUsers size={22} stroke={1.5} />}
                            label={transl("roomDetail.labels.capacity")}
                            value={transl("roomDetail.values.capacityPersons", { count: room.capacity })}
                            tone="primary"
                            accentColor="blue"
                        />

                        <InfoItem
                            icon={<IconBuilding size={22} stroke={1.5} />}
                            label={transl("roomDetail.labels.buildingType")}
                            value={buildingTypeLabel}
                            tone="primary"
                            accentColor="blue"
                        />

                        <InfoItem
                            icon={<IconStairsUp size={22} stroke={1.5} />}
                            label={transl("roomDetail.labels.floor")}
                            value={room.floor ?? transl("roomDetail.values.unknown")}
                            tone="primary"
                            accentColor="blue"
                        />
                    </SimpleGrid>
                </Stack>

                <Divider />

                <Stack gap="sm">
                    <Text fw={700} size="md">
                        {transl("roomDetail.sections.features")}
                    </Text>

                    <SimpleGrid cols={{ base: 1, sm: 1, md: 2 }} spacing="md" verticalSpacing="md">
                        <InfoItem
                            icon={<IconElevator size={22} stroke={1.5} />}
                            label={transl("roomDetail.labels.elevator")}
                            value={formatYesNo(room.hasElevator)}
                            valueTone={formatYesNoTone(room.hasElevator)}
                            tone="muted"
                            accentColor="cyan"
                        />

                        <InfoItem
                            icon={<IconSnowflake size={22} stroke={1.5} />}
                            label={transl("roomDetail.labels.airConditioning")}
                            value={formatYesNo(room.airConditioned)}
                            valueTone={formatYesNoTone(room.airConditioned)}
                            tone="muted"
                            accentColor="cyan"
                        />

                        <InfoItem
                            icon={<IconWheelchair size={22} stroke={1.5} />}
                            label={transl("roomDetail.labels.wheelchairAccess")}
                            value={formatYesNo(room.wheelChairAccessible)}
                            valueTone={formatYesNoTone(room.wheelChairAccessible)}
                            tone="muted"
                            accentColor="cyan"
                            clampLabel
                        />
                    </SimpleGrid>
                </Stack>

                <Divider />

                {room.equipment.length > 0 ? (
                    <Stack gap="sm">
                        <Group justify="space-between">
                            <Text fw={700} size="md">
                                {transl("roomDetail.sections.equipment")}
                            </Text>
                        </Group>

                        <Group gap="sm">
                            {room.equipment.map((eq) => {
                                const key = toEquipmentKey(eq);
                                const label = key ? transl(key) : String(eq);

                                return (
                                    <Badge
                                        key={eq}
                                        variant="light"
                                        leftSection={getEquipmentIcon(eq as EquipmentType)}
                                        radius="md"
                                    >
                                        {label}
                                    </Badge>
                                );
                            })}
                        </Group>
                    </Stack>
                ) : (
                    <Text c="dimmed" size="sm">
                        {transl("roomDetail.empty.noSpecialEquipment")}
                    </Text>
                )}
            </Stack>
        </Card>
    );
};