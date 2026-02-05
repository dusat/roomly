import { Group, Text, Box, Tooltip, Paper } from "@mantine/core";
import type { ReactNode } from "react";

type InfoItemTone = "primary" | "muted";
type InfoValueTone = "default" | "success" | "danger" | "dimmed";

interface InfoItemProps {
    icon: ReactNode;
    label: string;
    value: ReactNode;
    withTooltip?: boolean;
    clampLabel?: boolean;
    tone?: InfoItemTone;
    accentColor?: string;
    valueTone?: InfoValueTone;
}

const valueColor = (tone: InfoValueTone): string | undefined => {
    switch (tone) {
        case "success":
            return "green";
        case "danger":
            return "red";
        case "dimmed":
            return "dimmed";
        case "default":
        default:
            return undefined;
    }
};

export const InfoItem = ({
                             icon,
                             label,
                             value,
                             withTooltip = false,
                             clampLabel = true,
                             tone = "muted",
                             accentColor,
                             valueTone = "default",
                         }: InfoItemProps) => {


    const labelNode = (
        <Text
            size="sm"
            c="dimmed"
            lineClamp={clampLabel ? 2 : undefined}
            style={{
                whiteSpace: clampLabel ? "normal" : "nowrap",
                wordBreak: "break-word",
            }}
        >
            {label}
        </Text>
    );

    const background =
        tone === "primary"
            ? "var(--mantine-color-blue-0)"
            : "var(--mantine-color-gray-0)";

    const border =
        tone === "primary"
            ? "1px solid var(--mantine-color-blue-2)"
            : "1px solid var(--mantine-color-gray-2)";

    return (
        <Paper radius="md" p="sm" style={{ background: background, border }}>
            <Group gap="sm" wrap="nowrap" align="flex-start">
                <Box style={{ flexShrink: 0, color: accentColor ? `var(--mantine-color-${accentColor}-6)` : undefined }}>
                    {icon}
                </Box>
                <div style={{ minWidth: 0, flex: 1 }}>
                    {withTooltip ? (
                        <Tooltip label={label} withArrow>
                            {labelNode}
                        </Tooltip>
                    ) : (
                        labelNode
                    )}
                    <Text fw={600} c={valueColor(valueTone)}>
                        {value}
                    </Text>
                </div>
            </Group>
        </Paper>
    );
};