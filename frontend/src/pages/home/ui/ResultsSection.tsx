import {
    Badge,
    Center,
    Group,
    Loader,
    Pagination,
    Stack,
    Text,
    Title,
    Paper,
    ThemeIcon,
} from "@mantine/core";
import { IconInfoCircle } from "@tabler/icons-react";
import type { RoomVM } from "../../../features/rooms/model/roomsTypes.ts";
import type { SortFilterState } from "./sortFilter.ts";
import { SortFilterPopover } from "./SortFilterPopover.tsx";
import { RoomGrid } from "./RoomGrid.tsx";
import { useTranslation } from "react-i18next";
import { formatForUi } from "../../../shared/lib/dateTime.ts";

interface ResultsSectionProps {
    rooms: RoomVM[];
    from: string | null;
    to: string | null;
    persons: number | null;
    page: number;
    size: number;
    totalElements: number;
    loading: boolean;
    fetching: boolean;
    error: boolean;
    sortFilter: SortFilterState;
    onSortFilterChange: (sf: SortFilterState) => void;
    onPageChange: (nextPage: number) => void;
    onRoomDetail: (room: RoomVM) => void;
    onRoomReserve: (room: RoomVM) => void;
}

export const ResultsSection = ({
                                   rooms,
                                   from,
                                   to,
                                   persons,
                                   page,
                                   size,
                                   totalElements,
                                   loading,
                                   fetching,
                                   error,
                                   sortFilter,
                                   onSortFilterChange,
                                   onPageChange,
                                   onRoomDetail,
                                   onRoomReserve,
                               }: ResultsSectionProps) => {
    const { t: transl, i18n } = useTranslation();
    const uiLocale = i18n.language.startsWith("cs") ? "cs-CZ" : "en-US";
    const totalPages = Math.max(1, Math.ceil(totalElements / size));
    const pageUi = Math.min(totalPages, page + 1);
    const hasRange = Boolean(from && to);

    if (loading) {
        return (
            <Center h={200}>
                <Loader />
            </Center>
        );
    }

    if (error) {
        return <Text c="red">{transl("home.results.errorLoading")}</Text>;
    }

    return (
        <Stack gap="md">
            <Group justify="space-between" align="flex-end">
                <Stack gap={6}>
                    <Title order={3}>{transl("home.results.title")}</Title>

                    <Group gap="xs" wrap="wrap">
                        {hasRange ? (
                            <>
                                <Badge>
                                    {formatForUi(from, uiLocale)} → {formatForUi(to, uiLocale)}
                                </Badge>
                                {persons != null && (
                                    <Badge>{transl("home.results.personsBadge", { count: persons })}</Badge>
                                )}
                            </>
                        ) : (
                            <Text c="dimmed" size="sm">
                                {transl("home.results.allAvailableHint")}
                            </Text>
                        )}

                        <Text c="dimmed" size="sm">
                            {transl("home.results.pageInfo", { page: pageUi, total: totalPages })}
                        </Text>

                        {fetching && <Loader size="xs" />}
                    </Group>
                </Stack>

                <SortFilterPopover
                    value={sortFilter}
                    onChange={onSortFilterChange}
                    total={totalElements}
                    visible={rooms.length}
                />
            </Group>

            {rooms.length === 0 ? (
                <Center mih={260}>
                    <Paper withBorder radius="lg" p="xl" w="100%" maw={720}>
                        <Stack gap="md" align="center">
                            <ThemeIcon size={30} radius="xl" variant="light">
                                <IconInfoCircle size={30} />
                            </ThemeIcon>

                            <Text fw={400} size="lg" ta="center">
                                {hasRange
                                    ? transl("home.results.empty.withRange")
                                    : transl("home.results.empty.withoutRange")}
                            </Text>
                        </Stack>
                    </Paper>
                </Center>
            ) : (
                <RoomGrid rooms={rooms} onRoomDetail={onRoomDetail} onRoomReserve={onRoomReserve} />
            )}

            <Group justify="center">
                <Pagination total={totalPages} value={pageUi} onChange={(p) => onPageChange(p - 1)} />
            </Group>
        </Stack>
    );
};
