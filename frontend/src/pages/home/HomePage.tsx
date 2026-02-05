import { Divider, Modal, Stack, Text } from "@mantine/core";
import { useState } from "react";
import { PageContainer } from "../../shared/ui/PageContainer.tsx";
import { HeroSection } from "./ui/HeroSection.tsx";
import { SearchCard } from "./ui/SearchCard.tsx";
import { ResultsSection } from "./ui/ResultsSection.tsx";
import { useGetActiveRoomsQuery, useGetAvailableRoomsQuery } from "../../features/rooms/api/roomsApi.ts";
import { type RoomVM, toRoomVM } from "../../features/rooms/model/roomsTypes.ts";
import { buildSortParam, DEFAULT_SORT_FILTER, type SortFilterState } from "./ui/sortFilter.ts";
import { RoomDetailCard } from "../room-detail/RoomDetailCard";
import { FeatureUnavailable } from "../../shared/ui/FeatureUnavailable.tsx";
import { DEFAULT_PAGE_INDEX, DEFAULT_PAGE_SIZE } from "../../shared/constants/pagination";
import type { DraftRange, SearchCriteria } from "../../features/rooms/model/searchTypes.ts";
import { useTranslation } from "react-i18next";

type Mode = "ACTIVE_ROOMS" | "AVAILABLE_ROOMS";

export const HomePage = () => {
    const size = DEFAULT_PAGE_SIZE;
    const { t: transl } = useTranslation();
    const [mode, setMode] = useState<Mode>("ACTIVE_ROOMS");
    const [page, setPage] = useState(DEFAULT_PAGE_INDEX);
    const [detailOpened, setDetailOpened] = useState(false);
    const [selectedRoom, setSelectedRoom] = useState<RoomVM | null>(null);
    const [reservationOpened, setReservationOpened] = useState(false);
    const [reservationRoom, setReservationRoom] = useState<RoomVM | null>(null);
    const [uiDraft, setUiDraft] = useState<DraftRange | null>(null);
    const [appliedSortFilter, setAppliedSortFilter] = useState<SortFilterState>(DEFAULT_SORT_FILTER);
    const [confirmedSearchCriteria, setConfirmedSearchCriteria] = useState<SearchCriteria | null>(null);

    const activeRoomsQuery = useGetActiveRoomsQuery(
        {
            page,
            size,
            sort: buildSortParam(appliedSortFilter),
            equipment: appliedSortFilter.equipment,
        },
        { skip: mode !== "ACTIVE_ROOMS" }
    );

    const availableRoomsQuery = useGetAvailableRoomsQuery(
        {
            from: confirmedSearchCriteria?.from ?? "",
            to: confirmedSearchCriteria?.to ?? "",
            persons: confirmedSearchCriteria?.persons,
            page,
            size,
            sort: buildSortParam(appliedSortFilter),
            equipment: appliedSortFilter.equipment,
        },
        {
            skip: mode !== "AVAILABLE_ROOMS" || confirmedSearchCriteria === null,
        }
    );

    const currentQuery = mode === "AVAILABLE_ROOMS" ? availableRoomsQuery : activeRoomsQuery;
    const rooms: RoomVM[] = (currentQuery.data?.content ?? []).map(toRoomVM);

    const handleSortFilterChange = (sf: SortFilterState) => {
        setAppliedSortFilter(sf);
        setPage(0);
    };

    const handleRoomDetail = (room: RoomVM) => {
        setSelectedRoom(room);
        setDetailOpened(true);
    };

    const handleRoomReserve = (room: RoomVM) => {
        setReservationRoom(room);
        setReservationOpened(true);
    };

    const handleSearchSubmit = (criteria: SearchCriteria) => {
        setConfirmedSearchCriteria(criteria);
        setMode("AVAILABLE_ROOMS");
        setPage(0);
    };

    const handleSearchClear = () => {
        setConfirmedSearchCriteria(null);
        setMode("ACTIVE_ROOMS");
        setPage(0);
    };

    const handleDetailClose = () => {
        setDetailOpened(false);
    };

    const handleReservationClose = () => {
        setReservationOpened(false);
    };

    return (
        <PageContainer>
            <Stack gap="lg">
                <HeroSection />
                <SearchCard onDraftChange={setUiDraft} onSubmit={handleSearchSubmit} onClear={handleSearchClear} />
                <Divider />
                <ResultsSection
                    rooms={rooms}
                    from={uiDraft?.from ?? confirmedSearchCriteria?.from ?? null}
                    to={uiDraft?.to ?? confirmedSearchCriteria?.to ?? null}
                    persons={confirmedSearchCriteria?.persons ?? null}
                    page={currentQuery.data?.number ?? page}
                    size={currentQuery.data?.size ?? size}
                    totalElements={currentQuery.data?.totalElements ?? 0}
                    loading={currentQuery.isLoading}
                    fetching={currentQuery.isFetching}
                    error={currentQuery.isError}
                    sortFilter={appliedSortFilter}
                    onSortFilterChange={handleSortFilterChange}
                    onPageChange={setPage}
                    onRoomDetail={handleRoomDetail}
                    onRoomReserve={handleRoomReserve}
                />
                <Modal
                    opened={detailOpened}
                    onClose={handleDetailClose}
                    centered
                    size="md"
                    overlayProps={{ blur: 3 }}
                    withCloseButton
                    onExitTransitionEnd={() => setSelectedRoom(null)}
                    title={
                        selectedRoom ? (
                            <Text fw={600} size="lg">
                                {transl("home.modals.roomDetailTitle", { id: selectedRoom.id })}
                            </Text>
                        ) : null
                    }
                >
                    {selectedRoom && <RoomDetailCard room={selectedRoom} />}
                </Modal>
                <Modal
                    opened={reservationOpened}
                    onClose={handleReservationClose}
                    centered
                    size="md"
                    overlayProps={{ blur: 3 }}
                    withCloseButton
                    onExitTransitionEnd={() => setReservationRoom(null)}
                    title={
                        reservationRoom ? (
                            <Text fw={600} size="lg">
                                {transl("home.modals.reservationTitle", { id: reservationRoom.id })}
                            </Text>
                        ) : null
                    }
                >
                    {reservationRoom && (
                        <FeatureUnavailable message={transl("home.reservation.unavailableInDemo")} showBackHome={false} />
                    )}
                </Modal>
            </Stack>
        </PageContainer>
    );
};