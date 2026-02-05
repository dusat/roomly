import {
    Badge,
    Button,
    Checkbox,
    Divider,
    Group,
    Popover,
    Select,
    Stack,
    Text,
} from "@mantine/core";
import type { EquipmentType } from "../../../features/rooms/model/roomsTypes.ts";
import { DEFAULT_SORT_FILTER, type SortFilterState, type SortMode } from "./sortFilter.ts";
import { useTranslation } from "react-i18next";

interface Props {
    value: SortFilterState;
    onChange: (value: SortFilterState) => void;
    total: number;
    visible: number;
}

const isEquipmentType = (x: string): x is EquipmentType =>
    x === "TV" || x === "WASHING_MACHINE" || x === "FRIDGE";

const isSortMode = (x: string | null): x is SortMode =>
    x === "ID" || x === "CAPACITY_ASC" || x === "CAPACITY_DESC";

export const SortFilterPopover = ({ value, onChange, total, visible }: Props) => {
    const { t: transl } = useTranslation();
    const activeCount = (value.sortMode !== "ID" ? 1 : 0) + (value.equipment.length > 0 ? 1 : 0);

    return (
        <Popover width={280} position="bottom-end" shadow="md">
            <Popover.Target>
                <Button variant="default">
                    {transl("home.sortFilter.button.label")}
                    {activeCount > 0 && (
                        <Badge ml="xs" size="sm">
                            {activeCount}
                        </Badge>
                    )}
                </Button>
            </Popover.Target>

            <Popover.Dropdown>
                <Stack gap="sm">
                    <Stack gap={4}>
                        <Text fw={600} size="sm">
                            {transl("home.sortFilter.sections.sorting")}
                        </Text>

                        <Select
                            value={value.sortMode}
                            onChange={(v) =>
                                onChange({ ...value, sortMode: isSortMode(v) ? v : "ID" })
                            }
                            data={[
                                { value: "ID", label: transl("home.sortFilter.sortingOptions.ID") },
                                {
                                    value: "CAPACITY_ASC",
                                    label: transl("home.sortFilter.sortingOptions.CAPACITY_ASC"),
                                },
                                {
                                    value: "CAPACITY_DESC",
                                    label: transl("home.sortFilter.sortingOptions.CAPACITY_DESC"),
                                },
                            ]}
                        />
                    </Stack>

                    <Divider />

                    <Stack gap={4}>
                        <Text fw={600} size="sm">
                            {transl("home.sortFilter.sections.equipment")}
                        </Text>

                        <Checkbox.Group
                            value={value.equipment}
                            onChange={(v) => onChange({ ...value, equipment: v.filter(isEquipmentType) })}
                        >
                            <Stack gap={2}>
                                <Checkbox value="TV" label={transl("home.sortFilter.equipmentOptions.TV")} />
                                <Checkbox
                                    value="WASHING_MACHINE"
                                    label={transl("home.sortFilter.equipmentOptions.WASHING_MACHINE")}
                                />
                                <Checkbox
                                    value="FRIDGE"
                                    label={transl("home.sortFilter.equipmentOptions.FRIDGE")}
                                />
                            </Stack>
                        </Checkbox.Group>
                    </Stack>

                    <Divider />

                    <Group justify="space-between">
                        <Text size="xs" c="dimmed">
                            {visible} / {total}
                        </Text>

                        <Button
                            size="xs"
                            variant="subtle"
                            onClick={() => onChange(DEFAULT_SORT_FILTER)}
                        >
                            {transl("home.sortFilter.actions.reset")}
                        </Button>
                    </Group>
                </Stack>
            </Popover.Dropdown>
        </Popover>
    );
};