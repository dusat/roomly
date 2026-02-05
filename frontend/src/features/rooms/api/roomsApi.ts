import { createApi, fetchBaseQuery } from "@reduxjs/toolkit/query/react";
import type { EquipmentType, Page, RoomDto } from "../model/roomsTypes";

export interface GetActiveRoomsArgs {
    page: number;
    size: number;
    sort?: string[];
    equipment?: EquipmentType[];
}

export interface GetAvailableRoomsArgs {
    from: string;
    to: string;
    persons?: number;
    page: number;
    size: number;
    sort?: string[];
    equipment?: EquipmentType[];
}

const buildParams = (args: {
    page: number;
    size: number;
    from?: string;
    to?: string;
    persons?: number;
    sort?: string[];
    equipment?: EquipmentType[];
}): URLSearchParams => {
    const sp = new URLSearchParams();
    sp.set("page", String(args.page));
    sp.set("size", String(args.size));

    if (args.from !== undefined) sp.set("from", args.from);
    if (args.to !== undefined) sp.set("to", args.to);
    if (args.persons !== undefined) sp.set("persons", String(args.persons));

    (args.sort ?? []).forEach((s) => s && sp.append("sort", s));
    (args.equipment ?? []).forEach((e) => e && sp.append("equipment", e));

    return sp;
};

export const roomsApi = createApi({
    reducerPath: "roomsApi",
    baseQuery: fetchBaseQuery({ baseUrl: "/api" }),
    tagTypes: ["RoomsActive", "RoomsAvailable"],
    endpoints: (builder) => ({
        getActiveRooms: builder.query<Page<RoomDto>, GetActiveRoomsArgs>({
            query: ({ page, size, sort, equipment }) => ({
                url: "/v1/rooms/active",
                params: buildParams({ page, size, sort, equipment }),
            }),
            providesTags: ["RoomsActive"],
        }),

        getAvailableRooms: builder.query<Page<RoomDto>, GetAvailableRoomsArgs>({
            query: ({ from, to, persons, page, size, sort, equipment }) => ({
                url: "/v1/rooms/available",
                params: buildParams({ from, to, persons, page, size, sort, equipment }),
            }),
            providesTags: ["RoomsAvailable"],
        }),
    }),
});

export const { useGetActiveRoomsQuery, useGetAvailableRoomsQuery } = roomsApi;