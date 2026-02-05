import { Box, Button, Card, Group, NumberInput, Stack, Text } from "@mantine/core";
import { DateTimePicker } from "@mantine/dates";
import { useState } from "react";
import type { DraftRange, SearchCriteria } from "../../../features/rooms/model/searchTypes.ts";
import { normalizePickerValueToBackend, parseLocalDateTime } from "../../../shared/lib/dateTime.ts";
import { useTranslation } from "react-i18next";

interface SearchCardProps {
    onDraftChange?: (draft: DraftRange) => void;
    onSubmit?: (criteria: SearchCriteria) => void;
    onClear?: () => void;
}

interface FieldProps {
    label?: string;
    flex: string;
    errorMessage?: string | null;
    children: React.ReactNode;
}

const Field = ({ label, flex, errorMessage, children }: FieldProps) => {
    const labelText = label ?? "\u00A0";
    const errorText = errorMessage ?? "\u00A0";

    return (
        <Box style={{ flex }}>
            <Text fw={600} size="sm" style={{ minHeight: "1.5em", display: "flex", alignItems: "flex-end" }}>
                {labelText}
            </Text>

            {children}

            <Text size="xs" c={errorMessage ? "red" : "dimmed"} style={{ minHeight: "1.25em" }}>
                {errorText}
            </Text>
        </Box>
    );
};

export const SearchCard = ({ onDraftChange, onSubmit, onClear }: SearchCardProps) => {
    const { t: transl } = useTranslation();
    const [draftFrom, setDraftFrom] = useState<string | null>(null);
    const [draftTo, setDraftTo] = useState<string | null>(null);
    const [draftPersons, setDraftPersons] = useState<number>(1);
    const fromDate = draftFrom ? parseLocalDateTime(draftFrom) : null;
    const toDate = draftTo ? parseLocalDateTime(draftTo) : null;
    const toBeforeFrom = fromDate !== null && toDate !== null && toDate.getTime() <= fromDate.getTime();
    const toErrorMessage = toBeforeFrom ? transl("home.search.errors.toAfterFrom") : null;
    const isValid = fromDate !== null && toDate !== null && toDate.getTime() > fromDate.getTime();
    const handleFromChange = (value: string | null) => {
        const normalized = value ? normalizePickerValueToBackend(value) : null;
        setDraftFrom(normalized);
        onDraftChange?.({ from: normalized, to: draftTo });
        if (value === null) onClear?.();
    };
    const handleToChange = (value: string | null) => {
        const normalized = value ? normalizePickerValueToBackend(value) : null;
        setDraftTo(normalized);
        onDraftChange?.({ from: draftFrom, to: normalized });
        if (value === null) onClear?.();
    };
    const handleSubmit = () => {
        if (!isValid || !draftFrom || !draftTo) return;
        onSubmit?.({
            from: draftFrom,
            to: draftTo,
            persons: draftPersons,
        });
    };

    return (
        <Card radius="xl" p="lg" shadow="sm" withBorder>
            <Stack gap="md">
                <Group justify="space-between" align="flex-end" wrap="wrap">
                    <Field label={transl("home.search.fields.from")} flex="1 1 260px">
                        <DateTimePicker
                            value={draftFrom}
                            onChange={handleFromChange}
                            clearable
                            valueFormat="D. M. YYYY HH:mm"
                            withSeconds={false}
                            timePickerProps={{ withDropdown: true }}
                            popoverProps={{ withinPortal: true, zIndex: 100000 }}
                        />
                    </Field>

                    <Field label={transl("home.search.fields.to")} flex="1 1 260px" errorMessage={toErrorMessage}>
                        <DateTimePicker
                            value={draftTo}
                            onChange={handleToChange}
                            clearable
                            valueFormat="D. M. YYYY HH:mm"
                            withSeconds={false}
                            minDate={fromDate ?? undefined}
                            error={Boolean(toErrorMessage)}
                            timePickerProps={{ withDropdown: true }}
                            popoverProps={{ withinPortal: true, zIndex: 100000 }}
                        />
                    </Field>

                    <Field label={transl("home.search.fields.persons")} flex="0 1 180px">
                        <NumberInput
                            min={1}
                            max={15}
                            value={draftPersons}
                            onChange={(value) => setDraftPersons(typeof value === "number" ? value : 1)}
                        />
                    </Field>

                    <Field flex="0 1 200px">
                        <Button fullWidth size="md" radius="md" disabled={!isValid} onClick={handleSubmit}>
                            {transl("home.search.actions.findAvailable")}
                        </Button>
                    </Field>
                </Group>
            </Stack>
        </Card>
    );
};