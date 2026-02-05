import { Alert, Box, Button, Group, Paper, Stack, Text, Title } from "@mantine/core";
import { IconAlertTriangle, IconHome, IconInfoCircle } from "@tabler/icons-react";
import { useNavigate } from "react-router";
import { useTranslation } from "react-i18next";

interface FeatureUnavailableProps {
    title?: string;
    message?: string;
    hint?: string;
    showBackHome?: boolean;
}

export const FeatureUnavailable = ({
                                       title,
                                       message,
                                       hint,
                                       showBackHome = true,
                                   }: FeatureUnavailableProps) => {
    const navigate = useNavigate();
    const { t: transl } = useTranslation();

    return (
        <Box style={{ maxWidth: 760, margin: "0 auto", padding: "24px 16px" }}>
            <Paper radius="xl" p="lg" withBorder shadow="sm">
                <Stack gap="md">
                    <Group gap="sm" align="center">
                        <Box
                            style={{
                                width: 42,
                                height: 42,
                                borderRadius: 999,
                                display: "flex",
                                alignItems: "center",
                                justifyContent: "center",
                                background: "var(--mantine-color-blue-0)",
                                border: "1px solid var(--mantine-color-blue-2)",
                            }}
                        >
                            <IconAlertTriangle size={22} color="var(--mantine-color-blue-7)" />
                        </Box>
                        <div style={{ flex: 1 }}>
                            <Title order={3} style={{ margin: 0 }}>
                                {title ?? transl("common.featureUnavailable.title")}
                            </Title>
                            <Text c="dimmed" size="sm">
                                {message ?? transl("common.featureUnavailable.message")}
                            </Text>
                        </div>
                    </Group>
                    <Box mt="lg">
                        <Alert
                            radius="lg"
                            icon={<IconInfoCircle size={18} />}
                            title={transl("common.featureUnavailable.alertTitle")}
                            color="blue"
                            variant="light"
                        >
                            {hint ?? transl("common.featureUnavailable.hint")}
                        </Alert>
                    </Box>
                    {showBackHome && (
                        <Group justify="flex-end">
                            <Button
                                variant="light"
                                leftSection={<IconHome size={18} />}
                                onClick={() => navigate("/")}
                            >
                                {transl("common.featureUnavailable.actions.backHome")}
                            </Button>
                        </Group>
                    )}
                </Stack>
            </Paper>
        </Box>
    );
};